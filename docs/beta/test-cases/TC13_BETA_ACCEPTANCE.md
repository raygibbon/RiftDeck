# B13: Beta acceptance test specification

Proposed; not executed. Scope: Final gate after B00–B12 and B14–B20; no release if blockers remain.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B13-001: Regression

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Run all mandatory cases on exact candidate.
- Expected: Raw pass evidence or explicit blocking status.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B13-002: Data

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Upgrade populated Alpha fixture and restart.
- Expected: No silent data loss or duplicate content.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B13-003: Gameplay

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Play base games, Freedoom and representative available mods on Redmi.
- Expected: Actual gameplay, not menu-only; compatibility limitations recorded.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B13-004: Performance

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Repeat baseline workload on candidate.
- Expected: Within approved budget or explicit owner acceptance.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B13-005: Freeze

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Review release hash, source, licence, support matrix and rollback.
- Expected: Owner accepts exact candidate; no premature tag.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B13-006: Extended gameplay

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Play approved mandatory content on Redmi for at least 30 minutes including menu/save transitions.
- Expected: No crash, stuck input, lost state or unapproved regression; logs retained.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B13-007: Crash recovery

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Force-stop during staged launch or transaction in disposable fixture and restart.
- Expected: Last committed registry/config intact; partial staging cleaned; no unrelated loss.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B13-008: Save compatibility

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Load representative Alpha saves using same pinned engine/content and pack after upgrade.
- Expected: Supported saves load; incompatibility reported before overwrite; old bytes retained.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

## Revision 3 additional cases

### TC-B13-009: Maintenance and security gate

- Preconditions: exact release candidate and accepted B16–B20 evidence.
- Procedure: verify diagnostics redaction, backup recovery, parser limits, update rehearsal and independent consumer results against candidate and dependency versions.
- Expected: all mandatory gates accepted; no outstanding security, data-loss or licence blocker; no stale evidence on changed code.
- Evidence: candidate SHA, review links and applicability/rerun record.
- Result: not run.

### TC-B13-010: Feature freeze

- Preconditions: approved feature-freeze scope and candidate diff.
- Procedure: compare every post-freeze change with approved scoped bug, compatibility, security or measured performance correction and rerun affected tests.
- Expected: no unapproved feature expansion; each correction independently reviewed on exact candidate; owner approval before tag.
- Evidence: diff, change classification, test and review links.
- Result: not run.
