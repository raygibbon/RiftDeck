# REV01: Reusable framework

Independent review template; not reviewed or accepted.

Review [milestone](../B01_FRAMEWORK_ARCHITECTURE.md) and [test specification](../test-cases/TC01_FRAMEWORK_ARCHITECTURE.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Extract existing behavior incrementally; C11 for new portable core where appropriate, Java adapters as needed; UZDoom C++ remains unchanged.

- [ ] TC-B01-001 Dependency isolation: actual evidence reviewed.
- [ ] TC-B01-002 Ownership: actual evidence reviewed.
- [ ] TC-B01-003 Parity: actual evidence reviewed.
- [ ] TC-B01-004 Adapters: actual evidence reviewed.
- [ ] TC-B01-005 Incremental: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect actual dependency graph, headers, thread affinity, error paths and state ownership. Reject cosmetic renames and duplicate registries.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B01-006 Strict C11 independently verified.
- [ ] TC-B01-007 Dependency cycles independently verified.
- [ ] TC-B01-008 JNI lifetime independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
