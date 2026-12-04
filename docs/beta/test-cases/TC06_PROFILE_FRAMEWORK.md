# B06: Profiles and settings test specification

Proposed; not executed. Scope: Typed scoped settings, atomic persistence, migration and effective values.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B06-001: Precedence

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Set global, game and pack overrides.
- Expected: Documented precedence; unrelated scopes unchanged.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B06-002: Migration

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Load existing settings and profiles.
- Expected: Same effective mappings, graphics and save paths.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B06-003: Roundtrip

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Export/import supported profile.
- Expected: Equivalent values and stable references.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B06-004: Invalid

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Inject malformed config or failure during write.
- Expected: Reject safely; prior config intact.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B06-005: Isolation

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Change touch layout then launch another pack.
- Expected: No unintended graphics or other pack changes.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B06-006: Profile deletion

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Delete profile referenced by two packs in disposable fixture.
- Expected: Prevent deletion or explicit reassignment; no dangling reference or lost saves.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B06-007: Scoped reset

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Set different global/game/pack values then reset one pack override.
- Expected: Only selected override removed; inherited value restored.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B06-008: Missing profile

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Load pack referencing nonexistent profile.
- Expected: Warning and documented fallback/repair; no overwrite of stored pack or save path.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
