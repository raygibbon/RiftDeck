# B01: Reusable framework architecture

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Reusable framework architecture. Depends on B00.

## Current problems
LauncherActivity exceeds 2,000 lines and combines UI, storage, selection and execution. Category-specific catalogue identity caused regressions.

## Proposed design and module boundaries
Extract behavior in place first. Modules: platform/storage, content, library/packs, launch, input, profiles, UI and artwork. Application is composition root; engine adapter owns UZDoom-specific behavior. Keep modules in repository until APIs stabilize; portable C11 for suitable new core logic, narrow JNI boundary; Java extraction first when safer.

## Public interfaces (proposed)
Versioned C interfaces with opaque handles, explicit ownership, status/error contracts and injectable adapters; Java interfaces for existing services. No Android/SDL/UZDoom dependencies in portable content core.

## Migration strategy
Use compatibility facades over existing implementations; migrate callers in small commits. No simultaneous language rewrite and behavior change.

## Implementation phases
Inventory dependency graph; define contracts; extract modules behind facades; verify each; package reusable libraries only after a second consumer proves interfaces.

## Regression risks
Circular dependencies, over-abstraction, JNI lifetime errors, duplicated state.

## Testing requirements
Dependency checks, headless unit/contract tests, integration tests, unchanged Alpha gameplay.

## Acceptance criteria
Each module independently testable; app only composes services; no engine-specific logic in generic core.

## Mandatory evidence
See [test cases](test-cases/TC01_FRAMEWORK_ARCHITECTURE.md) and [independent review](reviews/REV01_FRAMEWORK_ARCHITECTURE.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

C11 for suitable new portable core, existing UZDoom C++ unchanged. Extract behavior behind adapters, Java first where safer. Document ownership, thread affinity, dependency edges and failure semantics.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
