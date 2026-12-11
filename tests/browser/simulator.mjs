// Real browser smoke test via Chrome DevTools Protocol; no npm dependencies.
// Requires Node >=22 and a locally installed Chrome/Chromium.
import assert from "node:assert/strict";
import {spawn} from "node:child_process";
import {mkdtemp, readFile, rm} from "node:fs/promises";
import {tmpdir} from "node:os";
import {join} from "node:path";
import {once} from "node:events";
import {setTimeout as delay} from "node:timers/promises";

const profile = await mkdtemp(join(tmpdir(), "blobora-ui-"));
const server = spawn("python", ["-m", "simulator.server", "--port", "0"], {stdio:["ignore","pipe","inherit"]});
let browser, ws;
async function until(fn, description) {
  for (let i=0;i<100;i++) {
    const value=await fn();
    if(value) return value;
    await delay(100);
  }
  throw Error("Timeout: "+description);
}
try {
  let output="";
  server.stdout.on("data", chunk=>output+=chunk);
  const base=await until(()=>output.match(/http:\/\/127\.0\.0\.1:\d+/)?.[0],"server");
  browser=spawn(process.env.CHROME_BIN || "google-chrome",[
    "--headless","--disable-gpu","--disable-dev-shm-usage","--no-first-run",
    "--no-default-browser-check","--remote-debugging-port=0",
    "--user-data-dir="+profile,"about:blank"
  ],{stdio:"ignore"});
  let startupError;
  browser.on("error", error=>startupError=error);
  const port=await until(async()=>{
    if(startupError) throw startupError;
    return (await readFile(join(profile,"DevToolsActivePort"),"utf8").catch(()=> "")).split("\n")[0];
  },"Chrome DevTools port");
  const targets=await (await fetch("http://127.0.0.1:"+port+"/json/list")).json();
  ws=new WebSocket(targets.find(target=>target.type==="page").webSocketDebuggerUrl);
  await once(ws,"open");
  let id=0;
  const pending=new Map(), errors=[];
  ws.addEventListener("message",({data})=>{
    const msg=JSON.parse(data);
    if(msg.method==="Runtime.exceptionThrown") errors.push(msg.params.exceptionDetails.text);
    if(pending.has(msg.id)){
      const {resolve,reject}=pending.get(msg.id);
      pending.delete(msg.id);
      msg.error?reject(Error(JSON.stringify(msg.error))):resolve(msg.result);
    }
  });
  const call=(method,params={})=>new Promise((resolve,reject)=>{
    const seq=++id;
    pending.set(seq,{resolve,reject});
    ws.send(JSON.stringify({id:seq,method,params}));
  });
  const evaluate=async expression=>{
    const response=await call("Runtime.evaluate",{expression,returnByValue:true});
    if(response.exceptionDetails) throw Error(JSON.stringify(response.exceptionDetails));
    return response.result.value;
  };
  await call("Runtime.enable");
  await call("Page.enable");
  await call("Page.navigate",{url:base});
  const ready=async (speed,rpm)=>until(()=>evaluate(
    `document.getElementById("speed-value")?.textContent === ${JSON.stringify(speed)} &&
      document.getElementById("rpm-value")?.textContent === ${JSON.stringify(rpm)}`), "gauge readings "+speed+"/"+rpm);
  await ready("0","850");
  const needle=async id=>evaluate(`(()=>{const n=document.querySelector("#${id}-gauge line[visibility]");return [n.getAttribute("visibility"),n.getAttribute("x2"),n.getAttribute("y2")];})()`);
  const initial=await needle("speed");
  assert.equal(initial[0],"visible");
  // Exercise actual input listeners, not direct HTTP mutation.
  const change=async (index,value)=>evaluate(`(()=>{const n=document.querySelectorAll('#controls input[type=range]')[${index}];n.value=${value};n.dispatchEvent(new Event('change',{bubbles:true}));})()`);
  await change(0,90);
  await change(1,2200);
  await ready("90","2200");
  assert.notDeepEqual(await needle("speed"),initial);
  await evaluate(`document.querySelector("#controls .control input[type=checkbox]").click()`);
  await ready("—","2200");
  assert.equal((await needle("speed"))[0],"hidden");
  await evaluate(`document.getElementById("reset").click()`);
  await ready("0","850");
  assert.deepEqual(await needle("speed"),initial);
  await evaluate(`document.getElementById("preset").click()`);
  await until(()=>evaluate(`document.getElementById("playback").textContent.includes("En cours")`),"preset starts");
  assert.equal(await evaluate(`document.querySelector("#controls input[type=range]").disabled`),true);
  await evaluate(`document.getElementById("stop").click()`);
  await until(()=>evaluate(`document.getElementById("playback").textContent.includes("Arrêté")`),"preset stops");
  await evaluate(`document.getElementById("reset").click()`);
  await until(()=>evaluate(`!document.querySelector("#controls input[type=range]").disabled`),"manual mode restored");
  await until(()=>evaluate('document.querySelector("#android-profile").options.length === 3'),"Android profile catalog");
  await evaluate(`(()=>{const n=document.getElementById("android-profile");n.value="autoradio-api28-anonymized-demo";n.dispatchEvent(new Event("change"));document.getElementById("apply-android-profile").click();})()`);
  await until(()=>evaluate('document.getElementById("android-profile-info").textContent.includes("versions incohérentes")'),"Android version conflict");
  assert.equal(await evaluate('document.getElementById("android-profile-details").textContent.includes("API 30 SdkExtensions.getExtensionVersion: absente")'),true);
  await until(()=>evaluate('document.querySelector("#profile").options.length === 3'),"profile catalog");
  await evaluate(`(()=>{const n=document.getElementById("profile");n.value="peugeot-307-2004-aee2001-demo";n.dispatchEvent(new Event("change"));document.getElementById("apply-profile").click();})()`);
  await until(()=>evaluate('document.getElementById("profile-info").textContent.includes("Peugeot 307")'),"profile selection");
  assert.equal(await evaluate('document.querySelector("#controls .control small").textContent'),"Source logique : OBD");
  await ready("0","850");
  await until(()=>evaluate('document.querySelector("#mechanical-profile").options.length === 2'),"mechanical catalog");
  await evaluate('document.getElementById("drive-mode").click()');
  await until(()=>evaluate('document.getElementById("mode").textContent.includes("DYNAMIQUE")'),"dynamic mode");
  await evaluate(`(()=>{document.getElementById("gear").value="1";document.getElementById("engagement").value="50";document.getElementById("throttle").value="100";document.getElementById("drive-step").click();})()`);
  await until(()=>evaluate('Number(document.getElementById("speed-value").textContent)>0'),"dynamic launch");
  assert.equal(await evaluate('document.getElementById("export").disabled'),true);
  await evaluate('document.getElementById("drive-run").click()');
  await until(()=>evaluate('Number(document.getElementById("speed-value").textContent)>5'),"continuous dynamics");
  await evaluate('document.getElementById("drive-run").click()');
  await evaluate('document.getElementById("reset").click()');
  await ready("0","850");
  await evaluate('document.getElementById("drive-preset").click()');
  await until(()=>evaluate('document.getElementById("playback").textContent.includes("En cours")'),"drive scenario starts");
  assert.equal(await evaluate('document.getElementById("drive-controls").disabled'),true);
  assert.equal(await evaluate('document.getElementById("export").disabled'),false);
  await until(()=>evaluate('Number(document.getElementById("speed-value").textContent)>0'),"scenario launch");
  await until(()=>evaluate('document.getElementById("gear-advice").textContent.includes("↑ 2")'),"upshift indicator");
  await evaluate('document.getElementById("stop").click()');
  await until(()=>evaluate('document.getElementById("playback").textContent.includes("Arrêté")'),"drive scenario stops");
  assert.equal(await evaluate('document.getElementById("gear-advice").textContent.includes("Aucun conseil")'),true);
  await evaluate('document.getElementById("reset").click()');
  await ready("0","850");

  await evaluate('document.getElementById("record-start").click()');
  await until(()=>evaluate('document.getElementById("recording-status").textContent.includes("Enregistrement en cours")'),"recording starts");
  await change(1,1800);
  await ready("0","1800");
  await change(0,25);
  await ready("25","1800");
  await evaluate('document.getElementById("record-stop").click()');
  await until(()=>evaluate('document.getElementById("recording-status").textContent.includes("2 entrée(s)")'),"recording stops with two records");
  const recordedState=await (await fetch(base+"/api/v1/state")).json();
  assert.equal(recordedState.playback.status,"manual");
  assert.equal(recordedState.recording.count,2);
  assert.equal(await evaluate('document.getElementById("replay-recording").disabled'),false,JSON.stringify(recordedState));
  await evaluate('(()=>{document.getElementById("replay-speed").value="2";document.getElementById("replay-recording").click();})()');
  await until(()=>evaluate('document.getElementById("playback").textContent.includes("Terminé · 2/2")'),"recording replay completes");
  await ready("25","1800");
  assert.deepEqual(errors,[]);
  console.log("PASS: browser startup, analog/digital gauges, input changes, unavailable, reset, timed preset, stop, manual mode.");
} finally {
  ws?.close();
  for(const child of [browser,server]){
    if(child?.pid && child.exitCode===null && child.signalCode===null){
      const ended=once(child,"exit"); child.kill(); await ended;
    }
  }
  await rm(profile,{recursive:true,force:true,maxRetries:5,retryDelay:100});
}
