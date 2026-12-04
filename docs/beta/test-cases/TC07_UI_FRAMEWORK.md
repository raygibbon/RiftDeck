# B07: Reusable UI test specification

Proposed; not executed. Scope: Shared view models and components; domain logic outside views.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B07-001: Components

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Render same list/card/modal using separate screen models.
- Expected: Reusable behavior without direct storage queries.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B07-002: Small screen

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Capture narrow landscape and tablet layouts.
- Expected: No overlap or clipped actions; readable controls.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B07-003: Focus

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Navigate lists/dialogs via touch and controller.
- Expected: Predictable focus; back closes correct layer.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B07-004: Lifecycle

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Rotate where supported or background during scan.
- Expected: No duplicated observers, stale callbacks or lost state.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B07-005: Large inventory

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Render/search large synthetic registry.
- Expected: Responsive within B00 agreed budget; no UI-thread IO.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B07-006: Accessibility

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Inspect semantic labels and traverse controls using accessibility/focus tooling.
- Expected: Every actionable control named and reachable; no unlabeled critical icon-only action.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B07-007: Large-list scrolling

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Scroll/search a deterministic large registry through repeated updates.
- Expected: Stable IDs and selection, no duplicate rows; frame/latency within approved B00 budget.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B07-008: Modal cancellation

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Edit classification/layout, cancel via Back and focus loss.
- Expected: No uncommitted mutation; focus restored; no ghost command.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
