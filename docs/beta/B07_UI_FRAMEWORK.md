# B07: Reusable mobile UI components

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Reusable mobile UI components. Depends on B01, B03, B04, B05, B06.

## Current problems
Launcher activity owns navigation, dialogs and list rendering; many persistent controls compete for small phone screens.

## Proposed design and module boundaries
Reusable presentation components for navigation, searchable lists, artwork cards, selection state, modal overlays, progress, empty/error states and settings. Keep domain logic in services; Android widgets initially, portable view models where useful. No mandatory cross-platform renderer rewrite.

## Public interfaces (proposed)
Screen model, observable state, commands, theme tokens, modal host and list/card component contracts.

## Migration strategy
Extract existing UI without changing behavior; then adopt shared components incrementally.

## Implementation phases
Define theme/layout primitives; extract components; test phone/tablet; integrate screens.

## Regression risks
Overdraw, inaccessible controls, focus loss, duplicate state, stale callbacks.

## Testing requirements
Small-screen layout, landscape, keyboard, touch and physical focus, lifecycle, accessibility labels, large inventories.

## Acceptance criteria
Components reused across screens; no direct database queries in view code; no clipped actions or permanent management clutter.

## Mandatory evidence
See [test cases](test-cases/TC07_UI_FRAMEWORK.md) and [independent review](reviews/REV07_UI_FRAMEWORK.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Shared components have explicit loading, empty, error, selection and focus states. Domain commands use services, not direct database queries. Validate phone-sized landscape via emulator/host and Redmi as the only physical device. Accessible labels and normalized layout, not hardcoded coordinates.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
