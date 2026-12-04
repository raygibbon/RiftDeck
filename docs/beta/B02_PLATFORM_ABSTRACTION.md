# B02: Platform and storage services

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Platform and storage services. Depends on B01.

## Current problems
Android SAF and filesystem access are coupled to catalogue and launcher; provider reads were associated with stalls.

## Proposed design and module boundaries
Define read-only discovery and byte-stream adapters for SAF and native filesystem, permission lifecycle, cancellation and transactional storage. Keep verified private-copy staging separate from source inventory. Inject clock, file access and store for tests.

## Public interfaces (proposed)
StorageSource.enumerate/open/stat; PermissionStore; MetadataStore.begin/commit/rollback; StagingStore.prepare/verify/evict; explicit errors and cancellation.

## Migration strategy
Wrap current SAF and PrivateContent code; preserve cache paths and permissions; do not move user files.

## Implementation phases
Extract adapters; add fake provider; migrate scanner and resolver; verify cached launch behavior.

## Regression risks
Revoked permissions, partial copies, storage exhaustion, UI-thread I/O, accidental source deletion.

## Testing requirements
Fake provider failures, cancellation, restart, hash verification, low space, duplicate locations and Redmi launches.

## Acceptance criteria
No scanning copies; staging only on launch; verified local copies reused; original content untouched.

## Mandatory evidence
See [test cases](test-cases/TC02_PLATFORM_ABSTRACTION.md) and [independent review](reviews/REV02_PLATFORM_ABSTRACTION.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Read-only source discovery; deterministic alternate source fallback. Stage verified bytes atomically; protect active/pinned cache entries; bounded cancellation and safe eviction.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
