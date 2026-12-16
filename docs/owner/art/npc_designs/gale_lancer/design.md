# Gale Lancer (SSR warrior) - 3D design (v2, re-posed)

Files: `tools/blockbench/gacha_new/gale_lancer.py` -> `tools/blockbench/gacha/gale_lancer.bbmodel` + `gale_lancer_sheet.png` (256x256 main) + `gale_lancer_wind.png` (64x64 emissive wind texture).
Renders: `python3 tools/blockbench/gacha_new/gale_lancer.py` then `NODE_PATH=$(npm root -g) node tools/blockbench/gacha_shot.js gale_lancer out.png 22 112` (ty 22, dist 112 so the long spear fits the frame).
Prop (old, unchanged): `tools/blender/gacha_gale_lancer_prop.py` -> `prop_blender.png`.

## What changed (171 cubes, up from 51)
- Pose: real leap built from Blockbench groups: torso leaned forward 12 deg, spear arm raised and bent at the elbow, other arm thrust straight out with four open fingers, front knee raised with shin kicked back, rear leg trailing.
- Spear at about 45 deg through the raised hand: jade shaft, gold grip/rings/socket/butt, 3D leaf blade (two crossed lozenge stacks, 5 tapering segments), gold swept wing-fins, gold vine tendrils. This replaces the old flat slab head.
- Hair: 6-cube tapering ponytail swept back and sideways + a second thinner strand, gold tie, side locks, 2 outward-angled white feathers + jade crest leaf, gold circlet with gem.
- Face: repainted from scratch (clean fringe with a parting, 2x3 green eyes with highlight, small mouth, no hair bleed into the skin).
- Collar/mantle: ring of small angled white feather cubes around the neck (open at the front) + a larger mantle ring and stacked fur pauldrons with gold trim.
- Coat: white bodice with gold seams and vine filigree, green lapels, black belt + gold buckle, flared skirt flaps, long tapered green coat tail (white lining, gold hem, swept back from the belt), short white asymmetric side panel, trailing green scarf.
- Legs: black shorts, thigh straps with gold buckles, white thigh boots with gold vine filigree, flared gold-trimmed cuffs, gold heels.
- Wind: three thin spiral ribbons round the spear and gust streaks on a second, emissive texture; nine leaf cubes drifting off the coat.
- Texture: flat panels with a 1px rim and gold seam lines instead of the old grey/white noise.

## Tools (honest)
- Blockbench: .bbmodel is WRITTEN BY A SCRIPT (rule-15 fallback), only previewed in real Blockbench via gacha_shot.js (6 render rounds this pass).
- Blender: the spear is now built from cubes inside the model. The separate Blender prop (plain bpy, no bl_lib bake) was NOT redone; rule 14 is still unmet for it.

## Limits
- Blade tip can crop at the right edge of the front render at this framing; wind ribbons render solid (Blockbench ignores the alpha on them), so they read as green wire rather than translucent.
- Hair is stiff cubes; the card's flowing fringe and the leaf-and-sky background are only hinted. No animation.

---
# ART-1 redo (v3) - owner feedback: weapon in Blender; hair redone properly; boots 3D but improve
Files: `tools/blockbench/gacha_new/gale_lancer_v3.py` -> `tools/blockbench/gacha/gale_lancer_v3.bbmodel`; spear `tools/blender/gacha_gale_lancer_art1.py` -> `prop_blender.png` + `tools/blender/out/gacha_gale_lancer_art1.glb`. Previews `art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`. v1/v2 untouched.
- Human: real player skin (fair skin, green catch-light eyes, lashes, blush, bangs painted on the face), player cubes. Nude render = black underlayer and skin.
- Signature pose (card): MID-AIR LEAP. Torso leaned forward 16 deg, right knee raised with the shin kicked back (real knee: thigh + shin cubes), left leg trailing, right hand thrown out with open fingers, left hand holding the spear that rises diagonally.
- HAIR (redone): no flat bar. Bangs + painted fringe, two 3-segment side locks, and a HIGH PONYTAIL of 6 tapering segments, hierarchically bent (S-curve sweeping back then down), plus three fanned streamers of different lengths and thickness, gold tie, three white feathers + leaf ornament, gold circlet with gem.
- BOOTS (improved): thigh-high white boots as stacked tapered cubes: thigh band with gold bands, calf, ankle (darker), foot with toe cap (gold trim), gold heel stack, flared gold-edged knee cuff, gold filigree rows on the shaft.
- Outfit: white short coat with jade lapel stripe and gold seams, black corset + gold buckle, layered flared skirt, feather ring collar, fluffy pauldrons, sleeves with gold lines, gold cuffs, black fingerless gloves, jade cape with ragged gold hem over a white lining.

## Weapon: TEMPEST SPEAR "Zephyr's Sigh"
Jade shaft with gold rings, vine filigree, leaf blade + swept gold fins, feather tassel (Blender mesh).
1. **Gale Thrust** - a dash-lunge that tears a thin wind blade along the line, piercing everything on it.
2. **Skyleap** - launches her upward, a spiralling updraft lifts nearby enemies for a moment.
3. **Cyclone Ring** - spins the spear overhead creating a wind ring that deflects projectiles and pushes enemies out.
VFX (description only): idle - three thin jade ribbons spiral along the shaft and leaves drift off the blade; Gale Thrust - the spear's tip shows a brief white-hot flash, the world blurs radially for 3 frames, a long translucent wind cone follows with feather-shaped streaks and a trailing shockwave; Skyleap - a vertical spiral of leaves and cloud wisps with a pressure ring at her feet; Cyclone Ring - a flat disc of curling wind with falling feathers and a soft whoosh that rises in pitch.
Honest limits: .bbmodel script-written (rule-15 fallback); arms/torso single cubes; the 3/4 render crops the spear tip at the frame edge; wind ribbons are VFX only (not modelled).


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Tempest Spear 'Zephyr's Sigh'**. scale: spear ~55 px (1.7x player). Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
