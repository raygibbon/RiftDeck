#!/bin/sh
# Verify the existing debug APK. Does not install or alter device data.
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-"$HOME/Android/Sdk"}}
ndk=${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}
signer=${ANDROID_APKSIGNER:-"$sdk/build-tools/36.0.0/apksigner"}
if [ -z "$ndk" ] || [ ! -x "$signer" ]; then
    echo 'Set ANDROID_NDK_HOME and, if needed, ANDROID_APKSIGNER.' >&2; exit 1
fi
case "${RIFTDECK_BUILD_NONFREE:-ON}" in
    ON) set -- ;;
    OFF) set -- --nonfree-off ;;
    *) echo 'RIFTDECK_BUILD_NONFREE must be ON or OFF.' >&2; exit 1 ;;
esac
python3 "$root/tools/riftdeck/verify-android-apk.py" \
    "$root/android/app/build/outputs/apk/debug/app-debug.apk" --ndk "$ndk" --apksigner "$signer" "$@"
