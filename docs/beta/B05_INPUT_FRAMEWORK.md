# B05: Reusable input and controller framework

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Reusable input and controller framework. Depends on B01.

## Current problems
Touch and physical input, profile editing, menu ownership and engine bindings are intertwined; ghost input and incorrect axis assignment have occurred.

## Proposed design and module boundaries
Extract device-independent action model, context-specific bindings, analog axes/deadzones/sensitivity, touch layout and physical remapping. Engine adapters translate actions to engine commands. Release-to-arm and state reset across menu/game/pause/device lifecycle. Preserve existing defaults including swap strafe/aim.

## Public interfaces (proposed)
InputRouter.dispatch/setContext/reset; DeviceRegistry; BindingProfile; TouchLayout; ActionSink; controller connection events.

## Migration strategy
Keep existing profile keys and layout coordinates via adapter; preserve user mappings and overlay behavior.

## Implementation phases
Capture baseline input traces; extract router and profiles; extract layout editor; validate on device before replacing existing implementation.

## Regression risks
Stuck buttons, ghost touches, physical controller changes caused by touch configuration, menu/game overlay conflict.

## Testing requirements
Virtual device tests; simultaneous axes; swap mapping; controller disconnect; pause/menu transitions; touch editor and physical controller on Redmi.

## Acceptance criteria
Existing working mappings and performance preserved; reusable headless input module; menu and gameplay independently configurable.

## Mandatory evidence
See [test cases](test-cases/TC05_INPUT_FRAMEWORK.md) and [independent review](reviews/REV05_INPUT_FRAMEWORK.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Normalized action traces per gameplay/menu/pause/text/edit context. Preserve verified defaults, independent swap/invert, release-to-arm, native keyboard. Touch and physical remapping independent.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
