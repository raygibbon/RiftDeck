# B11: Freedoom bundled starter content

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Freedoom bundled starter content. Depends on B03, B04.

## Current problems
Commercial Doom assets cannot be assumed redistributable; a new install should be playable without a user-provided WAD.

## Proposed design and module boundaries
Bundle verified upstream Freedoom Phase 1 and Phase 2 if licence review passes; register as built-in content with stable IDs and appropriate tags. Keep commercial WAD import optional. Prefer upstream assets or separately licensed covers. Treat built-in content as discoverable/restoreable without overwriting user files.

## Public interfaces (proposed)
BundledContentProvider; manifest with upstream version, hashes and licence; registry registration; default profiles.

## Migration strategy
Install idempotently; preserve user content and overrides; update bundled assets by explicit version policy.

## Implementation phases
Verify upstream release/licence; integrate fixtures; generate notices; test fresh install and upgrade.

## Regression risks
Incorrect asset licence, APK size, duplicate installed content, overwrite of user files.

## Testing requirements
Offline first launch, both phases gameplay, checksum, upgrades, duplicate imported Freedoom, storage constraints.

## Acceptance criteria
Fresh install plays both campaigns without network/account; required notices included; no commercial WAD bundled.

## Mandatory evidence
See [test cases](test-cases/TC11_FREEDOOM_INTEGRATION.md) and [independent review](reviews/REV11_FREEDOOM_INTEGRATION.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Pin Freedoom Phase 1 and 2 with verified rights; built-ins have stable identities, restore, offline play. B14 approves bundled payload before distribution. Updates never silently change older pack references.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
