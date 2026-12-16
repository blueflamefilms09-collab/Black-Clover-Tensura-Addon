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

## Stage E (owner's answers of 2026-12-16): unlocks with points, Teacher Ultimate gone, migration notices
- REPLACED: the Teacher Ultimate (`shishou`) is no longer held by anyone: the check (login, claim, every 100 ticks) removes it and sends the migration chat notice. The id stays REGISTERED (a registry entry cannot vanish without breaking old saves; it takes no slot, is never granted). Owner said fully remove: if you also want the registry entry and icon deleted, say yes and I will do it with a data-fixer note (rule 17).
- NEW: the sword's modes except Telekinesis are opened with Evolution points (nodes SWORD_SENSORY 3, DEFENCE 5, OFFENCE 6, STORAGE 4, COUNSEL 2, MAGIC 8, AKASHIC 12, BORROWED 10; screen pages Skills/Evolution now scroll). Locked press = grey line naming the node and cost. Setting `lockModesBehindNodes` (default true, false = old behaviour).
- NEW: `skill/migration/SkillMigrations` (pure table; add one entry whenever a skill is removed or moved) + `SkillMigrationNotice` (gold chat line, hover shows how it works now, click runs the command). Test `SkillMigrationsTest`.
- NOT DONE yet: right-click toggling of Magic/Akashic/Borrowed on the sword item itself (they are on the skill wheel now); refunding EP/souls taken by old versions (I do not know what was taken: tell me); the CurseForge changelog (to write at the end: "if you held the sword in an old version, re-equip it: the old Ultimate is wiped, you get the Shinso System, unlock abilities with points in the System screen"); wiki chapter for the new unlocks.

## Stage F: sword-item clicks and animated icons (owner: yes to both)
- NEW `shishou/SwordModes`: on the sword item, sneak + right click cycles the OPEN modes (Telekinesis always, others once bought), a plain right click uses the picked mode through the same server routing as the skill key (`ShishouGrantService.pressFromSword`). Per-player pick in memory, cleared at logout. Active while `lockModesBehindNodes` is on (default); off = old Stomach click. Tooltip text updated. KEPT: the skill wheel still has every mode.
- NEW animated icons (still icons untouched): `tools/shishou/gen_system_icon_anim.py` writes `textures/skill/extra/{shinso_system,system_lady}_anim.png` (32 frames, 3 ticks each) + mcmeta; ids appended to `IconStrip.EXTRA`. Shinso System: wing glow pulse, twinkling stars (the planned gem blink is too faint to see, treat as not done); Lady: breathing light plus a light sweep and a halo glint. Size added about 20 KB. Not seen in game.

## Stage G (finish pass)
NEW casts Quick Zone and Finishing Flash (wheel entries appended, lang added), Authority costs for the Lady's Potential Release (20,000) and Authority Transfer (10,000), High-Speed Thought (rests x0.75) and Parallel Thought (mastery x1.5) now do something. STILL NOT BUILT: Skill Taker SP cast, Slow Shield, Form Transformation Katana/Spear stances, passives P2 to P10 beyond those two, Orders/Record screens, HUD bar, silence/recoverability stages, speech AI, the Lady driving base Tensura magics (needs the reference file from the owner's local session), world rune rings.

## Stage H (owner feedback after testing)
- Screen: Status page two columns inside the window (nothing leaves it), every long line wrapped or cut to the window; Skills/Evolve/Consol. show ONLY the 10 evolver skills (owner answer); NEW tab 8 "Sword" holds the sword's unlock cards (Sensory, Defence, Offence, Storage, Counsel, Magic, Akashic, Borrowed; Telekinesis always open); tabs are 38 px wide.
- NEW chat guide when a skill is given (`SystemGuide`, `SystemService.guide`): Shinso System and The System Lady each print 4 to 5 lines on how they work.
- Shinso System icon now has a background (blue glow, frame, rounded corners); the old transparent icon is kept at docs/owner/art/teacher_icons/replaced/shinso_system_nobg.png; strip regenerated.
- STILL WAITING: the Forge GUI panel art (screen keeps the drawn look until the files exist); Tensura No Index icons: the mod is not on Modrinth and CurseForge needs a key, so I could not download it: owner please send the jar or screenshots of icons and the coloured skill text so I can match how it animates and tints names in the Tensura skill menu.

## Stage I: Shinso world event (owner)
NEW `ShishouEvent` (pure) + `ShishouService.worldEvent`: after the world is 7 Minecraft days old (world age / 24000, F3 Day), at the next dawn, when no Shishou exists and no wielder was online in the last 14 days (stamped once a minute in `SystemState.wielderSeen`), Shishou spawns near a random overworld player (loaded ground only) and chat shows "《Shinso, the Singularity, has been spotted.》". A failed try repeats at the next dawn; only a success sets `worldEventDone`. Settings `worldEvent` (default true) and `worldEventDays` (7). Cost: one compare a second server-wide; work only in the first 60 s of a day. Test `ShishouEventTest`. OPEN (owner asked, not done): the thrown sword's attack behaviour (pet AI exists with `pet.mode` default on but he only flies in practice) and the soul-crystal drop idea (awaiting owner's choice).

## Stage J: Evolution points from kills (owner)
NEW `EvolutionRules` (pure, tested) + `SystemState.killPoints`: each kill by the wielder or his sword pays hundredths of a point by victim EP vs wielder EP (a weak one under 10 % pays nothing, an equal one 1, 5x stronger 3, 20x stronger 20; up to 20 per kill); each repeat of the same kind pays 10 % less, from the 10th counted kill nothing until 2 in-game days after the last counted one (64 kinds tracked, saved). Chat action-bar line "+N Evolution points (Zombie x3)". Test EvolutionRulesTest. OPEN: sword LEVEL growth by killed EP and a gentler level curve (asked, not changed); node meaning per anime needs the owner's reference file.

## Stage K: crystals and portrait art
- Crystals (owner): Tensura low/medium/high magic crystals and this mod's Mana Core (guardian drop; stone value 150) are food of the sword by grade: stone value 10 / 30 / 90 / 150 and sword mana refilled 4 % / 12 % / 30 % / 100 % (hand feed and a thrown sword's kill drops). A player holding the Shinso System gets a chat note once per grade per login: "Compatible with Shinso crystal absorption ...". `ShishouCrystals`, `ShishouPredation.crystalGrade/manaShare`, test ShishouCrystalGradeTest. Other mod items (gneiss/release crystal ...) not included: owner to confirm.
- Art: angel.png and wolf.png redrawn by tools/shishou/gen_system_gui_art2.py (the black outline came from blurring a transparent-black canvas; shading, gold halo, fading hem; wolf from a 128 px drawing). Old versions kept in textures/gui/system/old_v1/.

## Stage L: skill crystals (owner)
NEW `SkillCrystalRules` (pure) + `SkillCrystals` (server): a dropped Tensura low/medium/high magic crystal or Mana Core has a low chance (3 / 6 / 12 / 25 percent, setting `crystalSkillPercent`, 0 = off) to carry one skill of the Borrowed table (any base Tensura / TR Nightmares / Mysticism / this mod's magics skill that is present); about 2 percent of hostile mobs spawn glowing "crystal bearers" (`crystalBearerPermille` 20) that always drop a low crystal with a skill. The skill is stored in the crystal's custom data (no new item, so no new texture or model; purple lore and a glint). Only Shishou eats it (hand feed or a thrown sword eating drops): the sword learns it as a Borrowed skill (needs the Borrowed node to use it). Tests: SkillCrystalRulesTest. LIMITS to tell the owner: the Borrowed table holds at most 64 skills (one saved bit mask), so "a mass amount of custom skills" needs either a second mask or the owner's list of custom skills to add as entries; plunder-capable custom skills are added as table entries (data/anime_multiverse/shishou/borrowed_skills.json, idx never reused). Not seen in a game.
