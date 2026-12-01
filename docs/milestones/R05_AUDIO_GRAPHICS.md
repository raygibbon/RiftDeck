# R5: Audio and graphics

Status: OPEN (not accepted). Depends on: R4.

## Baseline
GLES works on test device; Vulkan failed initialization; OpenAL stream and native MP3 decode reported but audible playback not verified.

## Scope and implementation
Verify sound effects, MIDI/SoundFont and digital music; audit FluidLite and codecs; fix GLES compatibility and widescreen; investigate Vulkan capability/fallback independently; keep working GLES; expose renderer/audio diagnostics.

## References
OpenTouch AudioLibs, emileb mobile engine, Sandstranger dependency builds, glKarin, ZMusic, OpenAL Soft and UZDoom GLES/Vulkan paths.

See [reference registry](../REFERENCES.md) for source provenance and licence rules.

## Acceptance gate
Listen to actual game audio and music in representative base/mod cases; verify rendering and aspect ratio; document Vulkan supported/unsupported device results and stable fallback; regress R1-R4.

## Required evidence
- [ ] Scoped commits and exact engine, dependency and APK revisions/hashes.
- [ ] Automated tests with commands, exit codes and logs; do not suppress failures.
- [ ] Device tests where applicable, including device/OS and exact content versions; record observed results, not inferred success.
- [ ] Regression checks for previously accepted milestones; preserve user data.
- [ ] Update [compatibility matrix](../COMPATIBILITY_MATRIX.md) and [implementation ledger](../IMPLEMENTATION_STATUS.md), including blockers and residual risks.
- [ ] Independent human review and explicit acceptance before public release; implementation may advance under the roadmap execution policy.

## Evidence / unresolved defects
No acceptance evidence recorded for this milestone yet. Existing prototype observations are baseline only. Add dated evidence with commit links and mark PASS, FAIL, BLOCKED or NOT RUN per test. Never commit proprietary game data or private device logs.
