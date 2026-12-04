# B12: Free ad-free distribution test specification

Proposed; not executed. Scope: Current store policy check, source compliance, signing, privacy; B14/B15 prerequisites.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B12-001: APK audit

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Inspect final APK and SBOM.
- Expected: Only approved assets and dependencies; notices complete.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B12-002: Source

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Map APK to exact source/dependencies/build instructions.
- Expected: Corresponding source available with required terms.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B12-003: Offline

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Run fresh onboarding with network disabled.
- Expected: No ads, tracking, login or unnecessary network dependence.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B12-004: Upgrade

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Install signed upgrade over compatible populated fixture.
- Expected: Saves, packs, permissions and profiles retained.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B12-005: Store

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Verify current target SDK, privacy and store rules.
- Expected: Document evidence; no claim of approval until reviewed.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B12-006: Network inspection

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Run onboarding, scan and offline game with controlled network capture; repeat online.
- Expected: No ads/analytics/account traffic; any necessary user-initiated traffic documented.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B12-007: Signing continuity

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Compare signer certificate and version code to approved prior release; rehearse upgrade in disposable fixture.
- Expected: Expected signer and increasing version; no uninstall; no secrets committed.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B12-008: Permission audit

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Inspect merged manifest and runtime prompts.
- Expected: Only justified permissions; SAF scoped; no unexpected broad storage/network access.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
