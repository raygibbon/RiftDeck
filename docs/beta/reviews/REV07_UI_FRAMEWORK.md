# REV07: Reusable UI

Independent review template; not reviewed or accepted.

Review [milestone](../B07_UI_FRAMEWORK.md) and [test specification](../test-cases/TC07_UI_FRAMEWORK.md). Inspect exact diff for scope, module ownership, compatibility, security, failure handling, data preservation and regression. Specific focus: Shared view models and components; domain logic outside views.

- [ ] TC-B07-001 Components: actual evidence reviewed.
- [ ] TC-B07-002 Small screen: actual evidence reviewed.
- [ ] TC-B07-003 Focus: actual evidence reviewed.
- [ ] TC-B07-004 Lifecycle: actual evidence reviewed.
- [ ] TC-B07-005 Large inventory: actual evidence reviewed.

Record base/head SHA, reviewer, environment, raw evidence links, findings with severity/source/repro, corrective tasks, re-review of corrected SHA, residual risks and owner acceptance. No self-approval; failed mandatory checks block advancement. Current result: pending.

## Revision 2 source review

Inspect actual view-model ownership, lifecycle subscriptions, stable keys, focus order, accessibility and UI-thread scheduling. Reuse must have real consumers or justified contracts.

- [ ] Architecture, ownership, dependencies and public contracts inspected.
- [ ] Failure paths, lifetime, security, concurrency and compatibility reviewed in actual diff.
- [ ] Performance/data preservation regressions evaluated.
- [ ] TC-B07-006 Accessibility independently verified.
- [ ] TC-B07-007 Large-list scrolling independently verified.
- [ ] TC-B07-008 Modal cancellation independently verified.
- [ ] Severity, source, repro, correction and rerun on corrected SHA recorded; owner acceptance only.
