# REV14: Licence and resource cleanup

Independent review template; not reviewed or accepted.

Review [milestone](../B14_LICENSING_AND_RESOURCE_CLEANUP.md) and [test specification](../test-cases/TC14_LICENSING_AND_RESOURCE_CLEANUP.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Use existing BUILD_NONFREE=OFF path; retain required notices; audit remaining resources and soundfont.

- [ ] TC-B14-001 Build flag: actual evidence reviewed.
- [ ] TC-B14-002 Archive inspection: actual evidence reviewed.
- [ ] TC-B14-003 Provenance: actual evidence reviewed.
- [ ] TC-B14-004 Visual fallback: actual evidence reviewed.
- [ ] TC-B14-005 Stale staging: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect CMake, Cart flags, staging and installed resource extraction. Compare restricted manifest with nested APK entries and hashes. Verify old ON install cannot retain active restricted bundled resources after OFF upgrade; inspect corresponding source.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B14-006 Installed upgrade cleanup independently verified.
- [ ] TC-B14-007 Nested provenance independently verified.
- [ ] TC-B14-008 Release defaults independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
