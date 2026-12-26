# How every weapon sits in the hand

This is a check only. Nothing in the mod was changed. All pictures are offline renders, not game screenshots.
Lengths are in blocks (1.00 = one block, a player is 1.8 high). "px" is a skin pixel (1/16 block).

## Short answer

- 645 weapon models were measured: every model file an item uses, all forms, all bow and crossbow draw steps, both hands, third and first person, plus two weapons that are drawn as flat pictures.
- 256 of them have something wrong with how they are held. 35 more are only long, short, or touch the ground.
- Most of it comes from a few shared mistakes, so a few fixes cure most of the list.
- The other 354 look right by the numbers and in the pictures.

## Fix these first

| Order | What | Models | Where the mistake is |
|---|---|---|---|
| 1 | **All 45 upgraded-look weapons are held in the wrong place.** The upgraded look is ON by default, so this is what players see. Two hang beside an empty hand. | 45 | The game looks the weapon up as `up/<name>`, finds no hold values and guesses. Drop the `up/` before the lookup (`WeaponGrip.resolve`), then give each dark Djinn weapon its own grip point. |
| 2 | **Bows float in front of the fist, and slide while drawn.** Up to 0.15 in front at rest, 0.24 at full draw. | 12 at rest, 60 draw steps | The grip is taken from the middle of bow + string + arrow, which moves as you draw. Write the grip point down once per bow. Draw steps of the legendary bow forms must also read the hold values of `legendary_bow`. |
| 3 | **Hand misses the grip.** | 40 | One grip point per weapon. For several swords the grip finder stops at the pommel and falls back to 6 % of the length, so the hand closes on the pommel. |
| 4 | **Items in the left hand sit beside the fist.** | 23 | The item file has no left-hand entry. Minecraft mirrors the right one, our grip code does not. |
| 5 | **Loaded crossbows point at the sky.** | 7 | They use the hold values of a sword. |
| 6 | **Lowered shields cannot be seen in first person.** | 22 | The hold values have no forward push. See the note on G: check in a game first. |
| 7 | **Katanas and other blades the wrong way round.** | 21 + 11 | The models themselves. |

## Your two earlier findings

- **"Most katanas curve the wrong way": true.** 18 of the 19 katanas, plus 3 other curved swords (`wavebreaker`, `hellblaze_the_demon_sin`, `legendary_sword__wind_king_katana`). Only `shishou_form_katana` is right. A real katana has its edge on the outside of the bend.
  - 4 are simply back to front: mirror them.
  - 16 have the edge on the correct side but bend toward it. **Do not mirror these**: that would turn the edge to the holder. The blade has to be bent again.
  - 1 is a wooden sword without an edge.
  - The rule is also written the wrong way in `docs/weapon_scale_orientation.md` line 18 and `tools/relics/weapon_orientation.py` line 58. Correct those first or new katanas will copy the mistake.
  - Your notes move katanas and relics to the chat "Relics Redesigns and Upgrades"; this list is for that chat.
- **"The Veilbow is held backwards": true.** The string is on the far side and the hand is on the string side, at rest and in all three draw steps.

The new Moonblades (on this branch, not released yet) are held correctly in both hands.

## Meant to float (not counted as wrong)

Gems, orbs, rings, sparks and shards that circle a weapon, for example the siderite stones, the chakram and astralis rings, the Demon-Slayer shards and the flower head of `djinn_weapon_zagan`. For these only the handle was judged.
The five `vassal_carriage` looks have no handle at all (group I). They are the only whole items where you have to say whether floating is wanted.

## Your decisions

1. Carriages: float beside the hand, or a small handle?
2. Djinn weapons are 1.7 to 4.3 long. They are protected, so no size change is proposed. Keep them?
3. `permafrost_sabre`: the docs say you approved its curve. Keep it?
4. `black_gunblade_of_envy`: barrel in front (now) or edge in front?
5. Short weapons in group L: keep them small? `emberwake_staff` is already being remade.
6. `giant_jawblade` (sheet b3): the big teeth point to the holder, small teeth to the front. A jaw has teeth on both sides, so it is not counted as wrong. Turn it so the big teeth lead?

## All findings

A model can be in more than one group. "Off its place" is the distance from the spot where the hand holds other weapons. Pictures are in `renders/`; each group names its sheet. Every weapon in a table is on a sheet, except the first two draw steps in group E (each bow is shown once: full draw, or step 1 for the legendary forms).

### A. Upgraded look held in the wrong place (sheets a1 to a4): 45

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| djinn_weapon_vassago_dark | hand is empty, weapon hangs off to the side | nearest part 0.54 away | A: look the item up without `up/` |
| djinn_weapon_furfur_dark | hand is empty, weapon hangs off to the side | nearest part 0.49 away; 2.78 long (class limit 1.8) | A: look the item up without `up/` |
| djinn_weapon_bael_dark | held too far up, on the blade or head side | 1.07 along the weapon, 0.25 off its place; 3.47 long (class limit 3.0) | A: look the item up without `up/` |
| djinn_weapon_belial_dark | held too far up, on the blade or head side | 0.91 along the weapon, 0.25 off its place; 3.63 long (class limit 3.0) | A: look the item up without `up/` |
| djinn_weapon_amon_dark | held too far up, on the blade or head side | 0.88 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_gusion_dark | held too far up, on the blade or head side | 0.80 along the weapon, 0.25 off its place; 3.25 long (class limit 1.3) | A: look the item up without `up/` |
| djinn_weapon_alloces_dark | held too far up, on the blade or head side | 0.77 along the weapon, 0.25 off its place; 3.70 long (class limit 1.8) | A: look the item up without `up/` |
| djinn_weapon_amdusias_dark | held too far up, on the blade or head side | 0.71 along the weapon, 0.25 off its place; 3.16 long (class limit 1.3) | A: look the item up without `up/` |
| djinn_weapon_murmur_dark | held too far up, on the blade or head side | 0.58 along the weapon, 0.25 off its place; 3.66 long (class limit 1.8) | A: look the item up without `up/` |
| djinn_weapon_haagenti_dark | held too far up, on the blade or head side | 0.56 along the weapon, 0.25 off its place; 3.46 long (class limit 1.2) | A: look the item up without `up/` |
| djinn_weapon_vepar_dark | held too far up, on the blade or head side | 0.51 along the weapon, 0.25 off its place; 3.48 long (class limit 1.8) | A: look the item up without `up/` |
| djinn_weapon_zepar_dark | held too far up, on the blade or head side | 0.41 along the weapon, 0.25 off its place; 3.24 long (class limit 2.0) | A: look the item up without `up/` |
| sanguine_wardens_cleaver | held too far down, behind the handle | 0.38 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_valefor_dark | held too far down, behind the handle | 0.37 along the weapon, 0.25 off its place; 3.03 long (class limit 0.9) | A: look the item up without `up/` |
| djinn_weapon_furcas_dark | held too far up, on the blade or head side | 0.37 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_glasya_labolas_dark | held too far down, behind the handle | 0.34 along the weapon, 0.25 off its place; 2.98 long (class limit 0.9) | A: look the item up without `up/` |
| djinn_weapon_bifron_dark | held too far up, on the blade or head side | 0.33 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_barbatos_dark | held too far down, behind the handle | 0.33 along the weapon, 0.25 off its place; 3.36 long (class limit 1.6) | A: look the item up without `up/` |
| djinn_weapon_agares_dark | held too far up, on the blade or head side | 0.29 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_andromalius_dark | held too far up, on the blade or head side | 0.26 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_kimaris_dark | held too far up, on the blade or head side | 0.26 along the weapon, 0.25 off its place; 4.17 long (class limit 3.6) | A: look the item up without `up/` |
| djinn_weapon_crocell_dark | held too far up, on the blade or head side | 0.23 along the weapon, 0.25 off its place; 3.70 long (class limit 2.6) | A: look the item up without `up/` |
| djinn_weapon_andrealphus_dark | held too far up, on the blade or head side | 0.23 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_vinea_dark | held too far up, on the blade or head side | 0.23 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_marchosias_dark | held too far down, behind the handle | 0.22 along the weapon, 0.25 off its place; 2.28 long (class limit 0.9) | A: look the item up without `up/` |
| djinn_weapon_shax_dark | held too far down, behind the handle | 0.22 along the weapon, 0.25 off its place; 3.29 long (class limit 0.9) | A: look the item up without `up/` |
| djinn_weapon_zagan_dark | held too far up, on the blade or head side | 0.19 along the weapon, 0.25 off its place; 3.90 long (class limit 2.6) | A: look the item up without `up/` |
| djinn_weapon_balam_dark | held too far up, on the blade or head side | 0.19 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_decarabia_dark | held too far down, behind the handle | 0.18 along the weapon, 0.25 off its place; 3.16 long (class limit 0.9) | A: look the item up without `up/` |
| djinn_weapon_buer_dark | held too far up, on the blade or head side | 0.17 along the weapon, 0.25 off its place; 3.51 long (class limit 2.6) | A: look the item up without `up/` |
| deepwatch_harpoon | held too far up, on the blade or head side | 0.17 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_sitri_dark | held too far down, behind the handle | 0.16 along the weapon, 0.25 off its place; 2.73 long (class limit 1.6) | A: look the item up without `up/` |
| djinn_weapon_baal_dark | held too far up, on the blade or head side | 0.15 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_focalor_dark | held too far up, on the blade or head side | 0.15 along the weapon, 0.25 off its place; 4.26 long (class limit 3.6) | A: look the item up without `up/` |
| djinn_weapon_paimon_dark | held too far up, on the blade or head side | 0.15 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| reflected_kings_mirrorblade | held too far down, behind the handle | 0.12 along the weapon, 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_dantalion_dark | right part of the weapon, wrong place in the hand | 0.25 off its place; 3.21 long (class limit 2.6) | A: look the item up without `up/` |
| djinn_weapon_camio_dark | right part of the weapon, wrong place in the hand | 0.25 off its place; 3.30 long (class limit 2.6) | A: look the item up without `up/` |
| chronarchs_pendulum_sabre | right part of the weapon, wrong place in the hand | 0.25 off its place | A: look the item up without `up/` |
| aurliels_seraph_halberd | right part of the weapon, wrong place in the hand | 0.25 off its place | A: look the item up without `up/` |
| djinn_weapon_seere_dark | right part of the weapon, wrong place in the hand | 0.25 off its place; 3.42 long (class limit 1.3) | A: look the item up without `up/` |
| orials_starfall_staff | right part of the weapon, wrong place in the hand | 0.25 off its place | A: look the item up without `up/` |
| paradox | right part of the weapon, wrong place in the hand | 0.25 off its place | A: look the item up without `up/` |
| rimeheart_greatblade | right part of the weapon, wrong place in the hand | 0.25 off its place | A: look the item up without `up/` |
| valkarins_stormlance | right part of the weapon, wrong place in the hand | 0.25 off its place | A: look the item up without `up/` |

### B. Katanas: bend and edge (b1, b2): 21

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| bloodbound_katana | edge faces forward (right), but the blade bends toward its edge | bend 2.6 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| corpse_eater | edge faces forward (right), but the blade bends toward its edge | bend 4.1 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| demon_slasher_katana | edge faces forward (right), but the blade bends toward its edge | bend 2.4 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| dragon_tooth_blade_red | edge faces forward (right), but the blade bends toward its edge | bend 2.5 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| hakurou_school_practice_katana | edge faces forward (right), but the blade bends toward its edge | bend 1.7 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| hellblaze_the_demon_sin | edge faces forward (right), but the blade bends toward its edge | bend 1.9 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| ilmare_gin_the_starlight_silver | edge faces forward (right), but the blade bends toward its edge | bend 2.4 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| katana_of_carnage | edge faces forward (right), but the blade bends toward its edge | bend 2.7 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| katana_of_the_crimson_shogun | edge faces forward (right), but the blade bends toward its edge | bend 2.1 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| kusanagi_the_grass_cutter | edge faces forward (right), but the blade bends toward its edge | bend 2.3 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| legendary_sword__wind_king_katana | edge faces forward (right), but the blade bends toward its edge | bend 2.1 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| miasma_infused_katana | edge faces forward (right), but the blade bends toward its edge | bend 2.1 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| selection_hopefuls_bokken | wooden, no edge; bends slightly to the front | 0.9 % of the blade | bend the other way (optional) |
| shadowsteel_katana | edge faces forward (right), but the blade bends toward its edge | bend 2.5 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| vassal_katana | edge faces the holder AND the blade bends to the front | thick back in front; bend 1.6 % of the blade | mirror the blade front to back: cures both; hilt follows |
| vassal_katana__sakura_stone_katana | edge faces forward (right), but the blade bends toward its edge | bend 2.5 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| vassal_katana__siderite_katana | edge faces the holder AND the blade bends to the front | thick back in front; bend 3.8 % of the blade | mirror the blade front to back: cures both; hilt follows |
| vassal_katana__soul_eater_katana | edge faces forward (right), but the blade bends toward its edge | bend 2.3 % of the blade | re-bend the blade backward; a mirror would turn the edge round |
| vassal_katana__white_tiger_katana | edge faces the holder AND the blade bends to the front | thick back in front; bend 2.2 % of the blade | mirror the blade front to back: cures both; hilt follows |
| void_origin_katana | edge faces the holder AND the blade bends to the front | thick back in front; bend 1.6 % of the blade | mirror the blade front to back: cures both; hilt follows |
| wavebreaker | edge faces forward (right), but the blade bends toward its edge | bend 1.6 % of the blade | re-bend the blade backward; a mirror would turn the edge round |

### C. Other edges and left halves back to front (b2, b3): 11

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| time_bender_dadao | edge toward the holder, thick back in front | 5.1 % bend | mirror front to back |
| krakeblade | edge toward the holder, spiked back in front | 180 degrees | mirror front to back |
| black_gunblade_of_envy | edge toward the holder, barrel in front | 180 degrees | ask: mirror it, or keep the barrel in front |
| black_gunblade_of_envy_coil | same as above | 180 degrees | same as above |
| frostfang | axe blade toward the holder, spikes in front | 180 degrees | mirror front to back |
| permafrost_sabre | no real edge; bends to the front | 2.4 % bend | mirror front to back (docs say the sprite curve was approved: ask) |
| twin_hook_swords_left | left half: hook toward the holder | mirrored twice | use the right half's direction; the game mirrors the hand itself |
| whirling_blades_left | left half: bends to the front | mirrored twice | same |
| twin_swords_of_deflection_left | left half: hook toward the holder | mirrored twice | same |
| vassal_projectile__hatchet | axe blade toward the holder, back spike in front | 180 degrees | mirror front to back |
| east_blue_cutlass | sabre bends to the front, toward its edge (same fault as `permafrost_sabre`) | 1.9 % bend | mirror front to back: both sides of the blade are sharpened alike, so nothing else changes |

### D. Bows the wrong way round (c1): 5

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| veilbow | bow is backwards: string away from the holder, wood behind the fist | 180 degrees; bow grip 0.11 behind the fist | turn 180 degrees, grip on the wood (veilbow_brokenbond preview has a remake) |
| veilbow_pull1 | bow is backwards: string away from the holder, wood behind the fist | 180 degrees; bow grip 0.17 behind the fist | turn 180 degrees, grip on the wood (veilbow_brokenbond preview has a remake) |
| veilbow_pull2 | bow is backwards: string away from the holder, wood behind the fist | 180 degrees; bow grip 0.26 behind the fist | turn 180 degrees, grip on the wood (veilbow_brokenbond preview has a remake) |
| veilbow_pull3 | bow is backwards: string away from the holder, wood behind the fist | 180 degrees; bow grip 0.31 behind the fist | turn 180 degrees, grip on the wood (veilbow_brokenbond preview has a remake) |
| nightfalls_reach | bow modelled a quarter turn round: string beside the hand | 90 degrees; nearest part 0.10 | turn the model 90 degrees about its length |

### E. Bows that slide while drawing (c2, c3): 60

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| arashs_stella_bow (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.10, draw -0.00 / 0.15 / 0.24 | write the bow grip point once and use it for every step |
| divine_mercy (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.06, draw -0.01 / 0.10 / 0.17 | write the bow grip point once and use it for every step |
| embrasure (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.09, draw -0.01 / 0.12 / 0.19 | write the bow grip point once and use it for every step |
| legendary_bow (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.05, draw -0.07 / 0.09 / 0.17 | write the bow grip point once and use it for every step |
| silver_eagles_galewing_bow (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.08, draw -0.02 / 0.11 / 0.18 | write the bow grip point once and use it for every step |
| spirit_of_boreas (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.10, draw -0.03 / 0.13 / 0.21 | write the bow grip point once and use it for every step |
| starforged_aeon_bow (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.09, draw 0.06 / 0.19 / 0.23 | write the bow grip point once and use it for every step |
| the_dragons_spirit (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.07, draw -0.04 / 0.10 / 0.18 | write the bow grip point once and use it for every step |
| the_reaver (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.08, draw -0.03 / 0.10 / 0.17 | write the bow grip point once and use it for every step |
| thornmothers_briar_bow (3 draw steps) | bow slides in the fist while drawing, then floats in front of it | bow grip in front of fist: rest 0.09, draw -0.03 / 0.13 / 0.22 | write the bow grip point once and use it for every step |
| legendary_bow__arrow_shower (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.04, draw -0.20 / -0.06 / 0.03 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__bind_arrow (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.05, draw -0.10 / 0.01 / 0.05 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__bird_hunting (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.15, draw -0.06 / 0.09 / 0.15 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__eagle_piercer (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.04, draw -0.25 / -0.11 / -0.03 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__frozen_rain (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.09, draw -0.11 / 0.03 / 0.09 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__hunters_bow (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.10, draw -0.08 / 0.06 / 0.10 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__meteor_bow (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.03, draw -0.22 / -0.08 / 0.00 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__sagittarius (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.04, draw -0.24 / -0.09 / -0.01 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow__scouts_bow (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest -0.00, draw -0.31 / -0.16 / -0.08 (- = behind) | let draw steps read legendary_bow's values, and the fix above |
| legendary_bow_curse (3 draw steps) | draw steps do not find the bow's hold values, so the bow jumps | grip point 0.21 off; bow grip rest 0.04, draw -0.19 / -0.05 / 0.03 (- = behind) | let draw steps read legendary_bow's values, and the fix above |

### F. Hand misses the grip (d1 to d4): 40

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| djinn_weapon_dantalion | shaft floats above the hand | 0.32 to the side | grip point on the shaft |
| djinn_weapon_camio | shaft below the hand | 0.07 to the side | grip point on the shaft |
| djinn_weapon_zagan | leaves in the hand, stem below | nearest part 0.05 | grip point on the stem |
| staff_of_moonlight | ribbon in the hand, shaft below | nearest part 0.06 | grip point on the shaft |
| djinn_weapon_seere | held by the tail ribbon | about 0.7 below the handle | grip point on the handle |
| twin_hook_swords | hand on the rear spike, green grip in front | 0.23 behind the grip | grip point on the green part |
| twin_hook_swords_left | same | 0.23 behind the grip | same (also in C) |
| vassal_sewing_set | hand on the scissors, spool above | spool above the fist | hold the spool |
| vassal_sewing_set__silk_thread_set | same | 0.17 to the side | hold the spool |
| vassal_sewing_set__ariadnes_thread | same | 0.22 to the side | hold the spool |
| vassal_instrument__guitar | guitar: hand on the loose cable behind the guitar | 0.34 behind, 0.12 to the side | grip point on the neck |
| vassal_fan | hand on the charm cord | 0.11 behind the handle | grip point on the handle |
| dragon_force_twin_fangs | both fangs in one hand, fist between and behind the grips | 0.15 behind | one fang per hand, or one grip in the fist |
| lokis_scepter | points sideways across the body | about 45 degrees; the item file has no hold values | add the normal staff values |
| black_sword_greed_shield | worn values of a shield, but placed like a sword: sticks forward through the hand; covers 34 % of the left-hand first person view | 90 degrees | add it to the list of worn shields |
| fairy_heart_gauntlets | a PAIR of gauntlets held like a sword: one glove in front of the fist, one below | hand in the empty space between them | wear one per hand, like `black_sword_greed_gauntlets` |
| fairy_glitter_gauntlets | same | same | same |
| emberwake_staff | held at the bare butt end | wrapped grip 0.34 to 0.55 in front of the hand | grip point on the wrap (it is being remade: tell that work) |
| starless_orrery | held at the bare butt end | wrapped grip 0.35 to 0.58 in front | grip point on the wrap |
| vassal_scythe | fist round the rear ornament, not on the wrapped shaft | wrapped grip starts 0.17 in front; shaft 0.06 beside the hand | grip point on the red wrap |
| overprotective_halberd | held at the bare butt end | 0.20 from the end of a 3.12 long weapon; other glaives are held at about a third | grip point at about a third |
| aurora_tonic_tray | fist inside the flask; tray stands on edge, as if tipped over | tray turned about 90 degrees | hold it under the tray, tray level |
| wisp_lantern | fist inside the cage, round the light | carrying ring 0.27 away | hold it by the ring, hanging down |
| aurora_lantern | same fault: fist inside the cage, lying on its side | ring 0.18 to 0.45 away | hold it by the ring, hanging down (also in J) |
| vassal_sewing_set__spider_wire_set | hand under the thimble end, spool above and in front | 0.04 outside the model, spool 0.12 above | hold the spool, like the other three sets |
| vassal_instrument | violin held through its body | neck starts 0.34 in front | grip point on the neck |
| vassal_instrument__humming_fairy_lyre | held at the pot-shaped body between the wings | 0.06 outside the body; the lyre has no neck | grip point on one arm of the frame, or under the pot |
| vassal_instrument__instrument_zero | fist inside the hoop and strings | neck starts 0.59 in front | grip point on the neck |
| sword_crystal | hand on the blade | short red grip 0.11 behind the hand | grip point on the red grip |
| the_dagger_of_many_daggers | hand on the pommel ring, whole grip in front of the fist | grip 0.03 to 0.19 in front | grip point on the grip |
| bottle_blade | hand on the bottom of the bottle | neck 0.22 to 0.39 in front | grip point on the neck or the middle of the bottle |
| caesars_gladius | hand on the pommel, whole grip in front of the fist | grip 0.05 to 0.20 in front | grip point on the grip |
| twin_swords_of_deflection | same | grip 0.02 to 0.23 in front | grip point on the grip |
| twin_swords_of_deflection_left | same | grip 0.02 to 0.23 in front | grip point on the grip (also in C) |
| weapon_of_resurgence | hand behind the pommel, whole hilt in front of the fist | grip 0.08 to 0.30 in front | grip point on the grip |
| kusanagi_the_grass_cutter | hand on the pommel gem | grip 0.04 to 0.30 in front | grip point on the grip (also in B) |
| legendary_sword__meteor_sword | hand on the pommel | grip 0.05 to 0.22 in front | grip point on the grip |
| legendary_sword__assassin_sword | hand on the pommel gem | grip 0.05 to 0.25 in front | grip point on the grip |
| legendary_sword__flash_sword | hand at the pommel end, mild | grip 0.01 to 0.21 in front | grip point on the grip |
| legendary_sword__phoenix_sword | same, mild | grip 0.01 to 0.21 in front | grip point on the grip |

### G. Shields in first person (h1, h2): 22

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| aegis_of_the_abyss | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 14 % | push of -10 instead of 0 px (then 6 / 5 %) |
| bastion_aegis | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 22 % | push of -10 instead of 0 px (then 11 / 11 %) |
| calamity_wave_aegis | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 18 % | push of -10 instead of 0 px (then 9 / 8 %) |
| celestial_support | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 5 % | push -10 **and** height 8 right / 6 left instead of 2 / 0 (then 6 / 6 %); raise the blocking pose by the same 6 px |
| heros_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 16 % | push of -10 instead of 0 px (then 9 / 8 %) |
| hylian_hero_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 17 % | push of -10 instead of 0 px (then 9 / 9 %) |
| legendary_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 8 % | push -10 **and** height 6 right / 4 left instead of 2 / 0 (then 7 / 6 %); raise the blocking pose by the same 4 px |
| legendary_shield__chimera_viper_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 4 % | push -10 **and** height 8 right / 6 left instead of 2 / 0 (then 6 / 5 %); raise the blocking pose by the same 6 px |
| legendary_shield__egg_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 8 % | push -10 **and** height 6 right / 4 left instead of 2 / 0 (then 7 / 7 %); raise the blocking pose by the same 4 px |
| legendary_shield__leaf_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 4 % | push -10 **and** height 8 right / 6 left instead of 2 / 0 (then 6 / 5 %); raise the blocking pose by the same 6 px |
| legendary_shield__light_metal_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 6 % | push -10 **and** height 7 right / 5 left instead of 2 / 0 (then 6 / 6 %); raise the blocking pose by the same 5 px |
| legendary_shield__needle_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 3 % | push -10 **and** height 9 right / 7 left instead of 2 / 0 (then 7 / 7 %); raise the blocking pose by the same 7 px |
| legendary_shield__orange_balloon_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 7 % | push -10 **and** height 7 right / 5 left instead of 2 / 0 (then 8 / 7 %); raise the blocking pose by the same 5 px |
| legendary_shield__slime_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 10 % | push -10 **and** height 5 right / 3 left instead of 2 / 0 (then 6 / 6 %); raise the blocking pose by the same 3 px |
| legendary_shield__soul_eater_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 6 % | push -10 **and** height 7 right / 5 left instead of 2 / 0 (then 6 / 5 %); raise the blocking pose by the same 5 px |
| legendary_shield__zombie_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 9 % | push -10 **and** height 6 right / 4 left instead of 2 / 0 (then 7 / 6 %); raise the blocking pose by the same 4 px |
| legendary_shield_curse | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 6 % | push -10 **and** height 7 right / 5 left instead of 2 / 0 (then 7 / 6 %); raise the blocking pose by the same 5 px |
| magebane_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 16 % | push of -10 instead of 0 px (then 7 / 6 %) |
| monolith_shield | lowered in first person: nothing on screen | covers 0.1 % of the view; raised 17 % | push of -10 instead of 0 px (then 11 / 10 %) |
| shishou_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 19 % | push of -10 instead of 0 px (then 7 / 7 %) |
| thunder_shield | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 9 % | push -10 **and** height 6 right / 4 left instead of 2 / 0 (then 7 / 6 %); raise the blocking pose by the same 4 px |
| timekeepers_bulwark | lowered in first person: nothing on screen | covers 0.0 % of the view; raised 9 % | push -10 **and** height 5 right / 3 left instead of 2 / 0 (then 6 / 5 %); raise the blocking pose by the same 3 px |

### H. Items wrong in the LEFT hand only (f, f2): 23

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| anti_bird_charm | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.05 | add the missing left-hand entry (mirror of the right one) |
| bond_thread | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.05 | add the missing left-hand entry (mirror of the right one) |
| book_of_mispells | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.03 | add the missing left-hand entry (mirror of the right one) |
| chronicle_sigil | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.02 | add the missing left-hand entry (mirror of the right one) |
| circlet_of_quickened_thought | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.04 | add the missing left-hand entry (mirror of the right one) |
| communication_magic_device | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.01 | add the missing left-hand entry (mirror of the right one) |
| devil_contract | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.12 | add the missing left-hand entry (mirror of the right one) |
| fortune_die | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.11 | add the missing left-hand entry (mirror of the right one) |
| grimoire_chain | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.11 | add the missing left-hand entry (mirror of the right one) |
| mana_core | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.01 | add the missing left-hand entry (mirror of the right one) |
| mana_method_rune_stone | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.01 | add the missing left-hand entry (mirror of the right one) |
| recovery_salve | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.11 | add the missing left-hand entry (mirror of the right one) |
| shroud_of_margins | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.03 | add the missing left-hand entry (mirror of the right one) |
| spirit_charm | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.02 | add the missing left-hand entry (mirror of the right one) |
| the_dragons_truth | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.16 | add the missing left-hand entry (mirror of the right one) |
| vassal_book | LEFT hand only: placed beside the fist | 0.24 off its place, gap 0.01 | add the missing left-hand entry (mirror of the right one) |
| vassal_book__animal_needle_book | LEFT hand only: placed beside the fist | 0.21 off its place, gap 0.20 | add the missing left-hand entry (mirror of the right one) |
| vassal_book__library_tome | LEFT hand only: placed beside the fist | 0.24 off its place, gap 0.17 | add the missing left-hand entry (mirror of the right one) |
| vassal_book__pipe_book | LEFT hand only: placed beside the fist | 0.24 off its place, gap 0.03 | add the missing left-hand entry (mirror of the right one) |
| vassal_book__revised_edition | LEFT hand only: placed beside the fist | 0.24 off its place, gap 0.06 | add the missing left-hand entry (mirror of the right one) |
| viola_of_moonlit_spirits | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.03 | add the missing left-hand entry (mirror of the right one) |
| written_consent | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.05 | add the missing left-hand entry (mirror of the right one) |
| zogratis_hourglass | LEFT hand only: placed beside the fist | 0.20 off its place, gap 0.00 | add the missing left-hand entry (mirror of the right one) |

### I. Carriages (g): 5

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| vassal_carriage | a vehicle round the fist, nothing to hold | 0.13 from the usual spot | owner decides: let it float beside the hand, or a small handle |
| vassal_carriage__filolial_carriage | a vehicle round the fist, nothing to hold | 0.20 from the usual spot | owner decides: let it float beside the hand, or a small handle |
| vassal_carriage__hourglass_sand_carriage | a vehicle round the fist, nothing to hold | 0.09 from the usual spot | owner decides: let it float beside the hand, or a small handle |
| vassal_carriage__queens_chariot | a vehicle round the fist, nothing to hold | through the legs 1.7 px | owner decides: let it float beside the hand, or a small handle |
| vassal_carriage__war_carriage | a vehicle round the fist, nothing to hold | 0.08 from the usual spot | owner decides: let it float beside the hand, or a small handle |

### J. Through the body (e, e2): 13

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| valkyrie_drill_lance | goes through the player | body 2.0 px, legs 2.0 px, head 0.7 px | move the grip behind the cone, or a smaller cone at the hand |
| fortune_die | goes through the player | body 2.0 px, legs 1.2 px, head 0.0 px | half the size, resting on the palm |
| aurora_lantern | goes through the player | body 1.3 px, legs 1.1 px, head 0.0 px | hold it by the ring, hanging down |
| djinn_weapon_buer | goes through the player | body 1.0 px, legs 1.9 px, head 0.0 px | move outward 1 to 2 px |
| djinn_weapon_agares | goes through the player | body 1.2 px, legs 1.2 px, head 0.0 px | no thorns at the grip |
| djinn_weapon_focalor | goes through the player | body 1.0 px, legs 1.2 px, head 0.0 px | no thorns at the grip |
| recovery_salve | goes through the player | body 1.7 px, legs 1.2 px, head 0.0 px | smaller, resting on the palm |
| the_dragons_truth | goes through the player | body 1.1 px, legs 1.1 px, head 0.0 px | move outward 1 px |
| written_consent | goes through the player | body 0.6 px, legs 1.0 px, head 0.0 px | move outward 1 px |
| communication_magic_device | goes through the player | body 0.9 px, legs 1.3 px, head 0.0 px | move outward 1 px |
| mana_method_rune_stone | goes through the player | body 1.0 px, legs 1.2 px, head 0.0 px | move outward 1 px |
| shroud_of_margins | goes through the player | body 1.0 px, legs 1.1 px, head 0.0 px | move outward 1 px |
| spirit_charm | goes through the player | body 1.0 px, legs 1.2 px, head 0.0 px | move outward 1 px |

### K. Under the ground (e2): 11

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| djinn_weapon_belial_scythe | end is under the ground when standing | 4.0 px under | shorten, or tilt up a little |
| djinn_weapon_shax_dark | end is under the ground when standing | 2.4 px under | shorten, or tilt up a little |
| djinn_weapon_vassago | end is under the ground when standing | 2.9 px under | shorten, or tilt up a little |
| vassal_chain | end is under the ground when standing | 2.3 px under | shorten, or tilt up a little |
| vassal_chain__drowsy_chain | end is under the ground when standing | 4.7 px under | shorten, or tilt up a little |
| vassal_chain__hydra_chain | end is under the ground when standing | 1.9 px under | shorten, or tilt up a little |
| vassal_chain__idle_chain | end is under the ground when standing | 2.8 px under | shorten, or tilt up a little |
| vassal_chain__long_afternoon | end is under the ground when standing | 3.2 px under | shorten, or tilt up a little |
| vassal_chain__orochi_chain | end is under the ground when standing | 1.2 px under | shorten, or tilt up a little |
| vassal_scythe__demon_dragon_scythe | end is under the ground when standing | 1.2 px under | shorten, or tilt up a little |
| vassal_scythe__scythe_zero | end is under the ground when standing | 1.1 px under | shorten, or tilt up a little |

### L. Size (e3 to e5; the others are on the d, c4 and a sheets): 34

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| cantors_cinderstaff | short for a staff | 0.79 long, class 2.0 to 2.6 | owner decides (small is not wrong) |
| zephyrs_sigh | short for a spear | 0.98 long, class 2.8 to 3.6 | owner decides (small is not wrong) |
| seraph_wing_halberd | short for a glaive | 0.98 long, class 2.8 to 3.6 | owner decides (small is not wrong) |
| cairnbreaker_maul | short for a hammer | 0.98 long, class 1.3 to 1.8 | owner decides (small is not wrong) |
| death_gaze | short for a greatsword | 1.26 long, class 2.2 to 3.0 | owner decides (small is not wrong) |
| elders_spear | short for a spear | 1.73 long, class 2.8 to 3.6 | owner decides (small is not wrong) |
| sunbrand | short for a longsword | 0.90 long, class 1.4 to 1.8 | owner decides (small is not wrong) |
| emberwake_staff | short for a staff | 1.36 long, class 2.0 to 2.6 | owner decides (small is not wrong) |
| dark_master_staff | short for a staff | 1.61 long, class 2.0 to 2.6 | owner decides (small is not wrong) |
| starless_orrery | short for a staff | 1.62 long, class 2.0 to 2.6 | owner decides (small is not wrong) |
| brokenbond | short for a whip | 1.19 long, class 1.6 to 2.4 | owner decides (small is not wrong) |
| djinn_weapon_alloces | long for a longsword | 3.00 long, class 1.4 to 1.8 | owner decides |
| djinn_weapon_amdusias | long for a rapier | 2.58 long, class 1.0 to 1.3 | owner decides |
| djinn_weapon_barbatos | long for a bow | 2.70 long, class 1.3 to 1.6 | owner decides |
| djinn_weapon_decarabia | long for a hand item | 2.30 long, class 0.5 to 0.9 | owner decides |
| djinn_weapon_glasya_labolas | long for a hand item | 2.30 long, class 0.5 to 0.9 | owner decides |
| djinn_weapon_gusion | long for a rapier | 2.90 long, class 1.0 to 1.3 | owner decides |
| djinn_weapon_haagenti | long for a cleaver | 2.70 long, class 0.9 to 1.2 | owner decides |
| djinn_weapon_marchosias | long for a hand item | 1.70 long, class 0.5 to 0.9 | owner decides |
| djinn_weapon_murmur | long for a mace | 2.80 long, class 1.3 to 1.8 | owner decides |
| djinn_weapon_seere | long for a sabre | 2.80 long, class 1.0 to 1.3 | owner decides |
| djinn_weapon_shax | long for a hand item | 2.30 long, class 0.5 to 0.9 | owner decides |
| djinn_weapon_sitri | long for a bow | 2.40 long, class 1.3 to 1.6 | owner decides |
| djinn_weapon_valefor | long for a hand item | 2.30 long, class 0.5 to 0.9 | owner decides |
| djinn_weapon_vepar | long for a hammer | 3.00 long, class 1.3 to 1.8 | owner decides |
| djinn_weapon_zepar | long for a battleaxe | 2.70 long, class 1.6 to 2.0 | owner decides |
| legendary_sword__assassin_sword | long for a longsword | 2.16 long, class 1.4 to 1.8 | owner decides |
| legendary_sword__meteor_sword | long for a longsword | 2.19 long, class 1.4 to 1.8 | owner decides |
| primordial_hearth_blade | long for a dagger | 0.86 long, class 0.45 to 0.7 | owner decides |
| shishou_form_daggers | long for a dagger | 1.61 long, class 0.45 to 0.7 | owner decides |
| spell_forged_rapier | long for a rapier | 1.55 long, class 1.0 to 1.3 | owner decides |
| vassal_instrument__guitar | long for a wand | 1.55 long, class 0.8 to 1.2 | owner decides |
| aurora_tonic_tray | short for a club | 0.71 long, class 1.3 to 1.8 | it is a tray, not a club: give it the class "hand item" (0.5 to 0.9), then the size is right |
| dragon_force_twin_fangs | long for a dagger | 0.85 long, class 0.45 to 0.7 | owner decides |

### M. Bows at rest, floating in front of the fist (c4): 12

One limit for everything that sits beside the hand: **0.07 or more is a fault**. `djinn_weapon_camio` is flagged at 0.07, so bows are too. Below it and not listed: `divine_mercy` 0.06, `legendary_bow` 0.05 and seven of its forms (0.05 or less), `black_sword_greed_bow` 0.04, `djinn_weapon_sitri` 0.00.

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| legendary_bow__bird_hunting | at rest the bow floats in front of the fist | 0.146 in front | one grip point on the wood (same fix as E) |
| arashs_stella_bow | at rest the bow floats in front of the fist | 0.105 in front | one grip point on the wood (same fix as E) |
| djinn_weapon_barbatos | at rest the bow floats in front of the fist | 0.096 in front | one grip point on the wood (same fix as E) |
| legendary_bow__hunters_bow | at rest the bow floats in front of the fist | 0.096 in front | one grip point on the wood (same fix as E) |
| spirit_of_boreas | at rest the bow floats in front of the fist | 0.096 in front | one grip point on the wood (same fix as E) |
| thornmothers_briar_bow | at rest the bow floats in front of the fist | 0.092 in front | one grip point on the wood (same fix as E) |
| embrasure | at rest the bow floats in front of the fist | 0.087 in front | one grip point on the wood (same fix as E) |
| legendary_bow__frozen_rain | at rest the bow floats in front of the fist | 0.086 in front | one grip point on the wood (same fix as E) |
| starforged_aeon_bow | at rest the bow floats in front of the fist | 0.085 in front | one grip point on the wood (same fix as E) |
| silver_eagles_galewing_bow | at rest the bow floats in front of the fist | 0.081 in front | one grip point on the wood (same fix as E) |
| the_reaver | at rest the bow floats in front of the fist | 0.079 in front | one grip point on the wood (same fix as E) |
| the_dragons_spirit | at rest the bow floats in front of the fist | 0.074 in front | one grip point on the wood (same fix as E) |

### N. Crossbows (c5): 10

The game raises the arm for a loaded crossbow (`WeaponRenderer` line 144, pose CROSSBOW_HOLD), but the item files use the hold values of a sword. In first person they point forward as they should. The older note in `docs/weapon_scale_orientation.md` only mentions the limbs standing upright.

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| bianca_charged | loaded: the crossbow points up, not at the target | about 90 degrees to the arm | third person values of a crossbow (along the arm, limbs level) instead of a sword's |
| bolt_thrower_charged | loaded: the crossbow points up, not at the target | about 90 degrees to the arm | third person values of a crossbow (along the arm, limbs level) instead of a sword's |
| crossbow_of_swift_death_charged | loaded: the crossbow points up, not at the target | about 90 degrees to the arm | third person values of a crossbow (along the arm, limbs level) instead of a sword's |
| dawnpiercer_crossbow_charged | loaded: the crossbow points up, not at the target | about 90 degrees to the arm | third person values of a crossbow (along the arm, limbs level) instead of a sword's |
| hyperborean_crossbow_charged | loaded: the crossbow points up, not at the target | about 90 degrees to the arm | third person values of a crossbow (along the arm, limbs level) instead of a sword's |
| needler_charged | loaded: the crossbow points up, not at the target | about 90 degrees to the arm | third person values of a crossbow (along the arm, limbs level) instead of a sword's |
| warlute_charged | loaded: the crossbow points up, not at the target | about 90 degrees to the arm | third person values of a crossbow (along the arm, limbs level) instead of a sword's |
| dawnpiercer_crossbow | unloaded: limbs and string on the far side of the stock | 180 degrees | turn the limbs and string round; every draw step the same |
| hyperborean_crossbow | unloaded: limbs and string on the far side of the stock | 180 degrees | turn the limbs and string round; every draw step the same |
| warlute | unloaded: limbs and string on the far side of the stock | 180 degrees | turn the limbs and string round; every draw step the same |

### O. No 3D model (d4): 1

| Weapon | Problem | Measured (blocks) | Proposed fix |
|---|---|---|---|
| djinn_weapon_belial_scythe_dark | registered weapon (`DjinnWeaponItems.CANON_DARK`, it has a Better Combat file) with no 3D model: the flat 16 x 16 icon is drawn, turned twice | 0.21 beside the hand, 0.95 long; its normal version is 3D and 2.52 long | make the dark model, or draw `djinn_weapon_belial_scythe` in dark colours until then |

**Instruments, all judged by one rule** (the hand belongs on the neck, stem or frame, not in the body): guitar, violin (`vassal_instrument`), `humming_fairy_lyre` and `instrument_zero` fail and are in F. `vassal_instrument__grilled_fish_horn` passes: it is held on the thin stem behind the body. `warlute` passes narrowly: the hand is on the first bit of the neck, the body just behind it; 0.1 further up would be better. `viola_of_moonlit_spirits` is a small charm lying in the palm (only its left hand is wrong, group H).

**Note on G.** The two numbers are right / left hand. 14 small shields stay below the screen edge with a push of -10 alone (0 to 1 %), so each has its own height: the lowest that shows at least 5 % in both hands. Their blocking pose needs the same lift, otherwise blocking would show less than resting. With that lift the raised `leaf_shield` (both hands) and `soul_eater_shield` (right hand) reach the crosshair, so check those two first. The push of -10 is Minecraft's own value as far as I remember; no Minecraft file was here to confirm it. Raised shields show today and third person is fine.

**Note on A.** The 45 figures compare with the hand spot on the normal version of the same weapon. The far-away copies of the dark Djinn weapons shift by at most 0.05 against the near ones, so they need no fix of their own.

## How sure is "fine"

- **Models without part names were not really checked by the numbers.** 261 of the 645 models do not say which part is the grip. For 173 of those the shape gives no grip either, so the script had nothing to compare with and stayed silent. That is how `emberwake_staff` and `starless_orrery` were missed the first time.
- To close that gap I looked at a close-up of the hand for every weapon that was cleared or only flagged for something else, in this round. That added 15 faults nobody had listed (`wisp_lantern`, the pommel group, `overprotective_halberd` and others) plus the crossbows. Distances to a grip without a name were read off a ruler in the picture, good to about 0.02.
- Not looked at one by one: draw steps of the crossbows, and the 47 cores and trophies (small pickups with a gap of about 0.10).
- All axe, hatchet and scythe heads were looked at: only `frostfang` and `vassal_projectile__hatchet` face the wrong way.
- Held on the shaft, but beside its wrapped part. Not counted, because the hand is well on the wood away from the end: `legendary_spear__dragon_minute_hand` (0.47 above the wrap), `explosion_wizards_staff` (0.41 above), `legendary_spear_curse` (0.24 below), `demon_shovel` (0.22 above), `legendary_spear` (0.21 below), `legendary_spear__hunters_spear` (0.15 below), `scepter_of_the_double_moon` (0.13 above), `legendary_spear__bruenack` (0.13 below), `wisp_staff` (0.11 above).
- `magic_tool_bow` is a flat picture in the hand, like Minecraft's own bow, with its own hold values. The hand is 0.04 from the bow in both hands. That is fine. It has no draw steps of its own, so it probably does not bend when drawn.
- The worn gloves (`vassal_gauntlet`, `vassal_claw`, `black_sword_greed_gauntlets`) sit on the fist. The first round also cleared the two fairy gauntlets here; that was wrong, they are in F.
- Size is judged when a weapon is more than 15 % outside its class. Charms, belts, sheaths, carriages, worn gloves and shields have no useful class size and are left out.

## Not covered

- **Relics drawn by `HandItemRenderer`**, for example `hellfire_gauntlet` and `bloodbound_gauntlets`, and all other relic gloves, flasks, bags and necklaces. They use a different placement file (`relic_hand/transforms.txt`) and were not measured.
- `devil_contract_book` and `elsdocia_legacy`: leftover model files. No Java code and no item name uses them, so no player can hold them. They are not in the totals. Nothing was removed; whether they go is your choice (rule 17).
- Older looks that only appear with a "classic" setting switched on.

## What the numbers cannot tell

No game was started. These need a look in a real client:

- Swings, Better Combat attacks, bow draw poses, casting and blocking. Only the calm standing pose was measured, for draw steps too.
- Slim arms, thick armour, and other mods that change the first person arms.
- Moving parts: chains, orbiting pieces and swing effects were measured at rest. Chains under the ground may hang differently in motion.
- Which side is the edge when only the picture shows it and the shape does not.
- The arm and hand position come from the project's own documents, not from Minecraft's code. The raised arm for a loaded crossbow is drawn at 90 degrees from memory.
- Whether something looks too heavy or too odd. The size table only compares with the class limits of the mod.

## Files

- `renders/`: contact sheets `a1` to `h2`.
- `all_weapons.csv`: every model with length, gap and offset for both hands, and its groups (or `ok`).
- `audit.json`: the full numbers, first person included.
- `tools/`: the scripts that made all this. `check.py` tests that the tables, the csv, the totals and the sheets agree. The older `tools/weapon_grip/hold_audit.py` still uses the shield size from before 4.71.0 (1.3 x 1.2 instead of 1.1 x 1.0); it was not touched.
