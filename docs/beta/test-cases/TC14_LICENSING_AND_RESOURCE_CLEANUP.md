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

## Revision 2 additional cases

### TC-B14-006: Installed upgrade cleanup

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: In disposable fixture install ON then upgrade OFF, launch and inspect private engine resources.
- Expected: No active stale restricted bundled resources; user-imported files untouched; no uninstall/clear-data.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B14-007: Nested provenance

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Map each shipped PK3 entry, soundfont, native library and art asset to source and licence; compare restricted paths/hashes.
- Expected: No unmatched or unapproved shipped item; unresolved rights block release.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B14-008: Release defaults

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Invoke normal public release target without manual environment override, inspect flags and APK.
- Expected: Non-free OFF enforced or release refuses; verifier rejects contamination; private ON remains explicit.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
