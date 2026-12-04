# B18: Backup, export, import and recovery

Status: proposed design, not implemented or accepted.

## Purpose and dependencies
Depends on B03, B04, B06, B02. Complete before B12 public distribution and B13 final acceptance. See execution order in README; dependencies are minimum prerequisites, not authorization to implement.

## Design and boundaries
Provide local, user-initiated versioned backup of registry metadata, pack definitions, profiles, layouts, settings and optional saves. Export manifest contains stable IDs, hashes and schema; references to user content remain references, not bundled commercial WADs/mods. Do not export SAF permission tokens or assume grants portable. Restore validates before mutation, previews conflicts and missing content, reauthorises locations, uses atomic commit/rollback. No cloud sync or automatic destructive restore. Preserve existing data on import; explicit replace requires confirmation and compatible snapshot.

## Proposed interfaces
BackupManifest; BackupExporter; RestorePlanner.preview/apply; conflict policy; staged transaction. Save inclusion opt-in with size warning; no executable content or secret export.

## Implementation phases
Inspect current code and existing contracts; freeze fixtures and expected outcomes; implement smallest scoped change behind compatible interfaces; run focused tests; independent review and corrections; rerun regression and owner acceptance. Preserve source content, saves, profiles and pack IDs. Redmi Pad SE 8.7 only physical target, verify serial/model, install -r only; no uninstall/clear-data. Destructive fixtures host/emulator only.

## Risks and review focus
Inspect archive parsing, manifest integrity, schema migration, identity conflicts, filesystem path containment, save version handling and atomic transactions. Review actual restored record/hash equivalence and recovery under failure.

## Acceptance criteria
All applicable mandatory cases in [TC18_DATA_RECOVERY.md](test-cases/TC18_DATA_RECOVERY.md) pass on exact candidate and [REV18_DATA_RECOVERY.md](reviews/REV18_DATA_RECOVERY.md) is accepted after independent source/evidence review. No implementation completion or test pass implied by this document.
