# Bastion Aegis and Sanguine Regalia, remade (PREVIEW, nothing is in the mod)

Look at `bastion_aegis_sheet.png` and `sanguine_regalia_sheet.png` first; the single pictures are in `renders/`.
They are **offline renders, not game screenshots**: drawn from the mod-format files in `model/`, with the game's item light, additive glow and hand transforms rebuilt in the render script.

## Bastion Aegis

A slab of a castle wall you can hold: stone tower shield, gold frame, white diamond.

| shipped shield | remake |
|---|---|
| grey stone slab in a gold frame, flat bottom, square corners | the same slab, width and height; moulded gold frame, broad flat bottom bar, top bar, four square gold corners |
| flat plate with painted squares | nine large, plain, cut stones; calm faces, one hairline crack here and there |
| square speckled stone boss, white diamond | the same square boss, a slim gold ring with four claws, the diamond as a real cut crystal: the one bright focus |
| three stepped light seams and the bar left of the boss | the same four, same place, same width, raised and unbroken, each in a dark groove: the brightest lines on the plate |
| dark course across the middle | kept |
| dark vertical edge at the right | the slim stone tower stands there, and has a twin on the left |
| three moss clumps at the top | kept in place, hanging over the top bar onto the stones, brighter green |
| plain stone back with two brown straps, a dark handle and moss | kept (compared in "BEFORE back / AFTER back"), with two iron bars across |

New next to that: a slim stone tower with dim slits inside each side bar, low battlements, a small gold gable with a dim gem, a small gold point on the bottom bar.

**Glow and aura:** crystal first, then the stepped seams. Slits and gem are at about half brightness, stone joints a deep dim blue. A soft halo behind the outline. The thin **ward of runes** turns slowly behind the shield (0.6 degrees a tick) and is shown **only while the shield is raised**; lowered it is hidden, because there it cut through the arm. No particles.

## Sanguine Regalia

A slender silver long blade with a living crimson vein, and a hilt that is a small crown.

| shipped sword | remake |
|---|---|
| long, slender, straight, single edge | the same length (1.5 blocks) and the same edge side, with a real edge, flat, fuller and spine |
| grey steel with a tile pattern | silver steel, one-pixel cutting edge, an uneven unbroken temper wave, darker at the guard and lighter at the tip, a few diagonal glints; the tiles stay as a faint trace on the flat |
| vein with a pale pink core stuck on one face | sunk in the fuller of both faces: pink-white hot core falling off to crimson, glowing and tapering to the very point, five connected capillaries climbing toward the edge |
| round gold guard with two upswept arms on a crimson block | kept: gold disc, two slim tapering arms, crimson hub |
| pale pink-white gem on the front of the guard | a cut ruby on both faces with that pink-white as its hot centre, a dark step round it, under a low three-point gold crown |
| brown leather grip with four gold rings | kept, with the seam of the winding |
| gold cup and pale gem as pommel | kept, the same ruby with a pink-white heart, held by small gold points |

**Glow and aura:** the vein and rubies glow. A thin red light hugs the blade only, with single wisps that lean away and taper toward the tip; half strength at the guard, none on the hilt. Five small shards circle the blade. No particles.

## Hold

- **Regalia:** held at the same share of the length (12% from the pommel), the same size and the same angles. Third and first person line up with the shipped sword in the sheets.
- **Aegis:** the renderer's own shield fit and the shipped display files, raised and lowered. Same height as shipped; width 0.65 of the height, shipped 0.64.
- Both sheets show the weapon in hand from the front, side and behind, and at **real game size** (5.5 blocks away on a 1080p screen).

## Left out

Aegis: no shipped part is missing. The mottled light and dark squares painted on the stone and the gold are now cut stones and gold plates of slightly different tone.

Regalia: the tip no longer sits on the middle line; the edge curves up to the spine, as on a single-edged blade. A centred tip would give it two edges. Say if you want it back.

## Budget

| | body | glow | halo and turning parts | in the file | before | skin |
|---|---|---|---|---|---|---|
| Bastion Aegis | 780 | 227 | 4 | 1011 | 192 | 512 px |
| Sanguine Regalia | 609 | 145 | 34 | 788 | 539 | 512 px |

Halo and turning parts are drawn in two passes, so the worst case is **1015** and **822** quads a frame for each visible holder (the shield two less while lowered). The game caps a mesh at 3000; the builder stops at 1200 and 700 body quads.
No entities, ticks, packets or particles. On the low effect quality the renderer already skips the light of halo, ward and shards.
Not in place yet: a cheaper copy for far or crowded holders (step 7).

## How it was made (rules 14 and 15)

**Scripted, not modelled by hand.** `source/build.py` builds the parts with Blender's Python module (bpy 5.3.1, no window). Blender holds the meshes, does the bevels and saves `model/*.blend` with every part as its own object.
The skins are painted pixel by pixel by the same script, with occlusion and coloured light worked out per pixel. No Blender bake, and Blockbench was not used.

Rebuild: a venv with `bpy pillow numpy scipy`, then in `source/`: `python -B build.py`, `python -B render.py <id> <views>`, `python -B render.py sheets`.

The builder checks each quad's winding against its normal, the texture coordinates and the quad budget.
**Not checked:** the game itself, the left hand, item frames, the ground, shader packs, any Java test. The mod's code-drawn arm straps (`ShieldStraps`) are not in the pictures, so their fit against the new handle has to be seen in a game.

## Port steps (only after your yes)

1. Copy the shipped meshes and skins (`.txt`, `.png`, `_glow.png`) to the existing `classic_follower` folders and add both ids to `REMADE_FOLLOWER_WEAPONS` in `WeaponRenderer.java`. The setting `models.classicFollowerWeapons` then brings the old look back.
2. Copy `model/<id>.txt` to `weapon_meshes/` and the two PNGs to `textures/entity/weapon/`. The `orbit` lines are already supported. Item ids, display files, engravings, icons and the Better Combat file stay.
3. The one renderer change: draw the shield's ward (`orbit 4`) only while it is raised. `WeaponUpgrade.draw` does not know that today, so `WeaponRenderer` has to pass it in; `HolderTracker.holderFor(ctx)` with `isUsingItem()` already does this for the drill parts. Without this step the ward also shows lowered and cuts through the arm.
4. Take both ids out of the outputs of `tools/blender/gacha_weapons_export.py` and `tools/gen_shield_models.py`, so a later run does not overwrite them, and move the builder to `tools/blender/`.
5. Run `tools/weapon_grip/grip_table.py --write` and `tools/safe_additive/scan_textures.py`. Then `ClassicFollowerWeaponsTest`, `ShieldClassesTest`, the mesh-cap, grip and asset tests.
6. Look at both in a game: both hands, raised and lowered, first person, arm straps, item frame, Better Combat swings.
7. Skip halo, ward and shards beyond 24 blocks in `WeaponUpgrade.draw` (helps every plain mesh with `orbit` lines).
8. New inventory icons are optional; the current ones still show the old shapes.

## Known limits

- Halo and ward are added light: strong at night, paler against a bright sky, and yellowish where a gold sleeve is behind them. The sword's red aura still turns slightly pink against a day sky.
- The hidden ward in the lowered pictures is done by the render script; the game needs step 3 for it.
- In first person the sword leaves the right edge of the screen, exactly as the shipped one does.

## To decide

Yes, no or changes for each of the two, and whether the shield keeps the turning ward.
