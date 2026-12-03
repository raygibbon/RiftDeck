# Android GPU compatibility and benchmark protocol

Status: planned experiments. Existing Unbound renderer investigation is the evidence baseline, not a completed benchmark: [ANDROID_RENDERER_OPTIMISATION.md](../../milestones/ANDROID_RENDERER_OPTIMISATION.md).

Redmi Pad SE 8.7 system compositor reports Mali-G52 MC2 and GLES 3.2 (driver v1.r49p1-03bet0). That is not proof of Unbound's negotiated engine context. The Android context patch requests ES 2.0; documented GLSL 100. Vulkan attempt failed minimum device requirements. Earlier provider-backed stalls and improved private staging were observed; do not attribute storage gains to renderer changes.

Record engine GL strings, context request/result, extensions and function availability, driver, build SHA and flags, content hashes, config, resolution, thermal state, controlled input and capture completeness. Use verified private copies for every renderer comparison. Compare cold/warm startup, p50/p95/p99 frame times, stutters, visual correctness and GPU errors; repeat equivalent DF01/DF03 workloads. Separate GLES version, robust access, shader cache and pacing changes. Preserve GLES baseline and fallback; validate on Redmi only until other devices authorised. Do not claim performance improvement from source inspection or compositor capabilities.
