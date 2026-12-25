# Bastion Aegis and Sanguine Regalia, remade (PREVIEW, nothing is in the mod)

Look at `bastion_aegis_sheet.png` and `sanguine_regalia_sheet.png` first; the single pictures are in `renders/`.
They are **offline renders, not game screenshots**: drawn from the mod-format files in `model/`, with the game's item light, additive glow and hand transforms rebuilt in the render script.

## Bastion Aegis

A castle gate you can hold. Still a tall tower shield of stone in a gold frame.

| shipped shield | remake |
|---|---|
| flat grey plate with painted squares | cut stones, each its own block, slightly bowed plate |
| gold frame of four bars | moulded gold rim with studs, two gate towers with battlements, gold lintel with a small keystone |
| square stone boss, white diamond | the same square boss, a gold ring on it, the same diamond as a real cut crystal held by four claws |
| stepped light seams on the plate | the same steps in the same places, now raised channels of light; the joints between the stones glow deeper |
| dark course across the middle | kept (darker stones level with the diamond) |
| three moss clumps at the top | kept, plus a little on the battlements |
| two brown straps and a dark handle behind | kept, on wooden planks in the gold frame |

**Glow and aura:** cyan light in the seams, slits, brace and crystal. A soft halo behind the outline. A thin **ward of runes** just behind the shield, turning slowly (0.6 degrees a tick, one turn in 30 seconds), seen mostly at the two sides. No particles.

## Sanguine Regalia

A slender silver long blade with a living crimson vein, and a hilt that is a small crown.

| shipped sword | remake |
|---|---|
| long, slender, straight, single edge | the same length (1.5 blocks) and the same edge side, with a real edge, flat, fuller and spine |
| grey steel with a tile pattern | silver steel, polished edge, broken temper line, darker spine |
| crimson vein stuck on one face | a red vein sunk in the fuller of both faces, a few capillaries leaving it |
| round gold guard with two upswept arms on a crimson block | kept: gold disc, two tapering arms, crimson hub |
| gem on the front of the guard | a cut ruby on both faces, under a low three-point gold crown |
| brown leather grip with four gold rings | kept, with the seam of the winding |
| gold cup and gem as pommel | kept, the gem held by small gold points |

**Glow and aura:** the vein and rubies glow, a thin blood-red flame follows the outline from the front and the side, and five small shards circle the blade. No particles.

An earlier draft of this preview had horns, thorns, black feathers and a floating crown on this sword, and was 1.75 blocks long. That was too eccentric and hid the shipped sword, so it was dropped.

## Hold

- **Regalia:** held at the same share of the length (12% from the pommel), the same size and the same angles. Third and first person line up with the shipped sword in the sheets.
- **Aegis:** uses the renderer's own shield fit and the shipped display files, raised and lowered. It fills the same height and is a little narrower at the same height.

## Left out

Aegis:
- The flat bottom edge. It is now a shallow rounded point (the sides are still straight for about 80% of the height).
- The plain square gold corners; the towers stand there.
- The single light bar left of the boss is now an inlay in the gold arm, and has a twin on the right.

Regalia:
- The tile pattern on the steel.
- The tip no longer sits on the middle line: the edge curves up to the spine, as on a single-edged blade.
- The gems were pale pink-white; they are now ruby red.

Say if you want any of these back.

## Budget

| | body | glow | halo and turning parts | in the file | before | skin |
|---|---|---|---|---|---|---|
| Bastion Aegis | 1190 | 569 | 4 | 1763 | 192 | 512 px |
| Sanguine Regalia | 624 | 211 | 34 | 869 | 539 | 256 px |

Halo and turning parts are drawn in two passes, so the worst case is **1767** and **903** quads a frame for each visible holder. The game caps a mesh at 3000; the builder stops at 1200 and 700 body quads.
No entities, ticks, packets or particles. On the low effect quality the renderer already skips the light of halo, ward and shards.
Not in place yet: a cheaper copy for far or crowded holders (step 6).

## How it was made (rules 14 and 15)

**Scripted, not modelled by hand.** `source/build.py` builds the parts with Blender's Python module (bpy 5.3.1, no window). Blender holds the meshes, does the bevels and saves `model/*.blend` with every part as its own object.
The skins are painted pixel by pixel by the same script, with occlusion and coloured light worked out per pixel. No Blender bake, and Blockbench was not used.

Rebuild: a venv with `bpy pillow numpy scipy`, then in `source/`: `python -B build.py`, `python -B render.py <id> <views>`, `python -B render.py sheets`.

The builder checks each quad's winding against its normal, the texture coordinates and the quad budget.
**Not checked:** the game itself, the left hand, item frames, the ground, shader packs, any Java test. The mod's code-drawn arm straps (`ShieldStraps`) are not in the pictures, so their fit against the new handle has to be seen in a game.

## Port steps (only after your yes)

1. Copy the shipped meshes and skins (`.txt`, `.png`, `_glow.png`) to the existing `classic_follower` folders and add both ids to `REMADE_FOLLOWER_WEAPONS` in `WeaponRenderer.java`. The setting `models.classicFollowerWeapons` then brings the old look back.
2. Copy `model/<id>.txt` to `weapon_meshes/` and the two PNGs to `textures/entity/weapon/`. The `orbit` lines are already supported, so no other renderer code is needed. Item ids, display files, engravings, icons and the Better Combat file stay.
3. Take both ids out of the outputs of `tools/blender/gacha_weapons_export.py` and `tools/gen_shield_models.py`, so a later run does not overwrite them, and move the builder to `tools/blender/`.
4. Run `tools/weapon_grip/grip_table.py --write` and `tools/safe_additive/scan_textures.py`. Then `ClassicFollowerWeaponsTest`, `ShieldClassesTest`, the mesh-cap, grip and asset tests.
5. Look at both in a game: both hands, raised and lowered, first person, arm straps, item frame, Better Combat swings.
6. Skip halo, ward and shards beyond 24 blocks in `WeaponUpgrade.draw` (helps every plain mesh with `orbit` lines).
7. New inventory icons are optional; the current ones still show the old shapes.

## Known limits

- The halo is added light: strong at night, pale against a bright sky, and it tints a gold sleeve behind it yellow.
- In the lowered pose the ward passes through the holder's arm.
- In first person the sword leaves the right edge of the screen, exactly as the shipped one does.

## To decide

Yes, no or changes for each of the two, and whether the shield keeps the turning ward.
