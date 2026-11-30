#!/bin/sh
# Build pinned host generators and ARM64 dependencies for the UZDoom probe.
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/../.." && pwd)
work=${RIFTDECK_DEPS_DIR:-"$root/build/riftdeck-deps"}
ndk=${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}
if [ -z "$ndk" ] || [ ! -f "$ndk/build/cmake/android.toolchain.cmake" ]; then
    echo 'Set ANDROID_NDK_HOME to Android NDK 27.0.12077973.' >&2; exit 1
fi
if ! grep -q 'Pkg.Revision = 27.0.12077973' "$ndk/source.properties"; then
    echo 'This build is pinned to Android NDK 27.0.12077973.' >&2; exit 1
fi
for cmd in cmake make curl sha256sum tar; do command -v "$cmd" >/dev/null || { echo "Missing $cmd" >&2; exit 1; }; done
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
sdl_archive="$work/downloads/sdl2-$sdl_commit.tar.gz"
vpx_archive="$work/downloads/libvpx-$vpx_commit.tar.gz"
fetch "https://github.com/libsdl-org/SDL/archive/$sdl_commit.tar.gz" "$sdl_archive" 10f1194f8d2e4a73ca1c7c553b3189d0b68ab9ef3544e8d2a268e4429456b373
fetch "https://github.com/webmproject/libvpx/archive/$vpx_commit.tar.gz" "$vpx_archive" 5f6519823db1cc67fba023dc5dcf33abcd3fbab65d7e3c6f1d8ff00917a8c1c6
for name in sdl2 libvpx; do
    dir="$work/src/$name"
    if [ ! -f "$dir/.riftdeck-extracted" ]; then
        if [ -e "$dir" ]; then echo "Refusing to overwrite $dir" >&2; exit 1; fi
        mkdir -p "$dir"
        case "$name" in sdl2) archive=$sdl_archive ;; *) archive=$vpx_archive ;; esac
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
