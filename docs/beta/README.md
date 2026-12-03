# Unbound: Alpha to Beta

Documentation only. No implementation authorised by this directory alone. Design baseline: `7f0b6f14fac242af73fde872923ddec1b5bf9c4a` on feature/android-platform, inspected 4 December 2026. This is not a verified working Alpha release. Freeze a known-good build separately.

## Principles

- Extract working behavior before redesign; incremental buildable checkpoints, no all-or-nothing rewrite.
- Thin Unbound application, independent reusable modules; portable C17 where appropriate, Java/Android adapters where necessary. Keep modules in this repository until interfaces stabilize and another consumer validates them.
- Content identity independent of classification, display and storage location. One authoritative library projection; pack resolution independent of visibility.
- Phone-first Library / Inventory / Settings; contextual overlays, minimal permanent actions.
- Preserve UZDoom behavior, existing performance, controller profiles, packs, saves, verified private staging and Cart integration unless a dedicated milestone proves a change.
- Only Redmi Pad SE 8.7 is authorised for physical Android validation; verify identity; no uninstall or data clear. Desktop/headless testing is encouraged.
- Free and ad-free; Freedoom starter content subject to licence audit.

## Roadmap

- [B00: Alpha baseline and freeze](B00_ALPHA_BASELINE.md)
- [B01: Reusable framework architecture](B01_FRAMEWORK_ARCHITECTURE.md)
- [B02: Platform and storage services](B02_PLATFORM_ABSTRACTION.md)
- [B03: Independent inventory and content registry](B03_CONTENT_FRAMEWORK.md)
- [B04: Library, packs and launch resolution](B04_LIBRARY_AND_PACKS.md)
- [B05: Reusable input and controller framework](B05_INPUT_FRAMEWORK.md)
- [B06: Profiles and settings](B06_PROFILE_FRAMEWORK.md)
- [B07: Reusable mobile UI components](B07_UI_FRAMEWORK.md)
- [B08: Phone-first launcher redesign](B08_LAUNCHER_REDESIGN.md)
- [B09: Build and regression reliability](B09_BUILD_AND_TESTING.md)
- [B10: Mobile renderer research and controlled experiments](B10_RENDERER_MODERNISATION.md)
- [B11: Freedoom bundled starter content](B11_FREEDOOM_INTEGRATION.md)
- [B12: Free, ad-free distribution readiness](B12_PUBLIC_DISTRIBUTION.md)
- [B13: Beta 1 acceptance and freeze](B13_BETA_ACCEPTANCE.md)

## Research

- [Sandstranger renderer](research/SANDSTRANGER_RENDERER.md)
- [Emile renderer](research/EMILE_RENDERER.md)
- [Android GPU compatibility](research/ANDROID_GPU_COMPATIBILITY.md)

## Integration policy

Keep planning changes confined to docs/beta. Do not modify Alpha sources, existing milestones, workflows or build configuration in documentation commits. Implementation begins only in a dedicated branch after baseline and scope are agreed. Each milestone records actual test evidence, not assumptions.
