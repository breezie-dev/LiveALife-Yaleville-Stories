#!/usr/bin/env bash
# Membangun LiveALifeYalevilleStories.exe (peluncur Windows asli) dengan MinGW-w64 dari Linux/macOS/WSL.
# Pemakaian: ./build-launcher.sh <folder-keluaran>
set -euo pipefail
cd "$(dirname "$0")"
OUT="${1:-.}"
mkdir -p "$OUT"
x86_64-w64-mingw32-windres launcher.rc -O coff -o "$OUT/launcher.res"
x86_64-w64-mingw32-gcc -O2 -Wall -Wextra -municode -mwindows -static \
  -o "$OUT/LiveALifeYalevilleStories.exe" launcher.c "$OUT/launcher.res" -lshlwapi -lshell32
x86_64-w64-mingw32-strip "$OUT/LiveALifeYalevilleStories.exe"
rm -f "$OUT/launcher.res"
echo "OK: $OUT/LiveALifeYalevilleStories.exe"
