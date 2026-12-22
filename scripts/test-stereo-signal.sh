#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/.." && pwd)"
test_dir="$(mktemp -d)"
trap 'rm -rf "$test_dir"' EXIT

javac -d "$test_dir" \
  "$repo_root/app/src/main/java/com/threestereo/speaker/StereoDemoSignal.java" \
  "$repo_root/tests/StereoDemoSignalTest.java"
java -cp "$test_dir" com.threestereo.speaker.StereoDemoSignalTest
