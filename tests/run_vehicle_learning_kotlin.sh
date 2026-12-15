#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build_dir="$(mktemp -d)"
trap 'rm -rf "$build_dir"' EXIT
kotlinc "$root/apps/launcher/headunit/VehicleSignals.kt" "$root/apps/launcher/headunit/GuidedLearning.kt" \
  "$root/apps/launcher/headunit/ValueFinder.kt" "$root/tests/kotlin/LearningQualification.kt" \
  -jvm-target 1.8 -include-runtime -d "$build_dir/learning-tests.jar"
java -cp "$build_dir/learning-tests.jar" org.blobora.automotive.launcher.headunit.LearningQualificationKt
