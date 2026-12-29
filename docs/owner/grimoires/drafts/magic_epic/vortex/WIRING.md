# Wiring (class HqVortex, three pages so far)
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
