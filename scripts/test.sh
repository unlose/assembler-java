#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
sh scripts/build.sh
mkdir -p build/test-classes
javac --release 17 -encoding UTF-8 -Xlint:all -cp build/classes -d build/test-classes tests/java/*.java
java -cp build/classes:build/test-classes hackasm.AssemblerTest
