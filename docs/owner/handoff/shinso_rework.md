# Lane SHINSO REWORK (branch `claude/lane-shinso-rework`)

Owner brief (2026-12-18): reopen the Shinso skill. Form Transformation never changed the sword's model (Greed-style form swap wanted), System Lady's redesign / skin / takeover pop-up are not in, library books must be levelable skills, and every ability must work as the research file says and be custom or built on Tensura / the mod's own systems.
Nothing here has been seen in a running game. Minecraft code compiles only in CI. Verdicts below come from **reading the code**, not from play-testing.

## JOB 1 - AUDIT

Sources read: `shishou/system/SystemCastRules, SystemRules, SystemCast, SystemService (potentialRelease, authority, pulse), SystemSkillCatalogue, SystemEvolutionLines, LadyPassives, SystemLibraryRules`, `shishou/ShishouModes, ShishouSkill, ShishouSpells (leap, divine, blackLightning, doppelganger, fire), ShishouAbilities`, `docs/research/shishou/SHISHOU_RESEARCH.md` (D.3 "Active skills", item 8 Form Transformation), `design/TAKEOVER_AND_SKILL_REWORKS.md`, `docs/owner/handoff/shinso_ui.md`.
Not read line by line (flagged "UNREAD" below): `SystemConsolidate`, the water/earth/wind/darkness/healing/purification spell bodies, `ShishouBorrow` casting, `ShishouStealTable` rows.

Verdict key: **WORKS** = does what the file says, own mechanic. **THIN** = works but is only a vanilla effect / a number, close to a copy of a game skill. **COPY** = duplicates another skill of this mod or of the game. **BROKEN** = does not do what its name says. **NOT BUILT** = in the file, not in the code.

### A. System nodes and casts (`SystemRules.Node` + `SystemCastRules.Cast`)

| # | Ability | What the file says | What the code does | Verdict | Plan |
|---|---|---|---|---|---|
| 1 | **Form Transformation** (node + cast `form_change`) | swap forms: longsword / katana (+attack speed) / spear (+reach) / armour on the wielder (absorb 40 %, uses durability); novel: sword and spear only at first; unverified: shield, arrow | `SystemCast.form`: cycles Katana/Rapier/Spear, gives Strength / Speed+Haste / Resistance+Jump potion effects for 30 s. No item, no model, no reach, no armour. The names "Rapier" is not in the file. | **BROKEN** (the owner's word) | JOB 2: real forms like the Greed weapon (item + model per form, server decides, synced near). Old cast id stays registered. |
| 2 | **Guardian Armour** (cast, node Form Transformation) | armour on the wielder: silver plate, cat ears, blue cracks; absorbs 40 %, spends durability | Resistance II + Absorption V for 60 s + a water-dress VFX. No armour look, no durability use, no 40 % rule. | **THIN / BROKEN** | JOB 2: becomes the Armour form (wielder wears it, 40 % absorb, durability drain, model). Old cast kept as the quick version behind the setting. |
| 3 | **Parallel Thought** | second line of thought; casts of wielder and sword run side by side | 12 s: every rest halved, running rests cut in half, speed I. | **WORKS** (own mechanic, numbers only) | keep; add the multi-cast hook below |
| 4 | **High-Speed Thought** | thinks faster, shorter rests | 10 s haste II + speed II, further 25 % off rests; node also takes 25 % off every rest permanently. | **WORKS / THIN** (vanilla effects) | keep; swap the potion effects for the mod's own "Quickened" state later if the owner wants |
| 5 | **Heavensight / Heavenly Eye** (node `heavensight`) | toggle: shows target skills and weak point, up to 64 targets, 35 blocks | No toggle. Node unlocks two casts: `sensory` (one-target chat read-out) and `core_pierce` (cuts a share of max health by EP ratio). | Sensory **WORKS** (one target); the 64-target toggle **NOT BUILT**; Core Pierce is not in the file (own invention, sensible, capped) | build Heavenly Eye as a toggle over the sword's Magic Sense pulse: marks up to 64 hostiles in 35 blocks, shows weak point, +10 % damage on the marked weak point; Core Pierce kept |
| 6 | **Doppelganger Creation (Max)** (`mana_doppelganger`) | 2-6 copies for 5 s, each repeats the next cast at 35 % | three instant hits on the creature in sight, no copies exist. Duplicates the sword's own Doppelganger (`ShishouSkill.DOPPELGANGER`, clone table). | **COPY** | rework onto the existing clone table (`ShishouClones`): 3-6 mana copies that live 5 s and strike |
| 7 | **Complex Doppelganger SP** (`convergence`) | every copy casts at once: five spells on one point | one combined hit on a radius around the creature in sight, four flame VFX. Not a multi-cast. | **THIN** | build the multi-cast: the next cast is repeated by the live copies at 35 % each (one repeat per copy, hard cap 6) |
| 8 | **Inferno Burst** | Fire Magic Lv5, golden flame burst, radius 5, <=12 targets | own flame explosion around the caster, radius 9 (file says 5), cap 16, golden VFX. | **WORKS** (radius differs; capped; own) | set radius to 5 per the file, 12 targets |
| 9 | **Skill Taker SP** | steals one skill on a hit; SP also Extra-tier; 10 min real time | takes the skill the Skill Eater steal table gives for the creature in sight, rest 2 min, plus borrowed skills (`ShishouBorrow.steal`). Nameless lock is broken during Authority. | **WORKS** | keep; set the rest to the file's 10 min with the admin skip |
| 10 | **Space-Time Magic** (node) -> casts Dimension Jump, Dimension Sword, Quick Zone | Dimension Jump (<=12 blocks line-checked), Quick Zone (slow hostiles in 8 blocks, <=16, 5 s), Dimension Sword (spatial slash), Slow Shield (projectile slow) | Jump: teleport up to 32 blocks. Sword: line hit + portal VFX. Quick Zone: Slowness IV + Weakness + Mining Fatigue for 8 s on <=24 in 12 blocks. **Slow Shield missing.** | Jump **COPY** of the sword's Spatial Motion; Sword **WORKS**; Quick Zone **THIN** (vanilla potions); Slow Shield **NOT BUILT** | Jump becomes an anchor jump (first cast marks, second returns, up to 128 blocks, own VFX) - the farewell scene in the novel; Quick Zone gets a real time-slow field (projectiles and mobs' tick effects slowed via the mod's time-slow state if one exists, else the potions stay); build Slow Shield |
| 11 | **Finishing Flash** | one dash-cut through <=8 targets in a line of 12 blocks; x2 during Potential Release | `FINISHING_FLASH -> sword(...)`, the **same function as Dimension Sword** (range 32, 12 targets, portal VFX). No dash, no x2. | **COPY** of Dimension Sword | rebuild: the wielder dashes along a 12 block line (collision checked), hits <=8, x2 in Potential Release, a single white line VFX |
| 12 | Sword-mode nodes (Sensory 3, Defence 5, Offence 6, Storage 4, Counsel 2, Magic 8, Akashic 12, Borrowed 10) | unlock the sword's own modes | gate the modes and the wheel entries | **WORKS** | keep |

### B. Potential Release, Authority, Consolidation, Library, passives

| Ability | File | Code | Verdict | Plan |
|---|---|---|---|---|
| Potential Release | 20-40 s, +150 % attack, +100 % mana, casts multi-cast x2, durability drains | 30 s Strength III + Resistance II + Speed II, mana share cost, durability >= 300 needed, 20 min rest; casts unlocked behind it. No multi-cast x2, no durability drain while it runs. | **WORKS / THIN** | add the multi-cast hook (see 7) and a bounded durability drain |
| Authority Transfer / takeover | her takeover once a day; she acts for the wielder | 30 s: every 20 ticks she runs `autoAct` (a free cast) plus up to 12 monsters in 16 blocks take a 20-damage hit; once she pulls the wielder back at 10 % health. The wielder keeps full control of the body. Player sees chat lines and a view window. | **WORKS but is not "control"** | JOB 5: ego-control style takeover (she steers, limits per design doc section 3), new pop-up |
| Consolidation | merge and scrap skills for points | `SystemConsolidate` / `ConsolidateRules` | **UNREAD** | read in job 1 follow-up |
| Library (8 books) | skills you can open and level | each book = two one-time gifts (cost/rest/Authority/points/mastery) learned by a 50 % study roll. No level bar, no XP. | **WORKS but not what the owner asked** | JOB 3: each book is a levelable skill page, XP in, level bar |
| Forecast (Lady passive) | predict hits | 25 % of creature hits cancelled, 150 Authority each | **WORKS** | keep |
| Top Priority (Lady passive) | protect the wielder | a killing blow leaves half health, 40,000 Authority, 10 min rest | **WORKS** | keep |
| Evolution lines / System Lady stage | evolve the System into her | tested pure table; story scene, stage change | **WORKS** (previous lane) | keep |

### C. The sword's own abilities (`ShishouSkill`, 38 entries, 9 modes)

Read in full: Telekinetic Grasp (lifts <=4, then hurls), Akashic Index (marks <=6, +15 % taken), Blades of the Record (5 waves), Akashic Sanctuary (5 s field), Divine Sword Release, Black Lightning, Doppelganger (clone table), Spatial Motion (leap with i-frames), Fire Magic (flame hit + burning).
Own mechanics, bounded, with their own particle themes: **WORKS** - Telekinetic Grasp, Akashic Index, Record Blades, Akashic Sanctuary, Divine Sword Release, Black Lightning, Doppelganger, Fire Magic, Spatial Motion.
Read from headers only (**UNREAD** bodies): Wind, Earth, Water/Ice, Darkness, Healing, Purification (elemental hits and the effect clears; Healing and Purification are close to vanilla Regeneration and effect removal, so **THIN** by the owner's standard), Multilayer Barrier (vanilla Absorption hearts: **THIN**), Magic Sense (Glowing pulse: **THIN**), Stealth (Invisibility style: **THIN**), Stomach (storage: WORKS), the passives (Skill Eater, Skill Sharing, Self-Repair ... mostly numbers: WORKS).
Plan for the THIN ones: after job 2 they get a Tensura skill behind them where one exists (Barrier -> Tensura `multilayer_barrier`, Magic Sense -> `magic_sense`, Stealth -> `presence_concealment`) via the same registry lookup `ShishouBorrow` already uses, with the old body as the fallback when the skill is missing.

### D. Forms named by the research file (job 2 input)

| Form | Source | Note |
|---|---|---|
| Longsword (base: gold crescent guard, beast-head emblem, cyan fuller lines) | research section on Teacher's look | the existing sword item |
| Katana | anime S2 ep 6 "speedier for slicing" [ANN ep 6]; novel | slimmer, curved, single-edged, +attack speed |
| Spear | novel ch 83 "only sword and spear shapes worked" | +reach |
| Armour on the wielder | novel ch 80, anime S2 ep 5 | silver-grey plate, cat-ear shapes, blue crack lines, gold crescent shoulders; absorb 40 %, durability use |
| "A second sword" | ANN ep 7 | a twin blade: dual-wield form (flagged as a reading of one news line) |
| Shield, arrow | one fan news blurb | **UNVERIFIED**, built only if the owner says yes; flagged |
| Could not be fetched | the Japanese wiki page for 形態変形 and the novel chapters themselves (no web access in this lane) | the table is from the repo's own research file |

### E. Counts

Casts: 14. Nodes: 18 (10 System + 8 sword-mode). Sword skills: 38. Library skills: 16. Lady passives: 2.
Verdict totals for the 14 casts: WORKS 5 (Inferno, Dimension Sword, Skill Taker, Parallel, Sensory), THIN 3 (High-Speed, Quick Zone, Guardian Armour), COPY 3 (Dimension Jump, Finishing Flash, Doppelganger Creation), BROKEN 1 (Form Transformation), plus Convergence THIN and Core Pierce (not in file, kept). NOT BUILT: Heavenly Eye toggle, Slow Shield, multi-cast x2 of Potential Release.

## Next chunks (order)

1b fixes to the casts above, then 2 forms, 3 library, 4 skin, 5 takeover pop-up + mock-up, 6 test sweep. The owner's rules apply: nothing is deleted, replaced abilities keep their ids.

## JOB 1b - fixes done (code, compiled only in CI)

| Cast | Change | Kind |
|---|---|---|
| Finishing Flash | own `flash()`: dash along a 12 block line (wall-checked), one cut on <=8 foes within 1.5 blocks, x2 raw damage while Potential Release runs, one white line VFX. Range 32 -> 12, cap 12 -> 8 per the file. | REPLACED (id kept) |
| Dimension Jump | anchor jump: first cast sets an anchor, the next one (same dimension, <=128 blocks) returns to it. No longer a copy of Spatial Motion. Anchor kept per UUID, cleared at logout. | REPLACED (id kept) |
| Doppelganger Creation | spawns real copies on the sword's clone table (<=3 per cast, <=6 in the world, 5 s, 35 % strikes every 10 ticks) instead of three instant hits. | REPLACED (id kept) |
| Inferno Burst | radius 9 -> 5, cap 16 -> 12 per the file. | REPLACED values |
COST: Flash one box query (<=8 hits), Jump one map entry per wielder, Copies reuse the existing table (6 clones world cap, one hit per 10 ticks each). No new packets (the existing cast Fx packet).
NOT DONE in 1b: Convergence multi-cast, Quick Zone time-slow, Slow Shield, Heavenly Eye toggle, Potential Release multi-cast and durability drain, SystemConsolidate read.

## JOB 2 - Form Transformation as a real form change (first slice)

| Part | State |
|---|---|
| Forms | `ShishouForms`: Longsword (base), Katana, Spear, Second Blade, Armour. Saved on the sword stack (`shishou_form` component). Keeps the cast id `form_change`; the old potion version is behind the server setting `shishouRealForms` (false = old). |
| What changes | model (client picks `shishou__<form>` mesh from the stack), attack damage share, attack speed, reach (attribute event), Armour: wielder takes 40 % less damage, 4 sword mana per absorbed hit. Synced like any held item (component), so only players who see the stack see it. |
| Admin | `/multiverse shishou system form <longsword\|katana\|spear\|twin\|armour>`; press the Form Transformation cast to cycle. |
| Tests | `ShishouFormsTest` (cycle, ordinals, absorb, numbers differ, mesh + skin files shipped), self-test `relic.shishou_system` extended. |
| **Models: FALLBACK, not new models.** Blender/Blockbench cannot run in this container. The three meshes are the mod's existing Blender-made meshes (hakurou katana, elders spear, Greed dual blade) copied and RECOLOURED to steel + cyan by `tools/shishou/gen_shishou_forms.py`. Not made in Blender or Blockbench for this change. |
| Armour look | **NOT BUILT**: no worn-armour render (silver plate, cat ears, blue cracks). The sword stays a longsword in the hand in this form. |
| Engravings / Better Combat | **NOT PER FORM**: one item id means one engraving set (the existing `shishou` set) and one BC file. A per-form BC file needs separate item ids (13 identity checks use `ShishouItems.SHISHOU`); decision for MAIN/owner. |
| Cost | one component write per change, one mana spend per absorbed hit, client picks a mesh id per frame (no allocation). |

### JOB 2 - correction (owner, 2026-12-19: "you're changing the design of the sword, that's a no-no")
- The recoloured katana / spear / Greed-blade meshes were **removed** (never released). Every form now uses the ORIGINAL sword's own hilt parts (pommel + grip, tang, guard, ornament, head, gem, collar) and its own skin; only the blade changes.
- Forms (7 + base): Longsword (base), **Greatsword, Katana, Daggers (one hilt, a main blade and two prongs: a sai-style set), Spear (shaft + leaf head), Shield (heater plate carrying the guard/head/gem emblem), Armour** (no worn render yet). Meshes `shishou_form_<x>` by `tools/shishou/gen_shishou_forms.py` - a **Python mesh builder = FALLBACK, not made in Blender / Blockbench**.
- Numbers per form (`ShishouForms`): damage share, attack speed, reach; Armour absorbs 40 % (4 sword mana per hit), Shield 25 % (2 mana per hit).
- Grip table: `EXTRA_CLASS` in `tools/weapon_grip/grip_table.py` + regenerated `weapon_grips.json` / `grip_golden.json`.
- Known limits: held pose uses the longsword class (a shield is not held like a shield); daggers mesh is ~7,400 quads (two whole swords), heavier than the 5,000 of the base; Better Combat / engravings are still one set (same item id); a preview rendered in software, nothing seen in a game.
- Redesign after owner feedback (2026-12-19): katana now a real katana (long, slim, single edge, the tip bends toward the spine, kissaki, a cyan hamon line); daggers are ONE Shishou hilt with a main blade and two prongs (no more two identical swords); spear = original grip as the butt, long shaft with gold bands, the hilt's guard/ornament/head/gem as the socket under a big leaf blade; shield = kite plate with gold rim, cyan line, raised midrib and the large hilt emblem. Colours: only texels of the original skin (steel, cyan, gold).

## Fresh sword starts at level 1 (MAIN request, owner report)
- `ShishouRules.FRESH_LEVEL = 1`: a new record / creative-tab sword starts at level 1. `START_LEVEL = 10` stays only as the baseline of the attack curve (`heldAttack`: levels 1-10 all give the same 8.5, so **balance numbers do not change**) and as the old name for pre-2.1 saves.
- Old saves keep their level and experience (the load only floors at the fresh level now; a save at 10 stays at 10).
- Config key renamed `startLevel` -> `freshStartLevel` (default 1, a floor only if raised). The old key had 10 written into existing config files, so a new key is used; the old one is ignored.
- Tier 1 skills (unlock level 1) work from level 1; Multilayer Barrier (unlock level 10) is now earned by level, not by the start floor.
- Tests updated: ShishouProgressionTest, ShishouUpdate21Test.

## Merge screen clipping + Library shelf redesign (owner via MAIN, 2026-12-19)
- **Merge screen:** labels no longer cut off: `ForgeSystemScreen.small()`/`centred()` now shrink a too-wide label to fit (down to 55 %) before trimming; "Needs the System Lady." is two lines in a 190-unit box; every other Merge label uses the same box. Applies to every label of the screen (they all go through those two helpers). Not seen on a screen.
- **Library:** mock-up first (rule 26): `docs/owner/handoff/shinso_library_mockup/library_shelf_mockup.png` (tool `tools/shishou/mock_library.py`). Plan after the owner says yes: 8 rows of 4 books (32 books, 64 study skills = the 64 bits of the saved mask), rows Combat / Defence / Magic / Skills / Authority / Evolution / Forms / Spirit; the existing 8 books and ids stay (placed by a layout table), 24 new books appended; study unlock rules unchanged. NOT wired yet.

### Library shelf WIRED (owner said do it)
- 28 books (8 old, ids and bit positions unchanged + 20 appended), shown as 7 rows of 4: Combat / Defence / Magic / Skills / Authority / Evolution / Forms (`SystemLibraryRules.ROWS/LAYOUT`). The "Spirit" row of the mock-up is dropped: 8 rows x 4 books = 64 bits, which does not fit the signed long mask; 7 rows = 56 bits does.
- The shelf is drawn on its own panel over the picture (no overlap with the art's shelves), real book spines with gold bands, a letter on some, a gem on read books, desk card on the right. Click opens the book as before; study rules unchanged.
- New gift kinds (bounded): DAMAGE (+5 % cast damage per skill, ceiling +30 %, applied in `SystemCast.hit`) and GUARD (+5 points Forecast chance per skill, ceiling +25, `LadyPassives`). Other new skills reuse cost / rest / Authority / points / mastery (existing ceilings).
- Not seen on a screen. Admin: `/multiverse shishou system library learn|all|clear|rest|status` (book argument now 0-27).

## JOB 4 - System Lady skin WIRED
New slim 64x64 skin (`textures/entity/system_lady/skin_v2.png`, from `shinso_ui_previews/system_lady_new_skin.png`, `skin_check.py`: ok). The old `skin.png` stays; client setting `systemLadyNewSkin` (default on, off = old skin) in `FlatPropsConfig` / `SystemLook.ladySkinV2()`. Before/after picture: `docs/owner/handoff/shinso_ui_previews/system_lady_before_after.png`. Not seen in a game. The extra 3D hair geo (`pmx_system_lady_hair.*`) is NOT wired.

## Library XP / levelling + cast VFX (owner, 2026-12-19)
- **Library XP:** every learned skill has XP 0-150 (levels 1-5 at 10 / 30 / 60 / 100 / 150). A study teaches level 1; `+XP 1pt` on the open book's skill puts 1 Evolution point in for +5 XP (server `SystemLibrary.train`, packet `KIND_TRAIN` carries only the skill index; the server checks the wielder, learned bit, points, cap). A skill's effect = its value x its level, still under the same ceilings (cost -25 %, rest -25 %, Authority +50 %, damage +30 %, Forecast +25). The open book shows `Level n / 5`, an XP bar and the button. Old saves read as level 1. The view packet grew by 56 bytes (one per skill), only when the window is asked for.
- **Admin:** `/multiverse shishou system library xp <skill 0-55> <xp>`.
- **Tests:** `SystemLibraryRulesTest.xpLevelsAndTheirEffectsStayBounded`; self-test `relic.shishou_system` extended (XP round-trip).
- **Cast VFX (explosions replaced where they did not fit):** Convergence = four converging light lines + a closing trinity seal; Quick Zone = spreading gold rings; Potential Release = a rising aura round the wielder; Authority pulse = a lance of light to each foe; her Dimension Jump escape = a space portal. Inferno Burst stays a flame burst. Time Magic untouched. Not seen in a game.

## JOB 5 - takeover pop-up WIRED (mock-up: docs/owner/handoff/shinso_library_mockup/takeover_popup_mockup.png)
- `client/shishou/system/SystemTakeover.java`: a full-width banner slides in at the top while her Authority acts: portrait (face + hair from `skin_v2.png`) in a gold frame with a pulsing glow and a breathing halo, "AUTHORITY TRANSFER" + seconds left (counted down between the server's HUD numbers), her line in a text box (changes every 5 s), the Authority gauge, a shimmer line along the top edge, gold teeth along the bottom. Layer `shishou_system_takeover`. The server now sends the HUD numbers at once when she takes over.
- GuiMoveRegistry: **fixed** (source `client/shishou/system/SystemTakeover.java`, reason: a short full-width banner, nothing to move).
- Cost: about 30 fills, 3 strings, 2 blits per frame while it shows; nothing allocated; nothing decided on the client.
- **TR Nightmare ego control: NOT built as control.** She still acts for the wielder (free casts + a pulse); the wielder keeps their body and can move, per the design doc's limits. The TR Nightmare jar was not in the container, so nothing was compared with that mod. The mock-up's "hold a key to take control back" hint was replaced by "You keep your body. She steers the fight." because there is no steering of the player's movement yet.

## Armour set look (owner, 2026-12-19)
- `client/shishou/ShishouArmourLayer.java` (added to every player skin in `SystemClient`): while the wielder holds Shishou in the Armour form (the form is on the held stack, so every client that sees it sees the set) a full set is drawn - helm, plate, arms, greaves - from `textures/entity/shishou_armour/layer_1|2.png` (silver plate, gold trim and shoulder crescents, cyan cracks) plus an additive cyan crack pass (`_glow`). Textures from `tools/shishou/gen_shishou_armour.py` = a Python painter, NOT an art app. Setting: `shishouRealForms`.
- **Not built:** the cat-ear shapes on the helm (needs extra geometry), a Blender/Blockbench-made armour, a visible Armour look when the sword is not held. Not seen in a game. Cost: two humanoid armour model renders + one glow pass per wearer in view, nothing for anyone else.

## Missing abilities built (audit: NOT BUILT)
- **Heavenly Eye** (cast `heavenly_eye`, node Heavensight, 4,000 Authority, rest 30 s): marks up to 64 hostiles within 35 blocks (Glowing 10 s, seen through walls) and reads out the strongest of the nearest 8 (EP, boss flag). One box query, 64 effect applications, 8 EP reads. Own effect shape EYE.
- **Slow Shield** (cast `slow_shield`, node Space-Time, 6,000 Authority, rest 45 s): 6 s zone; every 5 ticks the projectiles within 6 blocks (not the wielder's own, at most 32) lose 60 % of their speed. One zone per cast, one box query per pulse. Own effect shape DOME.
- Appended to the cast list (ids kept stable); admin `/multiverse shishou system cast heavenly_eye|slow_shield`.
- Still NOT built: Potential Release multi-cast x2, Convergence as a real multi-cast, Quick Zone time-slow (still potion effects), Tensura-skill backing for Barrier / Magic Sense / Stealth.

## Rework after the owner's review (2026-12-19): armour, and effects that match the research file
- **Armour rebuilt with the owner's guide** (`npc_skin_guide/02_ARMOUR.md`, Hinata's style) instead of my flat vanilla-layer texture, which is deleted: `tools/shishou/gen_shishou_armour.py` uses the guide's own `Armour` kit and writes `geo/entity/pmx_shishou_armour.geo.json` (the mod's player-model extras bones) + `textures/entity/pmx_shishou_armour.png` / `_glow.png`. 26 boxes: double-shell breastplate with the sword's beast head and cyan gem, gold crescent belt and shoulder horns, big layered pauldrons, hanging plates, back cloth, cuisses, hip plates, boots, and a circlet with two cat ears - **no helmet, the face stays free**. Silver-grey `#C0C0C0` plate with blue cracks as the anime clip shows. Drawn by `ShishouArmourLayer` through the same `ExtraModels` + `GeoDraw` the NPC looks use.
- **Blockbench:** neither Blockbench nor Blender can run in the container (download blocked). `tools/blockbench/geo_to_bbmodel.py` writes `tools/blockbench/shishou_armour.bbmodel` so the owner can open and refine the armour in Blockbench. The file was **written by a script, not made in the app**.
- **Effects now follow the research file's clip notes (section "Changes this makes to C.2"):** Heavenly Eye = a grey monochrome sketch screen look (client `SystemSightOverlay`, wielder only, 10 s) with white spikes piercing the marked foes (the cyan "eye of light" is gone); Quick Zone = screen drained to `#9FB3C8` for 4 s + grey rings; Convergence = a red magic circle with five orange-red / golden flame trails from five copies and white-blue sword copies round the target; Skill Taker = a purple-magenta beam (`#DA70D6`); Slow Shield = a cyan shield glyph round the wielder; Potential Release = white-gold aura with a dark "shadowy fire" aura. **Approximation:** the screen looks are translucent washes, not a per-pixel desaturation (that needs a post shader).
- **Test:** `ClientShot` has a new Shinso scene (stage 40+): the worn armour from the front and back, every reworked cast fired in front of a zombie, the takeover banner. Run it with the commit token `[clientshot]`; the pictures come back as `docs/previews/ingame/system_shinso_*.jpg`.

## Faint effects fixed (owner via MAIN, 2026-12-21) - seen in the real game with ClientShot
Before pictures: `docs/previews/ingame/system_shinso_fx_*.jpg` of sha 51a9ea43; after pictures come from the next `[clientshot]` run (same names).
- **Finishing Flash:** the cut is a thick white line with a bright core and a gold edge, longer-lived (24 ticks, was 10), a flare at both ends and six along it. The server-side lance (a tall pillar of light) and the rift disc where he lands was REMOVED (owner): the line is the effect.
- **Quick Zone:** the blocky grey ring (the server's wind-ring shape) is replaced by a clean magic circle `#9FB3C8`; the client ripples are now grey-blue (`#9FB3C8` / `#DDE8F5`); the screen drain is stronger (55 % wash + vignette).
- **Convergence:** the flame trails are now spiralling fire spears, size 1.9 (was 1.0), 28 ticks; still 5 trails + circle + sword copies = 7 packets.
- **Heavenly Eye screen look:** a 62 % grey wash, 70 % top and bottom vignette, sketch hatching every 14 px, twelve thick white trails. Real desaturation was NOT done (needs a post shader); this stays an approximation.
- **Cat ears:** short and stepped (3-wide base, 2-wide middle, 1-wide tip), silver outside, cyan inside, nearly upright (4 degrees), no longer tall horns; armour is 28 boxes. `shishou_armour.bbmodel` regenerated.
- **Worst-case cost:** screen look = about 55 fills a frame for 10 s, wielder only; Finishing Flash = 11 quads of the 20 allowed, one packet to players within 48 blocks, at most 24 effects alive; Convergence = 7 server shapes per cast, rest 12 s. All as before: no new entity, no scan, no chunk load.

## Finishing Flash debug result (owner: "go ahead", 2026-12-21)
- **Cause found with the in-game log:** `[clientshot] flash fx at 150.5 -59 162.5 dir 0 0 1 camera 150.5 -58.4 146.5` - the effect packet was sent AFTER the dash, so the cut started at the landing spot, 12 blocks ahead, and ran straight away from a camera standing behind: seen end-on it is a thin vertical sliver. Not a drawing bug.
- **Fix:** `SystemCast.exec` now remembers where the wielder stood and where he looked BEFORE the cast runs and sends the effect from there (all casts; for Dimension Jump the slit now opens where he left). No damage, cost, rest or balance number changed.
- The screenshot scene waits 9 ticks after the view turn (the command had not applied before the picture).

## Dimension Sword blades (2026-12-21)
The four floating blades are the real Shinso item model (client only). Worst case: 3 casts drawn per frame x 4 models (about 5k quads each model: up to 60k quads), within 24 blocks, about 2.2 s per cast (flight slowed at the owner's ask: 8 blocks over about 1.5 s; damage still lands at once). The flight itself has not been seen.

## Forms as their own items (2026-12-22, owner testing)
shishou_katana / spear / daggers / greatsword / shield are items (same components, record, soulbound rules); name says the form; shield goes to the off hand and blocks; right click per form (katana dash-cut, spear lunge, dagger blink, greatsword slam, armour bulwark; longsword keeps picked modes); thrown sword returns in the same form; per-cast and per-form mastery (rest 100% -> 20% over 100 uses; admin: /multiverse shishou system skillmastery <n>); thrown sword also targets training dummies and Tensura creatures you hit; reach = setting + kills/5, max 48. Cost per right click: 1 box query, <=10 hits, 1 effect packet. NOT seen in game. NOT done: hand placement / hilt gaps.

## Sword engravings unlock by level (2026-12-22)
Severance from level 1, magic interference 10, barrier piercing 20, magicule absorption 30, energy steal 40. Swords already engraved keep what they have. REPLACED: all five at once.

## Four fixes the owner asked for (2026-12-22)
Skill grids show an icon and short name (REPLACED three-letter codes); Form Transformation opens a picker in the System screen (the skill key still cycles); casts left shown per skill; skills costing 10,000+ start switched off for the System Lady, once also for existing worlds. Cost: one small packet per pick.

Per-weapon damage: share of base x level growth: greatsword 135%/1.5, spear 100%/1.2, base 100%/1.0, katana 90%/0.9, armour 80%/0.7, daggers 55%/0.6, shield 50%/0.4.
Guardian Armour (2026-12-22): REPLACED the 20,000 Authority cast with a passive of the armour form (Resistance II and Fire Resistance while held); the cast id stays registered but hidden.

## Placement (2026-12-22)
Form meshes had no models/item/shishou_form_*.json, so the grip finder read no display transforms: added (copies of the item models). Skill grid names use two lines. Screenshot scene stages 83-85 shoot each form in hand.
Shield (2026-12-22): a real shield-class item (vanilla shield pose, blocking model, frame, straps; off hand). Ability: a blocked melee blow is countered (attack + 4, knockback, slow; rest 5 s, down to 1 s with mastery; 10 sword mana).

## Loyalty throw (2026-12-24, owner)
REPLACED: Telekinesis throw as a hunting companion -> a throw that flies ~24 blocks along the look, hits up to 8 creatures each way (never players, tamed, villagers), and returns to its slot. Right click in the base form; Telekinesis is off the Tensura wheel. Server setting `loyaltyThrow` = false restores the companion. Cost while flying: 1 ray + 1 small box query a tick, one sword per world. Why the companion did nothing in the owner's world was NOT found. Side effect: Borrowed skills and the sword's auto-casts need the companion, so they do not fire while loyaltyThrow is on. Test: relic.shishou_throw.
