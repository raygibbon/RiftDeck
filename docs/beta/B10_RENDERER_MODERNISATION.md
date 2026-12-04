# B10: Mobile renderer research and controlled experiments

Status: Proposed design, not implemented or accepted.

## Purpose and dependencies
Mobile renderer research and controlled experiments. Depends on B00, B09.

## Current problems
Unbound requests GLES 2.0 and uses GLSL 100 in its documented path. Actual negotiated engine context not yet verified. Private staging improved observed gameplay; rendering gains must be isolated from storage.

## Proposed design and module boundaries
Preserve existing GLES path. Instrument actual GL_VENDOR/RENDERER/VERSION/GLSL and extensions. Experiment with GLES 3.0, robust buffer access, binary shader cache, then optional translation/frame pacing; independent feature flags and rollback. No assumption GLES 3.2 or Vulkan is better. Expose compact graphics settings only for validated options.

## Public interfaces (proposed)
GraphicsCapabilities; RendererPreference (auto, validated GLES modes); renderer adapter; driver-keyed shader cache; benchmark report.

## Migration strategy
Existing profiles keep known-good mode; cache invalidation keyed by engine/shader/driver; fallback safe and explicit.

## Implementation phases
Baseline; isolated GLES 3.0; robust context; shader cache; optional experiments; integration after tests.

## Regression risks
Shader errors, visual corruption, GPU faults, device incompatibility, cache poisoning, regressions on low-end GPUs.

## Testing requirements
Same private content hashes, config, device and workload; cold/warm shader loading; frame time percentiles and screenshots; compare DF01/DF03 with controlled input; gameplay not just menu.

## Acceptance criteria
No regression versus baseline; report measured tradeoffs; only validated modes shipped. See research/.

## Mandatory evidence
See [test cases](test-cases/TC10_RENDERER_MODERNISATION.md) and [independent review](reviews/REV10_RENDERER_MODERNISATION.md). No acceptance until actual evidence is reviewed.

## Revision 2: clarified contract

GLES3, robust access, shader binary caching and frame pacing are isolated reversible experiments, not mandatory features. Pin private storage, engine, workload and settings. Preserve known-good GLES path if experiments fail; no mandatory Vulkan.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
