# Djinn rework (lane claude/lane-djinn)

Brief: `docs/owner/prompts/djinn_rework_prompt.md` (section 11 wins). Base: 7.44.0. 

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

### PAUSED 2026-12-25 (owner switched the PC off) - start here

- Baal and Vinea are committed on `claude/lane-djinn`, on this PC only. Not pushed (owner's rule).
- **Not seen in the real game yet.** The first test run on this PC compiled, but the game stopped on its error
  screen before the menu: `Mod tensura requires terrablender 4.1.0.0 or above, currently not installed`.
  Nothing in the log points at the Djinn code. No picture was recorded.
- Next: get TerraBlender into the test run (it is a download, so ask the owner first), run
  `djinn_render/djinn_full.sh` again, check the films for clipping, send the owner pictures AND videos.
- The last test run had 1011 tests, 29 failed, all Djinn tests passed. Most failures are files missing from this
  sparse checkout; the rest are not explained. Run them again in the full copy.
- The `DjinnShots`/`ClientShot` video edits compiled in that run. `djinn_render/client_run1_crash.log` is the log.
- The temporary full copy on C: (scratchpad `mc`) can be deleted when the films are done.
