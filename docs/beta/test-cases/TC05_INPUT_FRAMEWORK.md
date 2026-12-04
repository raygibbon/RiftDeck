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

## Revision 2 additional cases

### TC-B05-006: Native keyboard

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Open save-name field, type, cancel and reopen/confirm.
- Expected: Text reaches intended field once; gameplay disabled; no stale key after dismissal.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B05-007: Weapon selection

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Press selector, change selection, cancel, repeat during menu transition.
- Expected: One intended action per press; no fire/movement leakage; safe cancellation.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B05-008: Axis inversion

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Send -1,-0.5,0,0.5,1 with swap/invert independently toggled.
- Expected: Expected sign and axis; zero unchanged; other axes independent.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B05-009: Physical remapping

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Map buttons to fire/use/menu, restart and reconnect.
- Expected: Exact profile retained; touch layout unchanged; no duplicate action.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B05-010: Focus loss

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Hold fire/movement, lose and regain focus in same poll, release/repress.
- Expected: Neutral until release; one fresh action after repress; no stuck controls.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
