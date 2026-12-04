# B16: Diagnostics and support

Status: proposed design, not implemented or accepted.

## Purpose and dependencies
Depends on B04, B06, B08, B09. Complete before B12 public distribution and B13 final acceptance. See execution order in README; dependencies are minimum prerequisites, not authorization to implement.

## Design and boundaries
Centralise local launch and runtime diagnostics without telemetry. Settings diagnostics shows Unbound and actual UZDoom revision, negotiated GL vendor/renderer/version, selected base and ordered mods, sanitized argv, staging/cache use, last launch result and structured engine error. Correlate launch ID across Java/native logs. Bounded rotating logs, safe redaction, explicit user-initiated export only. Crash details best effort; never promise recovery of data lost in native fatal signals.

## Proposed interfaces
DiagnosticsSnapshot; LaunchTrace; DiagnosticEvent; RedactionPolicy; ReportExporter. Native signal handlers must not perform unsafe allocation/Java calls; preserve existing engine fatal reporting.

## Implementation phases
Inspect current code and existing contracts; freeze fixtures and expected outcomes; implement smallest scoped change behind compatible interfaces; run focused tests; independent review and corrections; rerun regression and owner acceptance. Preserve source content, saves, profiles and pack IDs. Redmi Pad SE 8.7 only physical target, verify serial/model, install -r only; no uninstall/clear-data. Destructive fixtures host/emulator only.

## Risks and review focus
Verify source of every displayed version, native/Java correlation, bounded logs, path/token redaction, no network upload and error paths. Review privacy threat model and test exported bytes, not merely UI.

## Acceptance criteria
All applicable mandatory cases in [TC16_DIAGNOSTICS.md](test-cases/TC16_DIAGNOSTICS.md) pass on exact candidate and [REV16_DIAGNOSTICS.md](reviews/REV16_DIAGNOSTICS.md) is accepted after independent source/evidence review. No implementation completion or test pass implied by this document.
