# REV12: Free ad-free distribution

Independent review template; not reviewed or accepted.

Review [milestone](../B12_PUBLIC_DISTRIBUTION.md) and [test specification](../test-cases/TC12_PUBLIC_DISTRIBUTION.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Current store policy check, source compliance, signing, privacy; B14/B15 prerequisites.

- [ ] TC-B12-001 APK audit: actual evidence reviewed.
- [ ] TC-B12-002 Source: actual evidence reviewed.
- [ ] TC-B12-003 Offline: actual evidence reviewed.
- [ ] TC-B12-004 Upgrade: actual evidence reviewed.
- [ ] TC-B12-005 Store: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect final signed release artifact, permissions, network behavior, notices and corresponding source. Verify signing identity and store eligibility separately; no approval claim without evidence.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B12-006 Network inspection independently verified.
- [ ] TC-B12-007 Signing continuity independently verified.
- [ ] TC-B12-008 Permission audit independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
