#!/bin/sh
# CART entry point for the pinned host tools, target libraries, engine and APK.
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
work=${RIFTDECK_DEPS_DIR:-"$root/build/riftdeck-deps"}
mkdir -p "$work"
work=$(CDPATH= cd -- "$work" && pwd)
. "$root/tools/riftdeck/build-guard.sh"
riftdeck_build_lock
riftdeck_check_build_space
"$root/tools/riftdeck/build-android-deps.sh"
"$root/tools/riftdeck/build-android-engine.sh"
"$root/tools/riftdeck/build-android-apk.sh"
