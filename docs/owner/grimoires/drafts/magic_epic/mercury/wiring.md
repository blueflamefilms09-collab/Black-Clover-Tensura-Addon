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
The screen darkens only through `HqMercury.dark(t, hit, most)`: at most 0.18 (measured in the films: a fifth to a quarter darker), eight ticks from the hit, then daylight. Nothing in the drawing itself darkens the world. Hit ticks: eagle 1.5, star 6.2, rain 8.

# Nozel's five and the first six plain pages
New figures merc_blade, merc_spear, merc_regal (.txt, same sheet) and mercury_coat.png (64x64 player skin). The sheet now also holds the plain metal: (176,384 128x128) and (136,420 32x32). Kind = the size the art gets as p.

| page | what the server sends today | what draws |
|---|---|---|
| silver_blade | FX1 per sword (ticks 2, 4, 6) + body prop | cast, 24 ticks, size 0.70 / 0.71 / 0.72 for the 1st / 2nd / 3rd (its own way of turning); prop hidden |
| | nothing before that | one cast at tick 0, size 2, 8 ticks: the pouring out of the hand |
| | FX3 at the foe | burst 0.35, 14 ticks |
| silver_spear | as silver_blade | the same, sizes and pouring too |
| silver_bullet | FX1 hidden, cast 18 ticks each | cast 14 ticks, size 0.3; one cast at tick 0, size 2, 7 ticks |
| | FX3 | burst 0.2, 12 ticks |
| silver_shining_regal_spear | FX1 every 2 ticks, 6 ticks each | ONE cast that lives 47 ticks and follows hand and look (start = hand, end = reach). Re-sent pieces would start the drawing anew each time |
| | FX3 per foe | burst 0.5, 14 ticks |
| mercury_shield | FX2 following, 160 ticks | zone x 1.5 following him, 160 ticks; the coat: the player's skin drawn once more 10 percent larger with mercury_coat.png, shown up to height `HqMercury.coat(t)` |
| | FX3 1.2 at the start | burst 1.2, 30 ticks |
| | Aura.MERCURY armour (plates, wings, halo) | off while the coat is worn, or it hides it; the plates themselves stay in the mod |
| | FX3 0.3 per caught shot | burst 0.3, 10 ticks |
| | up to six spears at tick 160 | cast 18 ticks, size 0.71.. |
| quicksilver_pool | circle hidden, FX2 | zone x 1.5, 60 ticks |
| silver_needles | FX1 hidden, cast 14 ticks each | cast 18 ticks, size 0.61-0.64; one cast at tick 0, size 2, 3 ticks; burst 0.35 |
| mercury_whip | FX1, 18 ticks | cast, 20 ticks |
| silver_skate | FX1 from chest to chest, 12 ticks | cast, 24 ticks (the metal has to run dry) |
| silver_dome | MERCURY_DOME, 60 ticks although the guard lasts 120 | zone 120 ticks, so that it is seen as long as it guards |
| silver_shackles | FX1, 18 ticks | cast to the foe, for as long as he is held (60 in the film) + 11; the collars open during the last 11 |

A sword or needle that hits nothing falls and melts where its way ends. Hit ticks for the light: blade and spear 8.4 at 14 blocks (= 2 + way / 2.2), bullet way / 2.6, regal 1, guardian 161, needles 1 + way / 1.8, whip 1.7, shackles 5; pool, skate and dome: no darkening at all.
