# Final feature milestone: persistent Game Packs

Status: **in progress; not accepted, feature freeze not declared**.

## Baseline

- Branch `feature/android-platform`, starting commit `01661fa977bde7e9542b044630b7fb6719919ffd`; the working tree was clean at the start of this milestone. The immediately preceding quick-settings work is preserved in that commit and remains in progress.
- `sh tools/riftdeck/test-host.sh` passed, including its address/undefined-behavior sanitizer checks. Log: `/tmp/unbound-final-pack-baseline-tests.log`.
- The optimized Android debug build at this revision completed and passed APK verification; candidate SHA-256 `e53d3457ac6d08abd9f5a3dc5e073b0a3bfed42d44294ab4cabef4414034aa5c`. Build success does not establish device runtime correctness.
- The currently installed, previously working S01 APK has SHA-256 `a9f6561d3ee961aaf9ebda72f1d6b4b97d022a298bb9533961250aac4d2f5bd9`. A quick-settings candidate encountered a menu parser error and was replaced with this APK using `adb install -r`; the parser fix is in the source but has not yet been runtime verified.
- The sole connected and authorized device was identified by properties as Xiaomi `24075RP89G`, product `flare`, serial `136026527d84` (Redmi Pad SE 8.7). Subsequent ADB operations for this milestone must explicitly use `-s 136026527d84`.
- Existing packs are UUID-keyed entries in launcher preferences scoped to a base-game identity. They already have ordered mod selections, per-pack audio/frame-cap settings, optional controller-profile overrides and stable per-pack engine/save directories. Their manager supports create, select, rename, duplicate and delete, and retains shared files and saves on deletion. They are not yet first-class Library tiles, lack independent pack artwork and several requested management and recovery features, and their limitations are recorded in `U07_GAME_PACKS.md`.
- Launches already resolve content via `PrivateContent` and the common `startSelectedGame` path. Pack integration must continue through that path and retain the existing profile IDs.

## Validation and remaining work

The requested end-to-end workflow, device screenshots, manual-versus-pack performance comparison and feature-freeze gates have not been completed. No new Game Pack functionality is accepted yet.
