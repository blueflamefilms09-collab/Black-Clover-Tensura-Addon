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

## Stage C/D (System screen round 2, node casts) and the sword hilt fix
- C (0ac0f627, green): screen round 2 as reported to main. D (bc48bd03 + 45cc621e): casts Inferno Burst, Convergence, Dimension Jump, Dimension Sword, Core Pierce, Guardian Armour, Authority-paid, locked behind release or the Lady (setting `lockCastsBehindRelease`, default on; design docs do not say, main's default used; OWNER may change). Doc for the owner: `docs/previews/system/FUNCTIONS.md`.
- HILT FIX (owner report): Shishou's mesh had a 0.8 gap between the grip's top disc (y 28.3) and the guard head (y 29.1), only a thin tang showing. NEW: appended part `collar` (14 quads, 8-sided prism y 27.9 to 29.4, metal pixel taken from the guard) by `tools/shishou/fix_hilt_collar.py` (idempotent, append-only; the old 4965 quads are untouched). Wireframe check made with PIL before/after; NOT seen in a game or in the Blender pipeline (the mesh came from the new197 generator, not Blender, so this fix is a script patch, reported as such, rule 14). Added size: about 2 KB.
- UI ART WANTED from Forge GUI (main asked for the list): (1) `textures/gui/system/panel.png` 768x512 midnight-blue glass panel, thin white-gold frame, feather corners, no text, used as the System window background in `client/shishou/system/SystemScreen` (falls back to the current drawn look); (2) `tab.png` 92x28 and `tab_hot.png` 92x28 tab plates; (3) `card.png` and `card_hot.png` 304x56 skill card plates; (4) `stats_bg.png` 768x512 stats page background; (5) `boot.png` 768x512 boot-up backdrop with a loading frame; (6) `comment_box.png` 432x36 her comment bar. None wired yet (screens keep the drawn look until the files exist).
