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
