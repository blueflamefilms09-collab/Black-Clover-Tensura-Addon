# Wiring

Rows: `rows.txt`. Drawing: `HqExplosion.java` (made by `build.py` from `body.txt`). Paint: `tex/magic_kit_draft.png` (made by `paint.py`; same sheet layout as the other kits).

## Needs code
- Own lengths: burst 38 (delayed_charge), zone 58 (chain_detonation, server field runs 40), burst 60 (megaton_crater, server sends 24). Power is radius / 3, so the rows say `*3`.
- delayed_charge: the server already sends its MAGIC_CIRCLE at the aimed place for the 40 ticks before the blast (power = radius / 1.6, hence `*1.6`). The powder and the charge take its place; the old `+zone@24` guess is not needed. But the caster's own small casting circle comes with the same name (power 0.8), so the row alone would draw a second, small charge at the caster's feet: draw the zone only where the power is above 2, or let the server send the waiting time under its own shape. Not tried in the game.
- `HqExplosion.flash` must be set from the player's setting. No setting for all screen effects was found, only ones per magic (fireReducedFlashes, starReducedFlashes). Off = a small dull spark, no brighter screen.
- Screen, only seen in the film: brighter for 1.6 ticks by at most 16 %, half of that for the small blasts of the chain; then at most a fifth darker for about 8 ticks. No full white. Both off with the same setting.
- Shake: short, falling off with distance.
- Sound: dry crack, then two seconds with the world turned down and a thin ringing, then pattering earth. Not made.
- The hole and the turf are drawn above the real ground; no block is changed.

## Differences from the server
- megaton_crater: the damage falls at tick 0, the picture goes off at 1.9. To match exactly the server would have to wait two ticks; timing was left alone.
- The other two match: 40, and 0 / 10 / 20 / 30 / 40.

## Cost (faces, limit 2300; highest number met in the films)
| page | faces |
| --- | --- |
| delayed_charge | 579 |
| chain_detonation | 476 |
| megaton_crater | 931 |

No extra packets, no entities. Far away `m.some` draws the smaller numbers.
