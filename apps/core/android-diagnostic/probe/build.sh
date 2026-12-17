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
  project="$(cd "$root/../../open-headunit" && pwd)"
  gradle_user_home="${GRADLE_USER_HOME:-$HOME/.gradle}"
  gradle_build_root="${BLOBORA_GRADLE_BUILD_ROOT:-$out/gradle}"
  init_script="$out/blobora-build.init.gradle"
  cat > "$init_script" <<'EOF'
def bloboraBuildRoot = new File(System.getenv('BLOBORA_GRADLE_BUILD_ROOT'))
allprojects {
    def safePath = project.path == ':' ? 'root' : project.path.replace(':', '_')
    layout.buildDirectory.set(new File(bloboraBuildRoot, safePath))
}
EOF
  BLOBORA_GRADLE_BUILD_ROOT="$gradle_build_root" "$project/gradlew" --project-dir "$project" --gradle-user-home "$gradle_user_home" --init-script "$init_script" --no-daemon :app:assembleGithubDebug
  built_apk="$(find "$gradle_build_root/_app/outputs/apk/github/debug" -type f -name '*.apk' -print -quit)"
  test -n "$built_apk"
  cp "$built_apk" "$out/blobora-launcher.apk"
  "$tools/apksigner" verify "$out/blobora-launcher.apk"
  unzip -l "$out/blobora-launcher.apk" > "$out/archive-list.txt"
  grep -Fq 'assets/launcher-ui/index.html' "$out/archive-list.txt"
  grep -Fq 'assets/oel-clips/' "$out/archive-list.txt"
  grep -Fq 'assets/root/LICENSE' "$out/archive-list.txt"
  grep -Fq 'assets/root/UPSTREAM_NOTICE.md' "$out/archive-list.txt"
  exit 0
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
