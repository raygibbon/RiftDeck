# R0: Build integrity

Status: OPEN (not accepted). Depends on: None.

## Baseline
Current staging archives the original import 255e1414 and applies patches, while current touch changes live outside that archive. A locally modified stage may mask the defect.

## Scope and implementation
Choose one authoritative pinned engine source and explicit patch/adapter layout; include all native touch and input changes; invalidate stage on source and patch changes; pin toolchain and dependencies; embed actual source revision; preserve backup and user data.

## References
Inspect build-android-engine.sh, build-android-deps.sh, build-android-apk.sh, Cart configuration and upstream UZDoom 5.0.3 CMake.

See [reference registry](../REFERENCES.md) for source provenance and licence rules.

## Acceptance gate
Fresh stage and incremental rebuild both contain the latest touch implementation; compare source manifests and APK/native library hashes; install clean APK and verify runtime revision, title and input on device; repeat on fresh checkout; no manual stage edits.

## Required evidence
- [ ] Scoped commits and exact engine, dependency and APK revisions/hashes.
- [ ] Automated tests with commands, exit codes and logs; do not suppress failures.
- [ ] Device tests where applicable, including device/OS and exact content versions; record observed results, not inferred success.
- [ ] Regression checks for previously accepted milestones; preserve user data.
- [ ] Update [compatibility matrix](../COMPATIBILITY_MATRIX.md) and [implementation ledger](../IMPLEMENTATION_STATUS.md), including blockers and residual risks.
- [ ] Independent human review and explicit acceptance before public release; implementation may advance under the roadmap execution policy.

## Evidence / unresolved defects
No acceptance evidence recorded for this milestone yet. Existing prototype observations are baseline only. Add dated evidence with commit links and mark PASS, FAIL, BLOCKED or NOT RUN per test. Never commit proprietary game data or private device logs.
