#!/bin/sh
# Compiles all sources into the out/ folder.
cd "$(dirname "$0")"
mkdir -p out
find src -name '*.java' > sources.txt
javac -d out -cp "lib/*" @sources.txt && echo "Build successful."
rm -f sources.txt
