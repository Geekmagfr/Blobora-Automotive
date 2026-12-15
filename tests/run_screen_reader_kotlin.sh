#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build_dir="$(mktemp -d)"
trap 'rm -rf "$build_dir"' EXIT
kotlinc "$root/apps/launcher/headunit/VehicleSignals.kt" "$root/apps/launcher/headunit/ScreenReader.kt" \
  "$root/tests/kotlin/ScreenReaderQualification.kt" -jvm-target 1.8 -include-runtime -d "$build_dir/screen-tests.jar"
java -cp "$build_dir/screen-tests.jar" org.blobora.automotive.launcher.headunit.ScreenReaderQualificationKt
