#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build_dir="$(mktemp -d)"
trap 'rm -rf "$build_dir"' EXIT
kotlinc "$root/apps/launcher/GearAdvisor.kt" "$root/tests/kotlin/GearAdvisorVectors.kt" \
  -jvm-target 1.8 -include-runtime -d "$build_dir/gear-advisor-tests.jar"
java -jar "$build_dir/gear-advisor-tests.jar" "$root/tests/fixtures/gear-advisor-vectors.csv"
