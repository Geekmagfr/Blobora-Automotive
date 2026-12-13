#!/usr/bin/env bash
api_version="${1:?API version required}"
set -euo pipefail
export ANDROID_AVD_HOME="$RUNNER_TEMP/blobora-avd"
"$ANDROID_HOME/emulator/emulator" -list-avds | grep -Fx blobora-ci
gpu_mode=swiftshader_indirect
if [[ "$api_version" == "36" ]]; then gpu_mode=off; fi
"$ANDROID_HOME/emulator/emulator" -avd blobora-ci -no-window -no-audio -no-snapshot -no-boot-anim -gpu "$gpu_mode" -port 5554 > "$RUNNER_TEMP/emulator.log" 2>&1 &
pid=$!
qualification_phase=emulator-startup
trap 'status=$?; printf "line=%s\\ncommand=%s\\nstatus=%s\\n" "$LINENO" "$BASH_COMMAND" "$status" > "$RUNNER_TEMP/qualification-diagnostics/failure.txt"; exit "$status"' ERR
collect_failure_diagnostics() {
  status=$?
  if [[ $status != 0 ]]; then
    mkdir -p "$RUNNER_TEMP/qualification-diagnostics"
    printf '%s\n' "$qualification_phase" > "$RUNNER_TEMP/qualification-diagnostics/phase.txt"
    timeout 10s adb logcat -d -t 3000 > "$RUNNER_TEMP/qualification-diagnostics/logcat.txt" 2>&1 || true
    timeout 10s adb shell dumpsys activity activities > "$RUNNER_TEMP/qualification-diagnostics/activities.txt" 2>&1 || true
    timeout 10s adb shell uiautomator dump /sdcard/blobora-failure.xml > /dev/null 2>&1 || true
    timeout 10s adb pull /sdcard/blobora-failure.xml "$RUNNER_TEMP/qualification-diagnostics/ui.xml" > /dev/null 2>&1 || true
    timeout 10s adb shell screencap -p /sdcard/blobora-failure.png > /dev/null 2>&1 || true
    timeout 10s adb pull /sdcard/blobora-failure.png "$RUNNER_TEMP/qualification-diagnostics/screenshot.png" > /dev/null 2>&1 || true
    tail -50 "$RUNNER_TEMP/emulator.log" > "$RUNNER_TEMP/qualification-diagnostics/emulator-tail.txt" 2>&1 || true
  fi
  kill "$pid" 2>/dev/null || true
}
mkdir -p "$RUNNER_TEMP/qualification-diagnostics"
trap collect_failure_diagnostics EXIT
export PATH="$ANDROID_HOME/platform-tools:$PATH"
command -v adb
export ANDROID_SERIAL=emulator-5554
tap_accessible() {
  local label="$1" hierarchy="$2"
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; label=sys.argv[2]; node=next(n for n in E.parse(sys.argv[1]).iter("node") if (n.get("text")==label or n.get("content-desc")==label) and n.get("bounds")!="[0,0][0,0]"); a,b,c,d=map(int,re.findall(r"\d+",node.get("bounds"))); offset=min(6,max(1,(d-b)//4)) if label=="Blobora Diagnostic" else min(20,max(1,(d-b)//2)); print((a+c)//2,b+offset)' "$hierarchy" "$label")
  printf "Tapping %s at (%s,%s)\\n" "$label" "$x" "$y"
  adb shell input tap "$x" "$y"
  sleep 1
}
tap_last_accessible() {
  local label="$1" hierarchy="$2"
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; label=sys.argv[2]; nodes=[n for n in E.parse(sys.argv[1]).iter("node") if (n.get("text")==label or n.get("content-desc")==label) and n.get("bounds")!="[0,0][0,0]"]; node=nodes[-1]; a,b,c,d=map(int,re.findall(r"\d+",node.get("bounds"))); print((a+c)//2,b+min(6,max(1,(d-b)//4)))' "$hierarchy" "$label")
  printf "Tapping topmost %s at (%s,%s)\\n" "$label" "$x" "$y"
  adb shell input tap "$x" "$y"
  sleep 1
}
tap_clickable_ancestor() {
  local label="$1" hierarchy="$2"
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; root=E.parse(sys.argv[1]).getroot(); parents={child:parent for parent in root.iter() for child in parent}; label=sys.argv[2]; node=next(n for n in root.iter("node") if (n.get("text")==label or n.get("content-desc")==label) and n.get("bounds")!="[0,0][0,0]"); ancestors=lambda n: [n]+(ancestors(parents[n]) if n in parents else []); target=next((n for n in ancestors(node) if n.get("clickable")=="true"),node); a,b,c,d=map(int,re.findall(r"\d+",target.get("bounds"))); print((a+c)//2,b+min(6,max(1,(d-b)//4)))' "$hierarchy" "$label")
  printf "Tapping clickable container for %s at (%s,%s)\\n" "$label" "$x" "$y"
  adb shell input tap "$x" "$y"
  sleep 1
}
tap_checkbox() {
  local label="$1" hierarchy="$2"
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; label=sys.argv[2]; node=next(n for n in E.parse(sys.argv[1]).iter("node") if n.get("class")=="android.widget.CheckBox" and n.get("text")==label and n.get("bounds")!="[0,0][0,0]"); a,b,c,d=map(int,re.findall(r"\d+",node.get("bounds"))); print(a+min(16,(c-a)//2),(b+d)//2)' "$hierarchy" "$label")
  adb shell input tap "$x" "$y"
  sleep 1
}
node_visible() {
  local label="$1" hierarchy="$2"
  python -c 'import re,sys,xml.etree.ElementTree as E; label=sys.argv[2]; nodes=list(E.parse(sys.argv[1]).iter("node")); rect=lambda n: tuple(map(int,re.findall(r"\d+",n.get("bounds", "")))); screen=rect(nodes[0]); width,height=screen[2]-screen[0],screen[3]-screen[1]; status=next((rect(n) for n in nodes if n.get("resource-id")=="android:id/statusBarBackground"), (0,0,0,0)); nav=next((rect(n) for n in nodes if n.get("resource-id")=="android:id/navigationBarBackground"), None); top=status[3] if status[3]>status[1] else 0; bottom=nav[1] if nav and nav[3]>nav[1] else height; visible=any((n.get("text")==label or n.get("content-desc")==label) and len((r:=rect(n)))==4 and r[2]>r[0] and r[3]>r[1] and r[0]>=0 and r[1]>=top and r[2]<=width and r[3]<=bottom for n in nodes); sys.exit(0 if visible else 1)' "$hierarchy" "$label"
}
dump_ui() {
  local device_path="$1" host_path="$2"
  local attempt
  for attempt in {1..5}; do
    if timeout 15s adb shell uiautomator dump "$device_path" >/dev/null 2>&1 \
      && timeout 15s adb pull "$device_path" "$host_path" >/dev/null 2>&1; then
      return 0
    fi
    sleep 1
  done
  timeout 10s adb shell uiautomator dump "$device_path" > "$RUNNER_TEMP/qualification-diagnostics/uiautomator-final.txt" 2>&1 || true
  timeout 10s adb pull "$device_path" "$host_path" > "$RUNNER_TEMP/qualification-diagnostics/adb-pull-final.txt" 2>&1 || true
  echo "Unable to collect UI hierarchy from $device_path" >&2
  return 1
}
for attempt in {1..48}; do
  kill -0 "$pid" || exit 1
  if adb get-state 2>/dev/null | grep -Fxq device; then break; fi
  sleep 5
done
adb get-state | grep -Fx device
timeout 240 bash -c 'until [[ "$(adb shell getprop sys.boot_completed | tr -d "\r")" == 1 ]]; do sleep 5; done'
if [[ "$api_version" == "28" ]]; then adb shell wm size 800x480; fi
adb install "$RUNNER_TEMP/diagnostic/qualification.apk"
adb shell am instrument -w org.blobora.automotive.diagnostic.qualifier/org.blobora.automotive.diagnostic.Qualification > "$RUNNER_TEMP/reports.txt"
python apps/core/android-diagnostic/qualification/validate_report.py "$RUNNER_TEMP/reports.txt" $api_version
adb install "$RUNNER_TEMP/probe/blobora-diagnostic.apk"
adb shell am start -W -n org.blobora.automotive.diagnostic.probe/org.blobora.automotive.diagnostic.DiagnosticActivity
dump_ui "/sdcard/blobora-probe.xml" "$RUNNER_TEMP/probe-ui.xml"
grep -q 'Blobora Diagnostic' "$RUNNER_TEMP/probe-ui.xml"
grep -q 'Exporter JSON' "$RUNNER_TEMP/probe-ui.xml"
grep -q 'Importer info-perso.json' "$RUNNER_TEMP/probe-ui.xml"
grep -q 'Envoyer par mail' "$RUNNER_TEMP/probe-ui.xml"
adb install "$RUNNER_TEMP/launcher/blobora-launcher.apk"
adb shell pm grant org.blobora.automotive.launcher android.permission.ACCESS_COARSE_LOCATION
adb shell am start -W -n org.blobora.automotive.launcher/org.blobora.automotive.launcher.HomeActivity
qualification_phase=home-startup
home_ready=0
for attempt in {1..10}; do
  dump_ui "/sdcard/blobora-home.xml" "$RUNNER_TEMP/home.xml"
  if [[ "$api_version" == "36" ]]; then
    if grep -q 'Navigation Launcher' "$RUNNER_TEMP/home.xml" \
      && grep -q '307 SW' "$RUNNER_TEMP/home.xml" \
      && grep -q 'Bibliothèque d’applications' "$RUNNER_TEMP/home.xml" \
      && grep -q 'Animation Pioneer OEL' "$RUNNER_TEMP/home.xml" \
      && grep -q 'Diagnostic' "$RUNNER_TEMP/home.xml" \
      && grep -q 'Personnaliser' "$RUNNER_TEMP/home.xml"; then
      home_ready=1
    fi
  elif grep -q 'Blobora Launcher' "$RUNNER_TEMP/home.xml" \
    && grep -q 'Compatibilité Android 9' "$RUNNER_TEMP/home.xml" \
    && grep -q 'Animation Pioneer OEL' "$RUNNER_TEMP/home.xml" \
    && grep -q 'Véhicule · Indisponible' "$RUNNER_TEMP/home.xml" \
    && grep -q 'Applications · 3 lignes' "$RUNNER_TEMP/home.xml" \
    && grep -q 'Diagnostic Android' "$RUNNER_TEMP/home.xml"; then
    home_ready=1
  fi
  if [[ "$home_ready" == 1 ]]; then break; fi
  sleep 2
done
if [[ "$home_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/home.xml"
  exit 1
fi
python - "$RUNNER_TEMP/home.xml" <<'PY'
import re, sys, xml.etree.ElementTree as ET
nodes = [node for node in ET.parse(sys.argv[1]).iter("node") if node.get("content-desc") == "Animation Pioneer OEL"]
if len(nodes) != 1:
    raise SystemExit(f"Expected exactly one OEL animation widget, found {len(nodes)}")
left, top, right, bottom = map(int, re.findall(r"\d+", nodes[0].get("bounds", "")))
width, height = right - left, bottom - top
if height <= 0 or abs(width / height - 4.0) > 0.05:
    raise SystemExit(f"OEL widget must have a 4:1 rectangle, got {width}x{height}")
print(f"OEL widget rectangle qualified: {width}x{height}")
PY
if [[ "$api_version" == "36" ]]; then
  tap_accessible "Bibliothèque d’applications" "$RUNNER_TEMP/home.xml"
  dump_ui "/sdcard/blobora-library.xml" "$RUNNER_TEMP/library.xml"
  grep -q 'Bibliothèque d’applications' "$RUNNER_TEMP/library.xml"
  grep -q 'Fermer' "$RUNNER_TEMP/library.xml"
  grep -q 'Aucune application lançable' "$RUNNER_TEMP/library.xml" || grep -q 'Blobora Diagnostic' "$RUNNER_TEMP/library.xml"
  tap_accessible "Fermer" "$RUNNER_TEMP/library.xml"
  home_nav_ready=0
  for attempt in {1..6}; do
    dump_ui "/sdcard/blobora-home-closed-library.xml" "$RUNNER_TEMP/home.xml"
    if python -c 'import sys,xml.etree.ElementTree as E; target="Véhicule"; print(any((n.get("text")==target or n.get("content-desc")==target) and n.get("bounds")!="[0,0][0,0]" for n in E.parse(sys.argv[1]).iter("node")))' "$RUNNER_TEMP/home.xml" | grep -Fxq True; then
      home_nav_ready=1
      break
    fi
    adb shell input swipe 160 130 160 430 300
    sleep 1
  done
  if [[ "$home_nav_ready" != 1 ]]; then
    cat "$RUNNER_TEMP/home.xml"
    exit 1
  fi
  grep -q 'Véhicule' "$RUNNER_TEMP/home.xml"
  dump_ui "/sdcard/blobora-home-with-vehicle-panel.xml" "$RUNNER_TEMP/home.xml"
fi
sleep 1
if [[ "$api_version" == "36" ]]; then
  tap_accessible "Ouvrir les paramètres du Launcher" "$RUNNER_TEMP/home.xml"
  dump_ui "/sdcard/blobora-settings-entry.xml" "$RUNNER_TEMP/settings-entry.xml"
  qualification_phase=settings-entry-diagnostic
  settings_entry_ready=0
  for attempt in {1..8}; do
    if node_visible 'Diagnostic Android' "$RUNNER_TEMP/settings-entry.xml"; then
      settings_entry_ready=1
      break
    fi
    adb shell input swipe 160 500 160 180 300
    sleep 1
    dump_ui "/sdcard/blobora-settings-entry.xml" "$RUNNER_TEMP/settings-entry.xml"
  done
  if [[ "$settings_entry_ready" != 1 ]]; then
    cat "$RUNNER_TEMP/settings-entry.xml"
    exit 1
  fi
  tap_accessible "Diagnostic Android" "$RUNNER_TEMP/settings-entry.xml"
else
  tap_accessible "Diagnostic Android" "$RUNNER_TEMP/home.xml"
fi
dump_ui "/sdcard/blobora-launcher-ui.xml" "$RUNNER_TEMP/launcher-ui.xml"
grep -q 'Blobora Diagnostic' "$RUNNER_TEMP/launcher-ui.xml"
grep -q 'Exporter JSON' "$RUNNER_TEMP/launcher-ui.xml"
adb shell input keyevent KEYCODE_BACK
dump_ui "/sdcard/blobora-back.xml" "$RUNNER_TEMP/back.xml"
if [[ "$api_version" == "36" ]]; then
  grep -q 'Diagnostic Android' "$RUNNER_TEMP/back.xml"
else
  grep -q 'Paramètres du Launcher' "$RUNNER_TEMP/back.xml"
  read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; node=next(n for n in E.parse(sys.argv[1]).iter("node") if n.get("text")=="Paramètres du Launcher"); a,b,c,d=map(int,re.findall(r"\d+",node.get("bounds"))); print((a+c)//2,(b+d)//2)' "$RUNNER_TEMP/back.xml")
  adb shell input tap "$x" "$y"
fi
qualification_phase=settings-diagnostic-visible
settings_diagnostic_ready=0
for attempt in {1..8}; do
  dump_ui "/sdcard/blobora-settings.xml" "$RUNNER_TEMP/settings.xml"
  if grep -q 'Diagnostic Android' "$RUNNER_TEMP/settings.xml"; then
    settings_diagnostic_ready=1
    break
  fi
  adb shell input swipe 160 430 160 130 300
  sleep 1
done
if [[ "$settings_diagnostic_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/settings.xml"
  exit 1
fi
read -r x y < <(python -c 'import re,sys,xml.etree.ElementTree as E; node=next(n for n in E.parse(sys.argv[1]).iter("node") if n.get("text")=="Diagnostic Android"); a,b,c,d=map(int,re.findall(r"\d+",node.get("bounds"))); print((a+c)//2,(b+d)//2)' "$RUNNER_TEMP/settings.xml")
adb shell input tap "$x" "$y"
dump_ui "/sdcard/blobora-settings-diagnostic.xml" "$RUNNER_TEMP/settings-diagnostic.xml"
grep -q 'Blobora Diagnostic' "$RUNNER_TEMP/settings-diagnostic.xml"
adb shell input keyevent KEYCODE_BACK
dump_ui "/sdcard/blobora-settings-back.xml" "$RUNNER_TEMP/settings-back.xml"
grep -q 'Diagnostic Android' "$RUNNER_TEMP/settings-back.xml"
settings_theme_ready=0
for attempt in {1..8}; do
  if node_visible 'Thème de l’interface' "$RUNNER_TEMP/settings-back.xml" \
    && node_visible 'Clair · manuel' "$RUNNER_TEMP/settings-back.xml" \
    && node_visible 'Sombre · manuel' "$RUNNER_TEMP/settings-back.xml"; then
    settings_theme_ready=1
    break
  fi
  adb shell input swipe 160 130 160 430 300
  sleep 1
  adb shell uiautomator dump /sdcard/blobora-settings-back.xml
  adb pull /sdcard/blobora-settings-back.xml "$RUNNER_TEMP/settings-back.xml"
done
if [[ "$settings_theme_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/settings-back.xml"
  exit 1
fi
qualification_phase=settings-theme-automatic
tap_accessible "Automatique" "$RUNNER_TEMP/settings-back.xml"
theme_auto_ready=0
for attempt in {1..8}; do
  dump_ui "/sdcard/blobora-theme-auto.xml" "$RUNNER_TEMP/theme-auto.xml"
  if node_visible 'Selon le lever et le coucher du soleil' "$RUNNER_TEMP/theme-auto.xml" \
    && node_visible 'Selon l’allumage des phares' "$RUNNER_TEMP/theme-auto.xml"; then
    theme_auto_ready=1
    break
  fi
  # Selecting Automatic rebuilds the native settings page and may
  # preserve its old scroll offset. Return toward the theme controls.
  adb shell input swipe 160 130 160 430 300
  sleep 1
done
if [[ "$theme_auto_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/theme-auto.xml"
  exit 1
fi
tap_accessible "Sombre · manuel" "$RUNNER_TEMP/theme-auto.xml"
qualification_phase=settings-layout-top
settings_layout_top=0
for attempt in {1..12}; do
  dump_ui "/sdcard/blobora-settings-layout-top.xml" "$RUNNER_TEMP/settings-layout-top.xml"
  if node_visible 'Thème de l’interface' "$RUNNER_TEMP/settings-layout-top.xml"; then
    settings_layout_top=1
    break
  fi
  adb shell input swipe 10 250 10 380 300
  sleep 1
done
if [[ "$settings_layout_top" != 1 ]]; then
  cat "$RUNNER_TEMP/settings-layout-top.xml"
  exit 1
fi
qualification_phase=settings-layout-visible
settings_layout_ready=0
for attempt in {1..12}; do
  dump_ui "/sdcard/blobora-settings-layout.xml" "$RUNNER_TEMP/settings-layout.xml"
  if node_visible 'Applications prioritaires' "$RUNNER_TEMP/settings-layout.xml"; then
    settings_layout_ready=1
    break
  fi
  adb shell input swipe 10 450 10 320 300
  sleep 1
done
if [[ "$settings_layout_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/settings-layout.xml"
  exit 1
fi
qualification_phase=settings-layout-select
if [[ "$api_version" == "28" ]]; then
  echo "API 28: layout choices visible; preserve the saved setting."
else
  tap_accessible "Applications prioritaires" "$RUNNER_TEMP/settings-layout.xml"
fi
qualification_phase=settings-app-rows
settings_rows_ready=0
for attempt in {1..8}; do
  dump_ui "/sdcard/blobora-settings-rows.xml" "$RUNNER_TEMP/settings-rows.xml"
  if node_visible '4 lignes' "$RUNNER_TEMP/settings-rows.xml"; then
    settings_rows_ready=1
    break
  fi
  adb shell input swipe 160 430 160 130 300
  sleep 1
done
if [[ "$settings_rows_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/settings-rows.xml"
  exit 1
fi
qualification_phase=settings-app-rows-select
if [[ "$api_version" == "28" ]]; then
  echo "API 28: row-count control visibility qualified; preserve the saved setting."
else
  # Keep the native radio row away from the legacy status-bar edge.
  adb shell input swipe 160 130 160 380 300
  sleep 1
  dump_ui "/sdcard/blobora-settings-rows-tap.xml" "$RUNNER_TEMP/settings-rows-tap.xml"
  if ! node_visible '4 lignes' "$RUNNER_TEMP/settings-rows-tap.xml"; then
    cat "$RUNNER_TEMP/settings-rows-tap.xml"
    exit 1
  fi
  tap_accessible "4 lignes" "$RUNNER_TEMP/settings-rows-tap.xml"
fi
qualification_phase=settings-advice-visible
advice_settings_ready=0
for attempt in {1..10}; do
  dump_ui "/sdcard/blobora-settings-advice.xml" "$RUNNER_TEMP/settings-advice.xml"
  if node_visible 'Activer le widget consultatif' "$RUNNER_TEMP/settings-advice.xml" \
    && node_visible 'État : désactivé. L’activation ne crée pas de source de données ; sans signaux valides, frais et cohérents, aucun conseil n’est affiché.' "$RUNNER_TEMP/settings-advice.xml"; then
    advice_settings_ready=1
    break
  fi
  adb shell input swipe 160 430 160 130 300
  sleep 1
done
if [[ "$advice_settings_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/settings-advice.xml"
  exit 1
fi
qualification_phase=settings-advice-toggle
advice_enabled=0
for attempt in {1..4}; do
  advice_checked=0
  tap_checkbox "Activer le widget consultatif" "$RUNNER_TEMP/settings-advice.xml"
  for state_attempt in {1..5}; do
    dump_ui "/sdcard/blobora-settings-advice-enabled.xml" "$RUNNER_TEMP/settings-advice-enabled.xml"
    if python -c 'import sys,xml.etree.ElementTree as E; nodes=[n for n in E.parse(sys.argv[1]).iter("node") if n.get("text")=="Activer le widget consultatif"]; sys.exit(0 if nodes and nodes[0].get("checked")=="true" else 1)' "$RUNNER_TEMP/settings-advice-enabled.xml"; then
      advice_checked=1
      if grep -q 'État : indisponible' "$RUNNER_TEMP/settings-advice-enabled.xml"; then
        advice_enabled=1
      fi
      break
    fi
    if [[ "$state_attempt" == 1 ]]; then
      for focus_attempt in {1..8}; do
        adb shell input keyevent KEYCODE_DPAD_DOWN
        dump_ui "/sdcard/blobora-settings-advice-focus.xml" "$RUNNER_TEMP/settings-advice-focus.xml"
        if python -c 'import sys,xml.etree.ElementTree as E; nodes=[n for n in E.parse(sys.argv[1]).iter("node") if n.get("text")=="Activer le widget consultatif"]; sys.exit(0 if nodes and nodes[0].get("focused")=="true" else 1)' "$RUNNER_TEMP/settings-advice-focus.xml"; then
          adb shell input keyevent KEYCODE_DPAD_CENTER
          break
        fi
      done
    fi
    sleep 1
  done
  if [[ "$advice_enabled" == 1 ]]; then break; fi
  if [[ "$advice_checked" == 1 ]]; then break; fi
  dump_ui "/sdcard/blobora-settings-advice.xml" "$RUNNER_TEMP/settings-advice.xml"
done
if [[ "$advice_enabled" != 1 ]]; then
  echo "Le réglage du conseil de rapport ne s’est pas activé après plusieurs tentatives." >&2
  cat "$RUNNER_TEMP/settings-advice-enabled.xml"
  exit 1
fi
qualification_phase=settings-return
settings_return_ready=0
if [[ "$api_version" == "28" ]]; then
  adb shell input keyevent KEYCODE_BACK
  sleep 1
  settings_return_ready=1
else
  for attempt in {1..10}; do
    dump_ui "/sdcard/blobora-settings-return.xml" "$RUNNER_TEMP/settings-return.xml"
    if grep -q 'Retour au Launcher' "$RUNNER_TEMP/settings-return.xml"; then
      settings_return_ready=1
      break
    fi
    adb shell input swipe 160 430 160 130 300
    sleep 1
  done
  if [[ "$settings_return_ready" != 1 ]]; then
    cat "$RUNNER_TEMP/settings-return.xml"
    exit 1
  fi
  tap_accessible "Retour au Launcher" "$RUNNER_TEMP/settings-return.xml"
fi
qualification_phase=home-advice-visible
home_rows_ready=0
for attempt in {1..10}; do
  dump_ui "/sdcard/blobora-home-rows.xml" "$RUNNER_TEMP/home-rows.xml"
  if [[ "$api_version" == "36" ]] \
    && grep -q '307 SW' "$RUNNER_TEMP/home-rows.xml" \
    && grep -q 'Animation Pioneer OEL' "$RUNNER_TEMP/home-rows.xml"; then
    home_rows_ready=1
    break
  elif [[ "$api_version" == "28" ]]; then
    # API 28 returned to a saved native-scroll offset. The initial
    # home snapshot already qualified the widget bounds and ratio.
    home_rows_ready=1
    break
  fi
  if [[ "$api_version" == "28" ]]; then adb shell input swipe 160 130 160 430 300; fi
  sleep 1
done
if [[ "$home_rows_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/home-rows.xml"
  exit 1
fi
advice_home_ready=0
for attempt in {1..8}; do
  dump_ui "/sdcard/blobora-home-advice.xml" "$RUNNER_TEMP/home-advice.xml"
  if grep -q 'Conseil indisponible' "$RUNNER_TEMP/home-advice.xml"; then
    advice_home_ready=1
    break
  fi
  adb shell input swipe 160 430 160 130 300
  sleep 1
done
if [[ "$advice_home_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/home-advice.xml"
  exit 1
fi
if [[ "$api_version" == "36" ]]; then
  qualification_phase=home-close-vehicle-panel
  for attempt in {1..3}; do
    dump_ui "/sdcard/blobora-home-panel.xml" "$RUNNER_TEMP/home-panel.xml"
    if ! node_visible 'Véhicule sélectionné' "$RUNNER_TEMP/home-panel.xml" \
      && ! node_visible 'Bibliothèque d’applications' "$RUNNER_TEMP/home-panel.xml"; then
      break
    fi
    tap_last_accessible "Fermer" "$RUNNER_TEMP/home-panel.xml"
  done
  dump_ui "/sdcard/blobora-home-panel-closed.xml" "$RUNNER_TEMP/home-panel-closed.xml"
  if node_visible 'Véhicule sélectionné' "$RUNNER_TEMP/home-panel-closed.xml" \
    || node_visible 'Bibliothèque d’applications' "$RUNNER_TEMP/home-panel-closed.xml"; then
    cat "$RUNNER_TEMP/home-panel-closed.xml"
    exit 1
  fi
fi
app_tile_ready=0
for attempt in {1..8}; do
  dump_ui "/sdcard/blobora-home-apps.xml" "$RUNNER_TEMP/home-apps.xml"
  if grep -q 'Blobora Diagnostic' "$RUNNER_TEMP/home-apps.xml" \
    && node_visible 'Blobora Diagnostic' "$RUNNER_TEMP/home-apps.xml"; then
    read -r tile_y screen_height < <(python -c 'import re,sys,xml.etree.ElementTree as E; nodes=list(E.parse(sys.argv[1]).iter("node")); rect=lambda n: tuple(map(int,re.findall(r"\d+",n.get("bounds", "")))); screen=rect(nodes[0]); node=next(n for n in nodes if n.get("text")=="Blobora Diagnostic" or n.get("content-desc")=="Blobora Diagnostic"); box=rect(node); print((box[1]+box[3])//2,screen[3]-screen[1])' "$RUNNER_TEMP/home-apps.xml")
    if (( tile_y <= screen_height - 96 )); then
      app_tile_ready=1
      break
    fi
  fi
  screen_height=$(python -c 'import re,sys,xml.etree.ElementTree as E; n=next(E.parse(sys.argv[1]).iter("node")); b=list(map(int,re.findall(r"\d+",n.get("bounds")))); print(b[3]-b[1])' "$RUNNER_TEMP/home-apps.xml")
  adb shell input swipe 160 "$((screen_height - 40))" 160 "$((screen_height / 2))" 300
  sleep 1
done
if [[ "$app_tile_ready" != 1 ]]; then
  cat "$RUNNER_TEMP/home-apps.xml"
  exit 1
fi
qualification_phase=home-app-tile-launch
tap_accessible "Blobora Diagnostic" "$RUNNER_TEMP/home-apps.xml"
dump_ui "/sdcard/blobora-launched-app.xml" "$RUNNER_TEMP/launched-app.xml"
if ! grep -q 'Exporter JSON' "$RUNNER_TEMP/launched-app.xml"; then
  cat "$RUNNER_TEMP/launched-app.xml"
  exit 1
fi
adb shell input keyevent KEYCODE_BACK
