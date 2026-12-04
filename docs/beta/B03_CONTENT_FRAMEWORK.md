# B03: Independent inventory and content registry

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Independent inventory and content registry. Depends on B02.

## Current problems
Category-dependent historical IDs and inconsistent duplicate/filter queries have caused repeated regressions. Current v7 stores manual classification separately but legacy categories and aliases remain.

## Proposed design and module boundaries
Single logical registry keyed by stable ID and verified SHA-256; locations are separate records, multiple roots allowed. Supported extensions discover candidates only. New content defaults Unclassified. Manual Game/Mod/Unclassified classification is authoritative; exclusions are logical tombstones, independent of category. Retain all alternate locations and historical aliases. A changed file hash becomes new content, not a silent replacement. For multi-file games allow grouped manifests later.

## Public interfaces (proposed)
ContentRegistry.scan/list/get/classify/exclude/restore; resolveAlias; listLocations; transactional bulk operations; committed change event. One shared query model for inventory and bulk selection.

## Migration strategy
Backup existing SQLite; map old canonical IDs and fingerprints non-destructively; preserve user tags/exclusions and packs; explicitly flag conflicting historical tags; verify migration and rollback.

## Implementation phases
Create headless model and fake sources; test legacy fixture; implement adapter; shadow compare old/new queries; switch UI only after gates.

## Regression risks
Lost pack IDs, hidden duplicates, stale views, revoked grants, cancelled scans, inconsistent classification fallback.

## Testing requirements
Overlapping roots; identical bytes different filenames; conflicting tags; reclassification; bulk operations; exclusions across rescans; replacement bytes; unavailable alternate locations; migration with populated v7.

## Acceptance criteria
One inventory row per logical content; bulk/main queries agree; classification persists; no physical deletion; existing references resolve.

## Mandatory evidence
See [test cases](test-cases/TC03_CONTENT_FRAMEWORK.md) and [independent review](reviews/REV03_CONTENT_FRAMEWORK.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Stable global hash identity, independent locations, tags and tombstones. Conflicting historical tags preserve provenance and require manual resolution. Bulk operations atomic. Removing a scan root unregisters discovery, not source bytes or pack identity.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
