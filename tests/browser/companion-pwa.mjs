import assert from "node:assert/strict";
import {createServer} from "node:http";
import {spawn} from "node:child_process";
import {mkdtemp, readFile, stat, rm} from "node:fs/promises";
import {tmpdir} from "node:os";
import {dirname, extname, resolve, sep} from "node:path";
import {fileURLToPath} from "node:url";
import {once} from "node:events";
import {setTimeout as delay} from "node:timers/promises";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "../../apps/companion/web");
const profile = await mkdtemp(resolve(tmpdir(), "blobora-companion-pwa-"));
const contentTypes = new Map([
  [".css", "text/css; charset=utf-8"],
  [".html", "text/html; charset=utf-8"],
  [".js", "text/javascript; charset=utf-8"],
  [".json", "application/json; charset=utf-8"],
  [".png", "image/png"],
  [".svg", "image/svg+xml"],
  [".webmanifest", "application/manifest+json; charset=utf-8"],
]);
const server = createServer(async (request, response) => {
  if (request.method !== "GET") {
    response.writeHead(405).end();
    return;
  }
  let pathname;
  try {
    pathname = decodeURIComponent(new URL(request.url, "http://127.0.0.1").pathname);
  } catch {
    response.writeHead(400).end();
    return;
  }
  let path = resolve(root, `.${pathname}`);
  if (path !== root && !path.startsWith(root + sep)) {
    response.writeHead(403).end();
    return;
  }
  try {
    if ((await stat(path)).isDirectory()) path = resolve(path, "index.html");
    const body = await readFile(path);
    response.writeHead(200, {"Content-Type": contentTypes.get(extname(path)) ?? "application/octet-stream"});
    response.end(body);
  } catch {
    response.writeHead(404).end("Not found");
  }
});
await new Promise((resolveListen, reject) => {
  server.once("error", reject);
  server.listen(0, "127.0.0.1", resolveListen);
});
const base = `http://127.0.0.1:${server.address().port}/`;
let browser;
let ws;

async function until(fn, description) {
  for (let attempt = 0; attempt < 120; attempt += 1) {
    const value = await fn();
    if (value) return value;
    await delay(100);
  }
  throw Error(`Timeout: ${description}`);
}

try {
  browser = spawn(process.env.CHROME_BIN || "google-chrome", [
    "--headless", "--disable-gpu", "--disable-dev-shm-usage", "--no-first-run",
    "--no-default-browser-check", "--remote-debugging-port=0", `--user-data-dir=${profile}`, "about:blank",
  ], {stdio: "ignore"});
  let startupError;
  browser.on("error", (error) => { startupError = error; });
  const port = await until(async () => {
    if (startupError) throw startupError;
    return (await readFile(resolve(profile, "DevToolsActivePort"), "utf8").catch(() => "")).split("\n")[0];
  }, "Chrome DevTools port");
  const targets = await (await fetch(`http://127.0.0.1:${port}/json/list`)).json();
  ws = new WebSocket(targets.find((target) => target.type === "page").webSocketDebuggerUrl);
  await once(ws, "open");
  let sequence = 0;
  const pending = new Map();
  const errors = [];
  ws.addEventListener("message", ({data}) => {
    const message = JSON.parse(data);
    if (message.method === "Runtime.exceptionThrown") errors.push(message.params.exceptionDetails.text);
    if (!pending.has(message.id)) return;
    const {resolve: resolveCall, reject} = pending.get(message.id);
    pending.delete(message.id);
    message.error ? reject(Error(JSON.stringify(message.error))) : resolveCall(message.result);
  });
  const call = (method, params = {}) => new Promise((resolveCall, reject) => {
    const id = ++sequence;
    pending.set(id, {resolve: resolveCall, reject});
    ws.send(JSON.stringify({id, method, params}));
  });
  const evaluate = async (expression) => {
    const response = await call("Runtime.evaluate", {expression, awaitPromise: true, returnByValue: true});
    if (response.exceptionDetails) throw Error(JSON.stringify(response.exceptionDetails));
    return response.result.value;
  };

  await call("Runtime.enable");
  await call("Page.enable");
  await call("Network.enable");
  await call("Page.navigate", {url: base});
  await until(() => evaluate('document.title === "Companion — Blobora Automotive"'), "Companion page");

  const manifest = await evaluate(`fetch("./manifest.webmanifest").then((response) => response.json())`);
  assert.equal(manifest.display, "standalone");
  assert.equal(manifest.lang, "fr");
  assert.deepEqual(manifest.icons.map((icon) => icon.sizes).sort(), ["192x192", "512x512"]);
  assert.equal(await evaluate('document.querySelector("link[rel=apple-touch-icon]")?.getAttribute("href")'), "./assets/apple-touch-icon.png");

  await until(() => evaluate('navigator.serviceWorker.controller?.state === "activated"'), "active Companion service worker");
  const cacheReport = await evaluate(`(async () => {
    const keys = await caches.keys();
    const cache = await caches.open(keys.find((key) => key.startsWith("blobora-companion-shell-")));
    const urls = (await cache.keys()).map((request) => new URL(request.url).pathname);
    return {urls, apiCached: urls.some((url) => url.includes("/api/"))};
  })()`);
  assert.equal(cacheReport.apiCached, false);
  assert.ok(cacheReport.urls.some((url) => url.endsWith("/index.html")));
  assert.ok(cacheReport.urls.some((url) => url.endsWith("/companion.css")));
  assert.ok(cacheReport.urls.some((url) => url.endsWith("/assets/companion-icon-512.png")));
  await evaluate('fetch("./api/v1/private-test").catch(() => null)');
  const apiCacheCount = await evaluate(`(async () => {
    const keys = await caches.keys();
    const entries = await Promise.all(keys.map(async (key) => (await (await caches.open(key)).keys()).map((request) => request.url)));
    return entries.flat().filter((url) => url.includes("/api/")).length;
  })()`);
  assert.equal(apiCacheCount, 0, "API responses must never be cached");

  await until(() => evaluate('document.querySelector("#install-dialog")?.open === true'), "first-run install invitation");
  await evaluate('document.querySelector("#install-later").click()');
  const postponed = await evaluate('JSON.parse(localStorage.getItem("blobora.companion.install-prompt.v1"))');
  assert.equal(postponed.status, "later");
  assert.ok(postponed.remindAt > Date.now());
  await call("Page.navigate", {url: base});
  await until(() => evaluate('document.readyState === "complete"'), "page reload after postponing");
  await delay(1000);
  assert.equal(await evaluate('document.querySelector("#install-dialog")?.open'), false, "postponing suppresses the invitation");

  await evaluate(`Object.defineProperty(navigator, "userAgent", {configurable: true, value: "Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 Version/18.0 Mobile/15E148 Safari/604.1"})`);
  await evaluate('document.querySelector("#open-install").click()');
  assert.match(await evaluate('document.querySelector("#install-instructions").textContent'), /Safari.*Partager.*écran d’accueil/);
  await evaluate('document.querySelector("#install-help-close").click()');
  await evaluate(`Object.defineProperty(navigator, "userAgent", {configurable: true, value: "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/130.0.0.0 Mobile Safari/537.36"})`);
  await evaluate('document.querySelector("#open-install").click()');
  assert.match(await evaluate('document.querySelector("#install-instructions").textContent'), /Android.*menu.*Installer l’application/);
  await evaluate('document.querySelector("#install-help-close").click()');

  await evaluate(`localStorage.removeItem("blobora.companion.install-prompt.v1")`);
  await call("Page.navigate", {url: base});
  await until(() => evaluate('document.querySelector("#install-dialog")?.open === true'), "install invitation after clearing state");
  await evaluate(`(() => {
    window.__nativePromptCalled = false;
    const event = new Event("beforeinstallprompt", {cancelable: true});
    Object.defineProperties(event, {
      prompt: {value: async () => { window.__nativePromptCalled = true; }},
      userChoice: {value: Promise.resolve({outcome: "dismissed", platform: "test"})},
    });
    window.dispatchEvent(event);
    document.querySelector("#install-primary").click();
  })()`);
  await until(() => evaluate('JSON.parse(localStorage.getItem("blobora.companion.install-prompt.v1"))?.status === "dismissed"'), "durable install refusal");
  assert.equal(await evaluate("window.__nativePromptCalled"), true);
  await call("Page.navigate", {url: base});
  await until(() => evaluate('document.readyState === "complete"'), "page reload after refusal");
  await delay(1000);
  assert.equal(await evaluate('document.querySelector("#install-dialog")?.open'), false, "refusal suppresses future automatic invitations");

  await call("Network.emulateNetworkConditions", {
    offline: true, latency: 0, downloadThroughput: 0, uploadThroughput: 0, connectionType: "none",
  });
  await call("Page.navigate", {url: `${base}index.html`});
  await until(() => evaluate('document.querySelector("#home-title")?.textContent === "Bonjour"'), "cached Companion shell while offline");
  await call("Network.emulateNetworkConditions", {
    offline: false, latency: 0, downloadThroughput: -1, uploadThroughput: -1,
  });
  assert.deepEqual(errors, []);
  console.log("PASS: PWA manifest/icons, static-only cache, offline shell, first-use invitation, reminder, durable refusal, and Android/iOS help.");
} finally {
  ws?.close();
  if (browser?.pid && browser.exitCode === null && browser.signalCode === null) {
    const ended = once(browser, "exit");
    browser.kill();
    await ended;
  }
  await new Promise((resolveClose) => server.close(resolveClose));
  await rm(profile, {recursive: true, force: true, maxRetries: 5, retryDelay: 100});
}
