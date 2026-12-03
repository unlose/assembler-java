#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p build/classes
javac --release 17 -encoding UTF-8 -Xlint:all -d build/classes src/hackasm/*.java
jar --create --file build/assembler.jar --main-class hackasm.Main -C build/classes .
