#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
out="${1:?output directory required}"
mkdir -p "$out/dex"
out="$(cd "$out" && pwd)"
sdk="${ANDROID_HOME:?Android SDK required}"
platform="$sdk/platforms/android-36/android.jar"
tools="$sdk/build-tools/36.0.0"
test -f "$platform"
variant="${2:-probe}"
manifest="$root/probe/AndroidManifest.xml"
apk="blobora-diagnostic.apk"
extra=()
launcher_assets=""
if [[ "$variant" == launcher ]]; then
  launcher="$(cd "$root/../../launcher" && pwd)"
  manifest="$launcher/AndroidManifest.xml"
  apk="blobora-launcher.apk"
  launcher_assets="$launcher/ui"
  if grep -Eiq '<script|https?://' "$launcher_assets/index.html" "$launcher_assets/ui.css"; then
    echo "Launcher UI assets must remain script-free and offline" >&2
    exit 1
  fi
  extra+=("$launcher/SettingsActivity.kt" "$launcher/LauncherApplication.kt" "$launcher/LauncherShortcuts.kt" "$launcher/LauncherTheme.kt" "$launcher/LauncherHomePreferences.kt" "$launcher/LauncherDashboardPreferences.kt" "$launcher/LauncherGearAdvicePreferences.kt" "$launcher/GearAdvisor.kt" "$launcher/OelLkdDecoder.kt" "$launcher/PioneerOelWidgetView.kt" "$launcher/VuMeterModel.kt" "$launcher/VuMeterCapture.kt" "$launcher/StereoVuMeterView.kt" "$launcher/WebEngineRecovery.kt" "$launcher/LauncherHomeRole.kt" "$launcher/LauncherJournal.kt" "$launcher/StartupTrace.kt" "$launcher/StartupLogo.kt" "$launcher/StartupScreen.kt" "$launcher/HomeActivity.kt" "$launcher"/headunit/*.kt)
elif [[ "$variant" != probe ]]; then
  echo "Unknown variant: $variant" >&2; exit 1
fi
kotlinc -version
java -version
kotlinc "$root/AndroidDiagnostic.kt" "$root/probe/DiagnosticActivity.kt" "$root/probe/ApiProbes.kt" "$root/probe/PersonalConfig.kt" "$root/probe/ReportProvider.kt" "${extra[@]}" -classpath "$platform" -jvm-target 1.8 -include-runtime -d "$out/probe.jar"
"$tools/d8" --min-api 19 --lib "$platform" --output "$out/dex" "$out/probe.jar"
resources=()
if [[ "$variant" == launcher ]]; then
  "$tools/aapt2" compile --dir "$launcher/res" -o "$out/resources.zip"
  resources+=("$out/resources.zip")
fi
"$tools/aapt2" link -I "$platform" --manifest "$manifest" -o "$out/unsigned.apk" "${resources[@]}"
(cd "$out/dex" && zip -q "$out/unsigned.apk" classes*.dex)
if [[ -n "$launcher_assets" ]]; then
  mkdir -p "$out/assets/launcher-ui"
  cp -R "$launcher_assets"/. "$out/assets/launcher-ui/"
  mkdir -p "$out/assets/oel-clips"
  cp "$launcher"/oel-clips/*.lkd "$out/assets/oel-clips/"
  mkdir -p "$out/assets/startup"
  cp "$launcher"/startup/blobora-logo-{light,dark}.webp "$out/assets/startup/"
  (cd "$out" && zip -0 -q -r unsigned.apk assets)
  unzip -l "$out/unsigned.apk" > "$out/archive-list.txt"
  grep -Fq 'assets/launcher-ui/index.html' "$out/archive-list.txt"
  grep -Fq 'assets/launcher-ui/ui.css' "$out/archive-list.txt"
  test "$(find "$out/assets/oel-clips" -type f -name '*.lkd' | wc -l | tr -d ' ')" = 83
  test "$(grep -Ec 'assets/oel-clips/[^/]+\.lkd$' "$out/archive-list.txt")" = 83
fi
"$tools/zipalign" -f 4 "$out/unsigned.apk" "$out/aligned.apk"
# Ephemeral local test key; never reused or published.
keytool -genkeypair -keystore "$out/test.jks" -storepass android -keypass android -alias qualification -keyalg RSA -keysize 2048 -validity 1 -dname "CN=Blobora CI Test"
"$tools/apksigner" sign --ks "$out/test.jks" --ks-pass pass:android --key-pass pass:android --out "$out/$apk" "$out/aligned.apk"
"$tools/apksigner" verify "$out/$apk"
