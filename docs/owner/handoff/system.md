# Lane SYSTEM handoff (branch `claude/lane-system`)

Job: finish the Shinso System (Unique) and The System Lady (GOD Ultimate). Designs: `docs/research/shishou/design/`.

## Honest stage list (exists vs missing)

| # | Piece | State |
|---|---|---|
| 1 | Shinso System Unique (modes System, Potential Release + the sword's 9 modes), nodes/points/rank, Status/Skills/Evolution/Consolidation/Library/Announcements pages, cutscene, Lady body, Authority bar (stage 1 of the design) | EXISTS (6.7.0 to 6.25.0) |
| 2 | **Potential Release gated on full Shinso mastery; first mastered release evolves the Unique into the System Lady; mastery earned from ranks/meals/kills/presses** | **DONE in this lane, stage A** (setting `progress.requireShinsoMastery`, default true) |
| 3 | Authority COSTS for Potential Release and the modes (design A1 to A9) | MISSING |
| 4 | Nodes locked behind the release (node skills only castable once released / evolved) | MISSING (meaning to confirm with owner: castable only while Potential Release runs, or only after the evolution) |
| 5 | System screen round 2: boot animation, hover pop-out tabs/cards, scroll wheel, Lady comments box (server-picked), full 40-line log, Stats page (Tensura race/EP/magicule/aura/spiritual, health, armour, attack, Minecraft stats), kill switches | MISSING |
| 6 | Admin command `/shinso` (set stage, mastery, points, Authority, nodes, reset scene) | MISSING (`/skilltest` already covers grant/revoke/mastery/cooldowns for both skills) |
| 7 | Casts behind the nodes: Inferno Burst, Quick Zone, Dimension Jump/Sword/Shift, Slow Shield, Finishing Flash, Complex Doppelganger/Convergence, Heavensight Core Pierce, Skill Taker SP, Form Transformation | MISSING (nodes can be bought, nothing casts) |
| 8 | Passives P2 to P10 | MISSING (P1 notices exist as voice/log lines) |
| 9 | Orders screen, Record screen, HUD Authority bar, 《 》 box, new icons | MISSING |
| 10 | Silence / recoverability stages 3 and 4, A Smiling Farewell, takeover Control | MISSING (numbers exist, nothing sets them) |
| 11 | Speech AI, ElevenLabs lines | MISSING (text only) |

## Icon audit (plaid Shinso icons)
Checked statically: `textures/item/shishou.png` (32x32), `textures/skill/shinso_system.png`, `system_lady.png`, `shishou.png` (all 32x32 RGBA), `models/item/shishou.json` + `shishou_icon.json` (layer0 `anime_multiverse:item/shishou`), `textures/gui/system/{angel,rune_ring,wolf}.png`, `textures/gui/shishou/akashic.png`, `textures/entity/system_lady/*`, `dungeon_lich.png` all exist and every path in `client/shishou/system/*` resolves. No broken path found, so the plaid icons are NOT a missing-file problem. Not reproduced without a screenshot; likely cause to check in game: the item model is `builtin/entity` (the 3D sword) so the GUI/hotbar relies on `gui_light`/the icon model override; a screenshot is needed. A test asserting every Shinso path exists is added in stage B.

## Stage A (this commit): mastery gate and evolution
NEW: `SystemGate` (pure rules), `SystemGateTest`, `ShishouConfig.requireMastery()`, `SystemService.shinsoMastered/shinsoPercent/growMastery`.
- Potential Release (both skills) refuses with "《Potential Release is locked: master the Shinso System first (N%).》" until the Shinso System is mastered.
- Mastery (share of the skill's own max): +4 % per rank-up (ranks 5 to 30 alone fill the bar), up to +1 % per meal (value/110,000), +0.1 % per System press, +0.05 % per wielder kill, +0.4 % per boss.
- The first Potential Release of a mastered System starts the evolution story (any health). Setting false = old behaviour (always usable, story at a quarter health).
KEPT: everything else (screens, cutscene, nodes, Authority, Lady).
COST: server, one skill lookup per meal/kill/press (no scan, no tick work); network: none new; client: none.
TESTS: `SystemGateTest` (5; logic also checked with a plain javac main locally, JUnit jar download was rate-limited), self-test `relic.shishou_system` extended (same prefix, smoke list unchanged).
CAVEATS: not compiled by me (CI is the first compile); not seen in a game; skill description text not yet updated to mention mastery.

## Stage B (admin command and icon test)
NEW: `/multiverse shishou system status | stage <0-4> | points <n> | authority <n> | mastery <0-100> | node grant|revoke <id> | timers` (permission 2; edits the one world record, re-syncs skills and the screen; rule 21). `ShinsoIconPathsTest`: every texture the Shinso client names exists (9 found, 0 missing), item models name real textures, the four icons are real pictures (checked locally with a Python equivalent: none is the magenta/black checker). `SystemState` got four `admin*` methods; `ShishouCommand` one appended `.then(...)` line.
COST: command only, no tick work. CAVEATS: not compiled by me; not seen in a game. The plaid report stays unreproduced (all files and paths fine): needs a screenshot of where it shows.
