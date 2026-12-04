# B18: Backup, export, import and recovery test specification

Proposed; not executed. Freeze fixture IDs/hashes, exact command, configuration, limits and tolerances before execution. Record candidate SHA, raw logs, exit codes and observed/expected result. Use synthetic/disposable fixtures for adversarial and destructive cases; lawful user content only. No physical device other than authorised Redmi Pad SE 8.7, no uninstall/clear-data.

## TC-B18-001: Round trip

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Export populated disposable registry, packs, profiles, layouts and selected saves; restore to empty fixture.
- Expected: Stable IDs/aliases, ordered mods, overrides and selected save hashes match; no restricted source payload.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B18-002: Missing locations

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Restore backup on fixture without original SAF grants or files.
- Expected: Records and packs retained unavailable; explicit reauthorisation/repair; no silent substitution.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B18-003: Merge conflict

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Import backup containing existing ID and changed profile/pack into populated fixture.
- Expected: Preview conflict; explicit merge/skip/replace decision; unrelated data intact.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B18-004: Corrupt backup

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Alter manifest checksum or truncate archive.
- Expected: Reject before mutation; prior registry and saves identical.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B18-005: Interrupted restore

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Inject IO/full-disk/cancellation during restore commit.
- Expected: Last valid state retained or transaction recovered; no partial import.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B18-006: Save compatibility

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Restore save from unsupported engine/content version.
- Expected: Clear warning before overwrite; existing saves preserved; no false compatibility claim.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.
