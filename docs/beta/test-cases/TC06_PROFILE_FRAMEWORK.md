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
