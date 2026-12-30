#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
build=$(mktemp -d)
trap 'rm -rf "$build"' EXIT

javac -d "$build" src/main/java/rtz/*.java
javac -cp "$build" -d "$build" src/test/java/rtz/*.java

for file in src/test/java/rtz/*Test.java; do
    name=$(basename "$file" .java)
    echo "=== $name ==="
    java -cp "$build" "rtz.$name"
done
