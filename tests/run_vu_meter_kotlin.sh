#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build_dir="$(mktemp -d)"
trap 'rm -rf "$build_dir"' EXIT
kotlinc "$root/apps/launcher/VuMeterModel.kt" "$root/tests/kotlin/VuMeterQualification.kt" \
  -jvm-target 1.8 -include-runtime -d "$build_dir/vu-meter-tests.jar"
java -jar "$build_dir/vu-meter-tests.jar"
