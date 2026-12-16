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

---
# ART-1 redo (v3) - owner feedback: wings perfect, halo good; weapon and armour not good: redo both
Files: `tools/blockbench/gacha_new/war_doll_v3.py` -> `tools/blockbench/gacha/war_doll_v3.bbmodel`; glaive `tools/blender/gacha_war_doll_art1.py` -> `prop_blender.png` + `tools/blender/out/gacha_war_doll_art1.glb`. Previews `art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`. v1/v2 untouched.
- KEPT (unchanged, the v1 builders `wing()` / `halo()` from war_doll.py are called as-is): six layered wings and the tilted halo with sparkles; they stay in the nude render too (they are part of the doll, not armour).
- REPLACED armour (Iron's-style layered shells instead of bulky white blocks): sculpted cuirass (gold sternum seam, gem), separate gorget and back plate, navy waist + gold belt, three overlapping porcelain faulds, ragged navy skirt with gold stars (back + sides), plated thigh/greaves with gold front ridge, ball-joint gold knees/elbows/shoulders (rotated diamond cubes = the doll joints), three stacked petal pauldrons, gauntlets with four open fingers, sabatons with gold toe + spur, silver bob (side + back curtains), gold tiara with gem and two small wings.
- Human: real player skin (porcelain, silver fringe, blue Minecraft-style eyes), player cubes, real knee bend (thigh + shin bones).
- Signature pose (card): FLOATING mid-air, body tilted back 10 deg and lifted off the ground, right knee drawn up, right hand open, left hand on the long glaive that runs diagonally down to the viewer's right.
- REPLACED weapon: the old thin diagonal staff is now the Seraph Glaive: pearl shaft with gold bands and navy grip, winged guard, large swept crescent blade with gold inlay + blue gem, navy ribbon, floating halo ring (Blender mesh; cube version in the model).

## Weapon: SERAPH GLAIVE "Halo's Edge"
1. **Halo Sweep** - a wide horizontal slash that leaves a ring of light; enemies inside are pushed out and briefly stunned.
2. **Wings of Judgement** - spreads the six wings, each feather flicks a homing light shard to nearby enemies.
3. **Descent** - hovers up, then dives blade-first, pinning the target and bursting into a cross of light.
VFX (description only): idle - the halo drifts around the blade, feathers fall and dissolve into gold motes; Halo Sweep - the crescent leaves a long gold-white arc that lingers and fades like a stained-glass ray; Wings - feather shards trace curved paths with soft bell tones; Descent - a bright vertical light column, a cross-shaped impact flare, and falling feathers with slow-motion hit-stop.
Honest limits: script-written .bbmodel (rule-15 fallback); the front render crops the long glaive tip at the frame edge (three-quarter view shows it whole); the blade polygon in Blender is a simple crescent, not a sculpted one.


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Seraph Glaive 'Halo's Edge'**. scale: glaive ~52 px. Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
