# Wiring (class HqMagma, three pages so far)
| page | method | origin | ticks | r / len | hit | camera shake | world |
|---|---|---|---|---|---|---|---|
| magma_pool | zone | aimed ground spot, y 0 | 100 | r 3.5 * size | server every 20 ticks, the pool heaves with it | from 6 for 7, small | a fifth, 8 ticks |
| eruption | cast | hand line, x forward, ground 1.48 under it | 36 (server sends 18) | len 10 | server at once; the vents open at 2 to 6 ticks | from 2.8 for 11 | a quarter, 8 ticks |
| ultimate_magma (Planet's Core Eruption) | zone for the wind-up (190), burst for the release (60) | under his feet, y 0 | 190 + 60 | r 15 | release at 0, 10, 20: one wall each | from 191 for 28 | at most a third in the wind-up, then daylight |

- **Pictures:** `paint/magma_sheet.py` writes three: crust, melt, and the sheet with the six rocks. In the film crust and melt borrow the places STORM_PAINTING and KIT_PAINTING_TWO. In the game give each its own name at the END of `MagicMesh.NAMES`, starting with `magic_kit_`, and make sure `MagicMesh.firm` says yes for them: it goes by even and odd places in the list. Then point `HqMagma.CRUST`, `MELT` and the picture of `ROCK` at them. If they are not firm, the bodies turn see-through.
- **Eruption's reach:** filmed at the server's length, 10. The vents move closer together or apart with the length that is passed.
- Eruption must be drawn for 36 ticks although the server sends 18. With 18 it neither sets nor crumbles.
- Planet's Core: zone and burst are one continuous picture, same centre, same turn. If the wind-up is shorter than 190, stretch t.
- Level ground is expected; on slopes the plate and the pool cut into the hill or hang over it.
- Hide the old props and effects of these pages. Damage, reach and timing of the server are unchanged.
- All drawing state is static: render thread only.
- `HqMagma.java` is put together by `mk.py` from `src/body.txt` and the pose block of the Vortex class; after wiring, edit the class itself.
