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
New figures merc_blade, merc_spear, merc_regal (.txt, same sheet) and mercury_coat.png (256x256, a player skin at four pixels to one). The sheet now also holds the plain metal: (176,384 128x128) and (136,420 32x32). Kind = the size the art gets as p.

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
| mercury_shield | FX2 following, 160 ticks | zone x 1.5 following him, 160 ticks; the coat: the player's skin drawn once more 10 percent larger with mercury_coat.png, shown up to height `HqMercury.coat(t)`; from tick 150 to 159 it goes down again, head first (as in MercuryFilm.part) |
| | FX3 1.2 at the start | burst 1.2, 30 ticks |
| | Aura.MERCURY armour (plates, wings, halo) | stays as it is. Worn together it covers the coat: whether it is hidden meanwhile is the owner's decision, nobody has decided yet |
| | FX3 0.3 per caught shot | burst 0.3, 10 ticks |
| | up to six spears at tick 160 | cast 18 ticks, size 0.71.. |
| quicksilver_pool | circle hidden, FX2 | zone x 1.5, 60 ticks |
| silver_needles | FX1 hidden, cast 14 ticks each | cast 18 ticks, size 0.61-0.64; one cast at tick 0, size 2, 3 ticks; burst 0.35 |
| mercury_whip | FX1, 18 ticks | cast, 20 ticks |
| silver_skate | FX1 from chest to chest, 12 ticks | cast, 24 ticks (the metal has to run dry) |
| silver_dome | MERCURY_DOME, 60 ticks although the guard lasts 120 | zone 120 ticks, so that it is seen as long as it guards |
| silver_shackles | FX1, 18 ticks | cast to the foe, for as long as he is held (60 in the film) + 11; the collars open during the last 11 |

A sword or needle that hits nothing falls and melts where its way ends. Hit ticks for the light: blade and spear 8.4 at 14 blocks (= 2 + way / 2.2), bullet way / 2.6, regal 1, guardian 161, needles 1 + way / 1.8, whip 1.7, shackles 5; pool, skate and dome: no darkening at all.

# The last six
New figure merc_feather (.txt, same sheet). Pages 14-18 in pewter, 19 in bright silver.

| page | what the server sends today | what draws |
|---|---|---|
| silver_wave | FX3, 14 ticks, size r / 4 | cast from the eye, way = r (8), **22 ticks** (it has to fall to pieces); the blow itself stays at once |
| toxic_quicksilver | FX1 (1.6 a tick, 24 ticks) | cast, way = to the foe, 20 ticks |
| | FX3, 20 ticks | burst 0.6 on the body, 40 ticks (the poison lasts 100; it may be sent for as long as that) |
| liquid_metal_tide | FX1, 26 ticks | cast, way 14, 28 ticks |
| mercury_vortex | FX2 x 2.5, 30 ticks, circle | zone, r = the pull's radius (5), **36 ticks**; circle hidden |
| silver_wing_barrage | SPEAR hidden, 5 x cast 18 ticks | one cast at tick 0, size 2, 12 ticks: the wings; five casts at tick 3, 22 ticks, size 0.60 .. 0.64 = place in the fan, each to its own foe |
| | FX3 | burst 0.35, 12 ticks |
| ultimate_mercury | FX2 every 40 ticks for 80, following | ONE zone at the caster, r = the ultimate's radius (18), for the whole wind-up (160 ticks). Not re-sent: a second one would begin anew. Broken off = the zone is taken away; it needs the id of the piece for that |
| | FX3 60 ticks + DOME at 10 and 20 | ONE burst (page 19), p = radius, 78 ticks; it holds all three blows (0, 10, 20) itself, so the two later pictures are not drawn. MAGIC_CIRCLE and MAGIC_CIRCLE_EXPLOSION hidden |

Hit ticks for the light: wave 2.5, drop 0.6 + way / 1.6, tide 3, feathers 3 + way / 2, vortex none. The ultimate uses `HqMercury.gloom(t, 160)`: from tick 20 it gets slowly darker, at most 0.21, daylight 8 ticks after the release.
The feathers reach the foe at 3 + way / 2 ticks; the server's spears at way / 1.8. At 13 blocks that is 9.5 against 7.2 ticks: the number comes about two ticks before the picture. Letting the server throw three ticks later would close it (a change of timing, so not done).

# Liquid metal round (this folder, replaces the drawing of hq_mercury; pages, sizes, times and server calls are unchanged)
- What changed is the picture the metal mirrors: soft pale silver with one bright edge and a dark that melts away, instead of hard black and white stripes. The six figures were baked again in Blender with the same shapes, the outline is thin slate instead of thick black, and the hit star is silver.
- Copy tex/magic_kit_draft.png (53 KB, was 39), tex/mercury_coat.png, the six merc_*.txt and HqMercury.java together, never one alone: the places on the sheet belong to the texts.
- Most faces: ultimate 2165, eagle 1585, rain 1498, all others under 1500.
