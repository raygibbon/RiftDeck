# REV19: Untrusted content security and resource limits

Independent review template; not reviewed or accepted.

Review [milestone](../B19_SECURITY_RESOURCE_LIMITS.md) and [test specification](../test-cases/TC19_SECURITY_RESOURCE_LIMITS.md). Inspect exact candidate diff and source, not just test output. Inspect trust boundaries, integer overflow, path normalization, file descriptors, archive expansion, cancellation, JNI/native parsing and permission surface. Evaluate actual adversarial fixtures in disposable environments, not user data.

- [ ] Architecture/dependencies, interface ownership, compatibility and state lifetime reviewed.
- [ ] Security, failure paths, concurrency, data preservation and performance regression reviewed.
- [ ] TC-B19-001 Traversal: evidence independently verified.
- [ ] TC-B19-002 Expansion limit: evidence independently verified.
- [ ] TC-B19-003 Malformed headers: evidence independently verified.
- [ ] TC-B19-004 Arguments: evidence independently verified.
- [ ] TC-B19-005 Quota and cancellation: evidence independently verified.
- [ ] TC-B19-006 Fuzz regression: evidence independently verified.
- [ ] TC-B19-007 Backup security: evidence independently verified.
- [ ] Findings include severity, source, reproduction and scoped correction; corrected SHA and regression rerun independently verified.
- [ ] Owner acceptance of exact candidate; no self-approval or automatic advancement.

Record base/head SHA, reviewer, environment, raw evidence links, observed defects and residual risks. Result: pending.
