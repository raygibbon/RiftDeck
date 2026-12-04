# REV09: Cart and build reliability

Independent review template; not reviewed or accepted.

Review [milestone](../B09_BUILD_AND_TESTING.md) and [test specification](../test-cases/TC09_BUILD_AND_TESTING.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Preserve commands, dependency cache ownership, exact source provenance and safe locks.

- [ ] TC-B09-001 Clean build: actual evidence reviewed.
- [ ] TC-B09-002 Incremental: actual evidence reviewed.
- [ ] TC-B09-003 Lock: actual evidence reviewed.
- [ ] TC-B09-004 Native safety: actual evidence reviewed.
- [ ] TC-B09-005 Device: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Review staged source vs binary, actual dependency keys, lock ownership, verifier and APK packaging. No compiler-only runtime pass.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B09-006 Engine snapshot independently verified.
- [ ] TC-B09-007 Renamed root independently verified.
- [ ] TC-B09-008 Dependency invalidation independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
