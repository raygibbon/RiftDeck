# Emile renderer research

Status: reference only; no new external benchmark or build.

[emileb/gzdoom uz_5.0_pre](https://github.com/emileb/gzdoom/tree/uz_5.0_pre), revision [6f0a067d23df7eb30f735deea5d2ba0fcfaef2c0](https://github.com/emileb/gzdoom/tree/6f0a067d23df7eb30f735deea5d2ba0fcfaef2c0), was identified in existing Unbound docs/milestones/ANDROID_RENDERER_OPTIMISATION.md as requesting GLES 3.1 on mobile with explicit GLES 2 choice. The context request alone is not evidence of renderer compatibility or speed. Public branch activity does not establish the state of Delta Touch's shipped engine.

Compare context creation, shader versions, feature guards, buffer allocation, fallback and Android build integration against the pinned Unbound baseline. See [upstream discussion](https://github.com/UZDoom/UZDoom/issues/1386). Verify exact source revisions and licence notices before adopting changes. Prefer Sandstranger's tested-source approach as a separate experimental reference, not an assumed performance winner.
