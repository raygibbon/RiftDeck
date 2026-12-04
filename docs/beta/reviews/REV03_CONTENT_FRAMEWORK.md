# REV03: Inventory registry

Independent review template; not reviewed or accepted.

Review [milestone](../B03_CONTENT_FRAMEWORK.md) and [test specification](../test-cases/TC03_CONTENT_FRAMEWORK.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Stable global hash identity, independent manual tags, locations and persistent exclusions.

- [ ] TC-B03-001 Dedup: actual evidence reviewed.
- [ ] TC-B03-002 Tags: actual evidence reviewed.
- [ ] TC-B03-003 Exclude: actual evidence reviewed.
- [ ] TC-B03-004 Replacement: actual evidence reviewed.
- [ ] TC-B03-005 Migration: actual evidence reviewed.
- [ ] TC-B03-006 Bulk: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect transactions, alias resolution, constraints and query equivalence; compare logical snapshots, source hashes, pack refs and failure paths.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B03-007 Conflicting tags independently verified.
- [ ] TC-B03-008 Directory removal independently verified.
- [ ] TC-B03-009 Concurrent scans independently verified.
- [ ] TC-B03-010 Database corruption independently verified.
- [ ] TC-B03-011 Repeated imports independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
