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
