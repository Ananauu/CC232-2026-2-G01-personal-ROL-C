#!/usr/bin/env bash
set -euo pipefail

mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src tests -name "*.java")
java -cp out g01.rolc.BenchmarkRunner "$@"
