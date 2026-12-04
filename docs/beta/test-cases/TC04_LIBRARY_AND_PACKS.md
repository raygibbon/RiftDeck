# B04: Library and pack launch test specification

Proposed; not executed. Scope: One registry projection; explicit ordered launch plans independent of display categories.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B04-001: Projection

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Classify Game then reclassify Unclassified.
- Expected: Library updates immediately; inventory unchanged except tag.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B04-002: Pack order

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Create pack with base and two mods; reorder and restart.
- Expected: Stable ID and exact ordered argv.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B04-003: Reclassification

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Reclassify referenced mod without changing bytes.
- Expected: Pack references remain valid.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B04-004: Unavailable

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Remove grant or exclude dependency.
- Expected: Clear diagnostic/explicit repair policy; no silent base fallback.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B04-005: Standalone

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Launch compatible IPK3 as base rather than -file.
- Expected: Correct game launches without unintended Doom II base.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B04-006: Save isolation

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Launch two packs using same IWAD.
- Expected: Each uses its assigned profile and save location.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B04-007: Missing IWAD

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Remove all verified copies/grants for a saved pack base.
- Expected: Pack retained unavailable; no launch/default substitution; repair offered.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B04-008: Alias resolution

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Launch pack using legacy base/mod IDs in migrated duplicate fixture.
- Expected: Resolve canonical IDs exactly; preserve ordered arguments and pack ID.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B04-009: Excluded dependency

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Exclude referenced accessible mod, inspect selection and attempt launch.
- Expected: Hidden from new selection; pack retained; explicit confirmation before launch; no silent omission.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B04-010: Failed launch

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Inject engine init failure after plan/staging.
- Expected: Error identifies pack/reason; recover launcher; no selection/save/input corruption.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B04-011: Pack deletion

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Delete one of two packs sharing files using disposable fixture.
- Expected: Only selected pack removed after confirmation; shared files, other pack and saves intact.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
