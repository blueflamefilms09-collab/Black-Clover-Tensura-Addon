# Djinn rework (lane claude/lane-djinn)

Brief: `docs/owner/prompts/djinn_rework_prompt.md` (section 11 wins). Base: 7.44.0. 

## Newest: cloud chat, 2026-12-27 (branch `claude/djinn-cloud`)

- **Owner, typed in the Djinn chat:** "you can go on and input them into the mod" about Amon, Focalor, Zagan and Zepar, with sounds. They are in the code of this branch. Not merged, no version line, no release:
  that is the main chat's step.
- NEW: armour, arrival, dismissal, way of flying and 24 sounds of these four; grand magics of all six (Baal, Vinea too), drawn by `DjinnGrand`. REPLACED: their weapon meshes. KEPT: the old ones (`classic_relic`, `djinnLookClassic`).
- Seen in a real game: all of it, pictures in `docs/previews/djinn_grand_magic_6.jpg`. Your own eyes: anything of your own grand magic within 5 blocks fades, so the field stays visible.
- 2026-12-27, later: the owner found the grand magics worse in the game than in the films. Cause: the port drew smooth ribbons instead of the films' glowing blocks, and Baal and Vinea had lost their magic circle. REPLACED: all but Zagan's are drawn from blocks again (`DjinnSolid.block`, `link`, `seal`): Amon a block sun and block flames, Focalor seven tornadoes that become one (no more spirals), Zepar a giant gong struck by the titan's axe, Baal a cloud and block bolts, Vinea a block sea with two sea dragons. Film: `docs/previews/djinn_grand_magic_6.mp4` (`CLIENTSHOT_VIDEO=grand`).
- Shared fix: themed particles that sink into the ground keep their light instead of turning black (`FxParticle`).
- Worst case: 1,396 quads for one Djinn, tested on every tick of the grand magic. 1,481 tests passed (Djinn, relic, particle, fx, safety, source scans); the whole suite was not run.
- NOT measured: frame rate on a graphics card. NOT tried: several players. Sounds checked for size and level only, not by ear.
- PREVIEW ONLY: a third look for all 36 tiny Djinns (`tools/tiny_djinn/mini.py`, `docs/previews/tiny_djinn/v3/all36.png`). Their hand-held weapons were redone on the owner's wish (`tools/tiny_djinn/arms.py`, `weapons_1.jpg`, `weapons_2.jpg`). Waits for the owner's yes, then it is wired in `TinyDjinnAssets` with the old figures behind `djinnLookClassic`.
  Looks of Baal, Zepar, Paimon, Dantalion's fan and Glasya-Labolas's ogre tribe come from search results that quote the English Magi wiki (its pages refuse automated reading); the Japanese search had no looks. For
  Furfur, Gusion, Alloces, Belial and the 17 custom ones no look was found: they follow the old legends of the name and `docs/owner/djinn_concepts_proposal.md`.

## Latest, for the cloud chat "Djinn research and rework" (2026-12-26)

This branch is a shared work bench: `claude/lane-djinn`. The owner allowed pushes to GitHub, **but not into the mod**: do not merge it into the main or release branch, and
publish nothing, until the owner says so. Commit messages here carry `[no-build]`, so no mod file and no release is made. The PC session pushes here; fetch before you work, and use
your own branch for edits so we do not overwrite each other.

- **Owner's wishes, newest first:** section 13 of `docs/owner/prompts/djinn_rework_prompt.md`. **Look, sound and lag rules:** `docs/owner/prompts/MAGIC_VFX_AND_SOUND_RULES.md`.
- NEW: Baal (lightning) and Vinea (water) act out their element while putting on and taking off the equip (`DjinnActBaal`, `DjinnActVinea`; shared drawing in `DjinnSolid`).
- NEW: worn, Baal crackles and every blow throws lightning. Vinea has two whipping water arms (looks only, no damage: the owner has given no numbers).
- NEW: Vinea swims through the air with a fin on each foot. REPLACED: her fin wings.
- NEW: six custom sounds, made by `tools/audio/djinn_act_sounds.py`. Version 1 was turned down by the owner: the lightning sounded like thunder, the water hurt the ears (the bubbles
  rang 30 times too long, a shrill whistle). Version 2: sharp arcs, and quiet splashes. The owner has not judged version 2 yet.
- REPLACED: the bubbles, snowflakes and flat bolts. True cause: `UpgradeParticleOptions.dust(rgb)` picks its picture by colour (blue = bubble, pale blue = snowflake), and the tiny Djinn
  used it. It now throws its own element (`TinyDjinnFx.dust`: spark, droplet, else a plain mote). Rukh birds only come at the summoning. The panel is small and sits above the hotbar.
- SEEN in a real game (GitHub run of 088fb2eeb, pictures in `docs/previews/ingame/system_djinn_*`): the acts, the worn crackle, the swimming, the bolt, the panel; no bubbles, snowflakes or
  big glows any more.
- LAG, measured on GitHub (no graphics card): 9 to 10 ms a frame without a Djinn, Baal 13 to 17 ms, Vinea 13 to 16 ms. The much worse numbers from the PC (53 to 75 ms) were taken while it
  was busy. The one hot spot of ours was the panel, 11 to 12% of the time, because it sent each fill by itself; it now goes out in one batch. Not measured on a real graphics card.
  Test again with the commit tokens `[no-build] [clientshot] [shot-djinn-lag]` (lag only) or `[shot-djinn]` (all pictures).
- **The owner wants no Minecraft opened on the PC any more** (it slows it down). Do not run `runClient` there without asking.
- Checked: compiles; all Djinn and sound tests pass. 12 other source tests failed on this PC only because the test copy has no `docs/` (10) or has Windows line ends (2).
- NOT checked yet: swimming, fins, water arms, the new effects and the small panel have not been seen in the game. Frame rate not measured.
- Next: film these two, then previews of Amon, Focalor, Zagan and Zepar.

## Slice 0: audit

Pictures looked at: offline renders only (`docs/previews/djinn36/agares_sheet.png`, `docs/djinn_weapon_previews/sheetA.png`, `djinn_gui/phases_baal.png`,
`djinn_look/djinn_elements.png`, `tiny_djinn/contact_front_side_cast_1.png`). **No Djinn has been seen in a real client yet**: the scene exists
(`client/debug/DjinnShots.java`, token `[clientshot] [shot-djinn]`) but it only runs in CI, after a push.

### Looks

| Part | What the pictures show | Verdict |
|---|---|---|
| Weapons | The silhouettes differ, but the 18 on sheet A carry nearly the same dressing: spiked ring, ribbons, spiked collar, spiked pommel | Biggest gap. Keep each shape, replace the shared dressing with parts of its own |
| Armour (Agares) | Strong shape, rounded and smooth rather than blocky; the dark form is mostly the same mesh in black | Upgrade: blockier, own dark details |
| Tiny Djinns | Blocky, characterful, tell each other apart | Keep; make the Lesser Summon do more |
| HUD panel | Good frame and portrait. Bars have no labels or numbers, "Maso" is not explained | Upgrade (slice 1) |
| Cast effects | One per element. Strength impact and strike are the same picture; wind impact is almost invisible | Upgrade with the look groups |
| Menu | None | New (slice 4) |
| Seal icons | Not looked at | In the client scene |

### Section 3's problems, checked in the code

| # | Result |
|---|---|
| 1 wiki numbers | True, and on two pages (05 and 32). Real numbers: light 2,000-5,000, dark 4,000-7,000 (`DamageScaleEvents` passes grade 1 or 2 only; the 6,000 Genesis base is never used). "x25 and half damage" is true (`PowerConfig`), but the per-hit limit is applied after it |
| 2 twelve seals | True (`spec_adv.py:299`, `spec_q_bosses.py:151`) |
| 3 bind failure | True, no warning. It takes half the PRICE (12.5% of current EP), not half the EP as the brief says |
| 4 trust part-time | True, in three places, not one: dismiss, a new Lesser Summon, and logout/death |
| 5 hard-coded text | True: 73 `Component.literal` calls |
| 6 advancements | True: `relics/djinn`, `relics/djinn_seals` |
| 7 admin commands | True |
| Dark Djinn explained? | Not on any wiki page |
| Evolved / Ultimate Djinn skill | None found in `WeaponSkill` / `WeaponSkillRules` |

## Slice 3, first part (no owner's yes needed)

- REPLACED: wiki pages 05 and 32 (true numbers; steps, prices, trust, assimilation, dark Djinn, sharing).
- REPLACED: trust time under 30 s is kept over a dismiss, a new summon, logout and death. It still resets when the Djinn is released. A bug fix, so no setting.
- NEW admin commands: `/multiverse djinn trust <player> <0-100>`, `assim <player> <0-100>`, `cooldowns clear <player>`.
- KEPT: every price, limit, id, saved value and asset.
- COST: none per tick, no packets, no entities.

- REPLACED text: "Twelve Seals of the Djinn" is now "The First Twelve Seals" (advancement and both quests; same ids, same criteria).
- NEW advancement `relics/djinn_seals_all` "Every Voice Answers": all 36 seals, held at any time. It gives no XP until the owner names a number.
  `gen_advancements.py` could not run on this PC (it does not know the vanilla items here), so the JSON was written by hand and compared with
  `build_json(spec)`: equal for both files.

Still to do in slice 3: language keys for the hard-coded text, Seal and vessel tooltips, `say` and `hints reset`
(they belong to slices 5 and 6).

## Slice 1: the panel (the owner said "it's good", 2026-12-25)

- REPLACED (default): the three unnamed bars, the "Mastery" figure and the second timer bar. Now: Magicules, Strain and Trust by name and number, notches where
  Full Equip (40) and Extreme Magic (70) open, and one next-step line that follows `DjinnPhaseRules.request`. Same size as before.
- KEPT: the frame, medallion, colours and every other part; config `style = "UNNAMED_BARS"` gives the old bars, `CLASSIC` the small bar.
- "Strain" is assimilation. COST: no packet, no tick work; the text is built only when it changes.

## Seen in the real client (CI run on 798a07c60, 2026-12-25; server smoke test passed)

46 pictures in `docs/previews/ingame/system_djinn_*.jpg` on this branch: the seals, and Baal, Amon, Vinea, Zepar and Agares in nine moments each. Still pictures only:
no movement, sound or multiplayer.
- Panel: works for all five and in the dark form. Fixed after the pictures (not seen again yet): the time of the Lesser Summon ran off the frame, the bar names
  were too dim, "Next step at Trust 70" did not say what for, the charge line said "0s".
- Panel place: at TOP_LEFT (the default since 5.24.0) it covered the health, food and magicule HUD. REPLACED (the owner: "yes, just below them"): it starts below
  the bars; where the skill slots leave too little room (GUI height under 314) it is drawn at 3/4 size beside them. A panel moved with F9 stays where it is.
- "The First Twelve Seals" and "Every Voice Answers" are both granted. The mission system adds 5 gold stars to each by itself.
- Armour, old look: smooth and round beside the player, as in the audit. Dark forms are nearly black and look alike.
- Effects still flat pictures: lightning marks, bubbles, drops (Zepar, a Strength Djinn, throws red drops), smoke, stars. Amon's change shows a flat smoke cloud.
  The charge of an Extreme Magic whitens the whole screen.
- Scene faults, not the mod's, corrected in `DjinnShots`: it played in creative, where the Djinn weapon is never given (so the player held the katana), and it
  copied the katana for each Djinn, so the God of Order came for it and spoiled Amon's pictures.

Second run (e9dce2384, 2026-12-25; server smoke test passed): the panel stands below the bars and beside the skill slots in every picture, its text stays inside, and
the player holds the Djinn's own weapon from the Half Equip on. The God of Order stayed away. The window of that run is 960 x 540 at GUI scale 2, where the 3/4 size
makes the letters a little uneven; at GUI scale 4 (a 1080p screen) every pixel is a whole number of pixels. Not seen: that scale, F9 dragging, movement, sound.

## Slice 2, first two: Baal and Vinea (the owner: "Yes, both", 2026-12-25)

- NEW armour: `djinn/n_baal`, `djinn/n_vinea` (1,494 and 1,416 quads) with their skins, the files of the approved videos byte for byte, written by
  `tools/relics/djinn_blocky.py`. Made by script: the fallback of the Blender rule, not modelled by hand.
- NEW summoning: `DjinnAct` with `DjinnActBaal` and `DjinnActVinea`, the numbers of `tools/blender/djinn/act_<id>.py`. Bolts, water, drops and rings are solid
  blocks (`DjinnSolid`), no flat picture. The arms move (PlayerModelMixin), the weapon grows out of the hand and leaves last (new ItemInHandLayerMixin), and the
  player's own eyes see the bolts and the water too (`DjinnActClient`).
- REPLACED for these two only: the shared fly-in, flare, dust ring, forging picture and Rukh burst on Half and Full Equip. Sinbad's boss plays the same acts.
- KEPT: the old armour (fallback, and `djinnLookClassic`), every Dark Djinn's armour and effects, the sounds, the weapons, all numbers and timings of the rules.
- Differences from the videos: the lance is held straight ahead and points at the sky (the game's own grip); the wings beat with the game's flight.
- Known limits: with two empty hands after the dismissal the weapon is not shown leaving; a Full Equip pressed within 1.5 s of the Half Equip skips the rest of
  the arm's own dressing; with `djinnLookClassic` on, the old forging picture stays off for these two.
- For the next Djinn: put the armour in `djinn/n_<id>`, write one `DjinnAct`, name it in `DjinnAct.ACTS` and `relics/djinn/DjinnLook.actsItself`.

## Waiting for the owner's yes

- `docs/owner/djinn_summons.md`: one summoning idea for each of the 36, still to be agreed. Each one is shown as a video before it goes in.

**XP of "Every Voice Answers"**: none until the owner picks a number (the twelve-seal one gives 400).

Found on the way: `tools/gui/preview_djinn_gui.py` compiles the panel from the sources alone, and `Djinn` now reaches `BelialConfig` (NeoForge), so the tool
probably no longer runs. Seen in the copy, not tried on the tool itself.

## The owner's new wishes (voice, 2026-12-25; added to the brief)

1. **Armour and equip animation (slices 2 and 7):** redesign the armour style to match the mod's newest armours, and remake the equip and unequip animations.
   Show the owner a video, old beside new, before anything goes in. (They called it a recommendation, not an order.)
2. **Powers (with the look groups):** no flat PNG effects. Each power is real 3D and shows its element, aspect or concept in action.
3. **Tiny Djinns:** each one unique, with a real use. At the start they mostly hit with their own weapon, in their element's damage type; their
   abilities open with mastery. The mastery numbers and the damage are the owner's to approve.
4. **Voice lines (last, "towards the end", "maybe"):** research on video how each Djinn sounds in the anime, see which of the 36 can be found, then give
   them simple lines. This opens the brief's "no new audio" (section 7) again: ask about size and tool then. The lines and voices are our own; no clip
   of the anime and no copy of an actor's voice.
5. **Summoning (2026-12-25):** every Djinn's summoning acts out its own element or concept, weapon in hand (a music Djinn really plays; water is bent round
   the body). Sound effects come after all the reworks.

### In the real game, 2026-12-26 (this PC)

- TerraBlender 4.1.0.8 (Modrinth, owner said yes) lies in the test copy's `run/client/mods` only.
- First full recording: no crash; Baal and Vinea wear their armour, summon, and are dismissed with the weapon in hand.
- Found and changed after it (see the next recording): pale solids (lightning, foam) were shaded grey, now lit from above;
  `DjinnEngine.trail` and the flare at the end of a Maso put flat motes and an ice wall over the acts, now off for
  `actsItself` Djinns; the spark in Baal's fist was a box, now a small star; in first person the water keeps its distance.
- REPLACED (owner, by voice): the Djinn panel is about half as big and stands right above the hotbar (BOTTOM_CENTER is the
  default again). `DjinnScreenFx.reserve` tells the game how high it is, so item names and messages move above it.
- KEPT for the tiny-Djinn slice: the tiny Djinn's flat bubbles and snowflakes when it leaves; the Lesser Summon's flat flare.
- `djinn_render/djinn_full.sh` makes the full copy, runs the tests, and records.
- The owner's wishes of 2026-12-26 are section 13 of `docs/owner/prompts/djinn_rework_prompt.md`.

## Cloud session, 2026-12-26, branch `claude/djinn-cloud` (from the lane at a4baa51d1)
The owner said yes to "Film and previews". **Nothing here is in the mod or in a release; it waits for the owner's yes, Djinn by Djinn.**

- **Film of the real client:** the commit token `[shot-djinn-film]` (with `[no-build] [clientshot]`) films every tick of Baal and Vinea and joins them into `docs/previews/ingame/film_<djinn>.mp4`, name on top (`tools/ci/djinn_film.py`).
- **Previews of Amon, Focalor, Zagan, Zepar** (new armour, remade weapon, arrival, flight, dismissal). Made by scripts and rendered in Blender, not hand-modelled (rules 14/15).

| Djinn | Look | Arrives | Flies | Armour quads | Weapon quads |
|---|---|---|---|---|---|
| Amon | charred plate, white cloak, ram horns, braided beard, sun ring | sword driven into the ground, flames climb him, plates cool from red | fire jets from his feet, no wings | 1,674 | 1,092 |
| Focalor | jade plate, gold jewellery, hair of feathers | glaive spun overhead, a whirlwind lifts him, pieces circle and lock on | 14 loose feathers held by the wind, whirlwind under his feet | 2,274 (+13 x 54 for the repeated feather) | 1,230 |
| Zagan | bark plate, antlers, blossoms, cape of leaves | staff tapped once, roots climb, a bud opens into each piece | stands on an open flower, no wings | 2,586 (+13 x 54 for the repeated petal) | 1,492 |
| Zepar | wine-red plate, bone horns, gong on belly and back | three strikes, each ring of sound leaves a layer | bat wings, a ring of sound at every beat | 1,890 | 1,364 |

- Films and sheets: `docs/previews/djinn/preview_<id>.mp4` and `.jpg`.
- Files: `tools/relics/djinn_blocky_<id>.py`, `tools/weaponkit/djinn_four.py`, `tools/blender/djinn/act_kit.py` and `act_<id>.py`, `new_look.py` (stills). Run `djinn_blocky.py <id> <set>`, `djinn_four.py <set>/weapons`, then `film.py -- <id> new <set> <out>`
  (PART / PARTS split the pictures over several processes). Needs the pip package `bpy` and, on a bare Linux machine, `libegl1`.
- From the wiki: Amon's white cloth over back and arms and the third eye; Focalor's feathers, jewellery and marks under the eyes; Zepar's horns, bat wings and pot belly. Zagan's page has no written appearance: his look builds on the old set.
- Before they go into the game: Focalor and Zagan are heavier than Baal (1,494), so they need far-away versions and a frame-time measurement; the effects must fit the 600-quad rule of `MAGIC_VFX_AND_SOUND_RULES.md`. Sounds are not made yet.
- Weak spots of Baal and Vinea to fix after the owner has seen the film: Baal's own-eyes bolt is one thick ribbon, his worn crackle is hard to see; Vinea's water looks like smooth plastic and her drops like stones, the water arms are thin from far, a stray line under her in flight.

### Four stages (owner, 2026-12-26: every Djinn shows little summon, half equip, full equip, grand magic)
- Previews of the four and the real-game films of Baal and Vinea go through all of them. `film.py` holds the times, `tiny.py` the little Djinn (the mod's own model and clips), each `act_<id>.py` its grand magic. The arm is bent so the shaft crosses the fist (`act_kit.grip`).
- Owner likes the arrivals and the quality; Djinns with wings in the source keep them; not every Djinn has to fly (list offered in chat, not confirmed). Concept swaps for the 17 custom ones: `docs/owner/djinn_concepts_proposal.md`, waiting for a yes.
- Weak: the grand magics of Baal and Vinea are the old effects (flat bubbles and sheets, small zigzag pictures, blank last seconds). The four grand magics are over the 600-quad rule as drawn here and need a light version in the game. No sounds yet.

## 2026-12-27: grand magics, new weapons, new minis, first Blender armour
- **Grand magics** (in the code, six Djinns): `DjinnSolid` draws painted 3D billows, foam, flames and ribbons from `textures/entity/djinn/magic.png` (`python -B tools/relics/djinn_magic_atlas.py`). Magic circles are the drawn ones again. Amon keeps the block sun (owner), his fire is drawn flame. Zepar rings a giant gong. Ceiling: 1,400 quads at any moment (`DjinnActTest`). Film: `docs/previews/djinn_grand_magic_6.mp4`.
- **Weapons, PREVIEW ONLY** (waits for the owner's yes): `tools/weaponkit/djinn_all.py`, 36 recipes, at most 1,500 quads each. `docs/previews/djinn_weapons/{old,new}_all36.png`.
- **Little summons with those weapons, PREVIEW ONLY**: `tools/tiny_djinn/`, at most 175 cubes. `docs/previews/tiny_djinn/v3/`.
- **Player armour, PREVIEW ONLY, one sample (Baal)**: owner, 2026-12-27: "make the player versions in blender and of AAA souls like quality" (this goes before the blocky style note of rule 14 for these armours). `tools/blender/djinn/armour_kit.py` (plates, scales, horns, bake), `armour_baal.py` (recipe), `armour_look.py` (renders). 4,096 quads, one 1024 skin of 1.1 MB. `docs/previews/djinn_armour/baal_blender_sample.jpg`.
- **Rule from the owner**: the 19 anime Djinns keep element and look of Magi; only the 17 custom ones may get new concepts, at the same tier.
- **Size**: 36 armours at 1.1 MB are about 40 MB in the jar at a 1024 skin, about 10 MB at 512. The owner has to choose.

### Later on 2026-12-27: player weapons made anew in Blender (replaces the weapon preview above, which the owner turned down)
- **In the mod: all 36** (27 first, the other nine and the turning parts after the owner's yes, 2026-12-27). Solid blades, cutting edge on mesh -x (forward in the hand), bow strings on the archer's side, a hilt of its own for each. The old looks are in `weapon_meshes/classic_relic` and `textures/entity/weapon/classic_relic`, shown by `vassalForms.classicKatanas`. The `_dark` twins are unchanged. No damage, reach or cooldown was touched.
- Tools: `tools/blender/djinn/weapon_kit.py`, `weapons_all.py <out> [ids]` (DRAFT=1 is a quick bake), `weapon_look.py`, `weapon_sheet.py`, then `port_weapons.py <out> <ids>` and `tools/weapon_grip/grip_table.py --write`.
- Cost: 415 to 1,453 quads per weapon, one 512 skin and one glow skin (the old ones were up to 1024), no new draw calls, entities or packets.
- Seen in the real game (one player, software renderer): all 36 in a hand and in first person, `docs/previews/ingame/djinn_weapons_first_person.jpg`; scene `djinnarms` in `ClientShot`. Not seen: swinging, a real player's Equip, the dark twins beside them, frame time.
- Weak in first person: Furfur's bell, Vassago's fish head and Shax's fan run off the right edge of the screen.
- **Nine redone, second round** (owner: Amon must look like fire, Furfur smaller): `player_weapons_nine_redone.jpg`. **Turning parts** (`turning_parts.mp4`, made by `weapon_spin.py`) on Amon, Dantalion, Zagan, Buer, Crocell and Murmur: the game's own `orbit` lines (layer 3 and up), one or two extra draw passes a weapon, no packets or entities; the glow of turning parts is skipped on the low effect quality.
- `DjinnWeaponAssetsTest` now allows layers named by an `orbit` line, and Furfur's horn at 1.4 blocks (the owner asked for a small one; the others stay at 2.2 or more). Marchosias' third-person angle follows the forearm (55 to 135).

## 2026-12-27: Blender armours of Amon, Focalor, Zagan and Zepar (in the mod, owner: "Add the four armours")
- Owner: "Start those armours". Recipes `tools/blender/djinn/armour_{amon,focalor,zagan,zepar}.py`, new shapes in `armour_kit.py` (leaf, ring, disc, bloom, skull; `K.FALL` = how dark a plate gets towards its lower end), pictures `armour_look.py`, owner's sheet `armour_sheet.py` -> `docs/previews/djinn_armour/<id>_blender.jpg`.
- REPLACED: the blocky sets `djinn/n_<id>` of these four. The new sets are `djinn/b_<id>` with the skins `<id>_b_armor[_glow].png` (kind `DjinnLook.BLENDER`), same pieces, names and origins, so the acts, first person and the boss layer place them as before. KEPT: the blocky sets (client setting `djinnLook.djinnBlockyArmour = true`), the older ones (`djinnLookClassic`), every Dark Djinn, Baal's and Vinea's armour, all sounds, numbers and acts. No server code, no packet, no entity.
- Cost near: Amon 4,935 faces, Focalor 5,841 (his one `feather` is drawn 14 times), Zagan 5,072 (14 petals), Zepar 5,042; the lit part of a plate is drawn twice while it is hot (arriving). Light version: each piece's quads are sorted by size when loaded and only the largest, 85 % of the surface, are drawn (about half: Amon 2,548, Focalor 2,540). It is used beyond 24 blocks and for every wearer after the 4th in one frame (2nd at the low effect quality); nothing beyond 48 blocks. Worst case: your own body and 4 others in full, about 29,000 faces, about 2,600 for each further one within 48 blocks.
- Size: about 2.9 MB of skins, 4 MB of mesh text (packed in the jar). Skin 768 (baked at 1536).
- Test: `DjinnActTest.theBlenderArmourFitsTheActsAndHasALightVersion`. Pictures: `[shot-djinn]` now also takes `system_djinn_far_<id>_0/1` (the light version from 26 blocks).
- Sources: Amon, Focalor and Zepar from `docs/sinbad_boss_lore.md` (Magi); Zagan has no written look there, his builds on the set the owner liked.

## 2026-12-27: PAUSED (owner, through the main chat: push what there is, then pause)
- Done: the 36 little summons, the 36 player weapons and the staffs' turning parts; main 7.64.0 merged in, the old weapon looks moved to `src/classic`; the Blender armours of Amon, Focalor, Zagan and Zepar wired in.
- Half done: the real-game picture run of the four armours was stopped for the pause. Seen: Amon, Focalor and Zagan from the front, from behind and in the acts (`docs/previews/djinn_armour/in_game_amon_focalor_zagan.jpg`). NOT seen: Zepar in the game, the flights with the new sets, the light version from far away, the set on a boss; no frame time measured.
- Next step: run the scene for `CLIENTSHOT_DJINNS=zepar,amon,focalor,zagan` (it ends with the flights, `system_djinn_far_*` and the frame-time part), look at it, then Baal's own Blender armour (preview shown, no answer yet) and the other 31 armours in batches, previews first.

## 2026-12-27: the four sets seen in the game (main chat, 7.66.0)
- `[shot-djinn]` on the merged code: Zepar, the flights, first person and the light far version of all four look right (`docs/previews/djinn_armour/in_game_four_sets_7_66.jpg`). Mean frame 9.5 to 9.9 ms in the first two steps of the speed part, 11.5 to 12.9 in the third, 13.6 to 17.6 in the fourth. Still not seen: a set on a boss.

## 2026-12-27: going on (owner: "keep going")
- **The four armours in the mod, checks finished** with the pictures and the log of main's own client run (7.66.0): Zepar front, back and Half Equip, the flights of all four and their light version from 26 blocks look right. Mean frame in that run (a test server, not a player's PC): nothing worn 9 to 10 ms, step 3 11.5 to 12.9 ms (Baal's older set 11.3), step 4 13.6 to 17.6 ms. Still NOT seen: the sets on the Sinbad boss, several players at once.
- **Next four, previews only, nothing in the mod yet**: Valefor (4,641 quads), Vepar (4,530), Crocell (5,232), Furfur (5,507); recipes `tools/blender/djinn/armour_<id>.py`, sheets `docs/previews/djinn_armour/<id>_blender.jpg`. Skins 768. The limit in `DjinnActTest` is 6,000.
  Looks from Magi (`docs/sinbad_boss_lore.md`, English wiki): Valefor's nine-tailed white fox with eyes on the palms and the red jewel; Vepar's feelers, moth wings, earrings and ring; Crocell's horned crown, jaw guard, cheek stripes, furry ears and gold bracelet; Furfur's upright antlers, black hair and silver necklace. Invented here where the wiki is silent: Valefor's mask, keys and foxfire, Vepar's ring of swords (from her spell Vepar Istella), Crocell's ice wings and cape, Furfur's raven wings, moon and bells.
  Valefor's old cloth wings make way for eight of his tails (the piece `wing_in`, so they sway with the wing beat); the ninth is the tail chain.
- These four have no act of their own, so they are built for the shared places of `DjinnArmorLayer` (`armour_kit.back()` turns a place on the body into the wing piece's space; `armour_look.py` REST shows them the same way). `DjinnAct.of` is null for them: check that path when they are wired in.
- If the preview renderer dies with "Illegal instruction": the machine changed; set `MESA_SHADER_CACHE_DISABLE=1`.
- Next: the owner's yes for these four, Baal's own Blender armour (preview shown, no answer yet), then the other 27 in batches, previews first.

## 2026-12-28: calmer armours, player-sized weapons, real thunder

The owner: the armours look too high-def, not every one should have a circle or wings behind it, the weapons are ginormous, take the weapons from the anime, and Baal's sound got worse.

**The look (every armour from now on):** `K.PLAIN = True` in `tools/blender/djinn/armour_kit.py`: a 384 skin (was 768), flat steps of light, no grime, no engraving, fewer quads (new ones 1,805 to 2,875 near). Every armour is
drawn after its own picture on the English Magi wiki (looked at, never committed).

**What stands behind a Djinn** (one thing each, only what Magi shows):

| Djinn | Behind him | Weapon in Magi |
|---|---|---|
| Valefor | nine fox tails | none (hands, palm eyes) -> the mod's: one fox-fang dagger |
| Vepar | moth wings | slim gold sword with a red diamond in the guard (Vepar Istella) |
| Crocell | nothing (the mane) | very long thin saber |
| Furfur | ragged bat wings, thin tail | curved sword |
| Baal | nothing; wings only when he arrives or flies | straight sword, scaled claw guard |
| Amon | white cloths | black greatsword with flame |
| Vinea | nothing (the moon passes) | broad sword, crystal ball in the guard |
| Focalor | black feather mantle; opens in flight | none (tornadoes from the palms) |
| Zagan | plume of great leaves | long spear with a leaf blade |
| Zepar | bat wings, tail | none (voice) |
| Paimon | feathers on the body | fan that becomes a trident |
| Agares | flame ring (the only ring) | sword; huge claw arm |
| Alloces | nothing (plate) | lance |
| Barbatos | lion mane; small wings at the ankles | long spear |
| Belial | dragon bones | great black sword, scythe |
| Dantalion | long hair | fan |
| Glasya-Labolas | cape, half sun | poleaxe |
| Vassago | feathered angel wings | wavy greatsword |
| Gusion | no picture found | no picture found |

- Amon's sun ring, Zepar's gong, Focalor's wind ring, Vinea's moon and Baal's drum wheel show for two seconds while he arrives, then go (`DjinnAct.passes`). `djinnBlockyArmour = true` keeps them and brings back the older armours.
- **Weapons:** `LEN` in `weapon_kit.py` holds how long each one looks (1.1 to 2.2 blocks; they were 2.2 to 3.5), light and dark, all 36. Only the `place` line changed: damage, speed, reach and cooldowns are the same.
  Vepar, Crocell, Furfur and Valefor have new models; the old ones are in the Classic Looks add-on. Their `kind` in `DjinnWeaponRules` stays (the damage hangs on it); the swing files follow the new shape (`DJINN_REMADE`). The dark twins keep their old models and swings.
- **Baal's sounds** are Minecraft's own thunder and trident thunder now (`sounds.json`, no files of ours), with the lightning impact under the strike of the Extreme Magic. No other Djinn got a new sound.
- Amon, Focalor, Zagan and Zepar were baked again in the same calmer look (Zagan with the plume, Focalor with shorter black feathers).
- Worst case for one wearer: 4,863 quads near (Zepar; it was 5,841), under 60 % of that past 24 blocks, no entities, no new packets; one more sound per Extreme Magic of Baal.

- Under a closed Blender armour only the head keeps the glowing rune paint; on the body only scraps of it showed between the plates. Baal leans into his flight and his wings open only then.
- Seen in the real game (one player, software renderer): see `docs/previews/djinn_armour/eight_calmer_in_game.jpg`. Mean frame there, nothing worn 11.6 to 28 ms (noisy), Vepar 11.9 to 19.3, Furfur 11.1 to 17.0. Not seen: a set on a boss, several players, a real graphics card; the sounds cannot be heard here.

- **Preview only, not in the mod:** Baal's own Blender armour and sword after Magi's picture (`armour_baal.py`, `weapons_all.py` baal; `docs/previews/djinn_armour/baal_blender.jpg`, 3,500 quads). To wire him in: `DjinnActBaal` has no place for a tail yet, his wheel, drums and wings come from `n_baal`, and the sword must go through `port_weapons.py` with the swing file and the grip of a sword.

Still to do in this look: the other Magi Djinns (Vinea, Paimon, Agares, Vassago, Barbatos, Gusion, Dantalion, Alloces, Glasya-Labolas, Belial), then the 17 customs; weapons of the table that are not remade yet.

## 2026-12-28, later: built from blocks again (this replaces the "calmer" Blender look above)

The owner on the smooth sets: "You went from having a cool looking one to choppy looking", Baal "looks hideous"; "it needs to have the same design the original had, with the actual Minecraft blockiness of it, but I do like the new design, his claws, his tail and stuff ... of the same quality that the current game version had. That applies for all of them."

- **How:** `python3 tools/relics/djinn_blocky.py <id>2 <armour out> <weapon out>` writes the second look (`djinn/b_<id>/`, 384 skin) from `tools/relics/djinn_blocky_<id>2.py`, with the same cube kit and hard pixels as the `n_` sets. Baal, Amon, Focalor, Zagan and Zepar
  start from their `n_` set and add what Magi shows; Valefor, Vepar, Crocell and Furfur had no blocky set, so theirs are new. Shared hands, feet and hair: `djinn_blocky_parts.py`. New in the kit: scales, stripes and strands as pixel patterns, `limb` (tails, horns), `sheet` (a wing as one cut-out picture), `weapon`.
  These are models written by a script, not made in Blender or Blockbench.
- **New parts:** Baal scales, claws, tail; Amon red mane, claws; Focalor long dark hair, black feather mantle, talons; Zagan leaf plume instead of the arch, root claws; Zepar mane, shaggy arms, claws; Valefor nine fox tails; Vepar moth wings; Crocell tiger stripes, mane, horn; Furfur antlers, bat wings, tail.
- **Weapons:** the same nine are block-built too (198 to 522 quads). Baal's lance is a straight sword now (as in Magi), so it swings like a sword (`DJINN_REMADE`) and is called Baal's Thunder Sword; his `kind` stays a lance, so no number changes.
- **Replaced:** the smooth Blender bakes of the eight armours and the weapons above; their recipes stay in `tools/blender/djinn/`. `djinnBlockyArmour = true` still shows the first sets.
- `DjinnActBaal` draws his tail (five links and a tip) from the Full Equip on, only near by.
- **Cost near one wearer:** 1,384 (Vepar) to 3,774 quads (Zagan, 14 petals counted), all less than the smooth sets (up to 4,863); 650 to 1,694 past 24 blocks. Measured in the client with Baal on: mean frame 13.1 to 15.1 ms, with nothing on 12.8 to 14.2. No new entities or packets.
- **Seen in the real game** (one player, software renderer): `docs/previews/djinn_armour/blocks_in_game_{1,2}.jpg`. Not seen: several players, a real graphics card, a set on a boss; the dark twins and the inventory icons still show the older weapons.
- The owner said yes to these nine on 2026-12-28 ("Merge the nine").

### The other ten anime Djinns, the same way (2026-12-28; the owner: "Now do the rest of the anime Djinns the same way"; NOT yet approved for the merge)

- **Sets** (`djinn/b_<id>/`, 384 skins, recipes `tools/relics/djinn_blocky_<id>2.py`, written by a script, not Blender or Blockbench). Vinea starts from her `n_` set; the nine others are new and are drawn by the general `DjinnArmorLayer`:
  Vinea long blue hair, tiara, scales, ribbons (fins and passing moon kept); Paimon feathers on the body, no wings; Agares one beast arm, the ring with three flames (the only full ring), clawed tail; Vassago half black half white, feathered wings;
  Barbatos white mane, fur, metal beast legs, wings at the ankles, tail; Gusion hood, mirror mask, a mirror on the left arm (own idea: no picture of him was found); Dantalion ribbed ram horns, long hair, hood, black ribbons; Alloces black spiked plate, nothing behind him;
  Glasya-Labolas officer's collar and corset, greatcoat, half a sun; Belial (after the owner's notes in `docs/belial_rework.md`) long white hair, two eyes on the forehead, four arms, jagged black wings, gold jewelry, dragon bones, a pale scythe. Study source: the English Magi wiki pages of each.
- **Weapons:** Vinea a waved greatsword with the crystal ball (was a trident), Paimon a fan opened into a trident (was a glaive), Vassago a flamberge (was a scythe), Agares a sword (was a harpoon), Glasya-Labolas a sun poleaxe (was claws), Barbatos a bow of his spear's blades,
  Gusion a mirror rapier, Dantalion a fan staff, Alloces a lance-like longsword, Belial his scythe (`djinn_weapon_belial_scythe`). Five got new names. Vinea, Vassago, Agares and Glasya-Labolas swing like what they look like now (`DJINN_REMADE`), with the reach they had; `kind` and every number stay.
  Glasya-Labolas' poleaxe is two-handed in Better Combat, the claws were not.
- **Replaced:** what these ten showed before (`u_` sets, Vinea's `n_`, Belial's bone set) stays in the mod and is shown with `djinnBlockyArmour = true`; the weapon looks of the first version stay in the Classic Looks add-on.
- **Cost near one wearer** (limit 3,600 per set): Gusion 1,074, Glasya-Labolas 1,278, Agares 1,560, Alloces 1,566, Dantalion 1,668, Vinea 1,734, Barbatos 1,812, Vassago 2,304, Paimon 2,580, Belial 2,610 quads; 519 to 1,357 past 24 blocks. No new entities or packets.
- **Seen in the real game** (one player, software renderer): `docs/previews/djinn_armour/blocks_in_game_{3,4}.jpg`; Barbatos' bow got more metal and leaves after that picture. Not seen: several players, a real graphics card, a set on a boss, the poleaxe swinging; dark twins and inventory icons still show the older weapons.
- **Light fixed for all nineteen block-built sets and weapons (also the nine already released):** the kit wrote the normal of every box pointing inward, so the game lit each face as if it looked the other way. `RemadeWeaponsTest` found it on Belial's scythe. Shapes and skins did not change. The older `n_` sets (`djinnBlockyArmour = true`) still have the old light.

### The 17 custom Djinns, the same way (2026-12-28; the owner: "Now do the 17 custom Djinns the same way" ... "Continue"; the yes for the merge: "Merge the 17", 2026-12-28)

- **Sets** (`djinn/b_<id>/`, 384 skins, recipes `tools/relics/djinn_blocky_<id>2.py`, written by a script, not Blender or Blockbench). They are not in Magi; element, name, weapon type and every number stay, only the look is new. Each has a silhouette of its own; only Haagenti has wings, nobody has a ring:
  Marchosias a wolf's head as a hood, ruff, ribs of embers; Sitri a rising half sun, long hair, white robe, leopard pelt; Bifron a second face on the back of the head, forked horns, storm rods; Bael closed crown, beard, ermine and red mantle; Shax a dove's hood, a cloth over the mouth, a cloak of feathers, a bell without a clapper;
  Buer a lion's mane of leaves, healer's apron and flasks, one spoked wheel on the left shoulder; Andrealphus the peacock's train and crest; Kimaris a war-horse's chamfron, barding, hooves; Amdusias one horn, a conductor's coat with a stave of light, organ pipes; Decarabia a crab's shell with a star, eyestalks, one great claw;
  Seere turban, vest, wide trousers, curled shoes, a long scarf; Andromalius a judge's hood with an eye, a snake round the shoulders; Haagenti bull's horns, bronze plates, flasks, short copper wings; Furcas an old knight with a white beard, icicles, a ragged cloak; Balam a ram's head and a bull's head on the shoulders, a crown of flame;
  Camio a crow's hood and feathers down the arms; Murmur a skull with a crescent, ribs, a drum on the hip.
- **Weapons** (same types, sizes and grips as before, 222 to 576 quads): ember claws, dawn bow, storm glaive with a blade at each end, crown claymore, feather fan, wheel staff, starfall lance, horse-head lance, alicorn rapier with a lyre guard, crab pincers, swift sabre, seeker spear, bull cleaver, winter halberd, three-flame trident, quill staff, death drum mace.
- **Replaced:** the look these 17 showed before (`u_` sets) stays in the mod and is shown with `djinnBlockyArmour = true`; the weapon looks of the first version stay in the Classic Looks add-on.
- Under the plates: a sleeve in the set's own colour, and the skin's outer layer (jacket, sleeves, trousers) is not drawn while a Full Equip of the second look is on
  (`DjinnActClient.underArmour`). It showed through between the rows as thin strips of the player's shirt. This goes for all 36 Djinns.
- Cost: 1,104 (Seere) to 3,276 (Camio) quads close by, 429 to 1,206 far away; the weapons as above. Same limits as before: four wearers in full, the rest light, none beyond 48 blocks. No new entity, packet or particle.
- Seen in the real game: all 17, Half Equip, Full Equip from the front and the back, and the player's own eyes (`docs/previews/djinn_armour/custom_in_game_1..5.jpg`).

### The 17 custom Djinns: weapons from Blender, a hold you can see, a summoning move each (2026-12-28; the owner: "Add weapons and moves"; the yes for the merge: "Merge the 17", 2026-12-28)

- **NEW, weapons made in Blender** (`tools/blender/djinn/weapons_all.py`, baked, 512 skins, 791 to 1483 quads; put in with `port_weapons.py <dir> <ids>` run by Blender's Python). They replace the block-built weapons of the paragraph above, which the owner turned down;
  the first looks stay in the Classic Looks add-on (`vassalForms.classicKatanas`). Element, name, weapon type, length, reach, damage and price did not change. Balam keeps the idea of his first Blender weapon.
- **NEW, the hold in the own view** (only these 17): higher and larger, the whole weapon on the screen. The item json's `firstperson_*` and the mesh's `fpgrip` line come from `weapon_eyes.py: fit`. `DjinnFirstPerson.closesRound`: arm, vambrace and gauntlet are drawn with the fist round the grip and swing with the weapon,
  and the gauntlet is shown in third person too. Marchosias' claw is a gauntlet itself, so no second hand is drawn. The anime Djinns' own view is unchanged; the owner wants to see that first. The classic looks of six weapons got an `fpgrip` line so that they stay on the screen in the new hold.
- **NEW, a summoning move each**: `assets/anime_multiverse/djinn/summon_moves.txt` holds all 17 (Half and Full Equip: where the hands go, crouching, kneeling, turning, rising; where the plates come from; how the element moves). `DjinnMove` plays it, `summon_film.py` films the same file offline.
  The weapon grows out of the hand, the tail grows last. Sneaking, riding, gliding and swimming bodies keep their own pose; a walking player keeps the legs; a blow keeps its swing. The element is one small pixel picture per Djinn (`textures/entity/djinn/summon.png`, `summon_film.py ... atlas`).
- **REPLACED:** for these 17 in their light form the shared flare, ring and forging on Half and Full Equip (`DjinnLook.ownEntrance`) and the shared ring of light when the armour is put on. The sounds stayed.
- **KEPT:** the shared assembling for Dark Djinns, bosses, `djinnBlockyArmour` and `djinnLookClassic`; the shared shattering when the armour is taken off (no move of its own yet); the acts of the anime Djinns; the little summons' own weapons.
- **Cost:** no entity, packet or server work is added (the server sends less: no flare). Client, worst case: 34 pictures of 2 quads round one wearer for 3 seconds, only within 24 blocks and only for the wearers drawn in full (four and yourself); no allocation per frame.
- **Admin test:** `/multiverse djinn grant @s <id> bind`, then `/multiverse djinn phase 1`, `2`, `3`, `0`. Pictures: `CLIENTSHOT_SCENE=djinn CLIENTSHOT_VIDEO=moves CLIENTSHOT_DJINNS=<ids>`.
- `DjinnMoveTest`: 17 different moves, each takes hold and lets go, every plate arrives before the end, the drawn fist lies on every grip. `GripTableTest` reads the weapon files once now (it read all of them sixty times).
- The sparks the server put in front of the chest every 8 ticks (`DjinnEngine.trail`) are left out for these 17 in their light form: on the sound and lightning Djinns they piled up to a white patch over the armour. The sparks at the body and feet stay.
- **Seen in the real game** (one player, software renderer): all 17, both moves from the front, the own view and one blow (`docs/previews/djinn_armour/moves_in_game_1..5.jpg`).
  Not seen: several players, a real graphics card, the left hand, walking while the move plays, the sounds. Small leftover: during a blow Marchosias' claw shows the closed back of its cuff for a moment. Dark twins and inventory icons still show the older weapons.

## The dark weapons and the inventory icons (owner, 2026-12-28: "Now fix the dark versions and the inventory icons")

- **REPLACED: all 36 dark Djinn weapons, and NEW: the dark canon Belial scythe** (it had only a flat icon in the hand). Each has the model of its own light weapon: black metal, gold edge and trim, deep cloth, and it burns in the
  Djinn's own colour. Same hold, own view and swing as the light one. `python -B tools/blender/djinn/dark_weapons.py <out>` recolours the light skins (the light models are the Blender ones of the 17 customs and the block-built
  ones of the anime Djinns; nothing was modelled anew), `--port <out> <icons>` puts them in. Run both again after a light weapon changes; `DjinnDarkBudgetTest` fails until then.
- **REPLACED: 74 inventory icons** (light and dark), 32 x 32, drawn from the models by `tools/blender/djinn/weapon_icons.py <weapon dir> <out> <ids>`. The old ones were 16 x 16 and most showed the weapon of before.
- **CHANGED: no enchantment shimmer on any Djinn weapon** (`DjinnWeaponItem.isFoil`): it lay purple over the icons and the black metal. The engravings themselves are untouched.
- **KEPT**: the energy that runs up a dark weapon, the trail of its swing and its particles (`GodMeleeBRender.entry`, `visual_upgrade/*_dark.json`). Left out in the new look: the pieces that circled it and the halo shell.
- **KEPT in the add-on Classic Looks** (`vassalForms.classicKatanas`): the old dark weapons with their pieces and halo (`up/`), the plain ones before them, and the old icons (`textures/item/classic_relic`). About 40 MB of files left the main mod.
- Names that no longer fitted: Baal's Black Thunder Sword, Vinea's Drowned Greatsword, Paimon's Black Feather Fan Trident, Vassago's Black Abyssal Flamberge, Agares' Drowned Riptide Sword, Glasya-Labolas' Eclipsed Sun Poleaxe,
  Furfur's Black Resonance Saber, Valefor's Black Stormheart Dagger, Vepar's Black Wreckwater Sword, Crocell's Black Frost Saber.
- Better Combat: the eight dark twins whose shape changed swing like their light ones, with the same reach. Damage, price and cooldowns are untouched.
- Cost: at most 1,483 quads for a dark weapon (2,295 and up to 12 turning pieces before), and its glow a second time for the running energy, up to three more times during a swing; no glow beyond 24 blocks. No packets, no entities.
- Test: `/give @s anime_multiverse:djinn_weapon_<id>_dark`; pictures with `[shot-djinndark]`.
- The light under a dark weapon's glow is painted dark, because the game adds the glow on top (twice where the energy runs): painted bright it burned out to white.
- **Seen in the real game** (one player, software renderer): all 37 dark weapons in the hands of stands and in the own view, all 72 icons in the bar, and the old look with its old icons. Not seen: several players, a real graphics card, the trail of a swing.
- The Dark Djinns' armour is unchanged.
- Pictures: `docs/previews/djinn_armour/dark_weapons_1..3.jpg`, `dark_weapons_in_game.jpg`, `icons_new_over_old.jpg`. Jar: about 6.8 MB of dark weapons in the main mod now, about 22.8 MB of old ones moved to the add-on.
- `visual.djinn_dark_weapons` (server self-test) checks the new files and that the old upgraded meshes stay out of the main jar.
- Approved by the owner for the merge on 2026-12-28 ("Merge the dark weapons and icons").

## The own view of the anime Djinns' weapons (owner, 2026-12-28: "Yes please" to "raise the low weapons and show you pictures before anything goes in")

- **CHANGED: the hold in the own view of 20 weapons, light and dark** (the 19 anime Djinns and the canon Belial scythe): the same one the 17 customs have, higher and larger, the whole weapon on the screen, with the gauntlet closed
  round the grip. Before, only their tips showed. Written by `tools/blender/djinn/port_weapons.py --hold <id> ...` (Blender's python): the item json's `firstperson_*` and the mesh's `fpgrip` line, for the old looks in the add-on too.
- **KEPT**: the third-person hold, the models, damage, reach, price and swings. With the classic looks on, the old weapons are raised as well and no fist is drawn round them.
- Cost: nothing new for the anime Djinns' weapons themselves; in the own view the player's own arm (one box and its sleeve) is drawn with the armour, only for the player who holds it. No packets, no entities.
- Test: `DjinnMoveTest.theFistOfTheOwnViewLiesOnTheGrip` checks all 36, light and dark. In the game: `/give @s anime_multiverse:djinn_weapon_<id>`, with the arm `/multiverse djinn phase 2`; pictures with `[shot-djinnarms]` and `[shot-djinndark]`.
- The old looks (Classic Looks add-on) of these 20 hang a little lower in the hand where their heads would leave the screen (`weapon_eyes.top`, `OLD_TOP`): measured offline, not looked at again in the game.
- **Seen in the real game** (one player, software renderer): all 20, light and dark (`docs/previews/djinn_armour/own_view_light_now.jpg`, `own_view_dark_before_now.jpg`), and Baal, Focalor, Barbatos, Dantalion, Zagan and Valefor in the Half and the Full Equip and during a blow
  (`own_view_with_armour.jpg`). During a blow the gauntlet hides part of a short weapon (Valefor's dagger). Not seen: the left hand, drawing Barbatos' bow, several players, a real graphics card.
- Approved by the owner for the merge on 2026-12-28 ("Merge raised weapons"). Released in 7.85.0.

## The dark armour (owner, 2026-12-28: "Start the dark armour")

- **REPLACED (what is drawn): the Full and Half Equip of all 36 Dark Djinns** (`DjinnLook.BLENDER_DARK`): the light set's own models in a skin of its own, black plates with a thin gold rim, deep cloth, the Djinn's own glow. No new models.
  Skins: `textures/entity/djinn/<id>_b_dark_armor[_glow].png`, written by `python -B tools/blender/djinn/dark_armour.py <out> [id ...]` out of the light skin. **Run it again after a light skin changes** (a script recolours them, they were not painted by hand; the models came from Blender's block kit as before).
- **KEPT**: the old dark sets (`djinn/d_<id>`), back with the client setting `djinnBlockyArmour` or `djinnLookClassic` (restart the game); the black veins, the dark rune, the dark aura and the black rukh; the shared way a Dark Djinn is put on and flies; every number.
- The six Djinns with an act of their own wear what hangs behind them (cape, tail, wings, mantle, arch) in the dark set too, placed by `DjinnAct.cape`; the act itself stays the light one's.
- Cost: the same quads as the light set (at most 6,000 near, the light version beyond 24 blocks), 72 small pictures, about 0.6 MB. No packets, no entities.
- Test: `/multiverse djinn dark on`, then `/multiverse djinn phase 2` and `3`; pictures: scene `djinn` with `CLIENTSHOT_VIDEO=dark` and `CLIENTSHOT_DJINNS=<id,...>`. `DjinnActTest.everyDarkSkinFitsTheLightModel` fails when a dark skin no longer covers the light one's pixels.
- The black is a step lighter in the skin than it looks in a render: the game draws it darker, and at dusk the plates ran together. The Djinns of fur, bark and bone (Barbatos, Belial, Marchosias, Camio, ...) have only a little gold.
- **Seen in the real game** (one player, software renderer, by day): all 36 in the Half Equip and the Full Equip, front, back and from the own eyes (`docs/previews/djinn_armour/dark_armour_game_1..3.jpg`). Not seen: several players, the Dark Djinns' flight, putting on and taking off, a real graphics card.
- The sparks a Dark Djinn's hand gave off piled up on the chest and hid the armour: gone for all 36 dark sets, as they already were for 23 light ones (`DjinnEngine.trail`). The other 13 light sets lost them on 2026-12-29 (owner: "Sure").
- Approved by the owner for the merge on 2026-12-28 ("Merge the dark armour").

## The Dark Djinns' entrances (2026-12-29)

The owner: "Sure" to "Should I start on the Dark Djinns' entrances?" (each one its own, after its light Djinn's moves but in black; pictures before anything goes in).

- **REPLACED:** what all 36 Dark Djinns shared when the Half and the Full Equip go on (a flare, a ring, plates flying in).
  - Baal, Vinea, Amon, Focalor, Zagan and Zepar play their light act (`DjinnAct.equip`), putting on and taking off, with the dark plates; its solid parts are black and its light has the Djinn's dark glow (`DjinnSolid.dark`). They also have that act's sounds.
  - The 17 customs play their light move (`DjinnMove`), its little pictures black with the glow round them.
- **NEW:** 13 moves in `djinn/summon_moves.txt` and 13 little pictures in `summon.png` (its free cells) for the Djinns of Magi whose light armour goes on the shared way: Agares, Furfur, Paimon, Vassago, Valefor, Barbatos, Gusion, Vepar, Belial, Dantalion, Glasya-Labolas, Crocell, Alloces. Only the Dark Djinn uses them; the light ones are unchanged.
- **Fixed:** the few white rukh round a summoned dark weapon are black now. The flash and the motes round a Dark Djinn are its element's shadowed ones. The motes a dark weapon gives off are small and in the Djinn's own colour (leaves for Zagan, Barbatos and Buer); they were white stars, bubbles or snowflakes, whichever its pale colour happened to pick. A rukh (light or black, every rukh in the mod) fades out when it flies closer than two blocks to the camera.
- **KEPT:** the black rukh that gathers, the dark way to fly, the dark Extreme Magics, all numbers. With `djinnBlockyArmour` or `djinnLookClassic` the plates fly in as before.
- Cost: the light entrances' (at most 34 pictures of two quads for three seconds, or the act's own bound in `DjinnActTest.noMomentOfAnActIsHeavy`); no entities, no packets, fewer particles than before.
- Test: `/multiverse djinn dark on`, then `/multiverse djinn phase 1`, `2`, `3` and `0`; pictures: scene `djinn` with `CLIENTSHOT_VIDEO=darkmoves` and `CLIENTSHOT_DJINNS=<id,...>`; offline: `tools/blender/djinn/summon_film.py`.

**Seen in the real client:** half and full equip of all 36, front view and own view (`docs/previews/djinn_armour/dark_entrances_1..6.jpg`); the last film has every change in it.
**Not seen:** several players at once, taking the dark armour off, the sounds, a real graphics card.
**Tests:** the targeted sweep (Djinn, visual upgrade, particle, ServerSafetyTest, PerfSourceScanTest) is green: 438 tests, 0 failed.
**Merged:** the owner said yes (both sections of 2026-12-29).

## The 13 light entrances (2026-12-29)

Agares, Furfur, Paimon, Vassago, Valefor, Barbatos, Gusion, Vepar, Belial, Dantalion, Glasya Labolas, Crocell and Alloces (light) now use the moves their Dark versions got, in their own colours.
**REPLACED:** the shared assembling, flare and forging for those 13 (the "classic look" client setting still shows the old look). **NEW:** nothing else. **KEPT:** the other 23, all numbers.
**Cost:** the same per player as the 17 that already moved. **Test:** `/multiverse djinn grant @s <id> bind`, then the Half and Full Equip.
**Seen in the real client:** half and full equip of all 13 by day, the own view of 6 (`docs/previews/djinn_armour/light_entrances_1..2.jpg`). **Not seen:** sounds, taking off, several players.
**Tests:** Djinn, ServerSafetyTest and PerfSourceScanTest green. The full sweep and server smoke test were not run here.
**Merged:** the owner said yes (both sections of 2026-12-29).
