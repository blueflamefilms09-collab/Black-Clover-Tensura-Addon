# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqPlant. Models paint_figures/plant_{cannon,cradle}.txt + magic_kit_draft.png (Blender, models.py). From row 384 the sheet holds the living plants: keep it whole and unfiltered (nearest).

| page | what the server sends today | what draws |
|---|---|---|
| mimosa_magic_flower_cannon | PLANT_FX1 mouth -> end, 14 ticks, size 1.3 | cast, **40 ticks**, same start (1.8 ahead, 1.5 high) and end. The flower stands at the caster's right, its beam ends exactly at the end sent. Damage stays at tick 0; the beam leaves the mouth at 1.2 and arrives at 2.3 |
| | PLANT_FX3 at the end, 22 ticks | burst, size as sent (1.2), **34 ticks** |
| | PLANT_FX2, LIGHT_FLARE | stay hidden |
| mimosa_dream_healing_cradle | PLANT_FX3 follows the healed one, 50 ticks, 1.2 | burst, same |
| | PLANT_FX1 eye -> the healed one, 14 ticks, **hidden today** | **show it**: cast (garland, and the flowers at the edges of the own view). Not when cast on oneself |
| mimosa_flower_princess_utopia | PLANT_FX2 at the caster's place, 280 ticks, r 8 | zone, size r. Stays where it was cast |

- A caster in his own cradle or bloom is recognised by the place of the eye; whoever walks out sees it from outside.
- **The cradle rocks and follows**: the healed one can walk, the roots then glide over the ground with him. If the target can be held for the 50 ticks it looks better; that is a rule of the game and not changed.
- Wish: a crown of flowers on the caster's head during Utopia (as in canon) needs one more thing sent that follows the head.
- Darkening `HqPlant.dark(t, hit, most)`: Cannon 0.15 at 1.3, over after 8 ticks. Cradle and Utopia none.
- Tails: the longer ticks of the Cannon are only drawing.

## Mimosa's other three and the first seven plain pages
New models plant_robe, plant_sprite, plant_nut (Blender). The wild pictures (ivy, fern, blades, bell, moss, broad leaf, small flowers) are painted into the sheet from row 256.

| page | what the server sends today | what draws |
|---|---|---|
| mimosa_princess_healing_robe | PLANT_FX3 follows the target at +1, 160 ticks, 1.4 | **draw as zone, turned with the body, at the feet, r = 1 (a grown player)**, following. It is worn: 0,0,0 between the feet, front = +x. The effect lasts 400 ticks, the drawing 160 today; it can run for all 400 (`dur`) if wanted |
| | PLANT_FX1 eye -> target, 14 ticks, hidden | show it when the target is somebody else (cast, the garland of the Cradle) |
| | PLANT_FX2 at the feet | stays hidden |
| guidepost | PLANT_FX1 eye -> target, 14 ticks, .8 | cast, but **from the feet of the caster to the feet of the target, level, 46 ticks**; not when cast on oneself |
| | PLANT_FX3 at the feet of the target, 24 ticks, .6 | burst, **42 ticks, 12 ticks after the first** (then the lamps have reached it). The healing itself stays at tick 0. On oneself: at once |
| princess_healing_flower_garden | PLANT_FX2, 100 ticks, r 7 | zone |
| hundred_flowers | PLANT_FX2, 160 ticks, r 6 | zone; stays where it was cast |
| seed_bloom | PLANT_FX1 from the eye, 24 ticks, 40.8 long | cast, the same: the nut is at 1.7 x t, exactly where the bolt is. **Stop it when the bolt lands** (remove it, or send the length again); else it flies through the wall |
| | PLANT_FX3 where it lands, 22 ticks, .7 | burst, 30 ticks |
| healing_bloom | PLANT_FX1 eye -> place, 12 ticks | cast, 22 ticks |
| | PLANT_FX2, 170 ticks, r 5 | zone |
| | the prop PLANT_1 (variant 1) | **would stand inside the new flower: hide it for this page** when the new drawing is on |
| flower_sprite | PLANT_FX3 at 1.2 ahead, 1.6 high, 26 ticks | burst, .9 |
| | the prop PLANT_1 (variant 0) that circles | the film shows a wish: the new little one (`plant_sprite`) as zone, following, r 1. It flies its own circle, not that of the prop. To let it sit exactly on the prop, call `little(..)` at the place of the prop. Either way the old prop has to be hidden, never both |
| ivy_barrier | PLANT_FX2, front, 120 ticks, size 3 | zone, at 2.5 ahead, +x to the foe. **The real leaf blocks stand 240 ticks**: the drawing is made to lie over them (5 wide, 3 high, .5 to each side) and should then get 240 ticks too |
| blossom_dress | PLANT_FX3 follows at +1, 26 ticks, .7 | burst, 34 ticks, following and **turned with the body, not the head**. The forearm rows follow the arms through `HqPlant.sleeve(..)`; the film uses the arms of its own pose, the game must hand in the real arm angles. Rows lie from 3 to 16. **Delay the pieces of the mod's own Blossom armour: from 18 to 25** (today they fly in with 0-12 + 8 ticks and would lie under the leaves) |
| petal_storm | PLANT_FX2, following, 160 ticks, r 5 | zone |

- Own view: robe, dress, storm, garden and meadow know the caster by the place of the eye and keep the middle free. In the caster's own view the hedge dips in the middle; the leaf blocks behind it do not (they are glass-clear only if the blocks are hidden for the caster, which is not done here).
- Darkening: Seed Bloom 0.12 at the hit, over after 8 ticks. All others none.

## The last seven of Plant
| page | what the server sends today | what draws |
|---|---|---|
| magic_flower_bullet | PLANT_FX1 from the eye, 24 ticks, 38.4 long | cast, bud at 1.6 x t like the bolt. **Stop it when the bolt lands**, as Seed Bloom |
| | PLANT_FX3 where it lands, 20 ticks, .6 | burst, 32 ticks |
| pollen_puff | PLANT_FX3 eye -> 5 ahead, 14 ticks, 1.25 | cast, 44 ticks (the pollen settles) |
| bloom_leap | PLANT_FX3 from the feet along the leap, 14 ticks | cast **from the feet, level, 26 ticks; stays at the place of the start**. The petals beside the caster follow a leap 6 long and 2.6 high; a leap cut short by a wall leaves them flying on |
| | PLANT_FX3 at the feet at +14, 16 ticks | burst at the feet, 30 ticks. **The server sends the same shape twice**: the second needs a mark of its own |
| sunflower_beam | PLANT_FX1 eye -> end, 18 ticks, 1.2 | cast, 46 ticks. Beam leaves the flower at 1.7, arrives at about 2.6; the damage stays at tick 0 |
| wisteria_ward | PLANT_FX3 at the feet, 30 ticks, 1.67 | **zone at the feet, r 5, 110 ticks**, stays where it was cast. The shield lasts 200, the resistance 100 |
| lullaby_blossom | PLANT_FX2, as long as the bind | zone at the feet of the bound one, 60 ticks. **Wish: one more PLANT_FX1 eye -> foe, 40 ticks**, for the pollen thread and the flowers at the edges of the own view |
| ultimate_plant | charge PLANT_FX2 re-sent every 40, release and echoes PLANT_FX3 | **one zone from the start of the cast**, r 16, 282 ticks = 190 wind-up + 92 (`AFTER`). Fronds fall at 190, 200, 210 like the pulses. **Hide the re-sent charge, release and echo shapes**, else six of them grow into each other. Broken off early: end the zone |

- Darkening: Bullet 0.1, Leap 0.1 at the landing, Sunflower 0.12, Forest 0.15 at the first fall, each over after 8 ticks. Puff, Ward, Lullaby none.
- Robe: petals now lie on shoulders and upper arms (`HqPlant.sleeve`), they need the real arm angles as the Dress does.
- Sprite: in the caster's own view it hovers in the upper corners and changes side every 26 ticks; everybody else sees it circle.
- Worst cost: ultimate about 2100 faces, one shape; the other six under 1100. No entities, no new packets but the one wish.
