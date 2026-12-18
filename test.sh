#!/usr/bin/env bash
set -euo pipefail

mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src tests -name "*.java")

if [ "$#" -ge 2 ] && [ "$1" = "--case" ]; then
  java -cp out g01.rolc.RolCTests --case "$2"
else
  java -cp out g01.rolc.RolCTests --case ALL
fi
