#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

mkdir -p build

# Collect sources safely (the checkout path contains spaces).
mapfile -d '' sources < <(find src/main/java -name '*.java' -print0)
javac -encoding UTF-8 -d build "${sources[@]}"
java -cp build fuelwise.Main
