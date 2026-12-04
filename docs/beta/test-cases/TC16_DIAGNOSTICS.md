# B16: Diagnostics and support test specification

Proposed; not executed. Freeze fixture IDs/hashes, exact command, configuration, limits and tolerances before execution. Record candidate SHA, raw logs, exit codes and observed/expected result. Use synthetic/disposable fixtures for adversarial and destructive cases; lawful user content only. No physical device other than authorised Redmi Pad SE 8.7, no uninstall/clear-data.

## TC-B16-001: Version and GL

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Launch known game and compare displayed versions/context against actual binary and GL runtime trace.
- Expected: Exact engine/app identifiers and negotiated GL values; unavailable fields explicitly unknown.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B16-002: Launch trace

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Launch pack with two mods, then trigger missing dependency.
- Expected: Ordered base/mod IDs and sanitized argv reflect exact launch; failure correlated to same launch ID; no silent default.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B16-003: Redaction

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Inject private paths, document URIs, user names and token-like test strings into disposable logs; export report.
- Expected: Sensitive values absent in report; useful error/category/relative identifiers preserved.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B16-004: Bounded logs

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Generate more events than configured cap; restart during write.
- Expected: Log count/bytes remain within agreed limit; no crash or invalid registry/config.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B16-005: Fatal recovery

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Inject controlled engine fatal/init failure and reopen launcher.
- Expected: Clear last-error report where captured; next valid launch succeeds; no lost saves or stuck controls.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B16-006: Offline export

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Disable network, create report and cancel/confirm export.
- Expected: No unsolicited network traffic; cancel creates no shared report; explicit destination works.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.
