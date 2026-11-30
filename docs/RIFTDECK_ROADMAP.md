# Android-first roadmap

Every milestone requires scoped commits, commands, logs, test results, limitations and next steps in an implementation ledger. No milestone is complete solely because documentation exists.

| Milestone | Deliverable and exit gate |
| --- | --- |
| R0 | Record imported source provenance, pin verified UZDoom 5.0.3, preserve backup and licenses; establish isolated dependency/patch layout and reproduce baseline build. |
| R1 | Cross-compile ARM64 engine and dependencies with NDK; host tools separate; debug APK installs. Cart SDL2/external build work may proceed in parallel. |
| R2 | Launch Freedoom on Android; verify rendering, audio, native lifecycle, saves, back navigation and crash logs on real device. |
| R3 | Touch-first graphical library; import IWAD + PK3, create profile and launch with one tap; return safely to library. |
| R4 | Ordered multi-mod packs, portable manifests, artwork, independent saves/configs, import/export, validation and archive safety. |
| R5 | Customisable touch overlay and Bluetooth/USB gamepads, mod-specific actions, input and lifecycle regression tests. |
| R6 | Test representative compatible versions of Freedoom, Brutal Doom, Project Brutality, MyHouse.wad and Ashes 2063; record exact engine/mod versions, IWAD requirements, failures, performance and thermal evidence. No proprietary files committed. |
| R7 | Cart build integration if gates pass; reproducible free APK release, corresponding source, notices, CI, installation documentation and no tracking. |
| R8 | Optional Linux/Windows GUI and engine adapter support after Android release; not a prerequisite. |

First user-visible goal: import a WAD/PK3 and play it on Android without command-line interaction. First technical goal: a reproducible native ARM64 APK launching Freedoom. Target Pixel 7 for initial physical-device validation; additional devices later. Keep compatibility failures explicit; no promise that every GZDoom mod will work.
