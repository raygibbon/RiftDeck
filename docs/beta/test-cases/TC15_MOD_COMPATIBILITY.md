# B15: UZDoom and mod compatibility test specification

Proposed; not executed. Scope: Pin supported UZDoom revision; separate engine, Android and content issues; no commercial mod bundling.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B15-001: Base games

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Launch lawful user-supplied Doom/Doom II and Freedoom.
- Expected: Correct base identity and actual map gameplay.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B15-002: SIGIL and Doom64 CE

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Launch correct base and ordered dependencies from user content.
- Expected: Correct title/map and no unintended fallback.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B15-003: Brutal Doom and Project Brutality

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Launch each with compatible base and pinned versions; controlled horde workload.
- Expected: Weapons/audio/gameplay verified; frame data recorded.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B15-004: Blade of Agony

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Compare lawful compatible standalone IPK3 on desktop same engine revision and Redmi.
- Expected: Correct IWAD launch; errors classified as upstream/content/Android; no blanket support claim.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B15-005: Unsupported

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Load invalid or incompatible package and missing dependency.
- Expected: Actionable errors; no silent fallback, corrupted config or data loss.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B15-006: Free variant

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Repeat representative compatible mods with non-free assets disabled.
- Expected: Document explicit external resource dependencies; no automatic restricted bundling.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B15-007: Mod save/load

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Use pinned supported mod and exact base/order, save, restart and reload.
- Expected: Correct map and mod state restored; no cross-pack overwrite.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B15-008: Engine mismatch

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Run fixture requiring unsupported engine API/version and compare pinned desktop revision.
- Expected: Clear diagnostic and documented failure classification; no silent default launch.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B15-009: External resources

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Run pinned mod requiring optional external pack with pack absent, then user supplies lawful compatible file.
- Expected: Missing dependency identified where detectable; explicit ordered import resolves or documented unsupported result; no automatic restricted bundling.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
