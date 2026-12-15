#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build_dir="$(mktemp -d)"
trap 'rm -rf "$build_dir"' EXIT
kotlinc "$root/apps/launcher/headunit/VehicleSignals.kt" "$root/apps/launcher/headunit/HeadUnitDecoders.kt" \
  "$root/apps/launcher/headunit/VehicleText.kt" "$root/tests/kotlin/HeadUnitQualification.kt" \
  -jvm-target 1.8 -include-runtime -d "$build_dir/head-unit-tests.jar"
java -cp "$build_dir/head-unit-tests.jar" org.blobora.automotive.launcher.headunit.HeadUnitQualificationKt
