# Sovereign of Hollow Stars (hollow_star, SUR mage) - 3D design preview

Files: `front.png`, `three.png`, `back.png` (real Blockbench renders), `compare.png` (card | three-quarter), `prop_blender.png` / `prop_blender.glb` (Blender prop).
Sources: `tools/blockbench/gacha_new/hollow_star.py` -> `tools/blockbench/gacha/hollow_star.bbmodel` + `hollow_star_sheet.png` (256x256); `tools/blender/gacha_hollow_star_prop.py`.

## Design (from the card)
- Palette: deep indigo-to-violet robe (smooth gradient, a few white star pixels); translucent white-lavender iridescent cloth over a dark indigo cloak underside; silver hair; silver trim.
- Parts: long silver hair fanned into 7 locks plus side locks and wisps; dark veil over the lower face with two glowing violet eyes; silver circlet with spikes; large halo ring behind the head carrying 7 dead stars of mixed size and pale-grey shades;
  galaxy-swirl "hollow star" chest in a silver frame; 4-panel starry skirt ending at the boots; white cloak (shoulder mantles, indigo back drape, two tails, edge panels); one tight orbit ring at the hips (the huge back ring and cyan ring were cut);
  silver chains with hanging star charms; tall dark boots with silver trim and toe caps.
- Pose: wide and open. Right arm raised up and out (z -125) holding a black hole above the palm (violet-black swirl core, violet and white accretion disc, lens ring); left arm opened outward (z +100). Sleeve wings drape under both arms and 3 tapered ribbons trail from each.
- Glow: a second emissive texture (`hollow_star_glow.png`) with an inflated twin of the black hole, dead stars, halo beads, crown gem, chest galaxy and charms.

## How it is built
- Blockbench-format cubes (189 in the file: ~150 model cubes + 24 emissive twins + 11 player cubes; 256x256 sheets). Cloth painted by pattern functions (cosmos gradient / holo gradient / strand / galaxy / vortex) through `paint_cube`. Rings are closed loops of single-axis-rotated cubes.
- Blender prop master (`tools/blender/gacha_hollow_star_prop.py`) is unchanged and still NOT imported into the .bbmodel.

## Honest limits
- The .bbmodel is WRITTEN BY A SCRIPT (rule-15 fallback), not hand-modelled in the Blockbench app; Blockbench was only used to render the previews.
- Cube count did not drop to 120 (the emissive twins and ribbons add cubes); the rings were cut instead. Cloth cannot be translucent; the emissive layer was checked only as a texture, not in game.
- Figure is still short-legged (player rig), arm rotations are z-only, face is 8x8 pixels.
