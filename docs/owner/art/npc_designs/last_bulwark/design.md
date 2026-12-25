# The Last Bulwark (id last_bulwark, SUR tank)

Source card: top-left 640x896 of textures/gui/gacha/the_last_bulwark.png.

## Design
- Pose: braced in a deep lunge (whole body lowered 5 px, front leg forward, back leg kneeling back). Left arm (+x, viewer's left) raised with an open gauntlet and four fanned fingers plus thumb, the card's signature gesture. Right arm reaches forward and grips the shield edge with a big fist and curled knuckles.
- Shield: colossal tower shield, 20 wide x about 50 tall (wider than the knight's shoulder span, over 1.5x the knight's height), stands in front of the knight on the -x side, arched/tapering top, crenellated gold-capped rim (5 merlons), steel frame, crimson gate panel with plank lines, gold trim, two crimson fleur banners, steel foot. Back side is plain steel (seen in the back view).
- Glow (emissive 2nd texture `last_bulwark_glow.png`, fullbright): sigil ring, 8 radial rays, long cross and guard bar, lit rim lines on the shield, boss medallion, eye slit, chest sun, belt buckle. Emissive mode in Blockbench ignores soft alpha, so every glow pixel is fully lit or absent.
- Helm: dome with visor slit and gold chin band, brow, cheek plates, crimson crest, two swept-back spikes per side rooted inside the helm (no antennae), deep-crimson plume streaming back off the nape and ending above shoulder height so it no longer hides the cape.
- Shoulders: three stacked rounded plates per side, each flaring outward, gold rims, steel dome on top. No spikes.
- Cape: five wide panels fanned out and swept back plus two streamers toward the open hand, deep crimson (80..128 red) with ragged transparent holes, blood flecks and a gold fleur on the back. Tabard: long crimson fleur-de-lis tabard (two segments) hanging from the belt.
- Legs: cuisse, knee cop with gold spike, greave, boot and toe cap, all swing with the leg. Rubble chips at the feet.
- Palette: warm battered steel (142,138,146), dark steel (88,84,96), light steel (200,194,196), crimson (128,22,34), dark crimson (80,14,24), gold (226,176,62); dried blood, dents, rivets, gold rims on pauldrons/helm/greaves.
- 112 cubes (11 posed player cubes + extras), 256x256 main sheet + 256x256 glow sheet.

## How built
- Builder: tools/blockbench/gacha_new/last_bulwark.py -> tools/blockbench/gacha/last_bulwark.bbmodel + last_bulwark_sheet.png + last_bulwark_glow.png. The .bbmodel is WRITTEN BY A SCRIPT (rule-15 fallback), not hand-modelled in the Blockbench app; it was opened and rendered in the real Blockbench (web) via gacha_shot.js (ty 24, dist 125 for these renders, the shield is taller than the default frame).
- Blender (bpy 5.3.1) through the rule-14 pipeline (tools/blender/bl_lib.py: reset, mat, plate, bevel): tools/blender/gacha_last_bulwark_prop.py models the same tower shield (arched tapering slab, crenellations, panel with plank bars, banners, emissive ring/cross/rays), exports prop_gate_shield.glb and renders prop_blender.png. It is not UV-baked and not used in-game; the in-game shield is the matching cube version.

## Honest limits
- The kneel is faked with a lunge on player cubes (no true knee bend), the knight is not larger than a player; scale comes from the shield and the low stance.
- The shield is a set of cubes in front of the knight, not parented to the arm (the model is static; the fist and knuckles sit on its edge).
- The card's ragged battlefield backdrop, castle walls and torn banners in the sky are not modelled.
