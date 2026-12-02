# Android Build Performance and CART Native Optimisation

Status: in progress. Do not mark accepted until the standard CART command uses
the verified optimized engine profile, incremental builds are measured, and the
gameplay workloads pass on device.

This campaign spans Unbound and CART. Keep inventory, launcher, controller, and
gameplay behavior out of scope. Existing local changes in both repositories are
preserved.

## Milestones

| ID | Scope | Status |
| --- | --- | --- |
| B00 | Preserve optimized native performance independently of APK Debug mode; verify compiler commands, packaged identity, and installed binary. | In progress |
| B01 | Profile clean and unchanged full build pipelines and record per-stage timings. | Baseline partial; see below |
| B02 | Incrementally stage only native engine inputs; retain integrity and patch tests. | Implemented; host tests pass, Android engine/APK build pending |
| B03 | Fingerprint dependency inputs and validate cached outputs, including deep verification. | Not started |
| B04 | Use incremental CMake/Ninja builds, safe parallelism, and profile-specific caches. | Not started |
| B05 | Make generated Java, assets, JNI libraries, stripping, and Gradle packaging dependency-aware. | Not started |
| B06 | Extend CART's generic external-CMake orchestration and preserve SDL3 projects. | Not started |
| B07 | Detect and repair relocated caches and symlinks; report/prune cache safely. | Relocation retry and libvpx dependency repair implemented; full matrix pending |
| B08 | Report decisions, rebuild reasons, identities, errors, and stage timings. | Not started |
| B09 | Verify equivalent gameplay performance for default and explicit RelWithDebInfo. | Not started |
| B10 | Add the full build-isolation, cache, corruption, relocation, lock, and CART compatibility matrix. | Not started |
| B11 | Measure before/after time, cache-hit rate, and disk usage against acceptance goals. | Not started |

## Baseline record

- Unbound branch/revision: `feature/android-platform`,
  `c1828727dd6353bf91d2322a7a4df748787f3320`.
- CART branch/revision: `feature/sdl2-cmake-backend`,
  `31a11a457f06ad2af1226f9a0054fb1797c53fee`.
- Both trees contain pre-existing uncommitted changes. CART's Java-source
  configuration/export edits and generated build outputs were inspected and
  left untouched.
- `sh tools/riftdeck/build-android-apk.sh` unchanged-package baseline:
  **1.38 s real**. Gradle was entirely up to date, but the script still recopied
  Java/resources and ran the SDL patch step.
- `sh tools/riftdeck/build-android.sh` baseline: **0.35 s real, failed** while
  configuring `codec-ogg`; CMake reported that the cache had been created under
  the old `/home/rgibbon/Sync/git/RiftDeck` checkout. A retry progressed through
  `codec-ogg` but failed at `codec-vorbis` with the same relocation issue
  (**0.60 s real**). No clean build has been measured.
- Existing Android dependency/build cache: **5.4 GiB**. Four retained engine
  build directories are each about **991 MiB**; the three `.previous-*`
  directories account for about 3 GiB. Free filesystem space at measurement:
  **67 GiB**.
- Engine cache uses Unix Makefiles, not Ninja. Its `CMAKE_CACHEFILE_DIR` and
  `CMAKE_HOME_DIRECTORY` still point under the removed RiftDeck path. The
  generated `include/SDL2` symlink is relative and resolves inside the current
  checkout.
- Existing engine cache is `RelWithDebInfo`; the actual `zdoom` C/C++ compile
  commands contain `-O2 -g -DNDEBUG` (plus project/toolchain flags). The
  unstripped engine `.so` retains `.debug_info`, `.debug_line`, and `.symtab`;
  APK staging strips debug sections.
- `native-profile.sh` defaults to `RelWithDebInfo` and `-O2 -g -DNDEBUG`.
  Unsetting `RIFTDECK_NATIVE_PROFILE` and explicitly setting it to
  `RelWithDebInfo` resolve to the same values. A regression assertion now
  covers this. The currently inspected source does not explain why the user's
  earlier explicit environment invocation improved performance; verify actual
  installed binary identity and reproduce both workflows before drawing that
  conclusion.
- The relocated CMake-cache retry now advances past the old cache-path errors.
  Stale libvpx dependency-file paths were repaired; the dependency build
  completed in **7.32 s** and corrected 1,369 generated dependency paths.
- An engine build exposed a distinct stale `CMAKE_HOME_DIRECTORY` after
  checkout relocation. The configure helper now preserves that incompatible
  build tree as `*.previous-relocated-N` and configures a fresh tree rather
  than repeatedly retrying or overwriting the old cache.
- The first fresh engine attempt revealed that root `CONTRIBUTORS` is copied
  into the game resources; it is now included in the native staging inputs.
  The restarted build was paused before completion to address the SAF folder
  reconnect report. A successful full engine/APK build remains unverified.
- A second dependency build completed in **7.37 s** with all dependency input
  snapshots unchanged, but still recompiled `libmpg123` objects. Dependency
  output validation and no-op build behavior remain B03 work.
- B02 now fingerprints only engine source/configuration inputs and Android
  patch contents, excluding launcher Java, application artwork, and unrelated
  documentation. It keeps `CONTRIBUTORS` because CMake copies it into the
  packaged game resources. Patches are applied to a temporary source view;
  only changed files are synchronized into the stable `engine-stage`, stage
  tampering is repaired, and engine identity derives from the patched output
  tree. The prior `.previous-*` build trees are no longer rotated by staging.
- B02 host regression coverage passes for unrelated-file changes, source
  additions/removals, patch edits/removals, patch-metadata-only edits,
  tampering, and build-cache retention. On the existing checkout the first
  filtered stage completed in **8.02 s**; the unchanged stage completed in
  **0.95 s** with the engine `CMakeCache.txt`, staged source metadata, and
  output fingerprint unchanged. After the CMake-required `CONTRIBUTORS` input
  was included, the current staged output identity is `e91932ae26a3`.
- `sh tools/riftdeck/test-host.sh` passed after the CMake/libvpx relocation
  fixes and incremental staging changes.

## Acceptance evidence still required

Measure clean and unchanged end-to-end builds after making relocation safe.
Record per-stage timings and cache hit/miss reasons. Verify default and explicit
profile compile commands, output identities and installed libraries; benchmark
Vanilla Doom II, Brutal Doom, Project Brutality, and Horde Level 3 under matching
settings if device access permits. Exercise all B10 regression cases and verify
that Java, artwork, and documentation-only changes do not rebuild native code.
Document exact revisions, APK hashes, disk usage, and unresolved failures.
