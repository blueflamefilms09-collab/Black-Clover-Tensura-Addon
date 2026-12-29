# Ash Magic: how to build the three pages in (drawing only, damage and timing unchanged)

Files: HqAsh.java (all pages), tex/magic_own_draft.png (painted by paint.py), tex/magic_kit_draft.png and out/*.txt (models.py: ash_jaws, ash_brow, ash_crust, ash_clod). PaintFigure as for Fire.
paint.py: the game reads the ALPHA of the sheet as height, so all shading is in the alpha and the colour is white. Do not "clean up" the alpha.

| page | call | instead of | ticks |
|---|---|---|---|
| ash_snare_trap | ONE zone at the trap, size 2.6*s, 160 | ASH_FORMATION and the waiting shapes, trap prop ASH_1 (hide it) | from the laying until it fires or runs out |
| ash_snare_sprung | ONE zone at the same place, size 2.6*s, 80 | the ASH_FX shapes of the hit | the moment it fires; the foe is held 80 ticks, the jaws stay shut for the same 80 |
| counter_trap_magic | ONE zone that follows the caster's feet, size 4.5*s, 200 | ASH_FORMATION round the caster | whole time |
| counter_trap_answer | ONE cast for each swallowed spell, from the caster's eyes towards the foe that gets hit, len = distance (at most 18), size 1.5, 28 ticks | ASH_FX2 / ASH_FX3 and the nova | at the moment of swallowing |
| revelation_of_the_cowardly | ONE zone at the caster, size 16, 44 | ASH_FORMATION, ASH_FX3 | the cast only; the other 556 ticks show nothing on purpose |
| revelation_sprung | ONE zone at the attacker's feet, size .8, 30 | FX_SPIRIT_NOVA and ASH_FX2 | for each of the three attackers |

Points to watch
1. A waiting drawing must be ENDED when its trap fires (snare at once; counter after the third spell), or the seal stays lying under the jaws.
2. counter_trap_answer: the server hurts the foe at once, the drawing arrives 5-9 ticks later (3.6 blocks/tick). Either leave it, or start the damage text and sound with the drawing. No change to the damage itself.
3. The three seals of the Revelation are drawn at fixed places round the caster (5-9 blocks ahead). If real traps of the caster's lie within 16 blocks, their places would be better; the drawing would need them handed over.
4. The snare lies hidden: from tick 14 to the bite one sees only a faint patch of ash and, rarely, a glint. OWNER'S DECISION: the same for everybody (as in the film), or clearer for the caster and allies and invisible for enemies.
5. Steps on slopes: the seals are flat. Lay them on the block top; on stairs they float or sink by up to half a block.

6. The jaws close all round: whoever is caught stands inside. For the CAUGHT player's own first-person view leave out `ash_brow` (the lump behind and above), so that they can still see out between the teeth. OWNER'S DECISION if they should be blinded instead.
7. The mouth of the answer sits low while it is shut and swings up over the view when it opens: the crosshair is free except for the fraction of a tick in which the jaw passes it.

## Zora's other three
| page | call | instead of | ticks |
|---|---|---|---|
| pitfall_trap | ONE zone at the trap, size 2.0*s, 100 | ASH_FX2 (armed) | until it fires or runs out |
| pitfall_sprung | ONE zone at the same place, size 2.5*s, 80 (film: 60) | ASH_FX3 and the impact shape | the moment it fires; the server slows for 80 ticks, the pit stays as long |
| mine_trap | ONE zone, size 1.8*s, 100 | ASH_FX2 (armed) | until it fires or runs out |
| mine_sprung | ONE zone, size 3.5*s, 30 | ASH_FX3 and the impact shape | the moment it fires; the burst follows 1.8 ticks after the damage |
| ash_absorbing_formation | ONE zone at the aim, size 4*s, 160 (film: 100) | ASH_FX2 | the mouth snaps every 20 ticks, counted from the start like the server's drain |

- pitfall: the hole is painted ON the ground (nothing can be drawn below the blocks). Nobody is moved, they only seem to stand in it.
- mine and pitfall: the server puts the trap 0.1 above the aimed block; take that 0.1 off again for the drawing.

Cost, most faces at one time: snare 1185, counter 1626 (seal and answer together), Revelation 2263 for about 4 ticks, pitfall 560, mine 1095, formation 1239 (counted over every film frame). One call per event, no extra packets, no entities.

## The basic pages, first seven
The model sheet is now 1024 x 1024 (was 512). New models: ash_soldier_a, ash_soldier_b, ash_husk; ash_clod got a fifth piece "coal"; ash_brow got a crack with teeth and embers at the back. The painted sheet has "bank" where the unused tooth was.
| page | call | instead of | ticks |
|---|---|---|---|
| ash_bullets | ONE cast for the whole salvo, from the eyes along the view, len 18, size .34*s, 12 | the drawing of the six bolts (keep the bolts themselves, hide their look) | at the cast |
| ash_bullets_hit | ONE burst per hit, size .12, 12 | ASH_FX3 of the hit | at each hit |
| ash_cloud | ONE zone at the feet, size 5*s, 90 | ASH_FX2 | at the cast |
| ash_cloud_heap | ONE zone at the prop, size s, life of the prop | look of the prop ASH_1 variant 1 | until it springs or runs out; END it when it springs |
| ash_cloud_heap_sprung | ONE zone there, size s, 24 | ASH_FX3 | when it springs |
| ash_shroud | ONE zone that follows the feet, size s, 180 | ASH_FX3 | whole time; the worn ash armour (Aura.ASH) stays as it is |
| ash_soldier_a, ash_soldier_b | ONE zone per prop, turned like the prop, size s, life of the prop | look of the prop ASH_1 variant 0, and the ASH_FX3 at the centre and per soldier | first soldier a, second b |
| cursed_ash | ONE cast from the eyes to the foe, size .3, 14 | ASH_FX1 | at the cast |
| cursed_ash_mark | ONE zone at the foe's feet, size s, 22; may follow the foe | ASH_FX3 at the feet | at the cast |
| ash_lash | ONE cast, len 8*s, size 1.2, 18 | ASH_FX1 | at the cast |
| ash_step | ONE cast from the old to the new place, 1 above the feet, size 1, 12 | ASH_FX1 | at the jump |

- Soldiers: before each one is drawn call HqStage.soldier(walk, ready, struck): walk 0..1 while it moves, ready 0..1 while a foe is within reach, struck = ticks since the prop went to ACT (99 = none). The prop knows all three on the client; nothing new is sent. Its last 20 ticks are the crumbling.
- ash_bullets: the server scatters the six bolts at random and does not send how, so the drawing uses its own fixed scatter (same width). A bolt can hit up to about half a block beside its picture. To cure that, draw one coal per bolt entity.
- ash_cloud: the caster is invisible for 80 of the 90 ticks on the server; the cloud has nobody drawn in it.
- ash_step: the husk left behind is the drawing only, no entity, nothing can hit it.

Cost, most faces at one time (whole films): bullets 416, cloud 446, heap 466, shroud 308, both soldiers 601, cursed 422, lash 643, step 667.
With the new back of the jaws: snare 1283, mine about 1175, formation about 1270 (stills); Revelation unchanged (its three mouths have no back lump), counter unchanged.

## The last seven, and the two that came back
The painted sheet is now 1024 x 1024 (was 512): the cell "bank" holds three long torn banks and one row of glowing seams. New models on the same model sheet: ash_curse, ash_glove, ash_wall, ash_guard_a, ash_guard_b, ash_colossus; ash_clod got a sixth piece "plate".
Ash Cloud and Cursed Ash: same calls, sizes and ticks as above. Cursed Ash pulls at ticks 1, 5 and 9; the damage stays where it is.
| page | call | instead of | ticks |
|---|---|---|---|
| smothering_ash | ONE cast from the eyes along the view, len 6*s, size r/4, 20 | ASH_FX1 (14) | at the cast; 6 ticks longer than now so that it can sink, nothing else changes |
| ash_barricade | ONE zone in the middle of the 4 x 3 blocks, on the ground, turned like the wall, size s, 160 | EARTH_SPIKES; the 12 smooth basalt blocks stay as they are, inside it | whole life of the blocks; its last 20 ticks are the falling in |
| cinder_rain | ONE cast for the whole volley, from the eyes, len 14, size .6*s, 26 | the five ASH_FX1 and the look of the five bolts | at the cast |
| cinder_rain_hit | ONE burst per hit, size .14, 20 | ASH_FX3 of the hit | at each hit |
| smoldering_ground | ONE zone at the aim, size 5*s, 100 | MAGIC_CIRCLE and all ASH_FX2 pulses | whole time; it breathes every 10 ticks from its start, like the server's pulse |
| ash_sentinels | ONE zone that follows the caster's feet, size 3.5*s, 100 | MAGIC_CIRCLE and all ASH_FX3 pulses | whole time; a blow every 10 ticks from its start |
| ash_storm | ONE zone at the caster's feet, size 6*s, 24 | ASH_FX3 | at the cast |
| ultimate_ash | ONE zone at the caster's feet, facing his view, size 19, 190 | MAGIC_CIRCLE and all charge ASH_FX2 | ONCE for the whole wind-up. The packets now come with 80 ticks and are sent again every 40: with those it would start over. Send it once with 190, or keep the first start time |
| ultimate_ash_release | ONE zone there, size 19, 60 | MAGIC_CIRCLE_EXPLOSION, burst and echo ASH_FX3 | at the release; the three waves start at 0, 10 and 20 like the server's pulses |

- ash_barricade: the drawing is 4.9 wide, 1.9 thick and 3.6 high, so the 4 x 1 x 3 blocks disappear in it. On a view that is not square to the blocks the server lays them in steps: turn the drawing to the nearest quarter.
- ash_sentinels: the four stand 2.15 blocks from the caster and glide along with him, without steps. They are a drawing, nothing can hit them.
- ultimate_ash: the giant stands 5.2 blocks BEHIND the caster (13 high). In a cave it sticks in the ceiling. It is not drawn in the caster's own view after the first half tick of the blow.
- cinder_rain: drawn as straight tracks; each bolt is drawn where the server sends it when nobody's shot is altered.

Cost, most faces at one time (whole films): cloud 509, heap 466, cursed 668, smothering 193, barricade 820, cinder rain 461 (with one hit), smoldering 857, sentinels 1272, storm 430, Cinder Apocalypse 1250. One call per event, no extra packets, no entities.
