# Android reference-driven acceptance gates

Added 2026-11-30. All new gates are OPEN; prior evidence remains historical and must not be relabelled as device acceptance. This supplements, not replaces, the existing R0–R9 roadmap.

## Reference audit
- [EC7Wolf](https://github.com/jeddhor/EC7Wolf): inspect Android native build, APK, device, controls and import validation patterns; configurable touch overlay, lifecycle and scaling. Pin actual revision and paths before implementation.
- [ECWolf](https://github.com/ECWolfEngine/ECWolf): original game compatibility, presentation and mobile input behavior.
- [LZWolf](https://bitbucket.org/linuxwolf6/lzwolf/): optional enhanced gameplay research only; not a prerequisite for Android.
- [GZDoom Android 2026](https://github.com/manuelsiuro/GZDoom-Android-2026): primary mobile UZDoom integration reference; compare native dependency graph, ZMusic/OpenAL, GLES, launch arguments and touch dispatch against pinned UZDoom 5.0.3.
- Verify licences and provenance; independently implement patterns where licence compatibility is uncertain. No wholesale port or new engine dependency.

## Sequential acceptance
| Gate | Existing mapping | Required result |
|---|---|---|
| AR0 Native | R0/R8 | Clean reproducible Cart build; inspect ARM64 ELF dependency closure and APK native libraries; record pinned dependency revisions and APK hash. |
| AR1 APK and import | R1 | Install with data preserved; test fresh import in an isolated test context, cancellation, invalid content, duplicate names, relaunch and persistence. Use native IWAD identification; verify Doom, Doom II, TNT, Plutonia, Freedoom and supported rerelease data as available; preserve working TNT. |
| AR2 Presentation | R2/R5 | Capture actual device menus and gameplay, compare aspect, scaling, safe areas and overlay composition. Separate engine view and touch overlay; use existing SDL2/UZDoom path, not an SDL3 migration. |
| AR3 Controls | R2/R3 | Assert game-state changes from input, not just frame differences; move/aim/fire/use simultaneously, menu back, weapon cycle, configurable layout, focus cancellation, controller hotplug. Human verifies multi-touch and feel. |
| AR4 Gameplay/lifecycle | R1/R4/R5/R7 | Complete representative level, save/load/relaunch; background/foreground during play, audio recovery and no stuck inputs. Verify IWAD plus ordered PWAD/PK3 launch, mod actions, music and sound; compare failures against desktop UZDoom. |
| AR5 Release readiness | R6–R9 | Repeat prior gates, record frame times and sustained play on target Redmi device, test second device if available, verify packaging excludes proprietary data and release signing only with approval. |

## Device harness and review
Implement bounded Cart/ADB validation scripts incrementally using EC7Wolf as a behavioral reference. Emit separate native, APK, device, controls and import results; capture logcat, screenshots and debug-only state assertions (no sensitive paths or game data committed). Record baseline/commit, commands, exit codes, device/OS, content hashes, APK SHA-256, PASS/FAIL/BLOCKED/NOT RUN, and reviewer decision. Never infer gameplay from launch or screenshots alone; ADB single-pointer input cannot certify simultaneous physical touch. Never uninstall or clear owner data without permission. Keep existing milestone ordering and independent review gates; no automatic advancement past failing gates.
