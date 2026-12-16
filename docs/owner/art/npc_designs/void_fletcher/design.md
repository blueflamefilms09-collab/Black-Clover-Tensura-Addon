# Void Fletcher (SSSR archer) - 3D design

Builder: `tools/blockbench/gacha_new/void_fletcher.py` -> `tools/blockbench/gacha/void_fletcher.bbmodel` + `void_fletcher_sheet.png` (256x256 sheet, skin top-left 64x64). 141 cubes.

## Parts
- Hair/face: silver-white skin hair, long silver back fall and face locks, one glowing violet eye (other hidden by a fringe), pointed ear.
- Hood and cloak: black-violet hood with glowing star lining and gold brim, back cape with star lining, tattered violet side/back panels, gold-edged mantle.
- Outfit: black corset with gold lacing and star clasp, gold chain belt, asymmetric tattered black/violet skirt, black sleeves with gold bracers, gold pauldrons.
- Legs: thigh-high black boots, gold knee bands and toe caps, violet thigh strap.
- Weapon: tall black-gold longbow in the left hand (limb cubes along a curve, gold fins/tips, light-thread string), dark-star arrow with violet head.

## Palette
Black (30,22,44), deep black (16,12,26), violet (104,50,170), dark violet (58,28,100), gold (222,178,90), silver (224,226,240), glow pink-violet (236,150,255).

## How it was built
- Blockbench-format cubes: the whole character and the in-model bow. The .bbmodel is WRITTEN BY A SCRIPT (rule-15 fallback, as with the Wavecaller Adept), not hand-modelled in the Blockbench app; previews were rendered by the real Blockbench (headless Chromium) via `gacha_shot.js`.
- Blender (bpy, Cycles CPU): `tools/blender/gacha_void_fletcher_prop.py` models the bow (NURBS limbs, gold trim, fins, tips, glow string) and nocked dark-star arrow; exports `tools/blender/out/void_fletcher_bow.glb` and renders `prop_blender.png`. Plain bpy with flat materials, no UV bake. The in-game bow is the cube version; the Blender mesh is the higher-fidelity prop reference.

## Honest limits
- One render round only; not iterated to owner-picky standard. Silver hair reads mostly as a grey-white fringe in front view (hood covers it); the arrow and bow limb curve are cube-stepped.
- The card's cosmic purple backdrop, flowing ribbons and leg-raised action pose are not reproduced (static pose).
- Nothing wired into the game.


## Revision 2 (design fix)
- Silhouette: head/torso/arms lifted 3 so the legs read long; thigh cubes with gold garters; side-step stride (front leg forward 18 deg, back leg back 15 deg); bow arm pointing at the target, draw arm bent back to the string.
- Hair: layered silver/lavender cubes down the back, wind-swept side streams and face locks; pointed ears; face repainted (crisp violet eye, dark brow, silver fringe over the other eye).
- Outfit: open V bodice with gold lacing and chest chain, three gold chains at the waist, vambraces, stockings + gold garters, winged gold greaves with pointed toes, quiver (strap + fletching) and belt pouch attached to belt/back.
- Cloak/skirt: several ragged layered panels at different angles, flared asymmetric hem, floating tatters, glowing magenta edges, saturated violet hood lining.
- Bow: gold limbs with violet inlay, ring tips, star finial, luminous string drawn to the hand, star-tipped glowing arrow. Blender prop: gold limbs, thicker, black grip, glowing string, bigger star arrow, gradient backdrop.
- Aura: ring of 8 floating shards and 15 star specks (cubes; 141 cubes total, all static, no per-tick cost).

## Honest limits (rev 2)
- Still the rule-15 fallback: the .bbmodel is written by the script, not hand-modelled in the Blockbench app. Three render rounds only.
- Silhouette is cluttered at the skirt/cape and the card's raised-leg pose is only approximated by a stride; the stance is not a true sideways turn (cube rotations are single-axis).
- Star halo/shards are cube approximations; no emissive in Blockbench, brightness comes from texture colour only. Not seen in game.

---
# ART-1 redo (v3) - owner feedback: bow not good (Blender); the arrow should be a magic ability going off, not a stick
Files: `tools/blockbench/gacha_new/void_fletcher_v3.py` -> `tools/blockbench/gacha/void_fletcher_v3.bbmodel`; bow + effect `tools/blender/gacha_void_fletcher_art1.py` -> `prop_blender.png` + `tools/blender/out/gacha_void_fletcher_art1.glb`. Previews `art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`. v1/v2 untouched.
- Human elf: real player skin (violet eye, white fringe swept over the other eye, pointed ear cubes), player cubes, 2-bone drawing arm so the hand really reaches the cheek.
- Armour (Iron's shadowwalker/pyromancer rules: one loud silhouette + tiny palette): deep black hood with a gold brim and violet star flecks, black halter with gold chain lattice, purple asymmetric skirt tiers with ragged hems, black thigh boots with gold filigree + heel spike, bracers with gold bands, one tall gold-edged pauldron on the bow shoulder, tattered double cloak.
- Signature pose (card): LUNGING DRAW in a 3/4 view aiming right: front knee bent, back leg extended, left arm straight out holding the bow, right hand at the cheek on the string, long windswept silver hair streaming back (3 curved chains).
- Bow (redone): recurve with six tapering limb segments per side that curve toward the archer, gold grip/riser, hooked gold tips, violet light string. In Blender: curved black limbs, gold vine filigree with leaves, hooked tips, light string.
- ARROW IS NOW A MAGIC EFFECT: no shaft/fletching. At the nock a void-star flare (two crossed 4-point plates + a rotated white one + white core), a thin light beam, three rune rings of increasing size (gold/violet) in front of the bow, light streaks and sparks.

## Weapon: ECLIPSE RECURVE "Nightfall's Reach"
1. **Void Star Shot** - charge draws a growing star at the nock, release fires a piercing beam-bolt that leaves a star-shaped scorch.
2. **Rune Volley** - draws, the rune rings split into five light bolts that fan out and home on separate targets.
3. **Singularity Arrow** - a slow dark-violet orb that pulls enemies in and detonates into a shockwave of star shards.
VFX (description only): idle - the string glows and sheds violet motes, tiny stars orbit the grip; charging - the world dims, a lens-flare cross grows at the nock while three rune rings spin and tighten into it, with a rising choir-like hum; release - 4 frames of hit-stop, a white-hot streak with a trailing glittering ribbon, a ring shockwave at the bow and chromatic edge on the beam; impact - a star-shaped crater with falling glitter.
Honest limits: script-written .bbmodel (rule-15 fallback); the face is in profile in the 3/4 render so check front view; hair is cube chains.


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Eclipse Recurve 'Nightfall's Reach' + magic-effect arrow (void star + rune rings, no stick)**. scale: bow ~34 px (1.1x player). Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
