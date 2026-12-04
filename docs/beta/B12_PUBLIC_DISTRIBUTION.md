# B12: Free, ad-free distribution readiness

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Free, ad-free distribution readiness. Depends on B09, B11, B14 and B15.

## Current problems
Public distribution needs verified licensing, store policy and signing; personal APK tests do not establish store eligibility.

## Proposed design and module boundaries
No ads, subscriptions, tracking or in-app purchases. Google Play and GitHub releases first; F-Droid investigate; iOS separate feasibility review. Audit GPL-covered engine, dependencies, artwork, Freedoom and redistribution rights; provide corresponding source/build instructions and notices for released binaries. Verify current store requirements before submission.

## Public interfaces (proposed)
Release manifest, SBOM/licence inventory, reproducible source archive, signing process, privacy disclosure.

## Migration strategy
Keep app identity/signing consistent with upgrade plans; no published credentials or copyrighted WADs.

## Implementation phases
Audit; prepare source/notice package; verify store policies and target SDK/testing requirements; closed testing when ready.

## Regression risks
GPL/store incompatibility, unlicensed assets, signing loss, privacy misstatements, store rejection.

## Testing requirements
Licence review, APK/source mapping, clean install/upgrade, offline operation, privacy/network audit.

## Acceptance criteria
Free ad-free release meets verified licence/store requirements; no claims of approval until actual review.

## Mandatory evidence
See [test cases](test-cases/TC12_PUBLIC_DISTRIBUTION.md) and [independent review](reviews/REV12_PUBLIC_DISTRIBUTION.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

Free/ad-free with no ads, tracking or account requirement. Public release only after B14/B15; verify current store rules at release. Source/notice package and signing continuity mandatory. Use disposable emulator/profile for fresh install, not real Redmi reset.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
