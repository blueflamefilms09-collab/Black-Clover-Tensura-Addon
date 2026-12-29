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
| blossom_dress | PLANT_FX3 follows at +1, 26 ticks, .7 | burst, 34 ticks, following and turned with the body. The leaves lie from 3 to 24; show the mod's Blossom armour from about 18 on, so that it is there when the leaves jump off |
| petal_storm | PLANT_FX2, following, 160 ticks, r 5 | zone |

- Own view: robe, dress, storm, garden and meadow know the caster by the place of the eye and keep the middle free. In the caster's own view the hedge dips in the middle; the leaf blocks behind it do not (they are glass-clear only if the blocks are hidden for the caster, which is not done here).
- Darkening: Seed Bloom 0.12 at the hit, over after 8 ticks. All others none.
