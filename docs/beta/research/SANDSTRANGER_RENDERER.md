# Sandstranger renderer research

Status: source inspection, no build or benchmark performed.

The archived launcher [Mobile RPG Pack](https://github.com/sandstranger/com.mobilerpgpack.phone) main tree inspected in this review pins its UZDoom submodule to [ef666873ad690a8734f63ec9908a12c45f88f7c6](https://github.com/sandstranger/UZDoom/tree/ef666873ad690a8734f63ec9908a12c45f88f7c6). The wrapper's exact main commit was not pinned in this inspection; pin it before implementation.

Verified source differences:
- [UZDoomGLESVersion.kt](https://github.com/sandstranger/com.mobilerpgpack.phone/blob/main/app/src/main/java/com/mobilerpgpack/phone/engine/engineinfo/uzdoom/UZDoomGLESVersion.kt): GLES 2 and 3; legacy 3.2 setting maps to 3.0. Default 3.0 in preference storage.
- [sdlglvideo.cpp](https://github.com/sandstranger/UZDoom/blob/ef666873ad690a8734f63ec9908a12c45f88f7c6/src/common/platform/posix/sdl/sdlglvideo.cpp): Android requests ES context; selectable 2.0/3.0, robust access comments and setup. Check actual extension/SDL requirements.
- [gles_shaderprogram.cpp](https://github.com/sandstranger/UZDoom/blob/ef666873ad690a8734f63ec9908a12c45f88f7c6/src/common/rendering/gles/gles_shaderprogram.cpp): program binary load/save, link-status validation, shader converter and fallback. Unbound inspected GLES shader program lacks those equivalent calls.
- Launcher initializes native lightweight shader, render API, SPIRV-Cross, frame pacing and shader cache settings; ANGLE binaries present in wrapper tree. Presence is not proof of benefit or compatibility.

Priority: context instrumentation, GLES 3.0, robust access, then cache. Translation and ANGLE only if evidence justifies complexity. Review GPL obligations and third-party SDL/ANGLE/SPIRV-Cross notices and provenance before importing code; no licence clearance claimed. Prefer minimal separately tested changes, not wholesale engine replacement.
