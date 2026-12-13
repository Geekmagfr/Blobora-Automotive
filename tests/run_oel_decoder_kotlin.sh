#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build_dir="$(mktemp -d)"
trap 'rm -rf "$build_dir"' EXIT
kotlinc "$root/apps/launcher/OelLkdDecoder.kt" "$root/tests/kotlin/OelLkdDecoderQualification.kt" \
  -jvm-target 1.8 -include-runtime -d "$build_dir/oel-decoder-tests.jar"
java -jar "$build_dir/oel-decoder-tests.jar" "$root/apps/launcher/oel-clips"
