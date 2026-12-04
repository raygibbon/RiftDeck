# B17: Upstream UZDoom update management test specification

Proposed; not executed. Freeze fixture IDs/hashes, exact command, configuration, limits and tolerances before execution. Record candidate SHA, raw logs, exit codes and observed/expected result. Use synthetic/disposable fixtures for adversarial and destructive cases; lawful user content only. No physical device other than authorised Redmi Pad SE 8.7, no uninstall/clear-data.

## TC-B17-001: Pinned source

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Recreate engine staging from exact manifest twice in disposable checkout.
- Expected: Same intended source and patch hashes; candidate binary reports correct revision.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B17-002: Patch conflict

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Introduce deliberately conflicting patch in fixture and run staging.
- Expected: Fail before publishing candidate; original baseline and source untouched; clear failed patch.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B17-003: Adapter contract

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Run same launch/input/lifecycle contract against baseline and candidate build.
- Expected: Same approved behavior and ordered arguments; changes explicitly documented.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B17-004: Licence delta

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Compare candidate dependency and resource manifest with baseline, including non-free variant.
- Expected: Every added/changed shipped item identified for B14 audit; unresolved rights block release.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B17-005: Compatibility rehearsal

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Build isolated candidate, run mandatory content matrix and compare same private-staged workload.
- Expected: Actual results recorded; incompatible saves/mods classified; no automatic promotion.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B17-006: Rollback

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Reject failed candidate and restore verified baseline in disposable compatible fixture.
- Expected: Baseline executable/source recovered; data preserved; incompatible schema/save downgrade refused.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.
