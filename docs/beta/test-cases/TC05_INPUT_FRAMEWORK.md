# B05: Touch and physical controllers test specification

Proposed; not executed. Scope: Context ownership, configurable dual analogue layout, action routing and release-to-arm.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B05-001: Axes

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Apply simultaneous aim/movement/strafe and swap sides.
- Expected: Correct independent mapping and deadzones.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B05-002: Menu transition

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Hold fire and direction during game/menu/pause change.
- Expected: No ghost input; require release before rearm.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B05-003: Multitouch

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Move joystick and press action simultaneously; cancel pointer.
- Expected: Correct ownership; no stuck action.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B05-004: Controller

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Connect/disconnect while actions held.
- Expected: Reset actions; overlay follows configured policy.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B05-005: Layouts

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Edit independent game/menu layouts and restart.
- Expected: Positions, opacity, hidden buttons and mappings persist.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.
