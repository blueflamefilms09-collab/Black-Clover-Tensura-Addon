# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqMercury, pages as in the list; models assets/anime_multiverse/paint_figures/merc_{eagle,lance}.txt + tex/magic_kit_draft.png (Blender, models.py). The sheet also holds the picture of the bent mirror (0,384 128x128) and of the bead (136,384 32x32): they have to stay whole, unfiltered (nearest).

| page | what the server sends today | what draws |
|---|---|---|
| silver_eagle | FX3 at the start, 26 ticks, 1.4 | burst, size 1.4, 26 |
| | prop MERCURY_2, 34 ticks | hide it; send ONE cast from the eye along the flight (28 blocks, look with height x 0.3), 34 ticks, size 1 |
| | FX3 on a foe, 14 ticks, 0.5 | burst 0.5 |
| | FX3 at the landing, 28 ticks, 1.6 | burst 1.6 |
| silver_star_of_execution | FX2, 100 ticks, r/1.5 | zone x 1.5 |
| | prop MERCURY_3 | hide |
| | FX3 at the start, 30 ticks, 1.6 | burst 1.6 |
| | lance: FX1 14-16 ticks every 20 ticks | cast from the bar to the foe |
| | FX3 0.3 for a caught shot | burst < 1 |
| mercury_rain | FX2, 50 ticks, r/1.5 | zone x 1.5, 70 ticks (gather and end need it; the server's hits stay) |
| | MERCURY_DOME (cloud) | hide, the zone has the lake |
| | FX1 per drop, 6 ticks, 9 blocks down | cast |
| | FX3 per drop, 12 ticks, 0.3 | burst x 3 |

Wishes that would change the game, for the owner to decide, not needed: the eagle flies as low as the server carries you (at level look the feet stay at ground height), so it ploughs over the ground; lifting the rider by a block at the start would let it fly free.
The rider needs the `ride` movement while the 26 ticks run.

## Light (rule for every page)
The screen darkens only through `HqMercury.dark(t, hit, most)`: at most 0.22, eight ticks from the hit, then daylight. Nothing in the drawing itself darkens the world. Hit ticks: eagle 1.5, star 6.2, rain 8.
