#!/usr/bin/env bash
# LCH-18: the Launcher as the Android home screen. Runs on the emulator started by
# android-diagnostic-qualification.sh; the emulator does not qualify a real head unit.
api_version="${1:?API version required}"
set -euo pipefail
export PATH="$ANDROID_HOME/platform-tools:$PATH"
export ANDROID_SERIAL=emulator-5554
launcher=org.blobora.automotive.launcher
home="$launcher/.HomeActivity"
probe=org.blobora.automotive.diagnostic.probe
work="$RUNNER_TEMP/launcher-home"
mkdir -p "$work"

fail() { echo "LCH-18: $*" >&2; adb shell dumpsys activity activities | grep -E 'ResumedActivity|topResumedActivity' >&2 || true; exit 1; }
resumed() { adb shell dumpsys activity activities | tr -d '\r' | grep -E 'mResumedActivity|topResumedActivity|ResumedActivity:' || true; }
wait_resumed() {
  local component="$1" limit="${2:-30}" attempt
  for ((attempt = 0; attempt < limit; attempt++)); do
    if resumed | grep -Fq "$component"; then return 0; fi
    sleep 1
  done
  return 1
}
dump() {
  local attempt
  for attempt in {1..5}; do
    if timeout 15s adb shell uiautomator dump /sdcard/blobora-lch18.xml >/dev/null 2>&1 \
      && timeout 15s adb pull /sdcard/blobora-lch18.xml "$work/ui.xml" >/dev/null 2>&1; then return 0; fi
    sleep 1
  done
  return 1
}
home_text='Poste de conduite'
if [[ "$api_version" == 28 ]]; then home_text='Compatibilité Android 9'; fi
# True when light text is really drawn on the dark dashboard, whatever the accessibility tree says.
home_drawn() {
  adb exec-out screencap > "$work/home.raw"
  adb exec-out screencap -p > "$RUNNER_TEMP/qualification-diagnostics/incomplete-tree.png"
  python - "$work/home.raw" <<'PY'
import struct, sys
raw = open(sys.argv[1], "rb").read()
width, height = struct.unpack("<II", raw[:8])
pixels = raw[len(raw) - width * height * 4:]
light = sum(1 for i in range(0, len(pixels), 4) if min(pixels[i:i + 3]) > 200)
print(f"light pixels: {light} of {width * height}")
sys.exit(0 if 0.01 < light / (width * height) < 0.5 else 1)
PY
}
# On API 36, uiautomator sometimes reads a WebView tree without its leaves until the next page load,
# which the clock triggers every minute. The wait covers one minute change, but only if the screen is drawn.
wait_home_ui() {
  local limit="${1:-20}" attempt started=$SECONDS checked=0
  for ((attempt = 0; attempt < limit || (checked == 1 && SECONDS - started < 100); attempt++)); do
    if dump && grep -Fq "$home_text" "$work/ui.xml"; then return 0; fi
    if [[ "$api_version" == 36 && "$checked" == 0 && "$attempt" -ge 5 ]] && grep -Fq 'Navigation Launcher' "$work/ui.xml"; then
      echo "LCH-18: incomplete accessibility tree, checking the screen itself"
      home_drawn || return 1
      checked=1
    fi
    sleep 1
  done
  cat "$work/ui.xml" >&2 || true
  return 1
}
visible() {
  python -c 'import sys,xml.etree.ElementTree as E; sys.exit(0 if any(sys.argv[2] in (n.get("text"),n.get("content-desc")) and n.get("bounds")!="[0,0][0,0]" for n in E.parse(sys.argv[1]).iter("node")) else 1)' "$work/ui.xml" "$1"
}
# Clear of the bottom edge, where Android 16 also reads a tap as a navigation gesture.
reachable() {
  python -c 'import re,sys,xml.etree.ElementTree as E; nodes=list(E.parse(sys.argv[1]).iter("node")); rect=lambda n: list(map(int,re.findall(r"\d+",n.get("bounds")))); height=rect(nodes[0])[3]; sys.exit(0 if any(sys.argv[2] in (n.get("text"),n.get("content-desc")) and 0 < rect(n)[3] <= height*0.85 for n in nodes) else 1)' "$work/ui.xml" "$1"
}
tap_text() {
  local x y
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; n=next(n for n in E.parse(sys.argv[1]).iter("node") if sys.argv[2] in (n.get("text"),n.get("content-desc")) and n.get("bounds")!="[0,0][0,0]"); a,b,c,d=map(int,re.findall(r"\d+",n.get("bounds"))); print((a+c)//2,(b+d)//2)' "$work/ui.xml" "$1")
  adb shell input tap "$x" "$y"
  sleep 1
}

echo "LCH-18: proposed as a home application"
adb shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME | tr -d '\r' > "$work/homes.txt"
grep -Fq "$launcher" "$work/homes.txt" || { cat "$work/homes.txt"; fail "not proposed as a home application"; }

echo "LCH-18: settings show the current home and open the Android setting"
adb shell am start -W -n "$home" >/dev/null
wait_home_ui || fail "home not displayed before the settings check"
if [[ "$api_version" == 36 ]]; then
  tap_text 'Paramètres du Launcher'
else
  for attempt in {1..6}; do
    if visible 'Paramètres du Launcher'; then break; fi
    adb shell input swipe 160 400 160 200 300; sleep 1; dump
  done
  tap_text 'Paramètres du Launcher'
fi
wait_resumed SettingsActivity || fail "Launcher settings not opened"
found=0
for attempt in {1..14}; do
  dump
  if reachable 'Choisir l’application d’accueil'; then found=1; break; fi
  adb shell input swipe 160 400 160 280 500; sleep 1
done
[[ "$found" == 1 ]] || fail "home application setting not found"
grep -Eq 'État : (l’écran d’accueil Android est|aucun écran d’accueil)' "$work/ui.xml" || { cat "$work/ui.xml"; fail "current home not described"; }
tap_text 'Choisir l’application d’accueil'
for attempt in {1..10}; do
  if resumed | grep -Eq 'com.android.settings|permissioncontroller'; then break; fi
  sleep 1
done
resumed | grep -Eq 'com.android.settings|permissioncontroller' || fail "Android home setting not opened"

echo "LCH-18: chosen as home, Home key and Back key"
adb shell cmd package set-home-activity "$home"
adb shell input keyevent KEYCODE_HOME
wait_resumed HomeActivity || fail "Home key does not open the Launcher"
adb shell am start -W -n "$probe/org.blobora.automotive.diagnostic.DiagnosticActivity" >/dev/null
wait_resumed DiagnosticActivity || fail "probe application not opened"
adb shell input keyevent KEYCODE_HOME
wait_resumed HomeActivity || fail "Home key does not return from another application"
wait_home_ui || fail "home content missing after the Home key"
adb shell input keyevent KEYCODE_BACK
sleep 3
resumed | grep -Fq HomeActivity || fail "Back key leaves the home screen"
wait_home_ui || fail "home content missing after the Back key"

if [[ "$api_version" == 36 ]]; then
  echo "LCH-18: Back closes the application library"
  tap_text 'Bibliothèque d’applications'
  dump
  visible 'Fermer' || fail "library not opened"
  # The clock changes every minute and must not close the panel.
  sleep $((65 - 10#$(adb shell date +%S | tr -d '\r')))
  dump
  visible 'Fermer' || fail "library closed by the clock"
  adb shell input keyevent KEYCODE_BACK
  closed=0
  for attempt in {1..10}; do
    dump
    if ! visible 'Fermer' && visible 'Poste de conduite'; then closed=1; break; fi
    sleep 1
  done
  [[ "$closed" == 1 ]] || { cat "$work/ui.xml"; fail "Back does not close the library"; }

  echo "LCH-18: survives the web engine being killed"
  adb root >/dev/null 2>&1 || true
  sleep 2
  adb wait-for-device
  app_pid="$(adb shell pidof "$launcher" | tr -d '\r')"
  adb shell ps -A -o PID,NAME | tr -d '\r' > "$work/processes.txt"
  engine_pid="$(awk '/sandboxed_process/ {print $1; exit}' "$work/processes.txt")"
  [[ -n "$engine_pid" ]] || { cat "$work/processes.txt"; fail "web engine process not found"; }
  adb shell kill -9 "$engine_pid"
  sleep 3
  adb shell ps -A -o PID | tr -d ' \r' | grep -Fxq "$engine_pid" && fail "web engine still running"
  [[ "$(adb shell pidof "$launcher" | tr -d '\r')" == "$app_pid" ]] || fail "the Launcher stopped with its web engine"
  wait_resumed HomeActivity || fail "Launcher not in front after the web engine stopped"
  wait_home_ui 30 || fail "home not rebuilt after the web engine stopped"
fi

echo "LCH-18: displayed after a restart"
# Android writes the chosen home application to storage about 10 s later, and "adb reboot" skips
# the orderly shutdown: restarting at once would lose the choice, not test the Launcher.
sleep 20
adb reboot
sleep 15
timeout 120 adb wait-for-device
timeout 300 bash -c 'until [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d "\r")" == 1 ]]; do sleep 5; done'
wait_resumed HomeActivity 120 || fail "Launcher not displayed after the restart"
adb shell wm size
wait_home_ui 40 || fail "home content missing after the restart"
echo "LCH-18: Android home qualified on API $api_version"
