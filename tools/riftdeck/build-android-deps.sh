#!/bin/sh
# Build pinned host generators and ARM64 dependencies for the UZDoom probe.
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
work=${RIFTDECK_DEPS_DIR:-"$root/build/riftdeck-deps"}
mkdir -p "$work"
work=$(CDPATH= cd -- "$work" && pwd)
ndk=${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}
if [ -z "$ndk" ] || [ ! -f "$ndk/build/cmake/android.toolchain.cmake" ]; then
    echo 'Set ANDROID_NDK_HOME to Android NDK 27.0.12077973.' >&2; exit 1
fi
if ! grep -q 'Pkg.Revision = 27.0.12077973' "$ndk/source.properties"; then
    echo 'This build is pinned to Android NDK 27.0.12077973.' >&2; exit 1
fi
for cmd in cmake make curl sha256sum tar python3; do command -v "$cmd" >/dev/null || { echo "Missing $cmd" >&2; exit 1; }; done
mkdir -p "$work/downloads" "$work/src" "$work/build"
fetch() {
    url=$1 archive=$2 checksum=$3
    if [ ! -f "$archive" ]; then
        curl -fL --retry 2 "$url" -o "$archive.part"
        mv "$archive.part" "$archive"
    fi
    printf '%s  %s\n' "$checksum" "$archive" | sha256sum -c -
}
sdl_commit=5d249570393f7a37e037abf22cd6012a4cc56a71
vpx_commit=d168454ecd099805c675d4a98c66f4891373302a
audio_commit=fd02a14049b7c34b62e94b449e0c1adcc839e459
openal_commit=d3875f333fb6abe2f39d82caca329414871ae53b
sdl_archive="$work/downloads/sdl2-$sdl_commit.tar.gz"
vpx_archive="$work/downloads/libvpx-$vpx_commit.tar.gz"
audio_archive="$work/downloads/audiolibs-$audio_commit.tar.gz"
openal_archive="$work/downloads/openal-$openal_commit.tar.gz"
fetch "https://github.com/libsdl-org/SDL/archive/$sdl_commit.tar.gz" "$sdl_archive" 10f1194f8d2e4a73ca1c7c553b3189d0b68ab9ef3544e8d2a268e4429456b373
fetch "https://github.com/webmproject/libvpx/archive/$vpx_commit.tar.gz" "$vpx_archive" 5f6519823db1cc67fba023dc5dcf33abcd3fbab65d7e3c6f1d8ff00917a8c1c6
fetch "https://github.com/emileb/AudioLibs_OpenTouch/archive/$audio_commit.tar.gz" "$audio_archive" 7b5057fc0904de19bc86ad30a57261224c6ee9430fbd88d7a1bbb3b0c65751b2
fetch "https://github.com/kcat/openal-soft/archive/$openal_commit.tar.gz" "$openal_archive" 395f7f3906455594e8d15df7f017d85d7f521d261c52a7756d85d6867182be51
for name in sdl2 libvpx audiolibs openal; do
    dir="$work/src/$name"
    if [ ! -f "$dir/.riftdeck-extracted" ]; then
        if [ -e "$dir" ]; then echo "Refusing to overwrite $dir" >&2; exit 1; fi
        mkdir -p "$dir"
        case "$name" in sdl2) archive=$sdl_archive ;; libvpx) archive=$vpx_archive ;; audiolibs) archive=$audio_archive ;; *) archive=$openal_archive ;; esac
        tar -xzf "$archive" -C "$dir" --strip-components=1
        : > "$dir/.riftdeck-extracted"
    fi
done
cmake -S "$root" -B "$work/build/host" -DNO_OPENAL=ON -DHAVE_VULKAN=OFF -DDYN_OPENAL=OFF
cmake --build "$work/build/host" --target re2c lemon zipdir -j "${RIFTDECK_JOBS:-4}"
cmake -S "$work/src/sdl2" -B "$work/build/sdl2-android" \
    -DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=24 -DCMAKE_BUILD_TYPE=Debug \
    -DSDL_SHARED=ON -DSDL_STATIC=OFF -DSDL_TEST=OFF
cmake --build "$work/build/sdl2-android" -j "${RIFTDECK_JOBS:-4}"
cmake -S "$work/src/openal" -B "$work/build/openal-android" \
    -DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake" \
    -DCMAKE_POLICY_DEFAULT_CMP0057=NEW -DANDROID_ABI=arm64-v8a \
    -DANDROID_PLATFORM=24 -DCMAKE_BUILD_TYPE=Debug \
    -DALSOFT_UTILS=OFF -DALSOFT_EXAMPLES=OFF -DALSOFT_TESTS=OFF
cmake --build "$work/build/openal-android" -j "${RIFTDECK_JOBS:-4}"
cmake -S "$work/src/audiolibs/fluidsynth-lite" -B "$work/build/fluidlite-android" \
    -DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=24 -DCMAKE_BUILD_TYPE=Debug \
    -DBUILD_SHARED_LIBS=OFF \
    '-DCMAKE_C_FLAGS=-Wno-error=single-bit-bitfield-constant-conversion -Wno-error=unused-but-set-variable'
cmake --build "$work/build/fluidlite-android" -j "${RIFTDECK_JOBS:-4}"
python3 "$root/tools/riftdeck/check-fluidlite-api.py" \
    "$root/libraries/ZMusic/source/mididevices/music_fluidsynth_mididevice.cpp" \
    "$work/build/fluidlite-android/src/libfluidsynth.a" \
    "$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-nm"
mkdir -p "$work/build/libvpx-android" "$work/include"
if [ ! -e "$work/include/SDL2" ]; then ln -s "$work/src/sdl2/include" "$work/include/SDL2"; fi
(
    cd "$work/build/libvpx-android"
    PATH="$ndk/toolchains/llvm/prebuilt/linux-x86_64/bin:$PATH"; export PATH
    export CC=aarch64-linux-android24-clang CXX=aarch64-linux-android24-clang++
    export AR=llvm-ar AS=aarch64-linux-android24-clang LD=aarch64-linux-android24-clang
    export RANLIB=llvm-ranlib STRIP=llvm-strip
    "$work/src/libvpx/configure" --target=arm64-android-gcc --disable-examples \
        --disable-tools --disable-docs --disable-unit-tests --disable-webm-io \
        --enable-pic --disable-shared
    make -j "${RIFTDECK_JOBS:-4}"
)
printf 'Host tools: %s\nSDL2: %s\nlibvpx: %s\n' "$work/build/host/ImportExecutables.cmake" "$work/build/sdl2-android/libSDL2.so" "$work/build/libvpx-android/libvpx.a"
