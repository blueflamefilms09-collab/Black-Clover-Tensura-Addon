# Winterfang (UR warrior) - 3D design (reworked)

Card: tall lunging white wolf-warrior, streaming white mane and braid, huge fluffy tail, fur-trimmed frost-blue armour, two curved jagged ice-fang blades.

## Parts (146 cubes, one 256x256 sheet, `tools/blockbench/gacha_new/winterfang.py`)
- Pose and proportions: legs lengthened to ~20 (was 12), shoulders narrowed to 16 wide (was 21), head 8 cubed, upper body leans 12 degrees forward; left leg strides forward, right leg back (thigh + shin cubes, each rotated); left arm drives forward-up, right arm forward-low, both bent at the elbow.
- Head: darker nose with highlight, open jaw (pink mouth, tongue, white fangs), glowing ice-blue eyes with a white pixel under dark angry brows, thin upright two-piece ears with blue inner, steel circlet with ice gem.
- Mane: layered strand-pattern cubes behind, above and beside the head, two wing tufts swept out, long streams down the back, ragged tips; braid of four plaits with a blue bead and a fur tuft.
- Outfit: dark navy tunic and trousers, open fur chest, belt with ice buckle, rune tabard and side tassels, chest gem pendant, steel-trimmed chest plates with rivets, folded two-layer cape, three dorsal ice spikes; pauldrons sit on the shoulders with fur trim underneath and two ice spikes each; fur cuffs on boots, bracers and elbows; plated boots with strap, paws and toe claws.
- Tail: five fluffy segments swept out and up with side fur tufts, visible from front, side and back.
- Blades: curved chains of five tapering cyan cubes per hand (carried from the Blender prop: spine highlight, back-edge crystal spikes, steel guard, wrapped grip).
- Rarity: snow base with mounds, frost spikes and seven floating ice shards; bright white and cyan pixels act as the glow.
- Palette: fur (232,238,250)/(160,180,214); navy (22,36,84), blue (36,66,140); plate (70,88,124), steel (200,216,236); ice (110,224,255), (226,250,255), (40,120,230).

## Tools
- Blender (bpy 5.3, `tools/blender/gacha_winterfang_prop.py`, bl_lib): the ice-fang blade prop. Now with faceted frost (voronoi bump, deep-blue cracks), cyan emission, loose shards, snow backdrop and cyan rim lights. Exports `prop.glb`, Cycles CPU `prop_blender.png`. The glb is not used by the cube model; the in-model blades follow its curve and spikes as cube chains.
- Blockbench-format cubes: everything else, written by script (rule-15 fallback, not hand-modelled in the app); previews rendered in the real Blockbench web app (headless).

## Honest limits
- Blockbench cubes rotate on one axis, so arm/blade curves are chains of cubes and the lean is a translation for already-rotated pieces (ears, jaw, spikes).
- Blades read more clearly from the side than the front (thin in x). Fur is cube-tufted, not the card's flowing mane. Glow is bright pixels, not emissive.
