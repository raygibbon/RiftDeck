# Release resource policy

Proposed design; validate against actual implementation and existing milestone contracts.

Existing RIFTDECK_BUILD_NONFREE=OFF propagates BUILD_NONFREE=OFF, omits brightmaps.pk3 and game_widescreen_gfx.pk3 and excludes wadsrc_extra/nonfree from game_support.pk3. Core PK3, lights, soundfont and all dependencies still require audit. Keep required notices and corresponding source. Free does not automatically establish redistribution rights; do not bundle commercial WADs.

Acceptance requires the linked roadmap's applicable tests and independent review. No speculative rewrite or data-destructive migration.
