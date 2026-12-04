# B15: UZDoom and mod compatibility

Status: proposed, not implemented or accepted.

## Scope
Pin supported UZDoom revision; separate engine, Android and content issues; no commercial mod bundling.

Dependencies: B04, B09, B10, B14. Complete before B12/B13. Preserve existing source, engine capabilities and user data; no mandatory engine upgrade or special-case mod fork. Implement only after assigned scope. See [test cases](test-cases/TC15_MOD_COMPATIBILITY.md) and [independent review](reviews/REV15_MOD_COMPATIBILITY.md).

## Revision 2: clarified contract

Pin UZDoom revision and per-content manifest with versions, SHA256, base, ordered mods, settings, map and expected behavior. Mandatory: Freedoom both phases, Doom/Doom II/TNT/Plutonia and SIGIL with lawful fixtures (missing fixture blocks corresponding claim). Representative: Brutal Doom. Advanced: Project Brutality and Doom64 CE. Investigative: Blade of Agony. Stress only: Okuplok. Unsupported optional content is not a release blocker unless a claimed support regression.

Gate: original and new mandatory cases pass on exact candidate; independent review, correction, rerun and owner acceptance required. No implementation completion implied.
