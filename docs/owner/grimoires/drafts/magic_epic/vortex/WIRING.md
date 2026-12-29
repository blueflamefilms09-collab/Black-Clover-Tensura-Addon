# Wiring (class HqVortex, all 16 pages)
| page | method | origin | ticks | r / len | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| attribute_domain (Great Vortex) | zone | the ground 3 blocks before the caster, y 0, x along his level look | 160 (up to 240 with EP: pass the real life) | r 3.5 * size | server every half second | from 11 for 8 | at most a quarter, 8 ticks |
| attribute_cut (Spiral Lance) | cast | hand line, x forward, ground 1.48 under it | 18 | len 11 | server hits at once; the tip is at the end at tick 5.6 | from 3.4 for 8 | same |
| ultimate_vortex (Maelstrom Abyss) | zone for the wind-up (150), burst for the release (55) | under his feet, y 0 | 150 + 55 | r 20 | release at 0, 10, 20 | from 151.5 for 26 | at most a third in the wind-up, then daylight |

- **Great Vortex walks inside the drawing** (`walk(t)` = 0.3 blocks a tick, as the prop does). So its origin must stay where it was cast; do not hang it on the prop, or it walks twice. The prop VORTEX_1 (variant 1) and VORTEX_FX3 must be hidden. Its culling box must be about 50 blocks long. Level: it does not climb slopes, neither does the prop.
- **Maelstrom Abyss: the hole is a trick of the eye.** The field stays flat; what lies deeper is put where the line from the eye (`m.eye`) meets the ground. It works from every side and for every player by himself, but only on level ground: on a slope or on stairs blocks stick out of it. In the game the ground is drawn 0.03 to 0.06 above y 0.
- Maelstrom Abyss: zone and burst are one continuous picture, same centre and same turn. If the server sends the charge for fewer than 150 ticks, stretch t.
- **One own picture**: `paint/wind_sheet.py` (1024 x 1024, repeats at every edge). Give it its own name at the END of `MagicMesh.NAMES` and point `HqVortex.WIND` at it. In the film it stands on `NAMES.length - 2`.
- Figure `vortex_debris` (6 blocks: grass, dirt, cobble, log, leaves, plank; pixel textures), its picture strip lies on magic_kit_draft.png from row 560 on. `storm_man` is for the film only.
- Drawing order: SOFT (dark skin, ground), WIND (far peels, core, near peels), STREAK (loose threads). `layers()` fixes it.
- Damage, timing and texts are unchanged.

## The next seven pages, and the changed Lance and Abyss
| page | method | origin | ticks | r / len | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| attribute_bolt (Vortex Shot) | cast | hand line, x forward | 24 | len = true distance to the hit (13 in the film) | at 2 + len / 1.9, at most 0.6 of the time | from 8.8 for 7 | a quarter, 8 ticks |
| attribute_field (Whirlpool) | zone | aimed ground spot, y 0 | 120 | r 5 * size | server every 20 ticks | from 3 for 7, small | weak, 8 ticks |
| attribute_guard (Vortex Mantle) | zone, follows the caster | under his feet, y 0 | 180 | 1 (always the same size) | none | none | none |
| vortex_step | cast, from where the dash BEGAN | hand line at the start | 16 (server sends 12) | len = way really gone | server at once | from 3 for 5, small | weak |
| maelstrom_core | zone | aimed ground spot, y 0 (the server's core hangs 1.2 higher; the drawing's heart is at 2.4) | 160 (up to 240 with EP: pass the real life) | r 8 * size, threads only; the funnels keep their size | bursts 7 ticks before the end | from 153 for 8 | a quarter, 8 ticks |
| spiral_gale | cast | hand line | 18 (server sends 14) | len 9 * size | server at once, the horn is open at 6.4 | from 3.2 for 8 | a quarter, 8 ticks |
| eddy_bolt | cast | hand line | 24 | len = true distance (11 in the film) | at 2 + len / 1.6, at most 0.42 of the time; pulls from 3.4 ticks later | from 8.9 for 5 | weak |

- attribute_bolt, eddy_bolt: cast and burst are ONE drawing. Hide VORTEX_FX3 for these pages. The true distance is only known at the hit: send the drawing with the distance of the aim, or restart it at the hit.
- attribute_field: a hole like the Abyss (`sink`, with `brim`): level ground only. Seen from inside, the near half of the slope is hidden by design.
- attribute_guard: VORTEX_FX3 hidden for the cast must stay visible where a shot is swept away (VortexBook.mantle). The drawing does not know when that happens. In first person the coat itself is not drawn, only the sashes; it reads the look direction off a picture nobody sees (`gaze`).
- vortex_step: origin and direction frozen at the start; the first-person part is drawn only while the eye is near the running point.
- maelstrom_core: hide the prop VORTEX_1 (variant 0).
- eddy_bolt: the cord starts at `hand`, which `pose` fills: call `pose(9, t)` for THIS caster before the drawing, else it starts at a fixed place.
- attribute_cut: the drill now lies slanted; only its point is on the line of sight, its rear end stands 1.6 blocks to the left. The server's line is unchanged.
- All drawing state is static: render thread only. `layers()` resets it for every effect.

## The last six pages
| page | method | origin | ticks | r / len | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| swirl_kick | cast | hand line, x forward | 14 | len 4 * size | server at once; the foot is through at about 3 | small, from the kick | weak |
| vortex_centrifuge | zone, follows the caster | under his feet, y 0 | 28 | r 3.5 * size | server at once | from tick 8.8, the letting go | a quarter, 8 ticks |
| vortex_undertow | zone, follows the caster | under his feet, y 0 | 24 | r 6 * size | server at once | small | weak |
| vortex_whirlpool_snare | cast | from the eye to the middle of the target | THE REAL HOLD in ticks (60 in the film) | len = TRUE distance (9 in the film) | server at once | small, from 6 | weak |
| vortex_cyclone_lance | cast | hand line | 18 | len 14 | server at once | from the thrust | a quarter, 8 ticks |
| vortex_maelstrom_ring | zone, follows the caster | under his feet, y 0 | 80 | r 5 * size | server every 10 ticks | none after the start | weak |

- vortex_whirlpool_snare: pass the hold the server really gives as dur: 60 for players and mobs, 20 for bosses, half of it on repeats, never under 5. Opening and end shrink with it. The server does not sink the target; the earth is heaped up round its legs instead. The funnel is made for a man-sized target: scale it for big ones.
- vortex_centrifuge: the server hits at once, the rags fly off at tick 8.8. If the push should fit the picture, that is a timing decision for the owner; nothing was changed.
- vortex_maelstrom_ring, vortex_centrifuge, vortex_undertow: hang them on the caster, not on the spot of the cast.
- The exact shake values of the film are in s.sh (-Dshake, -Dshakefor, -Dweight), one line per page.
- Hide the old props and VORTEX_FX for all six. Damage, reach and timing of the server are unchanged.
