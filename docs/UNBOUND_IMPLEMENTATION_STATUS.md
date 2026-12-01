# Unbound implementation ledger

Campaign started 2026-12-01 on `feature/android-platform`. The Android application ID and storage paths remain unchanged. Original artwork remains in `assets/branding`.

| Milestones | Status | Evidence and outstanding work |
|---|---|---|
| U00–U01 | In progress | Source imagery visually inventoried and dimensions recorded; deterministic Pillow derivation and repeat hash comparison passed. Nine-slice frame and font remain. |
| U02–U05 | In progress | Android label, initial themed launcher and exact-filename game covers added. Full branding, reusable controls, responsive grid, game identity and overrides remain. |
| U06–U10 | In progress | Existing mod, pack, settings and touch handlers remain reachable. The requested dedicated feature screens, controller input architecture and responsive validation remain. |
| U11–U12 | Not complete | Host suite and APK packaging passed. New launcher device tests, Cart build, gameplay and screenshot comparison not run. |

Milestone details and remaining work are in `docs/milestones/U*.md`. Supplied mod artwork does not imply compatibility. The initial interface is a functional work in progress, not visual acceptance; the existing launcher dialogs retain their prior styling. Some prepared assets are not yet integrated. No screenshots have been captured for this implementation.

Validation: `sh tools/riftdeck/test-host.sh` passed; `ANDROID_HOME=$HOME/Android/Sdk ANDROID_NDK_HOME=$HOME/Android/Sdk/ndk/27.0.12077973 sh tools/riftdeck/build-android-apk.sh` passed. This packages the previously built native engine; it is not a fresh engine build. `python3 tools/unbound/prepare-assets.py` reproduced the checked-in derived asset hashes in this environment. The previously connected Android device was no longer listed by ADB, so the new APK was not installed or run.
