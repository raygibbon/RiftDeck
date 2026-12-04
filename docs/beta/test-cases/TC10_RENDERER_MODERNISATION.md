# B10: Renderer experiments test specification

Proposed; not executed. Scope: Measure actual GLES context; isolate GLES3, cache and frame pacing changes.

Freeze fixture, exact candidate commit, commands, expected configuration and numerical tolerances before implementation. Reuse existing tests where possible; synthetic results cannot substitute for actual Android gameplay. Only authorised Redmi Pad SE 8.7 may receive a physical deployment; verify serial/model, no uninstall or clear-data.

## TC-B10-001: Capabilities

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Log app GL vendor/renderer/version/GLSL and extensions.
- Expected: Actual negotiated context recorded, not inferred from compositor.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B10-002: Fallback

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Force unsupported context or shader failure.
- Expected: Known-good mode or explicit safe error.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B10-003: Cache

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Compare cold/warm shader cache and change driver/shader key.
- Expected: Correct invalidation; no visual corruption.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B10-004: Parity

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Capture identical private-staged scene across renderer modes.
- Expected: No material visual/gameplay regression.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## TC-B10-005: Performance

- Preconditions: pinned candidate, relevant validated fixture and known initial state; capture baseline/config and any required lawful user-provided content.
- Procedure: Repeat controlled DF01/DF03 runs with same config and input.
- Expected: Compare p50/p95/p99 and memory; only adopt justified improvements.
- Evidence: exact command, exit code, observed state/logs or screenshot as applicable, fixture revision and pass/fail/blocked determination.
- Result: not run.

## Revision 2 additional cases

### TC-B10-006: Corrupt cache

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Truncate or alter shader cache entry in disposable fixture, restart.
- Expected: Invalid entry rejected and rebuilt; bounded storage; no crash or visual corruption.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B10-007: Context loss

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Background/resume or simulate context recreation during gameplay.
- Expected: Resources recreated or safe fallback; no stale GL handles, stuck input or crash.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.

### TC-B10-008: Thermal soak

- Preconditions: pinned candidate, lawful/disposable fixture, recorded initial state; freeze exact command and tolerances before execution.
- Procedure: Run approved fixed workload at least 30 minutes and log frame times, thermal state and memory.
- Expected: No crash/unbounded growth; compare with approved sustained budget; report throttling separately.
- Evidence: candidate/fixture hashes, exact command, exit status, observed state and raw logs; independent result.
- Result: not run.
