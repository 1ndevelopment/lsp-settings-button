#!/bin/sh
# Builds the module APK. Usage: ./build.sh
set -eu
cd "$(dirname "$0")"

command -v gradle >/dev/null 2>&1 || { echo "gradle not found in PATH" >&2; exit 1; }
: "${ANDROID_HOME:=$HOME/android-sdk}"
export ANDROID_HOME

# Let Gradle find the SDK when ANDROID_HOME is not exported globally.
if [ ! -f local.properties ]; then
    printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
fi

# Single source of truth for releases: bump VERSION (e.g. v0.0.2).
VERSION_NAME=$(tr -d '[:space:]' < VERSION)

gradle --console=plain :app:assembleDebug

OUT="dist/io.github.ndevlabs.lsb-$VERSION_NAME.apk"
mkdir -p dist
cp app/build/outputs/apk/debug/app-debug.apk "$OUT"
chmod 644 "$OUT"
echo "APK: $(pwd)/$OUT (version $VERSION_NAME)"
