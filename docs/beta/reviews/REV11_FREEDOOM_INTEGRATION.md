# REV11: Freedoom starter content

Independent review template; not reviewed or accepted.

Review [milestone](../B11_FREEDOOM_INTEGRATION.md) and [test specification](../test-cases/TC11_FREEDOOM_INTEGRATION.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Verify upstream rights, stable built-in IDs and offline play.

- [ ] TC-B11-001 Integrity: actual evidence reviewed.
- [ ] TC-B11-002 Offline: actual evidence reviewed.
- [ ] TC-B11-003 Idempotence: actual evidence reviewed.
- [ ] TC-B11-004 Imported duplicate: actual evidence reviewed.
- [ ] TC-B11-005 Low space: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect actual payload provenance, registry idempotence, upgrade mapping, offline launch, disk use and notices; verify files rather than filenames.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B11-006 Built-in exclusion independently verified.
- [ ] TC-B11-007 Version migration independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
