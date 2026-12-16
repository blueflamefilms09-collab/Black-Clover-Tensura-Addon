# Dawnbreaker Knight (UR warrior) - 3D design

Source card: `textures/gui/gacha/dawnbreaker_knight.png`. Preview: `front.png`, `three.png`, `back.png`, `compare.png` (card left, 3/4 render right), `prop_blender.png`.

## Parts (217 cubes, main 256x256 sheet + emissive 256x256 glow sheet, skin top-left 64x64)
- Dark-skinned face (base skin from `gacha_art.skin`, pale tones remapped to brown). Face is open: a gold-banded white bucket helm sits above the brow, dark curl cubes frame the face and fall below the helm, with a back hair bundle; three feather fins sweep back on each side of the helm.
- Pose: the sword arm (+x) is raised at arm's length beside the head and the sword leans outward, clear of the face; the open reaching hand (-x) is stretched out and forward with a palm, four fingers and a thumb; legs stride (right forward, left back).
- Plate: warm-shaded white (shadows go peach, not grey) with clean gold: gorget, cuirass with a large painted sunburst, chest plate, belt and buckle, sun tabard with side tails, layered 3-lame pauldrons with gems, vambraces, elbow cops, gold gauntlets, cuisses, greaves, knee cops, shin plates, sabatons with pointed toes.
- Wings: three layered tiers of white feather cubes per side (8 + 7 + 6 = 21 feathers per side), spreading behind the shoulders, gold-tipped.
- Cape: shoulder panel with cream lining plus nine fanned strips flowing out behind and to the open-hand side, orange / light orange / cream with gold hems, plus three trailing cream ribbons.
- Dawnlight greatsword (long, leaning outward): grip with gold wraps, sun pommel, winged crossguard with a sun disc, ricasso, white blade with a gold edge, tapered tip.
- Glow layer (second texture, emissive render mode): soft radiant halo disc with a gold rim and 16 sun rays behind the head, 10 long sun-ray backdrop beams, blade glow, blade core, two lightning streaks up the blade, chest and helm-gem glows.
- Palette: white (255,252,246), gold (240,190,70), orange (252,122,46), cream (255,246,222), hair (34,24,22).

## How it is built
- Blockbench-format cubes: `tools/blockbench/gacha_new/dawnbreaker.py` -> `tools/blockbench/gacha/dawnbreaker.bbmodel` + `dawnbreaker_sheet.png` + `dawnbreaker_glow.png`. The .bbmodel is written by the script (rule-15 fallback), not hand-modelled in the Blockbench app. Rendered in the real Blockbench web app (headless Chromium) with `gacha_shot.js dawnbreaker out.png 28 130` (the model is now larger, so the camera is pulled back).
- Blender: `tools/blender/gacha_dawnbreaker_prop.py` (bpy, exports `tools/blender/out/dawnbreaker_prop.glb`, renders `prop_blender.png`): thicker grip and pommel, a layered fanned wing, a solid sun disc with rays, fixed lighting (the black undersides are gone). Still a reference render, no UV bake; the in-model sword, halo and wings are cubes.

## Honest limits
- Static pose, script-written .bbmodel (not hand-modelled in the app), not seen in game.
- The halo fill and glow rely on Blockbench's emissive alpha; in the back view the halo reads as a bright disc that hides some of the wings and cape.
- Cape strips are straight cubes, so the cloth is faceted rather than smoothly flowing; the legs are still 12 high (the player skeleton), so the heroic height comes from the sabatons, cuisses and the wings and sword instead.

---
# ART-1 redo (v3) - owner feedback: weapon ugly, armour ugly, model looks weird: redo, show with and without armour
Files: `tools/blockbench/gacha_new/dawnbreaker_v3.py` -> `tools/blockbench/gacha/dawnbreaker_v3.bbmodel`; sword `tools/blender/gacha_dawnbreaker_art1.py` -> `prop_blender.png` + `tools/blender/out/gacha_dawnbreaker_art1.glb`. Previews `art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`. v1/v2 untouched.
- Why it looked weird: v2 had a flat slab sword floating beside a half-built body and an unreadable plate mass. v3 starts from a real human (player skin: dark skin, curls, amber eyes) and puts the armour on top as separate shells, so "without armour" shows an ordinary person in a dark undershirt.
- REPLACED armour (Iron's paladin-style layered shells, white + one metal = gold): open-faced winged helm (cheek guards, gold crest, two wing pairs), gorget, sun-emblem cuirass with split breast plates, back plate, gold belt with sun buckle, four tassets + orange loincloth, three-piece pauldrons, rerebrace/couter/vambrace/gauntlets, cuisses with gold ridge, winged poleyns, greaves, sabatons.
- NEW: long orange/white wind cape (two bone chains with ragged gold hem), halo behind the head, two small wing pairs (same feather builder as the War-Doll wings).
- Signature pose (card): HEROIC STAND. Sunbrand planted point-down in front, right hand on the hilt, left arm thrown out with open fingers, one foot slightly forward.
- REPLACED weapon: SUNBRAND "Dawn-Edge" greatsword (Blender): fullered blade with glowing edge, sun-disc crossguard with a gem and swept layered wings, wrapped grip, sun-disc pommel, light rays.

## Weapon: SUNBRAND "Dawn-Edge"
1. **Sunrise Cleave** - a rising two-handed slash that throws a crescent of light along the ground; burns undead/dark for bonus damage.
2. **Radiant Aegis** - plants the sword; a dome of golden light shields allies and reflects part of ranged damage.
3. **Daybreak Judgement** - leaps, the blade grows a column of sunlight; the landing detonates in a sunburst that blinds and knocks back.
VFX (description only): idle - the fuller breathes warm light and motes drift up like embers at dawn; Sunrise Cleave - the screen warms to orange, the swing leaves a long gold-white crescent with lens-flare streaks and 4 frames of hit-stop; Aegis - a translucent dome with a rotating sun-ray pattern and wing-shaped shadows; Judgement - a tall light column, a ring of rays like a sunrise on the ground, then a white flash with trailing feathers and a deep brass chime.
Honest limits: script-written .bbmodel (rule-15 fallback); the cape is a stack of flat panels, helm plume reads grey in the render, hands are cube fingers. Not wired into the game.


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Sunbrand 'Dawn-Edge'**. scale: sword ~35 px; shown held point-up in the preview, planted point-down in the card pose. Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
