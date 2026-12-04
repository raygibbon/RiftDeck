# B20: Reusable framework portability

Status: proposed design, not implemented or accepted.

## Purpose and dependencies
Depends on B01, B02, B03, B04, B05, B06, B07, B09. Complete before B12 public distribution and B13 final acceptance. See execution order in README; dependencies are minimum prerequisites, not authorization to implement.

## Design and boundaries
Prove portable services with a small independent host consumer and fake platform/engine adapters in Unbound repository. Generic scanning/registry, storage contracts, pack model, input and profiles remain independent of UZDoom and Android; Android UI widgets are platform-specific while view-model contracts may be shared. WAD semantics, UZDoom argv, renderer and native engine lifecycle remain engine adapter responsibilities. C11 for suitable new portable code; Java remains appropriate for Android. No modification to Ironclaw3D/Wolf3D Revive, no external library extraction or ABI guarantee before real reuse. Do not mandate rewriting existing Java or UZDoom C++.

## Proposed interfaces
Public headers/interfaces, host example consumer, adapter capability contracts, dependency graph. Keep interfaces narrow, explicit ownership, status and cancellation.

## Implementation phases
Inspect current code and existing contracts; freeze fixtures and expected outcomes; implement smallest scoped change behind compatible interfaces; run focused tests; independent review and corrections; rerun regression and owner acceptance. Preserve source content, saves, profiles and pack IDs. Redmi Pad SE 8.7 only physical target, verify serial/model, install -r only; no uninstall/clear-data. Destructive fixtures host/emulator only.

## Risks and review focus
Inspect dependencies and actual independent link/run, error semantics, cross-platform path assumptions, generic-vs-engine boundaries. Verify no repository changes outside Unbound and no duplicate domain implementation.

## Acceptance criteria
All applicable mandatory cases in [TC20_FRAMEWORK_PORTABILITY.md](test-cases/TC20_FRAMEWORK_PORTABILITY.md) pass on exact candidate and [REV20_FRAMEWORK_PORTABILITY.md](reviews/REV20_FRAMEWORK_PORTABILITY.md) is accepted after independent source/evidence review. No implementation completion or test pass implied by this document.
