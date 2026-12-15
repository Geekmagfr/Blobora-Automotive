#!/usr/bin/env bash
# LCH-19: native startup screen. Runs on the emulator started by
# android-diagnostic-qualification.sh; durations measured here say nothing about a real head unit.
api_version="${1:?API version required}"
set -euo pipefail
export PATH="$ANDROID_HOME/platform-tools:$PATH"
export ANDROID_SERIAL=emulator-5554
launcher=org.blobora.automotive.launcher
home="$launcher/.HomeActivity"
probe=org.blobora.automotive.diagnostic.probe/org.blobora.automotive.diagnostic.DiagnosticActivity
data="/data/data/$launcher"
journal="$data/files/launcher-journal.txt"
work="$RUNNER_TEMP/launcher-startup"
mkdir -p "$work"

fail() { echo "LCH-19: $*" >&2; adb shell "tail -5 $journal" >&2 || true; exit 1; }
root_shell() {
  adb root >/dev/null 2>&1 || true
  sleep 2
  timeout 60 adb wait-for-device
  [[ "$(adb shell id -u | tr -d '\r')" == 0 ]] || fail "root shell required on the test emulator"
}
engine_pids() { adb shell "pgrep -f '[s]andboxed_process' || true" | tr -d '\r'; }
# A default home application restarts by itself when it is stopped in front: hide it first.
stop_launcher() {
  local attempt
  adb shell am start -W -n "$probe" >/dev/null
  sleep 1
  adb shell am force-stop "$launcher"
  for attempt in {1..20}; do
    [[ -z "$(engine_pids)" ]] && return 0
    sleep 0.5
  done
  fail "web engine still running after the Launcher was stopped"
}
# Counts lines rather than matching accented text with the device's own grep.
journal_count() { adb shell "if [ -f $journal ]; then wc -l < $journal; else echo 0; fi" | tr -d ' \r'; }
wait_journal() {
  local before="$1" attempt now
  for ((attempt = 0; attempt < 40; attempt++)); do
    now="$(journal_count)"
    if (( ${now:-0} > before )); then adb shell "tail -1 $journal" | tr -d '\r' | tee "$work/last.txt"; return 0; fi
    sleep 1
  done
  fail "startup not written to the journal"
}
expect_line() { grep -Fq "$1" "$work/last.txt" || fail "journal: « $1 » expected"; }
write_theme() {
  adb shell "cat > $data/shared_prefs/launcher-display.xml" <<XML
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map><string name="appearance">$1</string></map>
XML
}
pixel() {
  python - "$1" "$2" "$3" <<'PY'
import struct, sys
raw = open(sys.argv[1], "rb").read()
width, height = struct.unpack("<II", raw[:8])
start = len(raw) - width * height * 4
x, y = int(width * float(sys.argv[2])), int(height * float(sys.argv[3]))
print(*raw[start + (y * width + x) * 4:][:3])
PY
}
near() { python -c 'import sys; a=list(map(int,sys.argv[1].split())); b=list(map(int,sys.argv[2].split())); sys.exit(0 if max(abs(x-y) for x,y in zip(a,b))<=6 else 1)' "$1" "$2"; }
# Stops the web engine as soon as its main thread runs: the startup screen stays until a safety removes it.
# Any earlier, Android has not attached the process yet and replaces it after its own 10 s limit.
start_frozen() {
  adb shell "for i in \$(seq 1 1500); do p=\$(pgrep -f '[s]andboxed_process'); if [ -n \"\$p\" ] && grep -q CrRendererMain /proc/\$p/task/*/comm 2>/dev/null; then kill -STOP \$p; echo \$p; break; fi; sleep 0.01; done" > "$work/frozen.txt" &
  local watcher=$!
  adb shell am start -W -n "$home" >/dev/null
  wait "$watcher"
  frozen="$(tr -d '\r\n' < "$work/frozen.txt")"
  [[ -n "$frozen" ]] || fail "web engine not seen"
}
capture() {
  adb exec-out screencap > "$work/$1.raw"
  adb exec-out screencap -p > "$work/$1.png"
}

root_shell
echo "LCH-19: normal start"
stop_launcher
write_theme dark
before="$(journal_count)"; before="${before:-0}"
adb shell am start -n "$home" >/dev/null
for shot in {1..8}; do
  adb exec-out screencap > "$work/burst.raw"
  color="$(pixel "$work/burst.raw" 0.03 0.5)"
  echo "burst $shot: $color"
  if near "$color" "255 255 255"; then fail "white frame during a dark start"; fi
done
wait_journal "$before"
expect_line 'écran affiché'
if [[ "$api_version" == 28 ]]; then
  expect_line 'écran natif affiché'
  echo "LCH-19: startup screen qualified on API 28 (native home)"
  exit 0
fi
expect_line 'moteur web demandé'
expect_line 'page chargée'
expect_line 'première image affichée'

echo "LCH-19: dark theme, 10 s limit, usable native home behind"
stop_launcher
before="$(journal_count)"
start_frozen
sleep 2
capture startup-dark
color="$(pixel "$work/startup-dark.raw" 0.03 0.5)"
near "$color" "16 36 58" || fail "dark background expected, got $color"
wait_journal "$before"
expect_line 'délai de 10 s dépassé'
expect_line 'logo Blobora'
sleep 1
adb shell uiautomator dump /sdcard/blobora-lch19.xml >/dev/null
adb pull /sdcard/blobora-lch19.xml "$work/ui.xml" >/dev/null
grep -Fq 'Chargement de l’interface' "$work/ui.xml" || fail "native home expected after the limit"

echo "LCH-19: light theme, chosen logo, touch"
stop_launcher
write_theme light
python - "$work/red.png" <<'PY'
import struct, sys, zlib
def chunk(kind, body): return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))
size = 600
rows = b"".join(b"\0" + bytes((210, 20, 30, 255)) * size for _ in range(size))
open(sys.argv[1], "wb").write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(rows)) + chunk(b"IEND", b""))
PY
owner="$(adb shell stat -c %u:%g "$data/files" | tr -d '\r')"
adb push "$work/red.png" "$data/files/brand-logo.webp" >/dev/null
adb shell "chown $owner $data/files/brand-logo.webp; chmod 600 $data/files/brand-logo.webp; restorecon $data/files/brand-logo.webp"
before="$(journal_count)"
start_frozen
sleep 2
capture startup-light-chosen-logo
color="$(pixel "$work/startup-light-chosen-logo.raw" 0.03 0.5)"
near "$color" "220 234 240" || fail "light background expected, got $color"
color="$(pixel "$work/startup-light-chosen-logo.raw" 0.5 0.43)"
near "$color" "210 20 30" || fail "chosen logo expected, got $color"
read -r width height < <(python -c 'import struct,sys; print(*struct.unpack("<II", open(sys.argv[1],"rb").read(8)))' "$work/startup-light-chosen-logo.raw")
adb shell input tap $((width / 2)) $((height / 2))
wait_journal "$before"
expect_line 'écran touché'
expect_line 'logo image choisie'

echo "LCH-19: unreadable logo, web engine stopped"
stop_launcher
adb shell "echo broken > $data/files/brand-logo.webp"
before="$(journal_count)"
start_frozen
sleep 2
capture startup-light
adb shell "kill -9 $frozen"
wait_journal "$before"
expect_line 'moteur web arrêté'
expect_line 'logo Blobora'
rebuilt=0
for attempt in {1..30}; do
  adb shell uiautomator dump /sdcard/blobora-lch19.xml >/dev/null 2>&1 || true
  adb pull /sdcard/blobora-lch19.xml "$work/ui.xml" >/dev/null 2>&1 || true
  if grep -Fq 'Poste de conduite' "$work/ui.xml"; then rebuilt=1; break; fi
  sleep 1
done
[[ "$rebuilt" == 1 ]] || fail "home not rebuilt after the web engine stopped"
stop_launcher
adb shell rm -f "$data/files/brand-logo.webp"
write_theme dark
rm -f "$work"/*.raw
echo "LCH-19: startup screen qualified on API $api_version"
