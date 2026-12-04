# B11: Freedoom starter content test specification

Proposed; not executed. Scope: Verify upstream rights, stable built-in IDs and offline play.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B11-001: Integrity

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Verify pinned Phase 1/2 hashes and notices.
- Expected: Exact audited upstream payloads.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B11-002: Offline

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Launch both campaigns without network/account.
- Expected: Actual gameplay both phases.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B11-003: Idempotence

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Re-register or upgrade starter content.
- Expected: No duplicate entries; preserve user overrides.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B11-004: Imported duplicate

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Scan same Freedoom bytes externally.
- Expected: One logical item, alternate source.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B11-005: Low space

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Inject insufficient storage during installation/staging.
- Expected: Clear error; existing content preserved.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B11-006: Built-in exclusion

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Exclude built-in entry, restart/rescan and restore explicitly.
- Expected: Exclusion persists; packaged bytes intact; restore yields one row and correct game.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B11-007: Version migration

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Upgrade between two versioned lawful starter fixtures while existing pack references old hash.
- Expected: No silent pack substitution; explicit update/repair policy; overrides retained.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
