# B20: Reusable framework portability test specification

Proposed; not executed. Freeze fixture IDs/hashes, exact command, configuration, limits and tolerances before execution. Record candidate SHA, raw logs, exit codes and observed/expected result. Use synthetic/disposable fixtures for adversarial and destructive cases; lawful user content only. No physical device other than authorised Redmi Pad SE 8.7, no uninstall/clear-data.

## TC-B20-001: Independent consumer

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Compile/run minimal host app using registry, pack, profile and input services with fake engine/storage adapters.
- Expected: No UZDoom/Android dependency in portable core; actual operations work through public contracts.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B20-002: Second adapter

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Run contract suite with two fake providers and distinct engine adapter capabilities.
- Expected: Same generic semantics; engine-specific base validation remains adapter-owned.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B20-003: Portable build

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Build suitable C11 modules with supported host toolchains and strict flags.
- Expected: No new warnings or mandatory platform-specific extensions; unsupported platform documented.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B20-004: Input reuse

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Feed same action trace through fake engine sink and Unbound adapter.
- Expected: Generic actions equal; engine translation isolated; no duplicate routing.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B20-005: UI boundary

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Exercise view model with fake service and without Android widgets.
- Expected: State/commands deterministic; Android rendering remains separate; no direct DB access.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.

## TC-B20-006: Integration parity

- Preconditions: pinned candidate, relevant fixture and captured initial state; freeze configuration and numerical bounds before running.
- Procedure: Run existing Unbound regression suite after extraction and inspect diff.
- Expected: No regression in content, profiles, controls or launch; no external project modification.
- Evidence: candidate/fixture hashes, exact command, exit status, raw logs/state comparisons and independent pass/fail/blocked result.
- Result: not run.
