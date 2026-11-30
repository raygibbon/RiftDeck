# RiftDeck architecture

Status: approved direction; implementation and upstream provenance not yet verified.

## Product
RiftDeck is an independent, free, offline-first Android graphical mod library powered initially by UZDoom 5.0.3. Android ARM64 is the first and required delivery target; Linux and Windows are optional later targets. No accounts, ads, payments, telemetry or proprietary game data bundled. Keep original engine and third-party notices and comply with GPL corresponding-source requirements.

## Boundaries
RiftDeck owns the GUI, pack library, launch orchestration, storage, touch overlay and Android lifecycle integration. UZDoom owns rendering, gameplay, scripting and existing WAD/PK3 compatibility. Keep engine identifiers and in-game/mod-defined UI intact. Prefer SDL2 for initial shared native UI and engine compatibility; Android system file picker via platform bridge. Avoid an SDL3 migration or renderer rewrite.

Target layout:
- src/ — RiftDeck launcher and pack management
- engine/uzdoom/ — pinned upstream Git submodule at verified 5.0.3 commit
- patches/android/ — minimal, ordered, reviewable upstream patches
- android/ — application shell, lifecycle and storage bridge
- assets/ — original launcher artwork
- tests/ — unit, integration and device validation
- docs/ — architecture, roadmap and evidence

The current repository already contains an imported engine tree. Do not delete, rewrite history, or move it until provenance is recorded, a backup/ref is retained, and equivalent pinned source builds successfully. Use a dedicated migration branch and compare the imported tree against upstream. Preserve local changes and upstream licensing. Apply patches in a disposable build worktree rather than dirtying the submodule.

## Launch boundary
Use a typed launch specification: engine version, IWAD path, ordered mod paths, config path, save directory, explicit extra arguments. Translate to native argv (not shell strings); use existing -iwad and -file mechanisms and verify config/save options against pinned source. Desktop process launch is optional; Android needs a tested native entry point and lifecycle ownership. Do not assume repeated in-process engine initialization is safe: verify shutdown/restart, otherwise use a separate Android game activity/process. Keep engine menus and mod-defined controls.

## GUI and packs
Touch-first library with cover tiles, import, edit, duplicate, remove, launch, settings and diagnostics. Import via Storage Access Framework; copy selected content into app-managed storage where native paths are required. Support WAD/PK3 first; PK7 and outer ZIP bundles only after validation. Distinguish engine-readable archives from bundles. Never rewrite mods. Explicit base game selection and ordered mod list; no guessing compatibility. Per-pack saves/settings, cover art and optional mod-specific bindings. Offline export/import of portable versioned TOML profiles; optional payload export only with user permission and redistribution rights. Store relative managed paths/IDs, not device-specific absolute paths in portable manifests. Reject traversal, symlink escapes, oversized/decompression-bomb archives and unexpected executables; stage imports atomically, check free space, handle duplicate names, preserve existing saves. No automatic code execution outside the engine.

## Android controls
Landscape gameplay initially; launcher adapts to screen and safe areas. Translucent movable joystick, right-side swipe look, fire/use/jump/crouch/weapon actions, sensitivity and opacity settings; custom actions for mods. Bluetooth/USB controller mapping; hide touch overlay on active controller with manual override and restore on disconnect. Pause/resume, focus loss, surface recreation, audio interruption, back navigation and safe shutdown must be tested. Keep UI and engine ownership explicit.

## Cart
See RIFTDECK_CART.md. Cart is the intended top-level build interface if practical; upstream CMake remains the engine build implementation until equivalent functionality is demonstrated.
