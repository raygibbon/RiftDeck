# REV18: Backup, export, import and recovery

Independent review template; not reviewed or accepted.

Review [milestone](../B18_DATA_RECOVERY.md) and [test specification](../test-cases/TC18_DATA_RECOVERY.md). Inspect exact candidate diff and source, not just test output. Inspect archive parsing, manifest integrity, schema migration, identity conflicts, filesystem path containment, save version handling and atomic transactions. Review actual restored record/hash equivalence and recovery under failure.

- [ ] Architecture/dependencies, interface ownership, compatibility and state lifetime reviewed.
- [ ] Security, failure paths, concurrency, data preservation and performance regression reviewed.
- [ ] TC-B18-001 Round trip: evidence independently verified.
- [ ] TC-B18-002 Missing locations: evidence independently verified.
- [ ] TC-B18-003 Merge conflict: evidence independently verified.
- [ ] TC-B18-004 Corrupt backup: evidence independently verified.
- [ ] TC-B18-005 Interrupted restore: evidence independently verified.
- [ ] TC-B18-006 Save compatibility: evidence independently verified.
- [ ] Findings include severity, source, reproduction and scoped correction; corrected SHA and regression rerun independently verified.
- [ ] Owner acceptance of exact candidate; no self-approval or automatic advancement.

Record base/head SHA, reviewer, environment, raw evidence links, observed defects and residual risks. Result: pending.
