# B08: Phone-first launcher redesign

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Phone-first launcher redesign. Depends on B07.

## Current problems
Inventory and library expose too many management actions simultaneously.

## Proposed design and module boundaries
Three top-level destinations: Library, Inventory, Settings. Library displays playable games and packs; tap opens compact detail overlay with Play. Inventory is one searchable list with All/Games/Mods/Unclassified and overflow for directories, restore and repair. Long press enters bulk selection. Item tap opens modal classification/location/actions. Settings groups controls, profiles, graphics and storage. Keep branding and landscape behavior unless validated otherwise.

## Public interfaces (proposed)
LibraryScreen/InventoryScreen/SettingsScreen view models; contextual commands and navigation state; artwork provider.

## Migration strategy
Reuse existing packs, artwork and profile data; no new data schema for appearance alone.

## Implementation phases
Prototype small phone layouts; test navigation; integrate one screen at a time; compare Alpha workflows.

## Regression risks
Hidden essential actions, too many nested dialogs, accidental deletion, poor controller navigation.

## Testing requirements
Task-based tests: scan, classify, play, create pack, delete/restore, configure controls; phone and Redmi landscape captures.

## Acceptance criteria
Play reachable quickly; management controls appear only when needed; no overlapping panels; inventory operations consistent.

## Mandatory evidence
See [test cases](test-cases/TC08_LAUNCHER_REDESIGN.md) and [independent review](reviews/REV08_LAUNCHER_REDESIGN.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Library / Inventory / Settings. Visible Play action for game and pack details, contextual inventory actions, actionable empty/error states. Keep landscape baseline and verify tasks at phone and tablet sizes.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
