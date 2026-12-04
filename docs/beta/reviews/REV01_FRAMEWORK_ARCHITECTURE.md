# REV01: Reusable framework

Independent review template; not reviewed or accepted.

Review [milestone](../B01_FRAMEWORK_ARCHITECTURE.md) and [test specification](../test-cases/TC01_FRAMEWORK_ARCHITECTURE.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Extract existing behavior incrementally; C11 for new portable core where appropriate, Java adapters as needed; UZDoom C++ remains unchanged.

- [ ] TC-B01-001 Dependency isolation: actual evidence reviewed.
- [ ] TC-B01-002 Ownership: actual evidence reviewed.
- [ ] TC-B01-003 Parity: actual evidence reviewed.
- [ ] TC-B01-004 Adapters: actual evidence reviewed.
- [ ] TC-B01-005 Incremental: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.
