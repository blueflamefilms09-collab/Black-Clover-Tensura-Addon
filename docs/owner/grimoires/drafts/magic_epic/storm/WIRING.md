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
