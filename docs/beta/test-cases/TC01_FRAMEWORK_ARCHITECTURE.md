# B01: Reusable framework test specification

Proposed; not executed. Scope: Extract existing behavior incrementally; C11 for new portable core where appropriate, Java adapters as needed; UZDoom C++ remains unchanged.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B01-001: Dependency isolation

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Compile headless core with fake adapters, no Android/UZDoom/SDL dependency.
- Expected: Independent target passes.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B01-002: Ownership

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Exercise creation/destruction and adapter failures under sanitizers.
- Expected: No leaks, invalid accesses or double free.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B01-003: Parity

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Compare existing/extracted services on populated fixture.
- Expected: Same identity, packs and launch plans.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B01-004: Adapters

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Run identical contract against fake and platform implementation.
- Expected: Same semantics; one authoritative state.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B01-005: Incremental

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Build each extraction checkpoint.
- Expected: No unrelated rewrite or broken intermediate build.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B01-006: Strict C11

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Compile new portable targets with strict C11 warnings.
- Expected: No required extensions or Android/SDL/UZDoom headers in portable content core; no new warnings.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B01-007: Dependency cycles

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Generate dependency graph and link independent core.
- Expected: No cycles or generic-core dependency on app/engine adapter.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B01-008: JNI lifetime

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: If introduced, repeatedly construct/destroy and cancel adapter calls including null/error paths.
- Expected: No stale refs or use after free; if no JNI change, reviewer records explicit not applicable with diff.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
