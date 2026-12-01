# Cart integration

Status: proposal, not implemented. Cart repository README currently documents SDL3 AAR/Prefab and raylib Android backends, not SDL2 support or a general external CMake build backend. Existing external command tests are not an external build backend.

## Goal
Use Cart as the developer entry point (doctor, build, android build/install/run/log, test), while preserving upstream UZDoom CMake, native dependencies, host-generated tools and Gradle packaging as appropriate. Do not translate the entire engine into Cart source lists.

## Cart work
1. Add optional SDL2 backend following the existing structured [deps.sdl3] convention (proposed [deps.sdl2], schema to be verified). Separate SDL2 and SDL3 paths, headers, libraries, Android Java glue, native targets and validation. Reject incompatible mixed backend configurations. Preserve existing SDL3/raylib behavior.
2. Audit SDL2 Android distribution/SDLActivity and supported NDK/ABI; verify actual AAR or source packaging instead of assuming SDL3 Prefab layout works. Add compile and device smoke tests.
3. Add or verify external CMake project support: explicit source/build directories, configure/build target, toolchain, ABI, API level, dependency paths and output artifacts; support host tools independently from target binaries. Preserve upstream CMake cache and diagnostics, avoid shell concatenation and generated file overwrites.
4. Allow integration of an existing Gradle project or controlled native target packaging if generated Cart Android project cannot accommodate UZDoom. Do not force a premature exporter rewrite.
5. Cart doctor validates dependency versions, SDK/NDK/JDK/Gradle/CMake, ABI, host tools and runtime libraries. Preserve existing regression tests and add SDL2 and external project tests.

## RiftDeck migration gates
- First reproduce upstream baseline using native CMake.
- Build ARM64 engine and all required libraries/resources with Android NDK; verify host tools and renderer/audio dependencies.
- Establish minimal APK with SDL2 lifecycle and Freedoom launch.
- Add Cart orchestration incrementally; compare artifacts and runtime against direct build.
- Make Cart primary only when clean checkout, APK install, launch, mod smoke test and desktop regression evidence match. If blocked, retain CMake/Gradle and document exact missing Cart capability; never report Cart migration complete without evidence.

Desired commands (targets, not claims of current support):
    cart doctor android
    cart android build debug
    cart android install debug
    cart android run debug
    cart android log
    cart test

No ads SDK or permissions unrelated to gameplay. Keep signing credentials outside version control.

## Current command-test workflow

Cart's existing command-test runner can orchestrate the repository scripts; this
does not yet implement a native SDL2 Android exporter or external CMake backend.
With `ANDROID_HOME` and pinned `ANDROID_NDK_HOME` set, run:

```sh
../cart/build/linux/cart test --name android-apk
../cart/build/linux/cart test --name android-verify
../cart/build/linux/cart test --name android-install
```

`android-verify` inspects an existing APK and does not install it. It checks
signature, ARM64 libraries, direct ELF dependencies, exports, engine resources,
source marker and unexpected game-archive filenames. Device execution and
runtime-loaded libraries require separate tests. `android-install` performs an
ADB data-preserving upgrade; it must target an authorized device.
