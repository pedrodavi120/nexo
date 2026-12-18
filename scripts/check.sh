#!/usr/bin/env sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
BUILD_DIR="$ROOT/build/classes"
TEST_DIR="$ROOT/build/test-classes"
rm -rf "$ROOT/build"
mkdir -p "$BUILD_DIR" "$TEST_DIR"
find "$ROOT/src/main/java" -name '*.java' -print0 | xargs -0 javac --release 17 -Xlint:all -Werror -d "$BUILD_DIR"
find "$ROOT/src/test/java" -name '*.java' -print0 | xargs -0 javac --release 17 -Xlint:all -Werror -cp "$BUILD_DIR" -d "$TEST_DIR"
java -ea -cp "$BUILD_DIR:$TEST_DIR" dev.voidstudio.nexo.NexoTest
printf '%s\n' 'Nexo checks passed.'
