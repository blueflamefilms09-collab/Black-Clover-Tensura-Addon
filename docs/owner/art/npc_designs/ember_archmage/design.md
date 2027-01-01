# Archmage of Embers (ember_archmage, UR mage) - design preview

Card: sorceress, crimson-and-black robe with high collar and gold trim, crown of floating flame, long flame-red hair flowing upward, golden eyes, tan skin, phoenix made of flame.

## Parts (294 cubes, one 256x256 sheet, skin in the top-left 64x64) - iteration 2
- Skin re-toned to deep bronze (178,118,72) with shading; pink lips/blush repainted bronze; arms and legs re-painted so no crimson/pale shows through.
- Pose: both player arms swung up and out (left 120, right -148 degrees about the shoulder), each with a wide stacked bell sleeve (crimson, gold trim, burning hem, black lining) ending in a small hand and fingers.
- Body: torso boxes slimmed to a waist, bare tan shoulders, black-and-gold bodice with a tan V, corset, gold sash; bold black pauldrons with three gold-edged spikes each; high black collar.
- Hair: long wavy red-orange flowing mass down the back (7 curved strands), front locks, flame cap, plus a flame halo of 17 radial spikes with a gold ring behind the head and a taller crown of flame petals.
- Skirt: wide crimson back train (two layers), two layered side sweeps per side with gold hems, one front panel with black/gold loin, open slit on her right showing the bare leg with a gold chain lattice (8 diagonal bars), gold anklets/sandals.
- Phoenix: swooping firebird on the right side: head with beak, eye and streaming crest, body arcing across, near wing of 5 curved feather chains sweeping up and back, far wing of 4 chains swooping down, 5 tail streamers arcing over the opposite shoulder; every feather is a chain of angled cubes (curved). Flame trails run from both raised hands to the bird.
- Environment: 7 rising flame wisps off sleeves and hem, 22 lava/ember slabs on the ground, 20 floating embers.
- Palette: crimson (176,28,36), dark crimson (110,16,28), black, gold (232,184,76), flame ramp yellow-orange-red, bronze skin.

## How it is built
- `tools/blockbench/gacha_new/ember_archmage.py` writes `tools/blockbench/gacha/ember_archmage.bbmodel` + `ember_archmage_sheet.png`.
- Blender (bpy 5.3, Cycles CPU): `tools/blender/gacha_ember_archmage_prop.py` models the swooping phoenix (curved neck/body, head, beak, crest, two swept wings and a long tail of leaf-shaped feather ribbons) and a flame crown (18 curved blades on a gold band), exports `ember_archmage_props.glb` + `prop_blender.png`. It is a reference prop; the in-model bird is Blockbench cubes.
- Previews: real Blockbench via `tools/blockbench/gacha_shot.js ember_archmage out.png 35 150` (front / three / back; the extra args frame the wings uncropped).

## Honest limits
- The .bbmodel is written by a script (rule-15 fallback), not hand-modelled in the Blockbench app.
- Cubes cannot make the card's soft flowing cloth; the bird is built from angled flat cubes so its curves are stepped. The phoenix is far larger than the figure to match the card's scale and needs a wide frame.
- Face detail is limited to the 8x8 head skin. Not seen in game; not wired in. Elements named left_arm/right_arm carry a rotation, so a game rig must either keep them posed or reset it.
