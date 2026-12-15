// Real browser smoke test of the Launcher prototype car widget (LCH-23) via Chrome DevTools Protocol.
// No npm dependencies. Requires Node >=22 and a locally installed Chrome/Chromium.
// The vehicle pack is synthetic: 48 WebP silhouettes drawn in the page, never a real asset.
import assert from "node:assert/strict";
import {spawn} from "node:child_process";
import {mkdtemp, readFile, rm} from "node:fs/promises";
import {createServer} from "node:net";
import {tmpdir} from "node:os";
import {join} from "node:path";
import {once} from "node:events";
import {setTimeout as delay} from "node:timers/promises";

const freePort = await new Promise(resolve => { const probe = createServer().listen(0, "127.0.0.1", () => { const {port} = probe.address(); probe.close(() => resolve(port)); }); });
const profile = await mkdtemp(join(tmpdir(), "blobora-car-"));
const server = spawn("python3", ["-u", "apps/launcher/prototype/server.py", "--port", String(freePort)], {stdio:["ignore","pipe","inherit"]});
let browser, ws;
async function until(fn, description, tries = 100) {
  for (let i = 0; i < tries; i++) {
    const value = await fn();
    if (value) return value;
    await delay(100);
  }
  throw Error("Timeout: " + description);
}

// Builds a stored (uncompressed) ZIP pack in the page and imports it through the drawer input.
const SYNTHETIC_PACK = `(async () => {
  const crcTable = Array.from({length:256}, (_, n) => { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; return c >>> 0; });
  const crc32 = bytes => { let c = 0xffffffff; for (const b of bytes) c = crcTable[(c ^ b) & 255] ^ (c >>> 8); return (c ^ 0xffffffff) >>> 0; };
  const files = [];
  const add = (name, bytes) => files.push({name:new TextEncoder().encode(name), bytes});
  add('pack.json', new TextEncoder().encode(JSON.stringify({format:1, id:'synthetic-test-car', name:'Voiture synthétique de test', version:'1',
    config:{frames:48, homeView:8, doorSteps:1, doorViews:{fl:34}}})));
  const canvas = new OffscreenCanvas(720, 402), context = canvas.getContext('2d');
  for (let index = 0; index < 48; index++) {
    // Profile (16) is the widest silhouette, rear (28) the narrowest; a 2 px antenna sticks out above.
    const width = 140 + 440 * Math.abs(Math.sin((index - 28) * Math.PI / 24));
    context.clearRect(0, 0, 720, 402);
    context.fillStyle = '#7a8290';
    context.fillRect(360 - width / 2, 170, width, 200);
    context.fillRect(359, 60, 2, 110);
    const blob = await canvas.convertToBlob({type:'image/webp', quality:1});
    add('img/car/hero_' + String(index).padStart(2, '0') + '.webp', new Uint8Array(await blob.arrayBuffer()));
  }
  add('img/car/door_fl_1.webp', files[files.length - 48 + 34].bytes);
  const parts = [], central = [];
  let offset = 0;
  const u16 = v => [v & 255, (v >>> 8) & 255], u32 = v => [v & 255, (v >>> 8) & 255, (v >>> 16) & 255, (v >>> 24) & 255];
  for (const file of files) {
    const crc = crc32(file.bytes), size = file.bytes.length;
    const local = new Uint8Array([...u32(0x04034b50), ...u16(20), ...u16(0), ...u16(0), ...u16(0), ...u16(0), ...u32(crc), ...u32(size), ...u32(size), ...u16(file.name.length), ...u16(0)]);
    central.push(new Uint8Array([...u32(0x02014b50), ...u16(20), ...u16(20), ...u16(0), ...u16(0), ...u16(0), ...u16(0), ...u32(crc), ...u32(size), ...u32(size), ...u16(file.name.length), ...u16(0), ...u16(0), ...u16(0), ...u16(0), ...u32(0), ...u32(offset)]), file.name);
    parts.push(local, file.name, file.bytes);
    offset += local.length + file.name.length + size;
  }
  const centralSize = central.reduce((sum, part) => sum + part.length, 0);
  const end = new Uint8Array([...u32(0x06054b50), ...u16(0), ...u16(0), ...u16(files.length), ...u16(files.length), ...u32(centralSize), ...u32(offset), ...u16(0)]);
  const pack = new File([...parts, ...central, end], 'synthetic.zip', {type:'application/zip'});
  const input = document.querySelector('[data-launcher-vehicle-pack]');
  const transfer = new DataTransfer(); transfer.items.add(pack); input.files = transfer.files;
  input.dispatchEvent(new Event('change', {bubbles:true}));
  return true;
})()`;

const STATE = `(() => {
  const m = document.querySelector('.dashboard-page [data-car-widget-model]');
  if (!m || !m.bounds) return null;
  const widget = m.closest('.vehicle-widget').getBoundingClientRect();
  const rect = box => { const r = m.image.getBoundingClientRect(), n = m.bounds.natural, s = Math.min(r.width / n.width, r.height / n.height);
    const cw = n.width * s, ch = n.height * s, cl = r.left + (r.width - cw) / 2, ct = r.top + (r.height - ch) / 2;
    return {left:cl + box.left * cw, right:cl + box.right * cw, top:ct + box.top * ch, bottom:ct + box.bottom * ch}; };
  const inside = c => c.left >= widget.left - 0.5 && c.right <= widget.right + 0.5 && c.top >= widget.top - 0.5 && c.bottom <= widget.bottom + 0.5;
  const rear = rect(m.bounds.rear);
  return {frame:m.frame, motion:m.motionState, docked:m.isDocked, pinned:m.isPinned, wide:m.wide,
    unionInside:inside(rect(m.bounds.union)), rearInside:inside(rear), rearLeftGap:rear.left - widget.left, widgetHeight:widget.height,
    insetOpacity:Number(getComputedStyle(m.inset).opacity), reading:m.querySelector('[data-speed-reading]').textContent,
    antennaIgnored:m.bounds.union.top > 0.3};
})()`;

try {
  let output = "";
  server.stdout.on("data", chunk => output += chunk);
  const base = await until(() => output.match(/http:\/\/127\.0\.0\.1:\d+\/apps\/launcher\/prototype\//)?.[0], "prototype server");
  browser = spawn(process.env.CHROME_BIN || "google-chrome", [
    "--headless", "--disable-gpu", "--disable-dev-shm-usage", "--no-first-run",
    "--no-default-browser-check", "--remote-debugging-port=0",
    "--user-data-dir=" + profile, "about:blank"
  ], {stdio:"ignore"});
  let startupError;
  browser.on("error", error => startupError = error);
  const port = await until(async () => {
    if (startupError) throw startupError;
    return (await readFile(join(profile, "DevToolsActivePort"), "utf8").catch(() => "")).split("\n")[0];
  }, "Chrome DevTools port");
  const targets = await (await fetch("http://127.0.0.1:" + port + "/json/list")).json();
  ws = new WebSocket(targets.find(target => target.type === "page").webSocketDebuggerUrl);
  await once(ws, "open");
  let id = 0;
  const pending = new Map(), errors = [];
  ws.addEventListener("message", ({data}) => {
    const msg = JSON.parse(data);
    if (msg.method === "Runtime.exceptionThrown") errors.push(msg.params.exceptionDetails.exception?.description || msg.params.exceptionDetails.text);
    if (pending.has(msg.id)) {
      const {resolve, reject} = pending.get(msg.id);
      pending.delete(msg.id);
      msg.error ? reject(Error(JSON.stringify(msg.error))) : resolve(msg.result);
    }
  });
  const call = (method, params = {}) => new Promise((resolve, reject) => {
    const seq = ++id;
    pending.set(seq, {resolve, reject});
    ws.send(JSON.stringify({id:seq, method, params}));
  });
  const evaluate = async expression => {
    const response = await call("Runtime.evaluate", {expression, returnByValue:true, awaitPromise:true});
    if (response.exceptionDetails) throw Error(JSON.stringify(response.exceptionDetails));
    return response.result.value;
  };
  // Runtime.evaluate can briefly lose its execution context during a Page.navigate/reload.
  // Retry only read-only document readiness, never actions or the widget assertions.
  const waitForDocument = (expression, description) => until(async () => {
    try {
      return await evaluate(expression);
    } catch (error) {
      if (ws.readyState === WebSocket.OPEN &&
          (error.message === '{"code":-32000,"message":"Inspected target navigated or closed"}' ||
           error.message === '{"code":-32000,"message":"Execution context was destroyed."}')) return false;
      throw error;
    }
  }, description);
  const viewport = (width, height) => call("Emulation.setDeviceMetricsOverride", {width, height, deviceScaleFactor:1, mobile:false});
  const speed = kph => evaluate(`window.postMessage({type:'blobora.simulator.snapshot.v1', protocolVersion:1, state:{origin:'SIMULATED', speedKph:${kph === null ? "null" : kph}}}, location.origin)`);
  const state = () => evaluate(STATE);

  await call("Runtime.enable");
  await call("Page.enable");
  await viewport(1280, 720);
  await call("Page.navigate", {url:base});
  await waitForDocument(`location.href === ${JSON.stringify(base)} && document.readyState === 'complete' && Boolean(customElements.get('blobora-vehicle-model'))`, "prototype loaded");
  // Car widget alone on a full-screen desktop.
  await evaluate(`localStorage.setItem('blobora.launcher.dashboardLayout', JSON.stringify({layout:'single', activePage:0, pages:[{layout:'single', widgets:[{id:'car-1', type:'carModel', zone:'full'}]}]}))`);
  const previousDocument = await evaluate("performance.timeOrigin");
  await call("Page.reload");
  await waitForDocument(`performance.timeOrigin !== ${previousDocument} && document.readyState === 'complete' && Boolean(document.querySelector('[data-launcher-vehicle-pack]'))`, "reload");
  await evaluate(SYNTHETIC_PACK);
  await until(() => evaluate("document.querySelector('[data-launcher-car-pack-status]').textContent.includes('pack conservé')"), "pack import");
  await until(() => state(), "silhouettes measured");
  await evaluate(`document.querySelector('.dashboard-page [data-car-widget-model]').closest('.dashboard-page').scrollIntoView({inline:'start'})`);

  let s = await state();
  assert.equal(s.antennaIgnored, true, "thin antenna excluded from the silhouette");

  // Stopped: side profile, centred, nothing truncated.
  await speed(0);
  s = await until(async () => { const v = await state(); return v.motion === "stopped" && v.frame === 16 ? v : null; }, "profile when stopped");
  await delay(900);
  s = await state();
  assert.equal(s.docked, false);
  assert.equal(s.unionInside, true, "every view fits inside the widget");

  // Moving in a wide widget: rear view, car docked left, speed gauge faded in.
  await speed(60);
  s = await until(async () => { const v = await state(); return v.docked && v.frame === 28 ? v : null; }, "docked rear view");
  await delay(1400);
  s = await state();
  assert.equal(s.wide, true);
  assert.equal(s.rearInside, true, "docked rear view is not truncated");
  assert.ok(s.rearLeftGap >= 0 && s.rearLeftGap <= s.widgetHeight * 0.06 + 2, "car against the left edge: " + s.rearLeftGap);
  assert.equal(s.insetOpacity, 1);
  assert.equal(s.reading, "60");

  // Pinned: centred, no inset; released: docked again.
  await evaluate(`document.querySelector('.dashboard-page [data-car-widget-model]').togglePinned(true)`);
  assert.equal((await state()).docked, false);
  await evaluate(`document.querySelector('.dashboard-page [data-car-widget-model]').togglePinned(false)`);
  assert.equal((await state()).docked, true);

  // Doors keep priority: centred while open.
  await evaluate(`window.postMessage({type:'blobora.vehicle.model.doors.v1', state:{'vehicle.doors.driver':true}}, location.origin)`);
  await until(async () => !(await state()).docked, "door open recentres");
  await evaluate(`window.postMessage({type:'blobora.vehicle.model.doors.v1', state:{'vehicle.doors.driver':false}}, location.origin)`);
  await until(async () => (await state()).docked, "door closed docks again");

  // Unknown speed: centred.
  await speed(null);
  await until(async () => !(await state()).docked, "unknown speed recentres");
  await speed(60);
  await until(async () => (await state()).docked, "moving again");

  // Squarer widget: classic behaviour.
  await viewport(760, 720);
  await until(async () => { const v = await state(); return !v.wide && !v.docked ? v : null; }, "square widget stays centred");
  await delay(900);
  assert.equal((await state()).unionInside, true);

  // 800×480 head unit: wide again, docked and untruncated.
  await viewport(800, 480);
  s = await until(async () => { const v = await state(); return v.docked ? v : null; }, "docked at 800×480");
  await delay(1400);
  assert.equal((await state()).rearInside, true);

  assert.deepEqual(errors, []);
  console.log("Launcher car widget smoke test: OK");
} finally {
  ws?.close();
  browser?.kill();
  server.kill();
  await delay(200);
  await rm(profile, {recursive:true, force:true});
}
