# Veil-Dancer Empress (veil_empress), SUR archer

Card: empress in layered translucent silver-and-rose veils, jewelled crown with a veil, long black hair with pearls, barefoot, rose dress, bow of woven light with petal arrows.

## Build
- 155 cubes on one 256x256 sheet. The 64x64 skin is now hand-painted in the builder (`skin_sheet`): eyes, brows, lips, blush, parted fringe, pale silver-beaded bodice, bare midriff, bare skin arms and legs. Builder `tools/blockbench/gacha_new/veil_empress.py`, output `tools/blockbench/gacha/veil_empress.bbmodel` + `veil_empress_sheet.png`.
- Pose: archer mid-draw. Bow arm (viewer's right, as on the card) out and forward, draw arm flung out with a bent forearm to the nock at the chin, legs apart (front leg planted, back leg lifted).
- Skirt: rose underlayer plus three flaring tiers (rings of thin plates), pale sheer with rose streaks and sparkle beads, front slit open over the legs, longest at the back, two side sweeps.
- Hair: long black wavy fall with sheen lines and pearls, volume at the back, centre parting, hair roses and leaves attached to the hair.
- Crown: thin low silver tiara with five fine spikes, pearls, pink rose on the side. Head veil: lace panels falling down the back and over both arms, pale pink-white.
- Jewellery: collar, armlets, bangles, bracelets, waist chain with hanging strands, bust and hip rose clusters, anklets, silver beading.
- Bow: gold-pink curve of rotated segments with a glow halo, roses, leaves, gold tips, string from both tips to the nock, petal arrow laid on the string through the grip, tassel. Petals form one deliberate stream behind her.

## Which tool
- Blender (bpy): `tools/blender/gacha_veil_empress_prop.py` models the bow (curved limbs, weave, blossoms, string, tassel, petal arrow, floating petals), exports `tools/blender/out/veil_empress_props.glb`, renders `prop_blender.png` (Cycles CPU, 24 samples, 640x640). Drawn pose (string pulled to the nock, arrow on the string), gold-pink emissive limbs; no UV bake, the mesh is a reference of the shape, the in-game bow is the cube version.
- Blockbench format: the `.bbmodel` is WRITTEN BY A SCRIPT (rule-15 fallback, same as the Wavecaller Adept), not hand-modelled in the Blockbench app. Previews were rendered by loading it in the real Blockbench (headless Chromium, `gacha_shot.js`).

## Honest limits
- Translucency is faked with lace-cut pixels and pleat shading; true see-through veils are not possible with opaque cubes.
- The drawn string crosses the face from the upper tip to the nock (as in a real draw); the cube arm is stiff, the card's curved torso and lifted leg are only approximated.
- Skirt is a bell of flat plates, much boxier than the card's flowing cloth; the bow glow is a dithered halo, not a real emission.
- Not tested in the game.
