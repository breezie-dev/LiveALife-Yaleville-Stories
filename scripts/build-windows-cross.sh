#!/usr/bin/env bash
# =============================================================================
# Build LiveALifeYalevilleStories.exe untuk Windows x64 dari Linux / WSL / macOS.
#
# Hasil (di target/dist/):
#   LiveALifeYalevilleStories/                  folder game siap main (exe + app + runtime)
#   LiveALifeYalevilleStories_Windows_Final.zip ZIP folder di atas
#   LiveALifeYalevilleStories_Setup.exe         installer (bila makensis tersedia)
#
# Kebutuhan: JDK 17+ dan Maven (untuk kompilasi), python3 + pip (mengunduh runtime
# Java Windows dari PyPI), curl, unzip, zip, MinGW-w64 (x86_64-w64-mingw32-gcc,
# windres), opsional NSIS (makensis) untuk installer.
#   Ubuntu/Debian: sudo apt install maven mingw-w64 nsis zip unzip curl python3-pip
#
# Cara kerja:
#   1. mvn package  -> target/libs/LiveALifeYalevilleStories.jar
#   2. runtime Java 25 (Temurin) untuk Windows dari wheel PyPI "jdk4py" (win_amd64)
#   3. JavaFX 21.0.9 untuk Windows (classifier "win") dari Maven Central
#   4. LiveALifeYalevilleStories.exe: peluncur C asli, dikompilasi MinGW-w64 (ikon + info versi)
#   5. folder game dirakit, di-ZIP, lalu (opsional) dibuat installer NSIS
# =============================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
FX_VERSION="${FX_VERSION:-21.0.9}"
JDK4PY_VERSION="${JDK4PY_VERSION:-25.0.5.1}"
MAVEN_CENTRAL="${MAVEN_CENTRAL:-https://repo.maven.apache.org/maven2}"
WORK="$ROOT/target/windows-build"
DIST="$ROOT/target/dist"
APP="$DIST/LiveALifeYalevilleStories"

say() { printf '\n==> %s\n' "$*"; }
need() { command -v "$1" >/dev/null 2>&1 || { echo "Perintah '$1' tidak ditemukan. $2" >&2; exit 1; }; }

need mvn "Pasang Maven."
need python3 "Pasang Python 3."
need curl "Pasang curl."
need unzip "Pasang unzip."
need zip "Pasang zip."
need x86_64-w64-mingw32-gcc "Pasang MinGW-w64 (paket mingw-w64)."
need x86_64-w64-mingw32-windres "Pasang MinGW-w64 (paket mingw-w64)."

say "1/5 Kompilasi game (Maven)"
mvn -q -f "$ROOT/pom.xml" -DskipTests package
JAR="$ROOT/target/libs/LiveALifeYalevilleStories.jar"
[ -f "$JAR" ] || { echo "JAR tidak ditemukan: $JAR" >&2; exit 1; }

mkdir -p "$WORK/dl" "$WORK/fx"
say "2/5 Runtime Java Windows (jdk4py $JDK4PY_VERSION, win_amd64)"
WHEEL="$(ls "$WORK"/dl/jdk4py-"$JDK4PY_VERSION"-*win_amd64.whl 2>/dev/null | head -n1 || true)"
if [ -z "$WHEEL" ]; then
  python3 -m pip download --quiet --no-deps --only-binary=:all: --platform win_amd64 \
    --python-version 3.12 "jdk4py==$JDK4PY_VERSION" -d "$WORK/dl"
  WHEEL="$(ls "$WORK"/dl/jdk4py-"$JDK4PY_VERSION"-*win_amd64.whl | head -n1)"
fi
rm -rf "$WORK/jdk4py"
mkdir -p "$WORK/jdk4py"
unzip -q "$WHEEL" -d "$WORK/jdk4py"
RUNTIME="$WORK/jdk4py/jdk4py/java-runtime"
[ -f "$RUNTIME/bin/javaw.exe" ] || { echo "javaw.exe tidak ada di wheel jdk4py" >&2; exit 1; }

say "3/5 JavaFX $FX_VERSION untuk Windows"
for m in base graphics controls; do
  f="$WORK/fx/javafx-$m-$FX_VERSION-win.jar"
  [ -f "$f" ] || curl -fsSL -o "$f" "$MAVEN_CENTRAL/org/openjfx/javafx-$m/$FX_VERSION/javafx-$m-$FX_VERSION-win.jar"
done

say "4/5 Peluncur LiveALifeYalevilleStories.exe (MinGW-w64)"
"$ROOT/packaging/windows/launcher/build-launcher.sh" "$WORK" >/dev/null

say "5/5 Merakit folder game"
rm -rf "$APP"
mkdir -p "$APP/app/lib" "$APP/app/bin" "$APP/licenses"
cp "$WORK/LiveALifeYalevilleStories.exe" "$APP/"
cp -r "$RUNTIME" "$APP/runtime"
cp "$JAR" "$APP/app/"
cp "$WORK"/fx/javafx-*-"$FX_VERSION"-win.jar "$APP/app/lib/"
# DLL JavaFX diletakkan di app\bin agar tidak perlu diekstrak ke folder pengguna saat game dibuka
unzip -q -j -o "$APP/app/lib/javafx-graphics-$FX_VERSION-win.jar" '*.dll' -d "$APP/app/bin"
cp "$ROOT/packaging/windows/LiveALifeYalevilleStories.cfg" "$APP/app/"
cp "$ROOT/packaging/windows/BACA-SAYA.txt" "$ROOT/packaging/windows/THIRD-PARTY-NOTICES.txt" \
   "$ROOT/packaging/windows/Mode Aman (grafis software).bat" "$APP/"
cp "$RUNTIME/legal/java.base/LICENSE" "$APP/licenses/GPLv2-ClasspathException-OpenJDK-OpenJFX.txt"
# ubah akhir baris file teks menjadi CRLF agar rapi di Notepad lama
for f in "$APP/BACA-SAYA.txt" "$APP/THIRD-PARTY-NOTICES.txt" "$APP/Mode Aman (grafis software).bat" "$APP/app/LiveALifeYalevilleStories.cfg"; do
  sed -i.bak 's/\r\{0,1\}$/\r/' "$f" && rm -f "$f.bak"
done

rm -f "$DIST/LiveALifeYalevilleStories_Windows_Final.zip"
(cd "$DIST" && zip -q -r -9 LiveALifeYalevilleStories_Windows_Final.zip LiveALifeYalevilleStories)
echo "ZIP: $DIST/LiveALifeYalevilleStories_Windows_Final.zip"

if command -v makensis >/dev/null 2>&1; then
  say "Installer (NSIS)"
  (cd "$ROOT/packaging/windows" && makensis -V2 -DSRCDIR="$APP" -DOUTFILE="$DIST/LiveALifeYalevilleStories_Setup.exe" installer.nsi)
  echo "Installer: $DIST/LiveALifeYalevilleStories_Setup.exe"
else
  echo "makensis tidak ada: installer dilewati (ZIP sudah cukup untuk bermain)."
fi
say "Selesai"
