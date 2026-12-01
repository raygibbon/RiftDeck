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


## R07-C: Targeted C11 / ARM64 optimisation campaign

Status: OPEN; no measured speedups or device acceptance yet. Execute after a reproducible baseline, prioritising the active Android hardware renderer. Preserve UZDoom gameplay, ZScript, mod support and upstream integration. Do not rewrite the engine, introduce a general optimisation framework, or replace C++ solely for language preference.

### Reference audit
Compare [Emile's Android fork at 6f0a067](https://github.com/emileb/gzdoom/tree/6f0a067d23df7eb30f735deea5d2ba0fcfaef2c0) against [RiftDeck at 101b079](https://github.com/raygibbon/RiftDeck/tree/101b079fd5148e8d67f3166b990166b0d1f969a8). Both contain the GLES backend; Emile's mobile/Android_src.mk defines NO_SSE. Both inspected software lighting implementations use 1.0f / (dist2 * 0.01f) in the NO_SSE branch, which is not mathematically equivalent to reciprocal square root. Treat this as a correctness investigation, not a verified performance defect. Audit Android-specific context selection and ETC1 reference code for relevance, licensing, and actual usage before borrowing anything. Differences between engine revisions are not automatically mobile optimisations.

### Ordered work packages
| ID | Work | Evidence / gate |
| --- | --- | --- |
| R07-C00 | Capture release-build CPU profiles with Simpleperf, GPU/frame traces where supported, renderer identity, resolution, frame pacing, memory and thermal baseline. Use reproducible vanilla and heavy-mod workloads on Redmi Pad SE 8.7; Pixel 7 if available. | Record exact APK, device, content, settings, p50/p95/p99 frame times and CPU hotspots; distinguish CPU from GPU limits. |
| R07-C01 | Audit GLES renderer state changes, draw submission, texture uploads, dynamic-light packing and vertex processing. Compare Emile-specific changes with current upstream. | Identify measured costs; avoid quality reductions masquerading as optimisations. |
| R07-C02 | Profile actor simulation, collision, particles and ZScript native/VM boundaries under heavy mods. | Rank inclusive/exclusive costs and call counts; preserve simulation order, RNG and scripting semantics. |
| R07-C03 | Extract only measured, suitable numerical hotspots into small C11 functions with existing C++ callers. Prefer algorithmic, allocation and cache improvements first. | Scalar reference, differential tests, standalone microbenchmarks and end-to-end benchmarks. |
| R07-C04 | Add ARM64 NEON variants where profitable; retain portable C11 fallback and existing x86 acceleration. | Verify tails, alignment, bounds, aliasing, overflow, floating-point tolerances and dispatch. |
| R07-C05 | If software renderer is relevant, audit r_draw_pal.cpp AddLightsColumn and other NO_SSE branches, r_draw_rgba.cpp AddTiltedLights / DrawTiltedSpan, existing SSE2 span/wall/sprite kernels, and r_particle.cpp DrawMaskedSegsBehindParticle. | Investigate reciprocal-square-root mismatch separately from speed changes; compare lighting against intended reference, handle zero/nonfinite distances, preserve portal and draw order. Do not optimise inactive paths ahead of measured active ones. |
| R07-C06 | Profile texture conversion, decompression, loading and audio only if traces identify material costs. | Preserve format handling, audio output and mod load order; compare cold/warm loading and memory. |
| R07-C07 | Evaluate release -O2/-O3, ThinLTO and optional PGO with equivalent settings. | No global fast-math; retain only measured gains and verify ABI/build compatibility. |
| R07-C08 | Run full regression and sustained performance validation. | Base games, legally supplied Brutal Doom and other representative mods, touch/controller, saves, audio, lifecycle, sanitizers and 30-minute device runs. |

### Implementation constraints
- New extracted kernels use ISO C11 (target-scoped C_STANDARD 11 / C_STANDARD_REQUIRED ON or equivalent); use extern "C" guards on C-compatible headers. No unnecessary runtime dependency or per-pixel C/C++ boundary call.
- Keep upstream C++ interfaces and scalar/reference paths. Use fixed-width types, explicit buffer lengths and documented alignment/ownership. Keep architecture-specific code guarded.
- Each candidate must have a named original function, source location, profile evidence, test vectors, benchmark commands and results. Compare identical content, renderer, resolution, visual settings and thermal conditions over repeated runs. Record variance and regressions.
- Accept only meaningful repeatable gains beyond measurement noise with no material end-to-end regression; reject or revert unsuccessful rewrites. Do not claim an FPS gain from microbenchmarks alone.
- Keep correctness changes separate from performance changes. Preserve licensing and provenance; never copy proprietary assets.
- Device-dependent checks without access remain NOT RUN/BLOCKED, never PASS. Continue independent tasks while documenting blockers. Update implementation ledger and compatibility matrix. Human release acceptance remains unchanged.

## Required evidence
- [ ] Scoped commits and exact engine, dependency and APK revisions/hashes.
- [ ] Automated tests with commands, exit codes and logs; do not suppress failures.
- [ ] Device tests where applicable, including device/OS and exact content versions; record observed results, not inferred success.
- [ ] Regression checks for previously accepted milestones; preserve user data.
- [ ] Update [compatibility matrix](../COMPATIBILITY_MATRIX.md) and [implementation ledger](../IMPLEMENTATION_STATUS.md), including blockers and residual risks.
- [ ] Independent human review and explicit acceptance before public release; implementation may advance under the roadmap execution policy.

## Evidence / unresolved defects
No acceptance evidence recorded for this milestone yet. Existing prototype observations are baseline only. Add dated evidence with commit links and mark PASS, FAIL, BLOCKED or NOT RUN per test. Never commit proprietary game data or private device logs.
