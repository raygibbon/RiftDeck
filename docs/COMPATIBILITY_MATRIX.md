# Compatibility matrix

Baseline from implementation ledger at 42eac47576aef45bf69141593860919210e34c7e, not independent device verification. All milestone acceptance cases remain NOT RUN until tested on reproducible R0 APK. Reported earlier observations are retained separately. Use legally acquired files; never commit them.

| Content | Base / launch | Earlier reported observation | New gate |
|---|---|---|---|
| Doom / Ultimate Doom | doom.wad | Ultimate Doom E1M1 movement/turn/fire | NOT RUN |
| Doom II | doom2.wad | User reports launch; music plays; individual effects require separate retest | NOT RUN |
| TNT | tnt.wad | Title/menu | NOT RUN |
| Plutonia | plutonia.wad | Title | NOT RUN |
| Freedoom Phase 1 | freedoom1.wad | Not validated | NOT RUN |
| Freedoom Phase 2 | freedoom2.wad | Earlier Freedoom graphics init failure; exact phase not established | NOT RUN |
| Doom rerelease base IWADs | Exact selected base | Not validated | NOT RUN |
| No Rest for the Living | Compatible Doom II + nerve.wad | Not validated | NOT RUN |
| Master Levels | Compatible Doom II + appropriate map files | Not validated | NOT RUN |
| Brutal Doom | Doom II + `brutal22test6.pk3` | User reports effects and music audible with APK `409e141c487a4e5cc45f743686162437e6d7eb3d6db900a13e6abf173e048743` on Redmi Pad SE 8.7 | Partial audible check; full gate NOT RUN |
| Project Brutality | Version-specific IWAD + mods | Not validated | NOT RUN |
| MyHouse.wad / PK3 | Version-specific Doom II | Not validated | NOT RUN |
| Ashes 2063 | Follow exact release requirements | Not validated | NOT RUN |
| Ordered multi-mod profile | Compatible base + ordered files | Not validated | NOT RUN |

For each run record date, milestone, commit, APK hash, engine version, device/OS, renderer, content version/hash and exact arguments (redact private paths), desktop comparison if relevant, import/identification/startup/gameplay/level completion/save/load/exit/relaunch results, touch/controller, audio and frame metrics as applicable, error phase/log excerpt, and PASS/FAIL/BLOCKED/NOT RUN. Title screens alone never qualify as gameplay PASS. Unavailable tests remain BLOCKED with reason; no universal compatibility claim.
