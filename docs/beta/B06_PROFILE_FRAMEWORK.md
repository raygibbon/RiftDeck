# B06: Profiles and settings

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Profiles and settings. Depends on B01.

## Current problems
Settings are spread across launcher preferences, engine config and per-game/pack state.

## Proposed design and module boundaries
Typed versioned profiles with global defaults, engine overrides and explicit per-game/pack overrides; stable IDs, validation, atomic saves, import/export and reset by scope. Preserve unknown settings where practical.

## Public interfaces (proposed)
ProfileStore.get/save/list; SettingsSchema; EffectiveSettings.resolve; profile change events.

## Migration strategy
Import existing preferences/config without overwriting saves; preserve default values and keys through compatibility mapping.

## Implementation phases
Inventory settings; define schema; extract persistence; migrate and compare effective values.

## Regression risks
Loss of settings, unintended override precedence, malformed config.

## Testing requirements
Round-trip, default/override precedence, invalid values, migration, restart, touch and graphics isolation.

## Acceptance criteria
Existing settings survive migration; effective settings deterministic; modules do not access unrelated preferences directly.

## Mandatory evidence
See [test cases](test-cases/TC06_PROFILE_FRAMEWORK.md) and [independent review](reviews/REV06_PROFILE_FRAMEWORK.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Precedence global then engine/game then explicit pack overrides; absent value inherits. Scope reset affects selected scope only. Missing/deleted profile requires explicit repair or documented safe fallback, not destructive replacement.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
