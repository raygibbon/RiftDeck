# B17: Upstream UZDoom update management

Status: proposed design, not implemented or accepted.

## Purpose and dependencies
Depends on B00, B01, B09. Complete before B12 public distribution and B13 final acceptance. See execution order in README; dependencies are minimum prerequisites, not authorization to implement.

## Design and boundaries
Maintain one supported upstream revision at a time with pinned source/dependency hashes and minimal ordered Android patches. Separate upstream vendor tree, patch/staging machinery, engine adapter and generic framework. Update in isolated integration branch; build baseline and candidate with identical settings and audit licence delta. Track patch purpose, upstream status, applicability and retirement. No automatic version upgrade, no source overwrite or feature-branch merge without owner approval. Test before selecting candidate; retain verified compatible rollback artifacts and source, never assume save downgrade compatibility.

## Proposed interfaces
EngineRevisionManifest; patch series inventory; adapter contract version; update evidence report. Existing Cart/staging commands remain entry point; no vendor migration solely for this milestone.

## Implementation phases
Inspect current code and existing contracts; freeze fixtures and expected outcomes; implement smallest scoped change behind compatible interfaces; run focused tests; independent review and corrections; rerun regression and owner acceptance. Preserve source content, saves, profiles and pack IDs. Redmi Pad SE 8.7 only physical target, verify serial/model, install -r only; no uninstall/clear-data. Destructive fixtures host/emulator only.

## Risks and review focus
Inspect patch order, pinning, source staging and actual binary revision. Review every changed upstream-facing adapter, resource/licence delta and save compatibility. A rehearsal on the current revision or disposable candidate proves workflow, not support for an untested release.

## Acceptance criteria
All applicable mandatory cases in [TC17_ENGINE_UPDATE_MANAGEMENT.md](test-cases/TC17_ENGINE_UPDATE_MANAGEMENT.md) pass on exact candidate and [REV17_ENGINE_UPDATE_MANAGEMENT.md](reviews/REV17_ENGINE_UPDATE_MANAGEMENT.md) is accepted after independent source/evidence review. No implementation completion or test pass implied by this document.
