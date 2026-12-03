#!/usr/bin/env sh
set -eu
project_dir=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
sh "$project_dir/scripts/build.sh"
java -jar "$project_dir/build/assembler.jar" "$@"
