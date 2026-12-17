# Crimson Sovereign (SUR warrior) - 3D design

Files: `tools/blockbench/gacha_new/crimson_sovereign.py` (builder) -> `tools/blockbench/gacha/crimson_sovereign.bbmodel` + `crimson_sovereign_sheet.png` (256x256).
Prop: `tools/blender/gacha_crimson_sovereign_prop.py` -> `prop_blender.png`, `sword.glb`. Renders: `front.png`, `three.png`, `back.png`, `compare.png` (card left, 3/4 render right).

## Parts (104 cubes, one 256x256 sheet, skin in the top-left 64x64)
- Head: face repainted on the skin (brow line, dark lid row, red eyes, nose shadow, face-shadow row, dark smirking mouth); long windswept hair in layered tufts (back curtain, second back layer, side tufts, chest locks, fringe) with strands, highlights and a dark-red tip gradient; thin thorn circlet (low band + 9 slim spikes, lying flat).
- Body: black cuirass (gold only as a rim-free V chain swag, studs and the chain cubes), light-grey fur collar ring plus fur on both pauldrons, gorget, black belt with a small gold/red buckle, narrower red tabard (to the shin, gold cross + hem) so the black greaves show, tassets.
- Pauldrons: enlarged two-layer black plates with gold rims and tall spikes (3 per side).
- Arms (both rebuilt from limb cubes, player arm cubes dropped): open arm = upper arm down/out, forearm reaching forward, open palm with 3 fingers + thumb; sword arm = upper arm down/out, forearm hooked up so the glove grips the hilt at the shoulder.
- Legs: black greaves and tall black boots, gold only as edge pixels, shin/knee spikes.
- Cape: 4-tier stepped flared hem (top, mid, low, hem) + three billowing flares (big one on the character's left); gold filigree (spine, chevron scrolls, border, hem line) on BOTH faces, so the back view is no longer a blank slab.
- Sword: blood-red greatsword with near-black edge rows and a bright fuller, 4 cubes high in the middle, tapering over 4 segments to a point (about 60 cubes long including guard, longer than the figure), tall gold winged guard with gem, 7-cube long two-handed grip, gold pommel; rests on the shoulder with the blade running behind the head.
- SUR grandeur (partial): 6 static ember cubes and 3 floating blades behind the cape. Still MISSING: crimson mist, the sword-stair backdrop, real animated embers/aura (would need a particle or aura layer, not a cube model).

## Palette
Black (30,28,36) / (52,48,60), gold (226,176,76) used for trim only, crimson (176,26,40) / (110,12,26), fur (226,222,224) / (176,170,176), hair (22,14,20) with (46,26,34) / (98,36,46) tips.

## Blender vs Blockbench-format
- Blender (bpy 5.3 via tools/blender/gacha_crimson_sovereign_prop.py + bl_lib, Cycles CPU render): the signature greatsword only: long lofted blood-red lozenge blade with dark edge strips and a glowing fuller, tall up-swept gold crossguard spikes, long wrapped two-handed grip, gold pommel, gems. `sword.glb` + `prop_blender.png`. It is a preview/prop asset and is NOT wired into the .bbmodel (a .bbmodel is cubes only); the in-model sword is a cube version of the same design.
- Blockbench-format cubes: everything on the character. Rule 15 fallback: the .bbmodel is written by a Python script (tools/blockbench/gacha_new/crimson_sovereign.py), NOT hand-modelled in the Blockbench app; it was loaded and rendered in the real Blockbench web app.

## Honest limits
- Cube pose is an approximation: the cape curve is stepped flat panels, the arm hook is two straight limbs, the fur is cube plates.
- No crimson mist/stairs/background, no animation; the embers and floating blades are static cubes.
- The 3/4 render (az -35) sees the sword blade almost end-on; the back render shows it best.
- Cost: 104 cubes, one 256x256 texture (used area about 254x120).
