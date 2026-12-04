# B04: Library, packs and launch resolution

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Library, packs and launch resolution. Depends on B03.

## Current problems
Inventory entries were visible but games disappeared from library; launch resolution and presentation must not share category filters.

## Proposed design and module boundaries
Library is a projection of registry: available non-excluded Games and Mods, unclassified only in inventory. Packs are independent playable configurations with stable ID, base content ID, ordered mod IDs, profile, artwork and saves. Resolve packs regardless of visibility/classification; expose missing dependencies and explicit repair. Engine adapter validates base formats and assembles ordered argv without shell expansion.

## Public interfaces (proposed)
LibraryQuery.games/mods/packs; PackStore.create/update/delete/get; LaunchPlanner.plan(packId); ContentResolver.resolve(id); LaunchPlan with validated base, mods, config and save paths.

## Migration strategy
Map historical pack base and mod references including aliases; preserve names, ordering, save paths and profile bindings. Avoid implicit selection changes.

## Implementation phases
Extract selection and pack services; separate display from resolution; introduce events; compare legacy launch args; migrate UI.

## Regression risks
Missing historical IDs, stale selection, wrong mod order, excluded assets incorrectly invalidating existing pack.

## Testing requirements
Classify Doom and launch immediately; reclassify assigned mod; duplicate aliases; launch Doom II, SIGIL, Doom 64 CE and Brutal Doom; restart persistence.

## Acceptance criteria
Every valid classified game appears and launches; existing packs launch with exact load order; missing content reported clearly.

## Mandatory evidence
See [test cases](test-cases/TC04_LIBRARY_AND_PACKS.md) and [independent review](reviews/REV04_LIBRARY_AND_PACKS.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Library shows Games and packs, Mods managed in inventory/pack picker. Exclusions hide new selection, but existing packs retain refs; disclose excluded dependency and require confirmation before launching verified accessible bytes. Unavailable bytes block launch; no silent fallback.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
