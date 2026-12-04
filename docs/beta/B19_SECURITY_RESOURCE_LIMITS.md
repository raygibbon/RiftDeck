# B19: Untrusted content security and resource limits

Status: proposed design, not implemented or accepted.

## Purpose and dependencies
Depends on B02, B03, B04, B09. Complete before B12 public distribution and B13 final acceptance. See execution order in README; dependencies are minimum prerequisites, not authorization to implement.

## Design and boundaries
Treat imported WAD/PK3/IPK3 and backup archives as untrusted. Define measured, configurable bounds for entry counts, uncompressed size, compression ratio, nesting, metadata, staging quota and processing time; use checked arithmetic and streaming reads. Reject traversal, absolute paths and unsafe links when extracting. Validate launch argv without shell interpretation; isolate diagnostics and restrict app permissions. Upstream engine parsers remain attack surface; audit version and use focused fuzzing/sanitizers where feasible, no claim of perfect sandbox. B19 core content checks established before public release; backup parser tests exercised after B18.

## Proposed interfaces
ResourceLimits; ContentValidator; safe path resolver; bounded reader; validation diagnostics. Do not reject legitimate large mods by arbitrary unmeasured cap; freeze limits against lawful stress fixtures.

## Implementation phases
Inspect current code and existing contracts; freeze fixtures and expected outcomes; implement smallest scoped change behind compatible interfaces; run focused tests; independent review and corrections; rerun regression and owner acceptance. Preserve source content, saves, profiles and pack IDs. Redmi Pad SE 8.7 only physical target, verify serial/model, install -r only; no uninstall/clear-data. Destructive fixtures host/emulator only.

## Risks and review focus
Inspect trust boundaries, integer overflow, path normalization, file descriptors, archive expansion, cancellation, JNI/native parsing and permission surface. Evaluate actual adversarial fixtures in disposable environments, not user data.

## Acceptance criteria
All applicable mandatory cases in [TC19_SECURITY_RESOURCE_LIMITS.md](test-cases/TC19_SECURITY_RESOURCE_LIMITS.md) pass on exact candidate and [REV19_SECURITY_RESOURCE_LIMITS.md](reviews/REV19_SECURITY_RESOURCE_LIMITS.md) is accepted after independent source/evidence review. No implementation completion or test pass implied by this document.
