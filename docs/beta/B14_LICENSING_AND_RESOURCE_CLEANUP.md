# B14: Licence and resource cleanup

Status: proposed, not implemented or accepted.

## Scope
Use existing BUILD_NONFREE=OFF path; retain required notices; audit remaining resources and soundfont.

Dependencies: B00, B09. Complete before B12/B13. Preserve existing source, engine capabilities and user data; no mandatory engine upgrade or special-case mod fork. Implement only after assigned scope. See [test cases](test-cases/TC14_LICENSING_AND_RESOURCE_CLEANUP.md) and [independent review](reviews/REV14_LICENSING_AND_RESOURCE_CLEANUP.md).

## Revision 2: clarified contract

Public candidate must set non-free OFF. Audit remaining PK3s, soundfont, native libraries, art and notices; verify nested archive contents using source manifests and hashes. Free flag alone is not legal clearance. Never remove required notices.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
