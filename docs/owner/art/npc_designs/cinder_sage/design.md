# Cinder Sage (SSR mage) - 3D design

Source card: textures/gui/gacha/cinder_sage.png. Builder: `tools/blockbench/gacha_new/cinder_sage.py`. Outputs: `tools/blockbench/gacha/cinder_sage.bbmodel` + `cinder_sage_sheet.png` (256x256, skin top-left 64x64). Previews: front/three/back.png, compare.png (card vs 3/4 render).

## Design
- Old sage: white/grey hair with a big two-part ponytail (red tie) and wind-blown loose strands, white beard + tip, grey brow, amber eyes.
- Taller figure: torso lifted 4 cubes plus an extender, so head-to-body proportion reads as an elder sage.
- Palette: charcoal + grey-purple robe layers, crimson half-cloak/collar, gold trim bands on every layer, ember hems (yellow > orange > red), staggered orange crack dashes on dark cloth, black boots.
- Wide flared robe: robe halves, two side wings (asymmetric), front overskirt + a shorter torn second overskirt, long back train with two back layers, belt tails and tassels on the back; burning hem flames (9) and 6 burning page cubes, 15 floating ember motes.
- Hood behind the head with red lining and top cap, red collar, red-black shoulder drape (right) with a long side cloak, gold-edged left shoulder, 8-bead red rosary on the chest.
- Pose: left arm rotated forward with an open palm (palm, 3 fingers, thumb, sparks); right arm rotated forward gripping the staff (hand + red glove touch the shaft).
- Staff (~1.3x body): 2x2 knotted black shaft in three bent segments, knots, side twigs, hand grip, crown ring, six forked prongs, 4x4 bright ember core with two cut-out glow halos and sparks.
- Props: dark-covered gold-edged book, caged lantern with bright core, chain, cap, base and tassel.
- 133 cubes, one 256x256 texture.

## How it is built
- Blockbench-format cubes: all of the character (player cubes + extras), painted by PIL with the Tidecaller helpers (`paint_cube`, `element`); the .bbmodel is WRITTEN BY A SCRIPT (rule-15 fallback, same as the Wavecaller Adept), not hand-modelled in the Blockbench app. Previews were rendered in the real Blockbench (gacha_shot.js).
- Blender (bpy 5.3, Cycles CPU): `tools/blender/gacha_cinder_sage_prop.py` models the staff as a real mesh (thick knotted shaft with twigs, five forked claw prongs, emissive ember, ring, sparks), exports `cinder_sage_staff.glb`, renders `prop_blender.png`. It is a standalone modelling script, not the baked hero-weapon pipeline (no UV bake). The in-game staff is the cube version inside the .bbmodel; the Blender mesh is the high-detail reference/alternative.

## Honest limits
- The prop mesh is a reference; the in-game staff is the cube version. Loose hair strands read as grey rods from some angles; hem burn detail is limited by pixel resolution.
- 133 cubes is heavy for an NPC; if too costly, drop the motes/pages first.
- `gacha_art.py` is loaded without its import-time file writes so no existing asset is touched. Nothing wired into the game.
