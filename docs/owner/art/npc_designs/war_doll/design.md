# War-Doll Seraph (war_doll, SSSR warrior) - 3D design

Card: porcelain combat doll, ball joints, white-and-gold armour, short silver hair, six mechanical feathered wings, gold halo-ring blades, long glaive.

## Parts (152 cubes, one 256x256 sheet, skin in the top-left 64x64)
- Player cubes + porcelain limbs; face repainted (silver fringe, blue eyes with highlight, small soft mouth, no red blotches); layered silver bob (back, side volume with curls, fringe, side bangs, crown) and a gold leaf ornament.
- Armour: pearly white cuirass, gold centre line, star bust plates, blue core, gold waist joint; large gold ball joints at shoulders, elbows, knees; white greaves, white boots with a gold toe cap (the old gold pedestal block is gone).
- Skirt: widened into tiered white panels (front/side/back/hem, flared about the waist) over navy under-layers, gold star pixels throughout.
- Six wings, 3 per side (upper / middle / lower), each 3 broad primaries + 3 shorter coverts staggered in rows, swept back and curving, gold quills, gold strut and ball joint; span cut about 25 percent.
- Halo: one thin 12-segment gold ring tilted back behind the head, plus 5 star sparkles. The old double octagon and the two floating ring blades (with the stray grey spike bars) were removed.
- Glaive: now diagonal (blade low on the right, shaft rising across to the left hand like the card), 3D-rotated cubes: gold ball finial, navy grip, socket, broad silver leaf blade with gold filigree, two large curved crescent blades with gold rims, tip.
- Pose: left hand grips the shaft (arm raised forward), right arm reaches forward/outward, legs stepped one forward and one back.
- Texture: neutral whites brightened and given a soft blue shadow in a post pass (gold and navy untouched).
- Palette: porcelain (240,240,245), gold (236,190,84), navy (52,56,140), hair silver (236,242,252), eyes blue.

## How built
- Blockbench side: `tools/blockbench/gacha_new/war_doll.py` writes `tools/blockbench/gacha/war_doll.bbmodel` + `war_doll_sheet.png`. The script has a small matrix helper so any group of cubes can be rotated about a pivot (arms, legs, wings, halo, glaive) and written back as one euler per cube. The .bbmodel is written by script (rule-15 fallback), not hand-modelled in the app; it was opened and rendered in the real Blockbench web build (`gacha_shot.js`). The sheet packer now comes from `cinder_sage.build256` (gale_lancer no longer exports it).
- Blender side: `tools/blender/gacha_war_doll_prop.py` models the new glaive head (leaf + two crescents), a ring blade and a feather wing; `prop_blender.glb` / `prop_blender.png` are the design reference only, not baked into the entity texture.

## Honest limits
- Arms are straight rotated blocks (no elbow bend); the right hand is a plain block, not an open palm with fingers.
- The glaive crosses in front of the skirt and legs from the front view, as on the card.
- Blockbench shows white faces at about 78 percent brightness, so whites render light grey.
- Side effect: `A.skin` writes `src/main/resources/assets/anime_multiverse/textures/entity/gacha/war_doll.png` (new file, my id, uncommitted).
- Not wired into the mod; owner approval first (rule 18).
