# B14: Licence and resource cleanup test specification

Proposed; not executed. Scope: Use existing BUILD_NONFREE=OFF path; retain required notices; audit remaining resources and soundfont.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B14-001: Build flag

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Build via RIFTDECK_BUILD_NONFREE=OFF and inspect CMake/staging.
- Expected: BUILD_NONFREE=OFF propagated; separate free build paths.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B14-002: Archive inspection

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: List APK and nested PK3 contents.
- Expected: No brightmaps.pk3, game_widescreen_gfx.pk3 or wadsrc_extra/nonfree payload; retain core/support/lights as audited.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B14-003: Provenance

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Audit source, soundfont, icons, fonts and libraries.
- Expected: Each shipped item has verified rights and obligations; unresolved items block distribution.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B14-004: Visual fallback

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Launch compatible games with optional packs absent.
- Expected: No missing mandatory resources; visual differences documented.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B14-005: Stale staging

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Build ON then OFF without manual cache deletion.
- Expected: No restricted assets leak into free APK; verifier rejects contaminated staging.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.
