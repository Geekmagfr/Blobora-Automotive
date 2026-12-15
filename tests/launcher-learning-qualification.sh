#!/usr/bin/env bash
# LCH-26: teaches one door from the Launcher menus with a broadcast field that no decoder knows.
# Runs on the emulator started by android-diagnostic-qualification.sh; it does not qualify a real head unit.
api_version="${1:?API version required}"
set -euo pipefail
export PATH="$ANDROID_HOME/platform-tools:$PATH"
export ANDROID_SERIAL=emulator-5554
launcher=org.blobora.automotive.launcher
work="$RUNNER_TEMP/launcher-vehicle"
mkdir -p "$work"
read -r width height < <(adb shell wm size | tr -d '\r' | sed -n 's/.*: \([0-9]*\)x\([0-9]*\)$/\1 \2/p' | tail -1)

fail() { echo "LCH-26: $*" >&2; cat "$work/ui.xml" >&2 || true; exit 1; }
dump() {
  timeout 15s adb shell uiautomator dump /sdcard/blobora-lch26.xml >/dev/null 2>&1 \
    && timeout 15s adb pull /sdcard/blobora-lch26.xml "$work/ui.xml" >/dev/null 2>&1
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
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; n=next(n for n in E.parse(sys.argv[1]).iter("node") if (sys.argv[2] in n.get("text") or sys.argv[2] in n.get("content-desc")) and n.get("bounds")!="[0,0][0,0]"); a,b,c,d=map(int,re.findall(r"\d+",n.get("bounds"))); print((a+c)//2,(b+d)//2)' "$work/ui.xml" "$1")
  adb shell input tap "$x" "$y"
}
# Scrolls down until the text is on the screen.
reach() {
  local attempt
  for attempt in {1..10}; do
    if dump && grep -Fq "$1" "$work/ui.xml"; then return 0; fi
    adb shell input swipe $((width / 2)) $((height * 7 / 10)) $((width / 2)) $((height * 4 / 10)) 400
    sleep 1
  done
  return 1
}
send() { adb shell am broadcast -a com.can.doorinfo "$@" >/dev/null; }

adb shell am force-stop "$launcher"
adb shell am start -W -n "$launcher/.HomeActivity" >/dev/null
sleep 4
send --ei s1 0
wait_text 'Véhicule · ' 100 || fail "vehicle line missing from the home screen"
tap 'Véhicule · '
wait_text 'Mon véhicule' || fail "vehicle screen not opened"
reach 'Apprendre ma voiture' || fail "learning menu missing"
tap 'Apprendre ma voiture'
reach '3 portes' || fail "door count missing"
tap '3 portes'
wait_text 'Ouvrez la porte avant gauche' 60 || fail "first step not reached after the rest"
send --ei s1 1
wait_text 'Refermez la porte avant gauche' || fail "opening not noticed"
send --ei s1 0
wait_text 'Ouvrez la porte avant droite' || fail "closing not noticed"
adb exec-out screencap -p > "$work/learning-api$api_version.png"
for step in 'le coffre' 'le capot' 'la marche arrière' 'les feux de croisement'; do
  reach 'Passer' || fail "skip button missing"
  tap 'Passer'
  wait_text "$step" || fail "step not reached: $step"
done
reach 'Passer' || fail "skip button missing"
tap 'Passer'
wait_text '1 élément(s) sur 6' || fail "result is not the one taught door"
reach 'Enregistrer' || fail "save button missing"
tap 'Enregistrer'
reach 'Appris · 1' || fail "menu does not show the learning"
adb shell am force-stop "$launcher"
adb shell am start -W -n "$launcher/.HomeActivity" >/dev/null
sleep 4
send --ei s1 1
wait_text 'Porte avant gauche ouverte' 100 || fail "taught door not shown after a restart"
send --ei s1 0
echo "LCH-26: door learning qualified on API $api_version"
