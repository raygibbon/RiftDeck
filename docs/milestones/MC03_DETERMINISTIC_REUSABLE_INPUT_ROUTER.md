# MC03: Deterministic reusable input router

Status: OPEN.

## Scope

Deterministic reusable input router. Preserve original game presentation and existing layouts.

## Acceptance

Implement and verify the scoped behavior; record exact evidence and unresolved defects.

## Evidence

NOT RUN unless recorded below or in the implementation ledger.

## Current evidence

Menu controls use the existing per-finger ownership table; portable C supplies menu hit testing and directional mapping. Deterministic repeated claim/release and finger reuse are host tested. Full routing and source-neutral replay remain incomplete.
