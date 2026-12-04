# REV20: Reusable framework portability

Independent review template; not reviewed or accepted.

Review [milestone](../B20_FRAMEWORK_PORTABILITY.md) and [test specification](../test-cases/TC20_FRAMEWORK_PORTABILITY.md). Inspect exact candidate diff and source, not just test output. Inspect dependencies and actual independent link/run, error semantics, cross-platform path assumptions, generic-vs-engine boundaries. Verify no repository changes outside Unbound and no duplicate domain implementation.

- [ ] Architecture/dependencies, interface ownership, compatibility and state lifetime reviewed.
- [ ] Security, failure paths, concurrency, data preservation and performance regression reviewed.
- [ ] TC-B20-001 Independent consumer: evidence independently verified.
- [ ] TC-B20-002 Second adapter: evidence independently verified.
- [ ] TC-B20-003 Portable build: evidence independently verified.
- [ ] TC-B20-004 Input reuse: evidence independently verified.
- [ ] TC-B20-005 UI boundary: evidence independently verified.
- [ ] TC-B20-006 Integration parity: evidence independently verified.
- [ ] Findings include severity, source, reproduction and scoped correction; corrected SHA and regression rerun independently verified.
- [ ] Owner acceptance of exact candidate; no self-approval or automatic advancement.

Record base/head SHA, reviewer, environment, raw evidence links, observed defects and residual risks. Result: pending.
