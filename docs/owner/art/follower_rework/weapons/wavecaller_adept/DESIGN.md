# Wavecaller Adept (card `tidecaller`): new look and three water effects

PREVIEW ONLY. Nothing here is in the mod. All pictures are offline renders, not game pictures.

## Today's look, judged
Good: the navy, coral, teal and gold colours, the wide gold hat, the coral shoulders, the long tabard. All of that stays.
Weak: the hat top is a plain tilted block like a chimney; the hair is a flat dark helmet; the coral shoulders are two plain slabs; the coat is flat; nothing says "sea" except the colour. The shipped effects are mostly thin ribbons and rings.

## What is new and what stayed
| Part | Today | Proposal |
|---|---|---|
| Hat | navy, gold rim, gold front marks, tilted block | same rim and marks; the top now rolls forward like a breaking wave, with a gold ring, foam tip and a pearl under it; teal underside |
| Hair | dark blue, short | long pale sea-blue hair, the shipped dark blue at the tips |
| Face | cyan eyes, plain | cyan eyes kept; small smile, light blush |
| Shoulders | coral slabs, coral drips | coral kept, now branching coral on gold-edged plates; drips kept |
| Robe | navy, gold hem, teal and cream tabard | all kept; coat tails with coral lining and a foam hem, white wave on the tabard, scallop clasp, pearl belt |
| Sleeves | navy with a cream cuff | navy with gold bands, white silk behind the wrist, hand free |
| Extras | none | coral sprig and scallop on the hat, one pearl string on the left, two floating pearls |
| Staff | shipped trident staff | **plain 13-box placeholder**, at the same place and angle as today's staff (the shipped item's own hand display). The real one is the approved Wavecaller Staff v2 |

## Left out
Nothing was dropped. Three things are smaller than today: the dark blue hair is only at the tips, the charcoal trousers and gold thigh band are mostly under the skirts, and the cream cuff became white silk with gold bands. Say so if any should be bigger.
From the effects, the ribbons, foam rings, drops, flashes, six pearls in two rows, foot ring, pulses and rising drops are all still there, in fewer pieces.

## Glow and aura
* Two glow masks (`model/*_glow.png`), about 2% of the painted pixels: pearls, clasp gem, boot gems. Eyes, coral and gold do not glow.
* No standing aura. The two pearls bob slowly around her; that is her idle sign.
* Effects: a soft halo only on pearls, staff orb and impact, at most 4 at once. Water is solid colour, not additive light, so it reads by day.

## Moving groups (`model/moving_groups.json`), suggested values for the port
| Group | Motion |
|---|---|
| hat_wave | nods 3 degrees, 4 s |
| pearl_string, side_locks | swing 6 degrees, 2.5 s, plus the head turn |
| back_hair | 5 degrees, 3 s; lifts up to 20 degrees when running |
| pearls | bob 1 px, 3 s, half a turn apart |
| coat_middle, coat_right, coat_left | 4 degrees, 3 s; back up to 25 degrees when running |
| tabard | must swing forward with the front leg, up to 40 degrees (see Open points) |

These are written numbers. The motion was not animated or rendered.

## Effects
All in `effects/`, seen at 3 moments, at dusk and by day.
| Effect | Gather | Act | Break | Length | Peak |
|---|---|---|---|---|---|
| Wave Lash | water winds around the orb | a braided whip shoots out; its head rears up as one great wave between two small ones and curls over the foe | the wave breaks into tumbling lumps, spikes of water, drops, a white and a blue foam ring | 22 ticks (today 14) | 160 of 160 |
| Pearl Ward | six pearls rise on threads of water from a ring | each pearl grows a scallop shell; two rows circle against each other as a wall, coral below, mother-of-pearl above | the pearls burst into drops, the shells open, move out and shrink | 200 ticks (same) | 158 of 160 |
| Tidecaller's Dominion (switching on) | a pearl moon with a gold ring rises | five waves, one for each passive, stand up around her and bow to the moon | they turn outwards and run out along two foam rings | 60 ticks (today 30) | 294 of 300 |

How they differ: the Lash is a line that ends in a hook, the Ward is shells close to the body, the Dominion is a crown of waves with a moon over it.

## Quad budget
* Look: 45 cubes on top of the skin (limit 45), up to 270 quads. 22 are in the parts file and 23 in the armour file; the repo's file tests allow 24 and 40.
* Effects: the table above, counted by `render.py quads` over every tick at the start and end, every 6th tick of the ward's long middle, and 8 camera directions. Wave Lash has no spare room.
* Worst case with ten adepts in view who all cast Dominion: about 2,700 quads of look plus 2,940 of effects. Beyond that `PlayerLod` must thin or skip them.
* Server and network: no new cost. Still one effect packet per cast to nearby players, no entities.

## Port steps (only after the owner's yes)
1. Copy the skin, both geo files, textures and glow masks to `gacha_parts/`, `gacha_armour/` and `textures/entity/gacha/`; draw her through `GachaNpcLook` and `GachaBodyParts` instead of the cube model. Use the skin's wide arms.
2. Client setting `wavecallerNewLook`; off restores the shipped `gacha_models/wavecaller.json`. Old files stay.
3. Put the approved staff v2 in the hand with the display values already shipped for the staff.
4. Add the moving groups, with the tabard following the front leg.
5. Effects: translate `water.py` and the three files to `OrderMesh`. It has no unlit single face yet (`face(..., lit=False)`), so that helper must be added. Append three new `VfxShape` entries at the end; keep `WAVE_LASH`, `WAVE_WARD` and `WAVE_AURA` for the old look behind the same kind of setting. Counts go through `PlayerLod`.
6. Tests: file and texture tests, a quad cap test for each effect, a self-test prefix in the smoke list, an admin command that plays each effect without cooldown, and a picture from the CI game client.

## Questions for the owner
1. **Timing.** Damage lands when the key is pressed, but the new Lash reaches the foe about 6 ticks later. Keep the hit instant, or delay it to match the wave?
2. **Length.** Lash 14 to 22 ticks and Dominion 30 to 60: fine, or keep the old lengths?
3. **Him or her.** The task and docs say "her", the card art shows a young man. This look works for both. Which is meant?

## Open points
* At a full stride the front leg goes through the hanging tabard (`renders/walk_check_45.png`). Today's model does the same.
* In first person the Dominion's waves stand close around the player for about a second; this must be checked in game.
* Only a player casts Pearl Ward and Dominion today; the follower herself casts Lash, Barrier, Dash, Maelstrom, Tsunami and Pearl. Those other five effects are not redesigned here and stay as they are.
* The real staff v2 was not put in these pictures.

## What made what
Everything is **scripted in Python**: skin with the `npc_skin_guide` skin kit (Noelle head shape as base), geo files and textures with `source/build_look.py`, effects with the preview kit's `Fx` shapes. **Nothing was made in Blender or Blockbench**, so under rules 14 and 15 this is the script fallback.

## Rebuild and check
```
python3 -B source/build_look.py                       # stops if the look has more than 45 cubes
python3 -B source/render.py quads                     # fails if an effect is over its budget
python3 -B source/render.py effect wave_lash out.png  # or pearl_ward, tidecallers_dominion
python3 -B source/render.py look out.png both source/pose_cast.json
```
