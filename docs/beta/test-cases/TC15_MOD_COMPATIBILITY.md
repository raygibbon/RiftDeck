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
