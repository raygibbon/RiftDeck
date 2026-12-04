# Framework boundaries

Proposed design contract, not implementation or acceptance.

Generic services: scanning, registry, storage/cache contracts, pack model, profiles, device-independent actions and UI view models. Platform adapters: Android SAF, lifecycle, widgets, SDL/input and filesystem implementations. Engine adapter: UZDoom-specific IWAD/PWAD validation, argv, native lifecycle, renderer and engine settings. C11 suitable portable components, Java where safer; upstream C++ unchanged. Prove independent host consumer before extracting a separate library. No changes to other repositories. See B01/B20.
