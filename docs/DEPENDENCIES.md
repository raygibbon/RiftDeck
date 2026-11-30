# Android dependency sources

The following pinned sources are fetched by `tools/riftdeck/build-android-deps.sh` and verified by SHA-256 before extraction. They are build inputs, not redistributed binaries. The host generators are built from the preserved imported UZDoom tree; target libraries use NDK 27.0.12077973 and ARM64 API 24.

| Component | Source revision | Archive SHA-256 | Licence / notes |
| --- | --- | --- | --- |
| SDL2 2.32.10 | libsdl-org/SDL `5d249570393f7a37e037abf22cd6012a4cc56a71` | `10f1194f8d2e4a73ca1c7c553b3189d0b68ab9ef3544e8d2a268e4429456b373` | zlib; shared Android library |
| libvpx 1.15.2 | webmproject/libvpx `d168454ecd099805c675d4a98c66f4891373302a` | `5f6519823db1cc67fba023dc5dcf33abcd3fbab65d7e3c6f1d8ff00917a8c1c6` | BSD-style; see upstream LICENSE and PATENTS; static |
| FluidSynth-lite | emileb/AudioLibs_OpenTouch `fd02a14049b7c34b62e94b449e0c1adcc839e459` | `7b5057fc0904de19bc86ad30a57261224c6ee9430fbd88d7a1bbb3b0c65751b2` | LGPL-2.0-or-later as stated in its source; static, distribution obligations still require review |
| OpenAL Soft 1.23.1 | kcat/openal-soft `d3875f333fb6abe2f39d82caca329414871ae53b` | `395f7f3906455594e8d15df7f017d85d7f521d261c52a7756d85d6867182be51` | LGPL-2.0-or-later; shared; Android build detected OpenSL |

ZMusic's pinned source has no switch to omit its bundled FluidSynth; it also builds ADLMIDI, OPN, OPL, TiMidity and WildMIDI. The staged Android patch selects FluidSynth-lite without deleting those backends. Its library exports all 26 FluidSynth functions directly called by the adapter. Symbol presence does not prove behavioural equivalence: the patch uses the lite headers and accounts for the older settings API's success/failure return convention. Playback, soundfont handling, MIDI controls, and licence compliance for a shipped binary remain to be validated. Clang 18 reports a signed one-bit field conversion and an unused variable in this dependency; the build script leaves the warnings visible while allowing the upstream code to build. Review or correct these before release.

The project has not yet pinned or packaged additional optional audio codecs. Do not use host libraries in the Android build. No third-party game data or soundfont is supplied by these scripts.
