# MC02: Root-cause repair and regression tests

Status: OPEN.

## Scope

Root-cause repair and regression tests. Preserve original game presentation and existing layouts.

## Acceptance

Implement and verify the scoped behavior; record exact evidence and unresolved defects.

## Evidence

NOT RUN unless recorded below or in the implementation ledger.

## Current evidence

Audit identified a cancellation hazard: releasing a captured direct menu touch at its old coordinates can activate an item. Cancellation now sends release outside menu items. Whether this caused the reported repeated navigation remains unproven.
