# B09: Cart and build reliability test specification

Proposed; not executed. Scope: Preserve commands, dependency cache ownership, exact source provenance and safe locks.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B09-001: Clean build

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Build pinned native/Android targets.
- Expected: Correct APK resources, native libraries and manifest.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B09-002: Incremental

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Rebuild unchanged then edit one relevant source.
- Expected: Avoid unnecessary rebuild; changed code actually present.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B09-003: Lock

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Run concurrent test invocations and recover confirmed stale lock.
- Expected: No active lock removed; safe explicit error.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B09-004: Native safety

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Run portable core unit/contract tests and sanitizers.
- Expected: No unaccepted failures; skipped tests identified.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B09-005: Device

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Verify Redmi model/serial before install -r and gameplay.
- Expected: Only authorized device; no clear-data/uninstall.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B09-006: Engine snapshot

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Change engine marker or patch in disposable build and rebuild.
- Expected: New snapshot/hash appears in binary/version; verifier rejects stale artifact.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B09-007: Renamed root

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Build disposable checkout under renamed root with spaces.
- Expected: No symlinks/absolute paths into old RiftDeck checkout; dependencies resolve correctly.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B09-008: Dependency invalidation

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Change pinned dependency/config/patch independently then rebuild unchanged.
- Expected: Affected targets rebuilt; unchanged build reuses valid cache.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
