# Unbound: Alpha to Beta

Documentation only. No implementation authorised by this directory alone. Design baseline: `7f0b6f14fac242af73fde872923ddec1b5bf9c4a` on feature/android-platform, inspected 4 December 2026. This is not a verified working Alpha release. Freeze a known-good build separately.

## Principles

- Extract working behavior before redesign; incremental buildable checkpoints, no all-or-nothing rewrite.
- Thin Unbound application, independent reusable modules; portable C11 for suitable new reusable code where appropriate (no rewrite of upstream UZDoom), Java/Android adapters where necessary. Keep modules in this repository until interfaces stabilize and another consumer validates them.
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
- [B14: Licence and resource cleanup](B14_LICENSING_AND_RESOURCE_CLEANUP.md)
- [B15: Mod compatibility](B15_MOD_COMPATIBILITY.md)
- [B16: Diagnostics and support](B16_DIAGNOSTICS.md)
- [B17: Upstream UZDoom update management](B17_ENGINE_UPDATE_MANAGEMENT.md)
- [B18: Backup, export, import and recovery](B18_DATA_RECOVERY.md)
- [B19: Untrusted content security and resource limits](B19_SECURITY_RESOURCE_LIMITS.md)
- [B20: Reusable framework portability](B20_FRAMEWORK_PORTABILITY.md)
- [B13: Beta 1 acceptance and freeze](B13_BETA_ACCEPTANCE.md) (final gate after all required milestones B00–B12 and B14–B20)

## Research

- [Sandstranger renderer](research/SANDSTRANGER_RENDERER.md)
- [Emile renderer](research/EMILE_RENDERER.md)
- [Android GPU compatibility](research/ANDROID_GPU_COMPATIBILITY.md)

## Integration policy

Keep planning changes confined to docs/beta. Do not modify Alpha sources, existing milestones, workflows or build configuration in documentation commits. Implementation begins only in a dedicated branch after baseline and scope are agreed. Each milestone records actual test evidence, not assumptions.

## Test specifications and independent reviews

- B00: [Test cases](test-cases/TC00_ALPHA_BASELINE.md) · [Independent review](reviews/REV00_ALPHA_BASELINE.md)
- B01: [Test cases](test-cases/TC01_FRAMEWORK_ARCHITECTURE.md) · [Independent review](reviews/REV01_FRAMEWORK_ARCHITECTURE.md)
- B02: [Test cases](test-cases/TC02_PLATFORM_ABSTRACTION.md) · [Independent review](reviews/REV02_PLATFORM_ABSTRACTION.md)
- B03: [Test cases](test-cases/TC03_CONTENT_FRAMEWORK.md) · [Independent review](reviews/REV03_CONTENT_FRAMEWORK.md)
- B04: [Test cases](test-cases/TC04_LIBRARY_AND_PACKS.md) · [Independent review](reviews/REV04_LIBRARY_AND_PACKS.md)
- B05: [Test cases](test-cases/TC05_INPUT_FRAMEWORK.md) · [Independent review](reviews/REV05_INPUT_FRAMEWORK.md)
- B06: [Test cases](test-cases/TC06_PROFILE_FRAMEWORK.md) · [Independent review](reviews/REV06_PROFILE_FRAMEWORK.md)
- B07: [Test cases](test-cases/TC07_UI_FRAMEWORK.md) · [Independent review](reviews/REV07_UI_FRAMEWORK.md)
- B08: [Test cases](test-cases/TC08_LAUNCHER_REDESIGN.md) · [Independent review](reviews/REV08_LAUNCHER_REDESIGN.md)
- B09: [Test cases](test-cases/TC09_BUILD_AND_TESTING.md) · [Independent review](reviews/REV09_BUILD_AND_TESTING.md)
- B10: [Test cases](test-cases/TC10_RENDERER_MODERNISATION.md) · [Independent review](reviews/REV10_RENDERER_MODERNISATION.md)
- B11: [Test cases](test-cases/TC11_FREEDOOM_INTEGRATION.md) · [Independent review](reviews/REV11_FREEDOOM_INTEGRATION.md)
- B12: [Test cases](test-cases/TC12_PUBLIC_DISTRIBUTION.md) · [Independent review](reviews/REV12_PUBLIC_DISTRIBUTION.md)
- B13: [Test cases](test-cases/TC13_BETA_ACCEPTANCE.md) · [Independent review](reviews/REV13_BETA_ACCEPTANCE.md)
- B14: [Test cases](test-cases/TC14_LICENSING_AND_RESOURCE_CLEANUP.md) · [Independent review](reviews/REV14_LICENSING_AND_RESOURCE_CLEANUP.md)
- B15: [Test cases](test-cases/TC15_MOD_COMPATIBILITY.md) · [Independent review](reviews/REV15_MOD_COMPATIBILITY.md)

- B16: [Test cases](test-cases/TC16_DIAGNOSTICS.md) · [Independent review](reviews/REV16_DIAGNOSTICS.md)
- B17: [Test cases](test-cases/TC17_ENGINE_UPDATE_MANAGEMENT.md) · [Independent review](reviews/REV17_ENGINE_UPDATE_MANAGEMENT.md)
- B18: [Test cases](test-cases/TC18_DATA_RECOVERY.md) · [Independent review](reviews/REV18_DATA_RECOVERY.md)
- B19: [Test cases](test-cases/TC19_SECURITY_RESOURCE_LIMITS.md) · [Independent review](reviews/REV19_SECURITY_RESOURCE_LIMITS.md)
- B20: [Test cases](test-cases/TC20_FRAMEWORK_PORTABILITY.md) · [Independent review](reviews/REV20_FRAMEWORK_PORTABILITY.md)

[Acceptance policy](ACCEPTANCE_POLICY.md) · [Design contracts](design/README.md). All cases are proposed, not executed.

## Revision 3 execution order

B00 → B01 → B09 → B02 → B03 → B04 → B05 → B06 → B07 → B08 → B16 → B17 → B10 → B14 → B11 → B15 → B18 → B19 → B20 → B12 → B13. B09 regression infrastructure is established early and remains active. B13 final. All 21 milestones have test and independent review documents; 170 proposed cases total (31 new B16–B20 cases and 2 added final-gate cases). See [acceptance policy](ACCEPTANCE_POLICY.md) for mandatory evidence. All implementation and execution statuses remain pending.

## Beta scope freeze

After required features are accepted, only bug fixes, compatibility, security and measured performance corrections enter the Beta candidate. Defer multiple engine versions, marketplace, cloud sync, iOS, mandatory Vulkan, automatic mod downloads and extensive outdated-mod forks. See [scope freeze](design/BETA_FEATURE_FREEZE.md). No actual feature freeze or release tag until B13 acceptance.
