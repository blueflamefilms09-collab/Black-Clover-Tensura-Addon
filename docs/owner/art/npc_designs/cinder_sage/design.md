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

---
# ART-1 redo (v3) - owner feedback: plain arms OK, Iron's Spells mage armour, staff from existing staffs + Iron's
Files: `tools/blockbench/gacha_new/cinder_sage_v3.py` -> `tools/blockbench/gacha/cinder_sage_v3.bbmodel`; weapon `tools/blender/gacha_cinder_sage_art1.py` -> `prop_blender.png` + `tools/blender/out/gacha_cinder_sage_art1.glb`. Previews `art1_{front,three,back}_{armour,nude}.png`, `art1_overview.png`. v1/v2 untouched (rule 2).
- Followers stay human: real 64x64 Minecraft player skin (white hair + beard, amber eyes, grey brow) on player-proportion cubes (new `gacha_art1.skin64/player_parts`), plain blocky arms (open palm built from 5 small cubes only on the thrown-out hand).
- Armour (Iron's Spells rules from docs/research/irons/breakdown.md): one loud silhouette (deep hood with red lining and a drooping peak), layered shells (hood, coat shell, long skirt with open slit showing a grey-violet inner robe, back skirt, sleeve shells), tiny palette (charcoal + crimson + ONE metal, gold), ragged ember hems (yellow > orange > red), gold-edged pauldrons, belt with lantern + book + tassel, red back-cape with ember hem. Nude render = player skin in his red undershirt.
- Signature pose (from the card): stands calm, right hand on the staff, LEFT ARM THROWN OUT forward-left with an open palm.
- Staff (Iron's staff rule: thin shaft + ONE ornamented head): gnarled black wood in three bent segments, knots, a twig, red grip, gold ring, six hooked prongs round an ember core. The in-model staff is cubes; the hero version is the Blender mesh (shaft curve, hooked prongs, glowing core + ring cracks, orbiting burning pages).

## Weapon: EMBERWAKE STAFF
1. **Burning Page** - flicks a page from the orbiting set; it flies as a homing flame card and bursts into an ember cloud.
2. **Cinder Veil** - the hem of his coat flares, leaving a drifting curtain of ash and embers that blocks projectiles and hides him for a moment.
3. **Last Library** - calls up a short wall of burning bookshelves in front of him; enemies touching it are ignited and slowed.
VFX (description only): idle - six prongs breathe the orb between amber and white-gold, loose pages orbit slowly shedding sparks; cast - the orb contracts to a pinpoint, the world dims for two beats, then releases a shock-ring of sparks with 4 frames of hit-stop; ash trails hang in the air and glow orange when passing the staff head; shelves rise with a grinding wooden sound and shower burning paper confetti.
Honest limits: .bbmodel is script-written (rule-15 fallback); arms are single cubes (no elbow); staff head in the cube model is a simplified version of the Blender hero.


---
# Minecraft-style weapon (ART-1, final review set)
`weapon_mc.png` (Blender, cube-built, 16x16 pixel textures, emissive glow, NO glint shell) and `weapon_inhand.png` (same scale as the skin, 12 px per unit, to check size). Weapon: **Cantor's Cinderstaff (RENAMED from 'Emberwake', which is ART-2's ember_archmage staff)**. scale: staff ~50 px (1.6x player); abilities Burning Page / Cinder Veil / Last Library unchanged. Abilities and AAA Souls-like VFX text: see the weapon section above (unchanged). Not baked to a mod item model yet; engravings (rule 6) and Better Combat file (rule 13) pending.
