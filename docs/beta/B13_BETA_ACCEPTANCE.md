# B13: Beta 1 acceptance and freeze

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Beta 1 acceptance and freeze. Depends on B00–B12 and B14–B20. B13 is the final gate.

## Current problems
Alpha functionality is promising but inventory and launch regressions prevent assuming readiness.

## Proposed design and module boundaries
Feature freeze with evidence-based gates. No major refactor bundled with unrelated renderer changes. Each milestone leaves a buildable app; release blockers tracked explicitly.

## Public interfaces (proposed)
Acceptance matrix: requirement, commit, test, result, evidence, owner; release checklist.

## Migration strategy
Back up data; test upgrade without reset; keep verified Alpha rollback artifacts and migration notes.

## Implementation phases
Verify module contracts, migration, gameplay, UI, performance, licensing and build; tag Beta only after gates.

## Regression risks
False completion, unverified physical tests, scope creep, loss of saves/settings.

## Testing requirements
Redmi only: existing populated inventory, scan/classify/reclassify/exclude/restore/rescan, Doom/Doom II/SIGIL/Doom64 CE/Brutal Doom as available, controls, restart, offline Freedoom, performance baseline.

## Acceptance criteria
All mandatory gates pass or release remains blocked; limitations documented; no ads; source/notice package ready.

## Mandatory evidence
See [test cases](test-cases/TC13_BETA_ACCEPTANCE.md) and [independent review](reviews/REV13_BETA_ACCEPTANCE.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Final gate after all required milestones including B14–B20. Pin exact candidate, fixture matrix and scope. Mandatory tests cannot be waived merely because an advanced mod is unsupported. Optional renderer experiments can be rejected with baseline retained. Release only after independent review and all mandatory cases pass.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.

## Revision 3: final release gates

Require accepted diagnostics, upstream update rehearsal, backup/restore, resource security and framework portability (B16–B20). Confirm feature freeze and no deferred feature expansion. Reject unresolved mandatory security/data/licence blockers. Revalidate exact changed candidate after any fix. See TC-B13-009/010 and REV13.
