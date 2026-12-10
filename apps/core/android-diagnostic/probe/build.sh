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
kotlinc -version
java -version
kotlinc "$root/AndroidDiagnostic.kt" "$root/probe/DiagnosticActivity.kt" "$root/probe/ApiProbes.kt" "$root/probe/PersonalConfig.kt" "$root/probe/ReportProvider.kt" -classpath "$platform" -jvm-target 1.8 -include-runtime -d "$out/probe.jar"
"$tools/d8" --min-api 19 --lib "$platform" --output "$out/dex" "$out/probe.jar"
"$tools/aapt2" link -I "$platform" --manifest "$root/probe/AndroidManifest.xml" -o "$out/unsigned.apk"
(cd "$out/dex" && zip -q "$out/unsigned.apk" classes*.dex)
"$tools/zipalign" -f 4 "$out/unsigned.apk" "$out/aligned.apk"
# Ephemeral local test key; never reused or published.
keytool -genkeypair -keystore "$out/test.jks" -storepass android -keypass android -alias qualification -keyalg RSA -keysize 2048 -validity 1 -dname "CN=Blobora CI Test"
"$tools/apksigner" sign --ks "$out/test.jks" --ks-pass pass:android --key-pass pass:android --out "$out/blobora-diagnostic.apk" "$out/aligned.apk"
"$tools/apksigner" verify "$out/blobora-diagnostic.apk"
