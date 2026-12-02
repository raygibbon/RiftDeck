#!/bin/sh
# Package the debug prototype after build-android-deps.sh and build-android-engine.sh.
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
work=${RIFTDECK_DEPS_DIR:-"$root/build/riftdeck-deps"}
work=$(CDPATH= cd -- "$work" && pwd)
. "$root/tools/riftdeck/build-guard.sh"
riftdeck_build_lock
ndk=${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}
if [ -z "$ndk" ] || [ ! -f "$ndk/source.properties" ]; then echo 'Set ANDROID_NDK_HOME.' >&2; exit 1; fi
nonfree=${RIFTDECK_BUILD_NONFREE:-ON}
case "$nonfree" in
    ON) out="$work/apk-staging"; engine_build="$work/build/engine-android" ;;
    OFF) out="$work/apk-staging-free"; engine_build="$work/build/engine-android-free" ;;
    *) echo 'RIFTDECK_BUILD_NONFREE must be ON or OFF.' >&2; exit 1 ;;
esac
# Copy pinned SDL Java glue to generated staging before applying our small
# Android receiver fix. Never modify the extracted dependency source.
java_stage="$out/sdl-java"
mkdir -p "$java_stage/android-project/app/src/main/java"
cp -R "$work/src/sdl2/android-project/app/src/main/java/." "$java_stage/android-project/app/src/main/java/"
patch --batch --forward -d "$java_stage" -p1 < "$root/patches/sdl2/0001-usb-permission-receiver.patch"
mkdir -p "$out/jniLibs/arm64-v8a" "$out/assets/engine"
if [ "$nonfree" = OFF ] && { [ -e "$out/assets/engine/brightmaps.pk3" ] || [ -e "$out/assets/engine/game_widescreen_gfx.pk3" ]; }; then
    echo "Unexpected nonfree resources in $out; inspect the staging directory." >&2; exit 1
fi
for name in uzdoom.pk3 game_support.pk3 lights.pk3; do
    cp "$engine_build/$name" "$out/assets/engine/$name"
done
if [ "$nonfree" = ON ]; then
    for name in game_widescreen_gfx.pk3 brightmaps.pk3; do cp "$engine_build/$name" "$out/assets/engine/$name"; done
fi
soundfont=${RIFTDECK_SOUNDFONT:-"$root/soundfont/uzdoom.sf2"}
cp "$soundfont" "$out/assets/engine/uzdoom.sf2"
cp "$engine_build/src/libmain.so" "$out/jniLibs/arm64-v8a/libmain.so"
# Keep the original unstripped binary in the build tree for symbolization.
"$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip" --strip-debug "$out/jniLibs/arm64-v8a/libmain.so"
# Reuse the same validated argument builder as the desktop launcher.
"$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android24-clang" \
    -shared -fPIC -Wall -Wextra -Werror -I"$root/src/riftdeck" \
    "$root/tools/riftdeck/launch_jni.c" "$root/src/riftdeck/launch_spec.c" "$root/src/riftdeck/overlay/overlay.c" -lm \
    -o "$out/jniLibs/arm64-v8a/libriftlaunch.so"
cp "$work/build/sdl2-android/libSDL2.so" "$out/jniLibs/arm64-v8a/libSDL2.so"
cp "$work/build/mpg123-android/src/libmpg123/libmpg123.so" "$out/jniLibs/arm64-v8a/libmpg123.so"
cp "$work/build/openal-android/libopenal.so" "$out/jniLibs/arm64-v8a/libopenal.so"
cp "$work/codecs-android/lib/libsndfile.so" "$out/jniLibs/arm64-v8a/libsndfile.so"
resource_dir=$("$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/clang" -print-resource-dir)
cp "$resource_dir/lib/linux/aarch64/libomp.so" "$out/jniLibs/arm64-v8a/libomp.so"
cp "$ndk/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so" "$out/jniLibs/arm64-v8a/libc++_shared.so"
gradle=${RIFTDECK_GRADLE:-"$root/android/gradlew"}
if [ ! -x "$gradle" ]; then echo 'Set RIFTDECK_GRADLE to a Gradle 8.7 executable or wrapper.' >&2; exit 1; fi
"$gradle" -p "$root/android" ${RIFTDECK_GRADLE_OFFLINE:+--offline} -PriftdeckDepsDir="$work" -PriftdeckArtifactsDir="$out" -PriftdeckSdlJavaDir="$java_stage/android-project/app/src/main/java" assembleDebug
printf 'Debug APK: %s\n' "$root/android/app/build/outputs/apk/debug/app-debug.apk"
