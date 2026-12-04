# B09: Build and regression reliability

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Build and regression reliability. Depends on B01.

## Current problems
Cart Android build and test-report locking have previously caused friction; synthetic tests did not catch real library regression.

## Proposed design and module boundaries
Retain Cart as build entry point; isolate module targets and dependency caches; reproducible version/engine snapshot; headless tests for core, fake providers, migration fixtures, Android instrumentation, explicit physical acceptance. Evidence per milestone; no claim of device pass from compile alone.

## Public interfaces (proposed)
Cart target contracts and structured test reports; module fixtures; APK provenance manifest.

## Migration strategy
Preserve existing commands and build paths; change build integration only after baseline measurement.

## Implementation phases
Map targets; add tests for modules; improve incremental invalidation and lock handling with safe ownership; verify APK.

## Regression risks
Stale artifacts, unsafe locks, cross-device deployment, false pass reports.

## Testing requirements
Clean/incremental builds, sanitizers for native core, migration tests, Android install -r and gameplay evidence.

## Acceptance criteria
Repeatable build/test process; only Redmi Pad SE 8.7 used for physical testing unless separately authorised; no uninstall/clear-data.

## Mandatory evidence
See [test cases](test-cases/TC09_BUILD_AND_TESTING.md) and [independent review](reviews/REV09_BUILD_AND_TESTING.md). No acceptance until actual evidence is reviewed.
