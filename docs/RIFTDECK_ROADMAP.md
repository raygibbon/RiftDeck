# RiftDeck gameplay-first Android roadmap

Revised 2026-11-30 against Android prototype commit 42eac47576aef45bf69141593860919210e34c7e. Supersedes the earlier R0–R8 roadmap numbering; earlier implementation ledger entries are historical, not acceptance under this roadmap. Android-first, UZDoom 5.0.3, Cart orchestration, free offline gameplay and mod playback. No map editor, level builder or mod creation tools. Desktop is optional after Android release.

## Milestones

| Milestone | Dependency | Status |
|---|---|---|
| [R0 Build integrity](milestones/R00_BUILD_INTEGRITY.md) | None | OPEN |
| [R1 Base game compatibility](milestones/R01_BASE_GAMES.md) | R0 | OPEN |
| [R2 Touchscreen gameplay](milestones/R02_TOUCH_CONTROLS.md) | R1 | OPEN |
| [R3 Physical controllers](milestones/R03_CONTROLLERS.md) | R2 | OPEN |
| [R4 Mod compatibility](milestones/R04_MOD_COMPATIBILITY.md) | R3 | OPEN |
| [R5 Audio and graphics](milestones/R05_AUDIO_GRAPHICS.md) | R4 | OPEN |
| [R6 Graphical mod pack library](milestones/R06_MOD_LIBRARY.md) | R5 | OPEN |
| [R7 Gameplay performance and stability](milestones/R07_PERFORMANCE.md) | R6 | OPEN |
| [R8 Cart integration](milestones/R08_CART.md) | R0; final acceptance after R7 | OPEN |
| [R9 Public release](milestones/R09_RELEASE.md) | R0-R8 | OPEN |

## Execution rules
Start R0 immediately. R1–R7 are sequential gameplay gates; R8 may progress alongside them after R0, but may not block gameplay repairs. R9 requires all gates. Work autonomously within one active milestone, using small scoped commits and tests, then stop at its independent review gate. Do not advance merely because a build succeeds or title screen appears. Fix regressions before proceeding. If blocked by unavailable hardware/content, record exact blocker and continue independent work within scope; do not mark untested cases PASS. Preserve working TNT and all user data. Use official UZDoom behavior as compatibility authority, not a parallel incomplete launcher classifier. Never copy reference code without verifying licence and provenance.

For every milestone record baseline, exact commits, build commands, APK SHA-256, device/OS, test content versions/hashes, observations, failures, limitations and reviewer decision in the implementation ledger. Use [reference registry](REFERENCES.md) and [compatibility matrix](COMPATIBILITY_MATRIX.md). No release claim until gates pass.

Initial priority: clean reproducible engine staging, then diagnose IWAD failures with native logs. Redmi Pad SE 8.7 is the reported initial test device; Pixel 7 is a proposed second device. 60 FPS where feasible is a target, not a measurement.

## Reference-driven Android acceptance supplement

See [Android reference-driven acceptance gates](milestones/ANDROID_REFERENCE_GATES.md) for EC7Wolf-inspired device validation, source references and staged acceptance. Existing milestones and recorded evidence remain authoritative; new gates are OPEN.
