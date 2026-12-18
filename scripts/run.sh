#!/usr/bin/env sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
BUILD_DIR="$ROOT/build/classes"
mkdir -p "$BUILD_DIR"
find "$ROOT/src/main/java" -name '*.java' -print0 | xargs -0 javac --release 17 -d "$BUILD_DIR"
exec java -cp "$BUILD_DIR" dev.voidstudio.nexo.Nexo "$@"
