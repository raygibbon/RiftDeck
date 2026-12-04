# REV17: Upstream UZDoom update management

Independent review template; not reviewed or accepted.

Review [milestone](../B17_ENGINE_UPDATE_MANAGEMENT.md) and [test specification](../test-cases/TC17_ENGINE_UPDATE_MANAGEMENT.md). Inspect exact candidate diff and source, not just test output. Inspect patch order, pinning, source staging and actual binary revision. Review every changed upstream-facing adapter, resource/licence delta and save compatibility. A rehearsal on the current revision or disposable candidate proves workflow, not support for an untested release.

- [ ] Architecture/dependencies, interface ownership, compatibility and state lifetime reviewed.
- [ ] Security, failure paths, concurrency, data preservation and performance regression reviewed.
- [ ] TC-B17-001 Pinned source: evidence independently verified.
- [ ] TC-B17-002 Patch conflict: evidence independently verified.
- [ ] TC-B17-003 Adapter contract: evidence independently verified.
- [ ] TC-B17-004 Licence delta: evidence independently verified.
- [ ] TC-B17-005 Compatibility rehearsal: evidence independently verified.
- [ ] TC-B17-006 Rollback: evidence independently verified.
- [ ] Findings include severity, source, reproduction and scoped correction; corrected SHA and regression rerun independently verified.
- [ ] Owner acceptance of exact candidate; no self-approval or automatic advancement.

Record base/head SHA, reviewer, environment, raw evidence links, observed defects and residual risks. Result: pending.
