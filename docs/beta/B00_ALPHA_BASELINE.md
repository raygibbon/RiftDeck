# B00: Alpha baseline and freeze

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Alpha baseline and freeze. Depends on None.

## Current problems
Recent catalogue changes broke library visibility on the Redmi; source review does not establish a working APK.

## Proposed design and module boundaries
Record current commit separately from last verified working Alpha. Capture build flags, APK checksum, dependency revisions, data schema, controller profiles, launch arguments and representative performance traces. Tag only a verified baseline.

## Public interfaces (proposed)
Baseline manifest and reproducible test fixture; no production API changes.

## Migration strategy
Back up private app data securely; retain last known good APK and source revision. No destructive reset.

## Implementation phases
Identify last working build; reproduce; record failures separately; freeze and tag after acceptance.

## Regression risks
Mistaking a pushed commit for a working release; changing config or cached content between runs.

## Testing requirements
Build via Cart, launch Doom/Doom II and existing packs, test inventory and controller transitions; compare private-storage workload.

## Acceptance criteria
Verified gameplay and recorded rollback procedure; known failures explicitly documented.

## Mandatory evidence
See [test cases](test-cases/TC00_ALPHA_BASELINE.md) and [independent review](reviews/REV00_ALPHA_BASELINE.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Freeze last verified working Alpha separately from current source. If no usable baseline exists, repair the minimal blocker before extraction. No destructive downgrade.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
