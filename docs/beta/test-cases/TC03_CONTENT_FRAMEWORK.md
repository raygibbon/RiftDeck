# B03: Inventory registry test specification

Proposed; not executed. Scope: Stable global hash identity, independent manual tags, locations and persistent exclusions.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B03-001: Dedup

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Scan identical bytes under different names/overlapping directories.
- Expected: One row and multiple locations; same bulk/main query.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B03-002: Tags

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Import WAD/PK3/IPK3 with misleading names; classify and restart.
- Expected: New content unclassified; tags persist; no extension-based auto classification.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B03-003: Exclude

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Exclude, rescan, restore.
- Expected: Tombstone persists; source untouched; restored row unique.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B03-004: Replacement

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Replace source at same path with different bytes.
- Expected: New identity; old pack not silently redirected.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B03-005: Migration

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Upgrade populated v7 fixture with aliases, tags and exclusions.
- Expected: Preserve refs and settings; report conflicts; rollback on failure.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B03-006: Bulk

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Inject failure halfway through selected operation.
- Expected: Atomic rollback or documented bounded transaction; no stale selection.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B03-007: Conflicting tags

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Migrate two historical IDs with identical bytes, conflicting tags and packs referencing each.
- Expected: One canonical ID, both aliases and packs preserved; conflict flagged, no silent tag selection.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B03-008: Directory removal

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Scan overlapping roots, remove one, restart and rescan remaining root.
- Expected: Root removed; shared location remains; no source deletion; records with no locations retained unavailable.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B03-009: Concurrent scans

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Start overlapping scans and classify/exclude during scan.
- Expected: One ID per hash; manual tag/tombstone survives; no stale resurrection.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B03-010: Database corruption

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Open corrupt disposable registry or inject migration failure.
- Expected: Actionable recovery; original bytes/backup retained; no silent empty rebuild.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B03-011: Repeated imports

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Scan same root three times, re-register, rename same bytes and rescan.
- Expected: One row; locations updated; same ID/references.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
