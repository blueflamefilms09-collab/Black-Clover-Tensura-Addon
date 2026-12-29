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
