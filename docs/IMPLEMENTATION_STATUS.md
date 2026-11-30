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
