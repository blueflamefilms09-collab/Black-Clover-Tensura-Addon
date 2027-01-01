# Wavecaller Adept (card `tidecaller`): new look and three water effects

PREVIEW ONLY. Nothing here is in the mod. All pictures are offline renders, not game pictures.

## Today's look, judged
Good: the navy, coral, teal and gold colours, the wide gold hat, the coral shoulders, the long tabard. All of that stays.
Weak: the hat top is a plain tilted block like a chimney; the hair is a flat dark helmet; the coral shoulders are two plain slabs; the coat is flat; nothing says "sea" except the colour. The shipped effects are mostly thin ribbons and rings.

## What is new and what stayed
| Part | Today | Proposal |
|---|---|---|
| Hat | navy, gold rim, gold front marks, tilted block | same rim and marks; the top rolls over like a breaking wave, turned 28 degrees to one side so the curl shows from the front too; teal hollow, broken pale-aqua foam along the crest, a small pearl under the lip; teal underside |
| Hair | dark blue, short | long pale sea-blue hair that breaks up into the shipped dark blue: the lower half of the back and of both side locks |
| Face | cyan eyes, plain | cyan eyes kept, both clear under an even fringe; small light mouth, light blush |
| Shoulders | coral slabs, coral drips | coral kept, now thin forked branches (one tall, one short) on gold-edged plates; drips kept |
| Robe | navy, gold hem, teal and cream tabard | all kept; coat tails with coral lining and a foam hem, a foam wave on the tabard, scallop clasp, a belt chain of small beads and gold links |
| Sleeves | navy with a cream cuff | navy with a gold band and the cream cuff back below it; white silk behind the wrist, hand free |
| Extras | none | coral sprig and scallop on the hat, one pearl string on the left, two floating pearls (each a cross of two cubes in cream, pink and pale blue) |
| Staff | shipped trident staff | the approved Wavecaller Staff v2 (`../wavecaller_staff_v2`), loaded from its own files and not changed, held with the shipped display values so the coral grip is in the fist |

## Left out
No part, idea or colour of today's look or effects is gone. Two things show **less** than today, and one looks different. **Owner, please say if any should come back bigger:**
* **Dark blue hair:** today all of it, now about the lower half.
* **Charcoal trousers and gold thigh band:** both are still on the legs, but the skirts and coat tails cover most of them, above all from behind.
* **Hat top:** the plain tilted block with its gold bands became the wave; it keeps one gold band at its foot.

The cream cuff, turned into white silk in the first version, is back.
From the effects, the ribbons, foam rings, drops, flashes, six pearls in two rows, foot ring, pulses and rising drops are all still there, in fewer pieces.

## Glow and aura
* Two glow masks (`model/*_glow.png`), well under 1% of the painted pixels: the clasp gem, boot gems, one bead on the pearl string and one highlight per pearl. The pearls keep their shading. Eyes, coral and gold do not glow.
* The staff brings its own approved aura shells, orb and water streams. The adept has no other standing aura: only a faint halo on the hat pearl and the two floating pearls, which bob slowly (one extra quad each).
* Effects: one soft flash or halo at a time (the Lash's impact, the Ward's shells hardening, the Dominion's moon). Water is solid colour, not additive light, so it reads by day. Foam is always two or three tones.

## Moving groups (`model/moving_groups.json`), suggested values for the port
| Group | Motion |
|---|---|
| hat_wave | nods 3 degrees, 4 s |
| pearl_string, side_locks | swing 6 degrees, 2.5 s, plus the head turn |
| back_hair | 5 degrees, 3 s; lifts up to 20 degrees when running |
| pearls | bob 1 px, 3 s, half a turn apart |
| coat_middle, coat_right, coat_left | 4 degrees, 3 s; back up to 25 degrees when running (also in the walk picture) |
| tabard | swings forward with the front leg, up to 40 degrees (shown in `renders/walk_check_45.png`: the leg no longer goes through it) |

The walk picture shows one still pose with the tabard and coat values applied. The other numbers are only written; no motion was animated.

## Effects
All in `effects/`, seen at 3 moments, at dusk and by day.
| Effect | Gather | Act | Break | Length | Peak |
|---|---|---|---|---|---|
| Wave Lash | water winds around the orb | a braided whip shoots out; its head rears up as one great wave between two small ones and rolls over the foe with a blocky foam lip | five curved splash tongues with foam tips lean outwards, small stretched drops fly off, a white and a blue foam ring | 22 ticks (today 14) | 158 of 160 |
| Pearl Ward | six pearls rise on threads of water from a ring | each pearl grows a closed scallop fan with ribs, a darker rim, thickness and a hinge, bent round the ward and facing out; two evenly spaced rows circle against each other, coral below, mother-of-pearl above, joined by a thin water film with a foam edge. The circle is 1.85 blocks wide from the middle, clear of the staff head | the pearls burst into drops, the shells move out and shrink | 200 ticks (same) | 155 of 160 |
| Tidecaller's Dominion (switching on) | a pearl moon with a gold ring rises | five tapered waves with thin edges, one for each passive, stand up around her and curl in under the moon; the ones in front are lowest, so face, hand and staff stay in sight | they turn outwards and run out along two foam rings; moon and ring fade above her head | 60 ticks (today 30) | 211 of 300 |

How they differ: the Lash is a line that ends in a hook, the Ward is shells close to the body, the Dominion is a crown of waves with a moon over it.

## Quad budget
* Adept: 45 cubes on top of the skin (limit 45), up to 270 quads. 23 are in the parts file and 22 in the armour file; the repo's file tests allow 24 and 40.
* Staff v2 in the hand: **1,968 quads drawn** per frame (1,556 in its mesh; moving parts are drawn twice). So one standing adept with her staff is about 2,240 quads, and nearly all of that is the staff.
* Effects: the table above, counted by `render.py quads` over every tick at the start and end, every 6th tick of the ward's long middle, and 8 camera directions. Wave Lash has 2 quads to spare.
* Worst case, ten adepts in view who all cast Dominion: 2,700 (adepts) + 19,680 (staffs) + 2,110 (effects) = **about 24,500 quads per frame**. The staff decides this number, so `PlayerLod` must cover it: far adepts should drop the staff's aura shells and streams first (696 + 276 quads in the mesh, the streams and orb drawn twice), and be skipped beyond the usual distance. That thinning is not built or measured yet.
* Server and network: no new cost. Still one effect packet per cast to nearby players, no entities.

## Port steps (only after the owner's yes)
1. Copy the skin, both geo files, textures and glow masks to `gacha_parts/`, `gacha_armour/` and `textures/entity/gacha/`; draw her through `GachaNpcLook` and `GachaBodyParts` instead of the cube model. Use the skin's wide arms.
2. Client setting `wavecallerNewLook`; off restores the shipped `gacha_models/wavecaller.json`. Old files stay.
3. Put the approved staff v2 in the hand with the display values already shipped for the staff, and give it the far-away version described under Quad budget.
4. Add the moving groups, with the tabard following the front leg.
5. Effects: translate `water.py` and the three files to `OrderMesh`. It has no unlit single face yet (`face(..., lit=False)`), so that helper must be added. Pearls and drops turn their flat side to the camera. Append three new `VfxShape` entries at the end; keep `WAVE_LASH`, `WAVE_WARD` and `WAVE_AURA` for the old look behind the same kind of setting. Counts go through `PlayerLod`.
6. Tests: file and texture tests, a quad cap test for each effect, a self-test prefix in the smoke list, an admin command that plays each effect without cooldown, and a picture from the CI game client.

## Questions for the owner
1. **Timing.** Damage lands when the key is pressed, but the new Lash reaches the foe about 6 ticks later. Keep the hit instant, or delay it to match the wave?
2. **Length.** Lash 14 to 22 ticks and Dominion 30 to 60: fine, or keep the old lengths?
3. **Him or her.** The task and docs say "her", the card art shows a young man. This look works for both. Which is meant?

## Open points
* The coral branches are flat crossed sheets, like Minecraft's own coral. With an arm raised high they can be seen edge-on as thin lines from some angles.
* With the ward up, its water film passes in front of her face from some sides; she shows through it.
* In first person the Dominion's waves stand close around the player for about a second; this must be checked in game.
* Only a player casts Pearl Ward and Dominion today; the follower herself casts Lash, Barrier, Dash, Maelstrom, Tsunami and Pearl. Those other five effects are not redesigned here and stay as they are.
* The staff's turning parts stand still at one moment in these pictures.

## What made what
* **Staff v2: Blender.** Scripted shapes run through Blender's Python module (`../wavecaller_staff_v2/staff.blend`), as its own DESIGN.md says; not sculpted by hand. It was only loaded here, not rebuilt.
* **Adept and effects: scripted in Python, not Blender and not Blockbench.** Skin with the `npc_skin_guide` skin kit (Noelle head shape as base), geo files and textures with `source/build_look.py`, effects with the preview kit's `Fx` shapes. Under rules 14 and 15 this is the script fallback.
* **Pictures:** an offline Python renderer, never the game.

## Rebuild and check
```
python3 -B source/build_look.py                       # stops if the look has more than 45 cubes
python3 -B source/render.py quads                     # fails if an effect is over its budget
python3 -B source/render.py effect wave_lash out.png  # or pearl_ward, tidecallers_dominion
python3 -B source/render.py look out.png both source/pose_cast.json
```
