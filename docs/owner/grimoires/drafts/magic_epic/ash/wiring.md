# Ash Magic: how to build the three pages in (drawing only, damage and timing unchanged)

Files: HqAsh.java (all pages), tex/magic_own_draft.png (painted by paint.py), tex/magic_kit_draft.png and out/*.txt (models.py: ash_jaws, ash_crust, ash_clod). PaintFigure as for Fire.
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

Cost: snare at most 1037 faces, counter 1515 (seal and answer together), Revelation 2099 for about 6 ticks, otherwise under 1300. One call per event, no extra packets, no entities.
