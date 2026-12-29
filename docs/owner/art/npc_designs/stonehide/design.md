# Stonehide Brute (SR tank) - 3D design (revised)

Card: towering canyon brute, warm rust/tan rock-plate arms and shoulders, laced leather vest, fur trims, heavy belt with pouches, torn kilt and cape, headband + eyepatch + scarred face, carved monolith shield (his right, viewer's left) and a wooden club with a stone-knob head (his left).

## What changed (review fixes)
- Palette: stone is now warm tan-grey with rust-tinted mottled cells, irregular blocks, partial cracks (no cold grey brick). Leather/skin use low-frequency shading instead of per-pixel noise.
- Proportions: about 66 units tall (was 52); broad chest (26 wide) tapering to a 20 waist (V-taper), thick neck, 14^3 head with a protruding jaw, bigger shoulders (two stacked pauldrons + fur each side).
- Arms: both arms same length, stone upper arm + wrapped forearm + stone fist, so the left arm no longer merges with the shield.
- Shield: one 20x40 carved monolith slab standing in front of the arm, chiselled border, glowing rune, crumbled corners/top, three studded leather straps, grip bar to the fist.
- Club: wooden handle with leather grip wrap and pommel, clustered stone-knob head (core + 5 knobs) with a glowing gem, now wired into the cube model (the Blender club is a separate reference).
- Outfit: lace-up chest, belt with brass buckle + glowing gem + stone studs, two pouches, shin wraps, thigh straps, ragged torn tabard (uneven strips, rips), side flap.
- Face/hair: inflated hair cube with ragged edge, red headband, eyepatch, scar, heavy brow, stubble, grim mouth on the jaw cube.
- Back: torn cape, two stone plates on the shoulder blades, crossed straps, fur collar.
- Grandeur: rust-orange glowing runes (shield, pauldrons, belt gem, club gem) and 6 floating crumbled rock chunks.

## Parts (74 cubes, one 256x256 box-UV sheet)
Built by `tools/blockbench/gacha_new/stonehide.py` -> `tools/blockbench/gacha/stonehide.bbmodel` + `stonehide_sheet.png` (script-written .bbmodel, rule-15 fallback, not made by hand in the Blockbench app). Rendered in the real Blockbench web app with `gacha_shot.js stonehide <out> 33 185`.

## Honest limits
- `prop_blender.png` is the OLD Blender reference render (stacked-brick shield, bumpy club); Blender is not installed in this session, so `tools/blender/gacha_stonehide_prop.py` was updated to the new palette and monolith shield/wood club but not re-rendered.
- Legs are still fairly short under the tabard; stone is pixel texture, not sculpted; fur is a noise pattern. Not seen in the game, no rig/animation.
