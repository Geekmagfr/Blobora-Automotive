#!/usr/bin/env bash
# LCH-25: a head unit broadcast must reach the home screen and the vehicle screen. Runs on the emulator
# started by android-diagnostic-qualification.sh; it does not qualify a real head unit.
api_version="${1:?API version required}"
set -euo pipefail
export PATH="$ANDROID_HOME/platform-tools:$PATH"
export ANDROID_SERIAL=emulator-5554
launcher=org.blobora.automotive.launcher
work="$RUNNER_TEMP/launcher-vehicle"
mkdir -p "$work"

fail() { echo "LCH-25: $*" >&2; cat "$work/ui.xml" >&2 || true
  adb shell run-as "$launcher" sh -c 'cat files/*journal*' >&2 || true
  adb exec-out screencap -p > "$RUNNER_TEMP/qualification-diagnostics/vehicle.png" || true
  exit 1
}
dump() {
  timeout 15s adb shell uiautomator dump /sdcard/blobora-lch25.xml >/dev/null 2>&1 \
    && timeout 15s adb pull /sdcard/blobora-lch25.xml "$work/ui.xml" >/dev/null 2>&1
}
wait_text() {
  local text="$1" limit="${2:-30}" attempt
  for ((attempt = 0; attempt < limit; attempt++)); do
    if dump && grep -Fq "$text" "$work/ui.xml"; then return 0; fi
    sleep 1
  done
  return 1
}
tap() {
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; n=next(n for n in E.parse(sys.argv[1]).iter("node") if sys.argv[2] in (n.get("text") or n.get("content-desc") or "") and n.get("bounds")!="[0,0][0,0]"); a,b,c,d=map(int,re.findall(r"\d+",n.get("bounds"))); print((a+c)//2,(b+d)//2)' "$work/ui.xml" "$1")
  adb shell input tap "$x" "$y"
}
send() { adb shell am broadcast -a com.can.doorinfo "$@" >/dev/null; }

# On API 36, a page reloaded after a first uiautomator dump is often read without its content. Each state
# is therefore shown by a new process before its first dump.
start_home() {
  adb shell am force-stop "$launcher"
  adb shell am start -W -n "$launcher/.HomeActivity" >/dev/null
  sleep 5
  if [[ $# -gt 0 ]]; then send "$@"; sleep 5; fi
}

adb shell input keyevent KEYCODE_WAKEUP
start_home
wait_text 'Véhicule · Indisponible' 60 || fail "home does not say that no source is connected"
start_home --ez door_fl true --ez door_fr false --ei speed 42
wait_text 'Porte avant gauche ouverte' 60 || fail "open door not shown on the home screen"
start_home --ez door_fl false --ez door_fr false --ei speed 0
wait_text 'Ouvrants suivis fermés (2 sur 6)' 60 || fail "closed door not shown on the home screen"
tap 'Ouvrants suivis fermés'
wait_text 'Mon véhicule' || fail "vehicle screen not opened"
wait_text 'Porte avant droite' || fail "reading missing from the vehicle screen"
grep -Fq 'Diffusions de l’autoradio' "$work/ui.xml" || fail "source of the reading missing"
adb exec-out screencap -p > "$work/vehicle-api$api_version.png"
adb shell input keyevent KEYCODE_BACK
echo "LCH-25: vehicle reading qualified on API $api_version"
