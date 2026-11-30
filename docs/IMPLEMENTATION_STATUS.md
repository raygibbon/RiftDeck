# Android implementation status

Updated 2026-11-30. This is an incomplete implementation; no APK or playable
launcher has been produced.

## Baseline and provenance

- RiftDeck branch: `feature/android-platform`; original commit and backup ref:
  `255e141490b6a42a75218ac819fe81aed5f97b09`, `backup/pre-android-platform`.
- Original repository contains a single imported commit, not upstream history.
  Official UZDoom tag `5.0.3` resolves to
  `7910df7102033fd7754a317f3254f24101135926`.
- `git diff --name-status 7910df7102033fd7754a317f3254f24101135926 255e141490b6a42a75218ac819fe81aed5f97b09`
  shows missing upstream dotfiles, CI files and
  `libraries/Translation/engine/macros.csv`, plus changes to two files under
  `libraries/ZMusic/thirdparty/adlmidi/chips/ymf262_lle/`. Preserve the imported
  tree until each difference has been reviewed and a replacement builds.
- The three requested pre-existing RiftDeck architecture documents do not exist
  in this checkout. The repository currently retains upstream UZDoom structure.
- Cart branch: `feature/sdl2-cmake-backend`, based on
  `3ec716eb8a8f6e3371598e89891139affccfbb9e` from
  `fix/sdl3-android-diag`. Existing uncommitted changes in Cart source and
  tracked build outputs were retained and not committed.
- Cart baseline used a temporary copy of the checkout, including those existing
  edits: `./build/linux/cart build && ./build/linux/cart test`. Build passed;
  tests: 7 passed, 2 failed. `targets` failed to load `libSDL3.so.0` in a
  fixture; `sdl3` failed its generated manifest SDLActivity assertion. No tests
  were disabled. The temporary copy was `/tmp/cart-baseline.GFchcP`.
- Android SDK and NDK 27.0.12077973 are present. No Android build or device test
  has been completed.

## Implemented

A standalone C17 launch-specification component validates required fields and
produces a native argument vector using UZDoom's `-iwad`, `-config`, `-savedir`
and ordered `-file` arguments. It does not launch UZDoom, validate file
contents, provide process isolation, or implement Android lifecycle handling.
The code is intentionally not wired into the upstream build yet.

Validation: `cc -std=c17 -Wall -Wextra -Werror -pedantic
-fsanitize=address,undefined -Isrc/riftdeck src/riftdeck/launch_spec.c
tests/riftdeck/test_launch_spec.c -o /tmp/riftdeck-test-launch &&
/tmp/riftdeck-test-launch` passed.

## Remaining work and continuation

C0–C5 and R0–R11 remain incomplete. First diagnose the two Cart baseline
failures in the context of its existing uncommitted changes, preserving those
changes. Then implement and test Cart SDL2/CMake support; review the complete
upstream source differences and engine dependencies; build the Android engine;
and implement the launcher, storage, controls, lifecycle, CI and device
validation. Do not claim mod compatibility or device performance without tests.

## Continuation: Wolf3D reference and Android dependency probes

Wolf3D Revive was inspected read-only. `cart.toml`, `android/java/.../Wolf3DActivity.java`, and generated `build/android/` use SDL3's AAR/Prefab, SDLActivity, a custom SAF activity, Gradle 8.7, NDK 27.0.12077973 and ARM64. Its `src/platform/touch_overlay.c`, `controller_input.c`, `virtual_input.c`, and `touch_tracker.c` are SDL3/Wolf3D-specific and marked GPL-2.0-only. Reuse requires licence and interface review; no code has been copied.

Cart commit `1507af7` selects the SDL3 static archive explicitly on GNU-style Linux toolchains; the prior `-lSDL3` selected the shared library whenever both were present. Cart commit `e06e0ba` adds initial SDL2 desktop configuration and a fixture; it does not implement SDL2 Android packaging. Android explicitly rejects SDL2 until that backend exists. `cart test` passed 10/10 locally with the pre-existing Cart edits and a small uncommitted correction in `src/export/android/tools.c`: map default `NativeActivity` to SDLActivity for the SDL3 backend while retaining custom activity support. This correction is in a file already modified before this assignment and is intentionally not committed with those unrelated edits. The Cart build regenerated its already-modified tracked `build/linux` outputs; the prior versions were not separately backed up in this turn.

`cmake -S . -B /tmp/riftdeck-host-tools -DNO_OPENAL=ON -DHAVE_VULKAN=OFF -DDYN_OPENAL=OFF` configured the host build, and `cmake --build /tmp/riftdeck-host-tools --target re2c lemon zipdir -j 4` built host generators. SDL 2.32.10 source commit `5d249570393f7a37e037abf22cd6012a4cc56a71`, downloaded as a temporary GitHub archive (SHA-256 `10f1194f8d2e4a73ca1c7c553b3189d0b68ab9ef3544e8d2a268e4429456b373`), built for ARM64 with NDK 27.0.12077973 in `/tmp/riftdeck-sdl2-android`. These are local probes, not yet reproducible repository build scripts. Cross-configuring the imported UZDoom tree with those host tools and SDL2 reached a required missing libvpx dependency; OpenAL and Vulkan were disabled for this diagnostic only, so this is not a representative playable configuration. The first configure also cached host pkg-config results; use a fresh Android build directory for subsequent attempts.

ADB listed one authorised device. No install, launch, gameplay or lifecycle test was performed. No APK has been produced. Next: finish Android libvpx, configure UZDoom afresh with target-only dependencies and the host `ImportExecutables.cmake`, compile and address actual Android source/link errors; implement Cart SDL2 Android and external CMake support. Preserve Cart's pre-existing uncommitted changes when staging future commits.
