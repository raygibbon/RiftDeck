# REV04: Library and pack launch

Independent review template; not reviewed or accepted.

Review [milestone](../B04_LIBRARY_AND_PACKS.md) and [test specification](../test-cases/TC04_LIBRARY_AND_PACKS.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: One registry projection; explicit ordered launch plans independent of display categories.

- [ ] TC-B04-001 Projection: actual evidence reviewed.
- [ ] TC-B04-002 Pack order: actual evidence reviewed.
- [ ] TC-B04-003 Reclassification: actual evidence reviewed.
- [ ] TC-B04-004 Unavailable: actual evidence reviewed.
- [ ] TC-B04-005 Standalone: actual evidence reviewed.
- [ ] TC-B04-006 Save isolation: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect actual native argv, base identity, order, alias migration, failure recovery and save isolation. Distinguish exclusion from unavailable source.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B04-007 Missing IWAD independently verified.
- [ ] TC-B04-008 Alias resolution independently verified.
- [ ] TC-B04-009 Excluded dependency independently verified.
- [ ] TC-B04-010 Failed launch independently verified.
- [ ] TC-B04-011 Pack deletion independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
