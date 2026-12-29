# Wiring (class HqMagma, ten pages so far)
| page | method | origin | ticks | r / len | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| magma_pool | zone | aimed ground spot, y 0 | 100 | r 3.5 * size | server every 20 ticks, the pool heaves with it | from 6 for 7, small | a fifth, 8 ticks |
| eruption | cast | hand line, x forward, ground 1.48 under it | 36 (server sends 18) | len 10 | server at once; the vents open at 2 to 6 ticks | from 2.8 for 11 | a quarter, 8 ticks |
| ultimate_magma (Planet's Core Eruption) | zone for the wind-up (190), burst for the release (60) | under his feet, y 0 | 190 + 60 | r 15 | release at 0, 10, 20: one wall each | from 191 for 28 | at most a third in the wind-up, then daylight |
| magma_bullet | cast | hand line | 26 | len = distance (11 in the film) | server's shot, speed 1.4: lands at 2 + len / 1.4 | from the hit for 6 | weak |
| lava_lance | cast | hand line | 28 | len = distance (11) | speed 2.0; leaves the hand at 2.6, lands at 2.6 + len / 2 | from the hit for 6 | weak |
| volcanic_bomb | cast | hand line, ground 1.48 under it | 40 | len = distance (10) | speed 1.0: lands at 2 + len; area 4 | from 12 for 9 | a quarter |
| ember_splash | cast | hand line | 26 | len 5, opening 60 degrees to each side | server at once; the sheet passes left to right in 1.2 to 6 | from 2.4 for 5 | weak |
| lava_whip | cast | hand line | 28 | len 9 | server at once; the rope lands at 4.2 to 4.6 | from 4.6 for 8 | weak |
| molten_stride | cast, starts where he stood | hand line of the start | 26 | len = way really gone (6) | server's dash; he is at `HqMagma.stride(t)` of the way | from 2 for 4 | none |
| obsidian_crust | zone, follows the caster | under his feet, y 0 | 200 (as long as the server's effect) | - | - | from 14 for 5 | weak |

- **New files for obsidian_crust:** `paint_figures/obsidian_skin.txt` (303 faces of glass on the joints of the plain player figure) and two splinters at the end of `magma_rocks.txt`, both painted by `paint/obsidian.py` into the same sheet as the rocks. In the game hang the seven parts on the parts of the player model itself, as with the thunder gloves; the drawn pose of the film is only for the film. Slim arms (3 pixels) need the arm pieces one pixel narrower. If the effect ends early, jump to dur - 13 so that it still breaks off him.
- obsidian_crust in first person: the splinters in the two lower corners stay for the whole effect. If that bothers anyone, a client setting should hide them after tick 26.
- molten_stride: if a wall stops the dash, pass the way really gone as len.
- The flight pages reckon the landing from len and speed. If the server's shot hits something earlier, pass that distance.
- **Pictures:** `paint/magma_sheet.py` writes three: crust, melt, and the sheet with the six rocks. In the film crust and melt borrow the places STORM_PAINTING and KIT_PAINTING_TWO. In the game give each its own name at the END of `MagicMesh.NAMES`, starting with `magic_kit_`, and make sure `MagicMesh.firm` says yes for them: it goes by even and odd places in the list. Then point `HqMagma.CRUST`, `MELT` and the picture of `ROCK` at them. If they are not firm, the bodies turn see-through.
- **Eruption's reach:** filmed at the server's length, 10. The vents move closer together or apart with the length that is passed.
- Eruption must be drawn for 36 ticks although the server sends 18. With 18 it neither sets nor crumbles.
- Planet's Core: zone and burst are one continuous picture, same centre, same turn. If the wind-up is shorter than 190, stretch t.
- Level ground is expected; on slopes the plate and the pool cut into the hill or hang over it.
- Hide the old props and effects of these pages. Damage, reach and timing of the server are unchanged.
- All drawing state is static: render thread only.
- `HqMagma.java` is put together by `mk.py` from `src/body.txt` and the pose block of the Vortex class; after wiring, edit the class itself.
