# R4: Mod compatibility

Status: OPEN (not accepted). Depends on: R3.

## Baseline
Native launch supports ordered -file but LauncherActivity passes empty mods array.

## Scope and implementation
Separate IWAD and mod catalogs; import WAD/PK3 and supported standalone packages; ordered files and DEH/BEX handling; dependency hints and safe archive handling; per-pack saves/config; minimal usable selector; preserve argument arrays and ordering.

## References
Reference LaunchArgs.kt, LaunchState.kt, IwadScan.kt; UZDoom resource loader; RiftDeck launch_spec.c and launch_jni.c.

See [reference registry](../REFERENCES.md) for source provenance and licence rules.

## Acceptance gate
Test exact desktop-compatible versions of Nerve/Master Levels with Doom II, Brutal Doom, Project Brutality, MyHouse and Ashes 2063 plus multi-mod load order; record exact version/hash/base requirements and actual gameplay, saves, errors; no claim of universal mod compatibility.

## Required evidence
- [ ] Scoped commits and exact engine, dependency and APK revisions/hashes.
- [ ] Automated tests with commands, exit codes and logs; do not suppress failures.
- [ ] Device tests where applicable, including device/OS and exact content versions; record observed results, not inferred success.
- [ ] Regression checks for previously accepted milestones; preserve user data.
- [ ] Update [compatibility matrix](../COMPATIBILITY_MATRIX.md) and [implementation ledger](../IMPLEMENTATION_STATUS.md), including blockers and residual risks.
- [ ] Independent human review and explicit acceptance before public release; implementation may advance under the roadmap execution policy.

## Evidence / unresolved defects
No acceptance evidence recorded for this milestone yet. Existing prototype observations are baseline only. Add dated evidence with commit links and mark PASS, FAIL, BLOCKED or NOT RUN per test. Never commit proprietary game data or private device logs.
