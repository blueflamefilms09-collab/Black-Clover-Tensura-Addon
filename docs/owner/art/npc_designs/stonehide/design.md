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

---
# ART-1 redo (v3) - owner feedback: "make clear what he holds are his weapons"
Files: `tools/blockbench/gacha_new/stonehide_v3.py` -> `tools/blockbench/gacha/stonehide_v3.bbmodel` (+ `_sheet.png`); props `tools/blender/gacha_stonehide_art1.py` (+ `gacha_art1_lib.py`) -> `prop_blender.png`, `tools/blender/out/gacha_stonehide_art1.glb`.
Previews: `art1_{front,three,back}_{armour,nude}.png` (+ `art1_overview.png`). Old v1/v2 files are kept untouched (rule 2).
- Body is now a real human under the gear (bare skin cubes `B_*`, armour `A_*`, weapons `W_*`): the "nude" renders hide all `A_*` cubes (he keeps a loincloth).
- Signature pose: GUARD STANCE. Tower shield planted out to his right (viewer's left) with the forearm bent behind it, stone maul raised head-up on his left. Shield and maul are separated from the body by a gap and drawn as clean silhouettes.
- Shield is now a standalone slab with brass rims; maul is a long haft + big five-knob stone head with a rune gem.

## Weapon: CAIRNBREAKER (stone-knuckle maul, with the Monolith shield as its off-hand half)
Engravings (rule 6) are not picked here; main chooses them from the `#tensura:engraving` tag when wiring (heavy-crush / guard fit).
1. **Landslide Slam** - 1.2 s charge, then the maul drives into the ground; a cone of rubble rolls forward, knocking back and staggering.
2. **Monolith Guard** - hold block: shield plants, absorbs damage into a stored "Weight" counter; releasing it shoves everyone in front away with the stored amount.
3. **Fault Line** - a glowing crack races from his feet; enemies on it are slowed and take bonus damage from the next hit.
VFX (AAA Souls-like, description only, no code): the maul's rune core pulses ember-orange and dust drips off the head while idle; on a slam the screen holds for 3 frames (hit-stop), a ring of dust and flung rocks bursts out, the fault line glows white-hot at the crack and cools to orange embers as it travels; the Monolith rune flares at the moment a hit is absorbed, with a low stone-grinding thud and slow floating rock motes.

---
# Weapon, Minecraft-style (ART-1, replaces the smooth Blender render for review): `weapon_mc.png`
Made in Blender (`tools/blender/gacha_art1_mc.py stonehide`): cube-built, 16x16 pixel textures with box projection and Closest filtering (one pixel size everywhere), emissive pixel runes (real glow), faint purple enchant-glint shell. Weapon = **Cairnbreaker** maul + **Monolith** shield (abilities and VFX above are unchanged: Landslide Slam, Monolith Guard, Fault Line). Extra VFX notes: the five head stones hum and shed pixel dust; the diamond rune pulses on every blocked hit; enchant glint sweeps diagonally every 2 s.
Not yet: baked mod texture / item model, engravings (rule 6), Better Combat file (rule 13). Preview + script only.


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Cairnbreaker maul + Monolith shield**. scale: maul ~29 px tall, shield 23 px tall (player 32 px). Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
