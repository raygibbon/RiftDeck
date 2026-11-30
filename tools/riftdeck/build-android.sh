#!/bin/sh
# CART entry point for the pinned host tools, target libraries, engine and APK.
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
"$root/tools/riftdeck/build-android-deps.sh"
"$root/tools/riftdeck/build-android-engine.sh"
"$root/tools/riftdeck/build-android-apk.sh"
