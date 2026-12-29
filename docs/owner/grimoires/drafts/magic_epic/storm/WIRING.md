# Wiring (class HqStorm, pages in the order of PAGES)
Figures: storm_man (film only), storm_turf (the clods of Downburst), both on magic_kit_draft.png. Shared: Dome.glass.

| page | method | origin | ticks | r | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| downburst | zone | aimed ground spot, y 0 | 24 | 5 * size | server hits at once, it lands at tick 4 | from 4 for 11, strong | a quarter darker, ticks 4-12 only |
| eye_of_the_storm | zone, follows the caster | under his feet (the server sends it 1 block up: subtract) | 100 | 5 * size | every 10 ticks | small, 6 ticks at every hit from 10 on | a quarter darker, ticks 11-19 only (the first strike)|
| kaiser_area_helix | zone | aimed ground spot, y 0 | 170 | 8 * size | every 20 ticks up to 160 | from 9 for 7, then none | a quarter darker, ticks 9-17 only |

- kaiser_area_helix: one drawing for the whole spell. It replaces VORTEX_FX1, 2, 3 and WIND_RING that areaHelix sends one over another (hide all four for this page).
- downburst sends r/3 for shapes that do not stand: pass the true radius.
- eye_of_the_storm: the wall is cut low on the side of whoever looks at it (the drawing reads m.eye), in the eyes of the caster it is open from knee to above the head.
- The server hurts at the moment of the cast; the picture of Downburst needs 4 ticks to come down. Moving the hit by 4 ticks would be right, but is not changed here.
- LIGHT RULE kept: outside those 8 ticks the screen stays full daylight; the darkness is only in the clouds.
