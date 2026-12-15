#!/usr/bin/env bash
# LCH-27: captures one page of an application chosen in the Launcher, here the Blobora diagnostic, through
# the accessibility service. Runs on the emulator; it does not qualify a real vehicle application.
api_version="${1:?API version required}"
set -euo pipefail
export PATH="$ANDROID_HOME/platform-tools:$PATH"
export ANDROID_SERIAL=emulator-5554
launcher=org.blobora.automotive.launcher
service="$launcher/$launcher.headunit.VehicleAppService"
work="$RUNNER_TEMP/launcher-vehicle"
mkdir -p "$work"
read -r width height < <(adb shell wm size | tr -d '\r' | sed -n 's/.*: \([0-9]*\)x\([0-9]*\)$/\1 \2/p' | tail -1)
density="$(adb shell wm density | tr -d '\r' | sed -n 's/.*: \([0-9]*\)$/\1/p' | tail -1)"

cleanup() { adb shell settings delete secure enabled_accessibility_services >/dev/null 2>&1 || true; }
trap cleanup EXIT
fail() { echo "LCH-27: $*" >&2; cat "$work/ui.xml" >&2 || true; exit 1; }
dump() {
  timeout 15s adb shell uiautomator dump /sdcard/blobora-lch27.xml >/dev/null 2>&1 \
    && timeout 15s adb pull /sdcard/blobora-lch27.xml "$work/ui.xml" >/dev/null 2>&1
}
reach() {
  local attempt
  for attempt in {1..12}; do
    if dump && grep -Fq "$1" "$work/ui.xml"; then return 0; fi
    adb shell input swipe $((width / 2)) $((height * 7 / 10)) $((width / 2)) $((height * 4 / 10)) 400
    sleep 1
  done
  return 1
}
tap() {
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; n=next(n for n in E.parse(sys.argv[1]).iter("node") if (sys.argv[2] in n.get("text") or sys.argv[2] in n.get("content-desc")) and n.get("bounds")!="[0,0][0,0]"); a,b,c,d=map(int,re.findall(r"\d+",n.get("bounds"))); print((a+c)//2,(b+d)//2)' "$work/ui.xml" "$1")
  adb shell input tap "$x" "$y"
}

adb shell am force-stop "$launcher"
adb shell settings put secure enabled_accessibility_services "$service"
adb shell settings put secure accessibility_enabled 1
adb shell am start -W -n "$launcher/.HomeActivity" >/dev/null
sleep 4
for attempt in {1..60}; do if dump && grep -Fq 'Véhicule · ' "$work/ui.xml"; then break; fi; sleep 1; done
tap 'Véhicule · ' || fail "vehicle line missing from the home screen"
reach 'Ordinateur de bord de l’application véhicule' || fail "application menu missing"
tap 'Ordinateur de bord de l’application véhicule'
reach 'Voir toutes les applications' || fail "the service is not recognised as enabled"
tap 'Voir toutes les applications'
reach 'Blobora Diagnostic' || fail "application missing from the list"
# uiautomator disconnects the other accessibility services while it dumps: let ours come back.
sleep 5
tap 'Blobora Diagnostic'
sleep 8
adb exec-out screencap -p > "$work/capture-api$api_version.png"
bar=$((height - 44 * density / 160))
adb shell input tap $((width / 6)) "$bar"
sleep 2
adb exec-out screencap -p > "$work/captured-api$api_version.png"
adb shell input tap $((width / 2)) "$bar"
sleep 3
reach 'Vérifiez ce que le Launcher a compris' || fail "capture not brought back to the Launcher"
adb shell input keyevent KEYCODE_HOME
echo "LCH-27: application capture qualified on API $api_version"
