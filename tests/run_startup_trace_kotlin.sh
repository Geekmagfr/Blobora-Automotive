#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build_dir="$(mktemp -d)"
trap 'rm -rf "$build_dir"' EXIT
kotlinc "$root/apps/launcher/StartupTrace.kt" "$root/tests/kotlin/StartupTraceQualification.kt" \
  -jvm-target 1.8 -include-runtime -d "$build_dir/startup-tests.jar"
java -jar "$build_dir/startup-tests.jar"
