# R7: Gameplay performance and stability

Status: OPEN (not accepted). Depends on: R6.

## Baseline
No measured performance baseline yet.

## Scope and implementation
Measure baseline FPS/frame times, input responsiveness, memory, thermal behavior and audio glitches; optimize measured bottlenecks; settings presets; lifecycle and repeated launches; no quality regressions.

## References
UZDoom renderer and profiler; Android performance tooling; Redmi Pad SE 8.7 then Pixel 7 if available.

See [reference registry](../REFERENCES.md) for source provenance and licence rules.

## Acceptance gate
Record reproducible 30-minute sessions and frame-time distributions on representative base/mod content; aim for 60 FPS where hardware permits, document actual results and tradeoffs; no critical crashes, sustained leaks or stuck inputs; resume/relaunch tests.

## Required evidence
- [ ] Scoped commits and exact engine, dependency and APK revisions/hashes.
- [ ] Automated tests with commands, exit codes and logs; do not suppress failures.
- [ ] Device tests where applicable, including device/OS and exact content versions; record observed results, not inferred success.
- [ ] Regression checks for previously accepted milestones; preserve user data.
- [ ] Update [compatibility matrix](../COMPATIBILITY_MATRIX.md) and [implementation ledger](../IMPLEMENTATION_STATUS.md), including blockers and residual risks.
- [ ] Independent human review and explicit acceptance before public release; implementation may advance under the roadmap execution policy.

## Evidence / unresolved defects
No acceptance evidence recorded for this milestone yet. Existing prototype observations are baseline only. Add dated evidence with commit links and mark PASS, FAIL, BLOCKED or NOT RUN per test. Never commit proprietary game data or private device logs.
