# REV15: UZDoom and mod compatibility

Independent review template; not reviewed or accepted.

Review [milestone](../B15_MOD_COMPATIBILITY.md) and [test specification](../test-cases/TC15_MOD_COMPATIBILITY.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Pin supported UZDoom revision; separate engine, Android and content issues; no commercial mod bundling.

- [ ] TC-B15-001 Base games: actual evidence reviewed.
- [ ] TC-B15-002 SIGIL and Doom64 CE: actual evidence reviewed.
- [ ] TC-B15-003 Brutal Doom and Project Brutality: actual evidence reviewed.
- [ ] TC-B15-004 Blade of Agony: actual evidence reviewed.
- [ ] TC-B15-005 Unsupported: actual evidence reviewed.
- [ ] TC-B15-006 Free variant: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect actual engine argv, exact content hashes, desktop comparison and Android logs. Distinguish content mismatch, upstream engine, GLES/storage and launcher failures. Do not claim universal compatibility or redistribute restricted mods.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B15-007 Mod save/load independently verified.
- [ ] TC-B15-008 Engine mismatch independently verified.
- [ ] TC-B15-009 External resources independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
