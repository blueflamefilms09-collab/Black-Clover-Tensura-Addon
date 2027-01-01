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

- **burst_shot, heat_sphere**: the server sends no picture shape for these two shots, so the rows add their own cast. It stops at blocks but does not know when a creature is hit, and Tensura's own flying entity stays visible: the hit has to end the flight (send the length), and the entity's own drawing has to be hidden.
- **grand_explosion**: after an early hit the server's trail keeps flying; it must end at the hit (length = way flown).
- **cluster_bomb**: four casts and four bursts; the trail is always drawn 20 long, it must get the real length for the same reason. The five little ones hop out of every burst, only in the picture, without damage.
- **flash_bang**: only the pale print and the burst at the edges are seen by the caster; the short white in the eyes of those who are hit is the server's blindness, not drawn here.
- **blast_step**: the picture starts where the caster stood, one block above the ground; the caster is already 7 further on.
- **blast_leap**: the arm of smoke follows the reckoned way of the leap (up .85, forward 1.1, slow falling), not the real player. A wall or a ceiling is not noticed. Needs the caster's facing (frontburst).
- **blast_ward**: hovers round him, 200 ticks, `follow`. The seven cores read `HqExplosion.off[i]`, the tick each one went off (999 = still there). Needs code: when the ward answers a blow, the server names the attacker, the client takes the core whose `wardWay(i, t)` lies nearest to them and writes the tick (HqWard.java shows it in 6 lines). The array has to be kept per caster and set before each drawing. Without that code the cores only hover and burn out.
- **carpet_blast**: the powder line has to start with the cast (`+front`), then five frontbursts at 3, 6, 9, 12, 15.
- **ultimate_explosion**: ONE run of 150 ticks for the wind-up although the server sends FIRE_WILD again and again. It must stop if the wind-up is broken off. The cloud stands 13 blocks in FRONT of the caster while the server's middle is the caster: keep the direction of the first tick for the burst. Waves two and three sit in the one burst drawing (ticks 10 and 20), so FIRE_BURST is hidden. The burst needs 108 ticks and about 40 blocks of sky.
- **Drawing distance**: grand_explosion is about 9 blocks high, the ultimate about 27: they must not be thrown away when their foot is out of the picture.
- Screen for the ultimate: down by at most 28 % between ticks 106 and 149 of the wind-up, daylight again at the release, then the usual short fifth.

## Differences from the server
- volatile_ground: the server hits at 0, 25, 50, 75, 100; the blisters burst on the same ticks. The first ones stand already half swollen at tick 0.
- ultimate_explosion: the six walking blasts of the wind-up do no damage; the server hits at release, +10 and +20.
- powder_burst: damage at tick 0, the flash needs until tick 3.5 to cross the fan.
- megaton_crater: the damage falls at tick 0, the picture goes off at 1.9. To match exactly the server would have to wait two ticks; timing was left alone.
- The other two match: 40, and 0 / 10 / 20 / 30 / 40.

## Cost (faces, limit 2300; highest number met in the films)
| page | faces |
| --- | --- |
| delayed_charge | 579 |
| chain_detonation | 476 |
| megaton_crater | 931 |
| burst_shot | 76 |
| heat_sphere | 180 |
| grand_explosion | 564 |
| cluster_bomb | 528 |
| powder_burst | 283 |
| flash_bang | 418 |
| shockwave_ring | 684 |
| blast_step | 198 |
| blast_leap | 484 |
| blast_ward | 204 |
| carpet_blast | 862 |
| volatile_ground | 472 |
| ultimate_explosion | 878 |

cluster_bomb and carpet_blast are the sum of all their drawings at once.

No extra packets, no entities. Far away `m.some` draws the smaller numbers.
