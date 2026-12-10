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
kotlinc "$root/AndroidDiagnostic.kt" "$root/qualification/Qualification.kt" "$root/probe/PersonalConfig.kt" -classpath "$platform" -jvm-target 1.8 -include-runtime -d "$out/qualification.jar"
"$tools/d8" --min-api 23 --lib "$platform" --output "$out/dex" "$out/qualification.jar"
"$tools/aapt2" link -I "$platform" --manifest "$root/qualification/AndroidManifest.xml" -o "$out/unsigned.apk"
(cd "$out/dex" && zip -q "$out/unsigned.apk" classes*.dex)
"$tools/zipalign" -f 4 "$out/unsigned.apk" "$out/aligned.apk"
# Ephemeral local test key; never reused or published.
keytool -genkeypair -keystore "$out/test.jks" -storepass android -keypass android -alias qualification -keyalg RSA -keysize 2048 -validity 1 -dname "CN=Blobora CI Test"
"$tools/apksigner" sign --ks "$out/test.jks" --ks-pass pass:android --key-pass pass:android --out "$out/qualification.apk" "$out/aligned.apk"
"$tools/apksigner" verify "$out/qualification.apk"
