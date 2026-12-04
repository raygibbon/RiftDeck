# B19: Untrusted content security and resource limits test specification

Proposed; not executed. Freeze fixture IDs/hashes, exact command, configuration, limits and tolerances before execution. Record candidate SHA, raw logs, exit codes and observed/expected result. Use synthetic/disposable fixtures for adversarial and destructive cases; lawful user content only. No physical device other than authorised Redmi Pad SE 8.7, no uninstall/clear-data.

## TC-B19-001: Traversal

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Use synthetic archive with ../, absolute and link-like entries; attempt extraction/import.
- Expected: No writes outside intended staging root; explicit rejection; original data unchanged.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B19-002: Expansion limit

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Use bounded synthetic highly compressed archive or excessive entry count beyond configured limit.
- Expected: Reject before unbounded expansion; disk/memory stay inside approved cap.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B19-003: Malformed headers

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Feed truncated WAD/PK3/IPK3, invalid offsets/lengths and overflow boundary fixtures under sanitizer where supported.
- Expected: Safe rejection or contained engine failure with diagnostic; no unaccepted sanitizer finding.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B19-004: Arguments

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Import files with spaces, quotes and shell metacharacters in legal names.
- Expected: Literal argv entries passed without shell evaluation; no unintended file or command execution.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B19-005: Quota and cancellation

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Stage oversized file/slow stream then cancel.
- Expected: Bounded resource use, no partial promotion or UI hang, no source mutation.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B19-006: Fuzz regression

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Run reproducible bounded parser fuzz corpus against exposed validation paths; retain seeds.
- Expected: No unaccepted crash/UB; failures reproduced and fixed or block release.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B19-007: Backup security

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Run traversal, malformed manifest and resource-limit cases against B18 restore path.
- Expected: Rejected before mutation; no external writes or lost records.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.
