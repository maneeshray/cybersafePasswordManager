#!/bin/sh
# Starts CyberSafe (run build.sh first).
cd "$(dirname "$0")"
java -cp "out:lib/*" com.cybersafe.Main
