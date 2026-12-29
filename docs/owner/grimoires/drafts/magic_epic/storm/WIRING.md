# Wiring (class HqStorm, pages in the order of PAGES)
Figures: storm_man (film only), storm_turf (the clods of Downburst), both on magic_kit_draft.png. Shared: Dome.glass.

| page | method | origin | ticks | r | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| downburst | zone | aimed ground spot, y 0 | 24 | 5 * size | server hits at once, it lands at tick 4 | from 4 for 11, strong | a quarter darker, ticks 4-12 only |
| eye_of_the_storm | zone, follows the caster | under his feet (the server sends it 1 block up: subtract) | 100 | 5 * size | every 10 ticks | small, 6 ticks at every hit from 10 on | a quarter darker, ticks 11-19 only (the first strike)|
| kaiser_area_helix | zone | aimed ground spot, y 0 | 170 | 8 * size | every 20 ticks up to 160 | from 9 for 7, then none | a quarter darker, ticks 9-17 only |
| vortex_shield | zone, follows the caster | under his feet (the server sends it 1 block up: subtract) | 200 | 2.5 (as sent) | pushes and turns aside every 2 ticks | from 12 for 4, small | 12-20, weak |
| storm_maelstrom | zone | aimed ground spot, y 0 | 24 | 8 * size | server hits at once, the knot bursts at tick 5 | from 5 for 11, strong | 5-13 |
| thunderhead_strike | zone | the foe's feet | 14 | not used (always 7.6 high) | server hits at tick 1, the finger is down at tick 3 | from 3 for 8 | 3-11 |
| squall_front | cast | hand (1.48 over the ground), x runs forward | 18 | len 14 * size | server hits at once along the line; the front starts 3 blocks ahead, is at the end at tick 13 | from 3 for 8, small | 3-11, weak |
| rain_curtain | zone, follows the caster | under his feet (sent 1 block up: subtract) | 200 | 1 * size | none | none | none |
| thundercloud | zone, follows the caster | under his feet | 100 | 6 * size | every 20 ticks; the skirt of rain leaves at the pulse and lands 6 ticks later | 5 ticks at every pulse, small | first pulse only |
| tempest_ring | zone | under his feet | 24 | 5 * size | server hits at once, the ring leaves at tick 3 and is out at tick 12 | from 3 for 9 | 3-11 |

- kaiser_area_helix: one drawing for the whole spell. It replaces VORTEX_FX1, 2, 3 and WIND_RING that areaHelix sends one over another (hide all four for this page).
- downburst sends r/3 for shapes that do not stand: pass the true radius.
- eye_of_the_storm: the wall is cut low on the side of whoever looks at it (the drawing reads m.eye), in the eyes of the caster it is open from knee to above the head.
- The server hurts at the moment of the cast; the picture of Downburst needs 4 ticks to come down. Moving the hit by 4 ticks would be right, but is not changed here.
- LIGHT RULE kept: outside those 8 ticks the screen stays full daylight; the darkness is only in the clouds.
- vortex_shield: one drawing for the whole spell, it replaces what vortexShield sends today. Nothing tells the drawing when a shot was turned aside; the four whirls glint on a beat of their own.
- storm_maelstrom and tempest_ring: pass the true radius (nova sends r/3 for shapes that do not stand).
- thunderhead_strike: today the effect goes from 16 blocks up down to the foe; this drawing wants the foe's feet as its origin.
- squall_front: line() sends size 1.2; the drawing takes its width (3.3 to each side, the server hits 2.5) by itself and keeps the ground 1.48 under the start. On a slope it stays level.
- `layers()`: the game draws picture by picture in the order they are first used. The new pages fix that order (soft, flame, cloud, smoke), otherwise the light of a cloud can land under its dark and the heads get black outlines.

## Second half: the shared cloud, the three repairs, the last eight pages
**The shared cloud.** One own picture, made by `paint/cloud_sheet.py` (1024 x 1024, 4 x 4 cells: storm heads, wind-combed heads, long rags, rain, spray, gust, foam). It needs its own name in the game: append it at the END of `MagicMesh.NAMES` (not starting with `magic_kit_`, it must not count as "firm") and point `HqStorm.SHEET` at its index. In the film it stands on `NAMES.length - 2`.
- The magic shader (`follower_magic.fsh`) reads only the ALPHA of such a picture, as a height map; its colours are ignored. The light is therefore painted into the alpha and the slate tone comes from the vertex colour. A normal coloured picture drawn this way comes out white.
- Order: `layers()` now fixes SOFT, FLAME, STREAK, CLOUD, SMOKE, SHEET; additive light last. The heads are sorted far to near by the drawing itself (at most 420 a frame, no allocation).

| page | method | origin | ticks | r / len | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| storm_lance | cast | hand line, x forward | 16 | len to the hit (15 in the film) | leaves at tick 2.6, is there at 7.4 | 7.4 for 7 | 7-14, weak |
| thunder_sphere | cast | hand line | 24 | len to the hit (13 in the film) | hit at 0.66 of the time (15.8) | 15.8 for 8 | 16-24 |
| gust_jab | cast | hand line | 14 | 5 (server cone 5) | server hits at once, the push is out at tick 3-4 | 2.6 for 6 | weak |
| static_snap | cast | hand line | 26 | len to the foe (11 in the film) | there at 6, snaps shut at 8.3 | 8.3 for 6 | 8-14, weak |
| squall_step | cast, from where the dash BEGAN | hand line at the start | 16 | 8 | none | 3 for 5 | weak |
| hailstone_volley | cast | hand line | 14 | 16 in the film | 0.55 of the time (7.7) | 8 for 5 | weak |
| tempest_barrage | zone | the foe's feet, y 0 | 27 for all, 14 for one | not used (7.4 high) | the drop is down 2.6 ticks after its start | 2.8 for 14 | 3-11 |
| ultimate_storm | zone for the wind-up (130), burst for the release (60) | under his feet, y 0 | 130 + 60 | 19 | release at 0, 10, 20 | 131.5 for 26 | at most a third in the wind-up, then daylight |

- storm_lance, thunder_sphere: today real projectiles with their own flight. Either hide the projectile and pass the true distance as len, or play the flight part up to the real hit: the drawing takes its hit time from dur and len.
- hailstone_volley: the server sends five effects, one per stone. With `m.places >= 0` the drawing shows ONE stone per send; without a game it shows all five.
- tempest_barrage: the server sends one effect per foe, 4 ticks apart, from 14 up down to the foe. This drawing wants the foe's FEET. With `m.places >= 0` one blow per send.
- squall_step: origin and direction must be frozen at the start of the dash (not following); the first-person spray is only drawn while the eye is near the running point.
- ultimate_storm: zone and burst are one continuous picture. The burst must be drawn on the ground, y 0, at the same centre and turned the same way as the zone, else the sky jumps at tick 130. The server sends the charge for min(80, wind-up): the drawing needs the whole wind-up (130). If it stays at 80, pass t * 130 / 80.
- ultimate_storm is 2.6 x r wide (about 50 blocks to each side) and hangs 11 to 17 blocks up: indoors and under trees it is cut by the blocks; its culling box must be that large.
- rain_curtain (new drawing): thin sheets of rain at four depths round the caster, driven by gusts; no arrows any more, not even in the film. The page gives fire resistance and absorption (`empower`) and does not turn shots aside; whether it should is the owner's decision.
- rain_curtain in first person reads the look direction off a picture nobody sees (`gaze`: one face, alpha 4) and leaves 0.36 rad to each side of the middle free. It needs `m.pos` as `sprite` writes it: right = corner 1 - corner 0.
- rain_curtain: `HqStorm.swing` = how fast the caster turns, in degrees per tick, set by the game before the drawing of THIS caster (it is a static: set it for every effect, also to 0). It now slants the rain.
- thundercloud: leans and strikes toward the nearest foe in `m.place[]`; without places it uses examples. With `m.places == 0` it strikes straight ahead of itself.
- HqStorm keeps its own drawing state in static fields: render thread only.

- gust_jab (new drawing): no cloud heads. It reads the foes from `m.place` (feet, caster's frame, up to 3) and leaves a soft body of spray where each stood for about three ticks, then blows it apart sideways; for other creatures it is still the size of a man, 1.9 high.