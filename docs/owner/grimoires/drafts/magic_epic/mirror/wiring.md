# Mirror Magic, new flagships (HqMirror.java)
Rows: `large_reflect_refrain MIRROR_RAY=cast`, `real_double MIRROR_STEP=frontburst:36`, `full_reflection +front:160` (as in work/mirror/rows.txt; these three replace those drawings, the others stay).
Files: HqMirror.java; assets/.../paint_figures/mirror_{tall,tall_s,tile,gate,hand}.txt; tex/magic_kit_draft.png (own name, add to MagicMesh.NAMES, point KIT at it).

Needs code, nothing here changes damage or timing:
1. **Real Double**: the drawing has to be sent at tick 0 at the place of the mirror (2 blocks ahead, one block over the feet, x = where he looks); the copy itself still comes at tick 10. Sent at tick 10 with 20 ticks, as now, it falls back to the breaking glass only.
2. **The skin in the glass**: magic_kit_draft.png holds the plain player at 448,448 (64 x 64) as a stand-in for the film. In the game those faces have to be drawn with the skin of the caster (own batch), and the stand-in must be taken out of the sheet before shipping: it is the game maker's picture.
3. **The foe in the glass**: `m.places / m.place` is used for the foe of Full Reflection; without it an example stands 8.4 blocks ahead. Large Reflect Refrain shows him at the end of the lane.
4. **Full Reflection, the returned hit**: `burst` of the page with 20 ticks at the place of the hit, x = the way back, power 1. Today only a small mirror prop is sent there.
5. Old mirror props (MIRROR_1) still draw on top: skip them for these pages.
6. The mirrored world is painted (day: blue, grass). At night, in caves and other dimensions multiply the colours in `world()` with the sky and ground colour there.
7. Large Reflect Refrain: all damage falls at tick 0, the ray reaches the end of the lane at tick 4.8. Not changed.
Cost: client only, at most 1922 faces (films). No arrays are made while drawing.
8. Full Reflection: the foe in the panes is drawn as a player with the caster's skin tinted bluish; in the game use the skin of the foe (players) or a dark body of his size (mobs).

## Gauche's other pages and Reflect Iris
Rows. "zone" is drawn from his feet, "cast" from where the effect starts to its end, "burst" at a place one block over the ground.
- `reflect_ray`: `+front:(10 + 4 x rays)` = the turning mirror (it counts its rays from its length), `MIRROR_FX1=cast` = one ray, 12 ticks, as sent now. The ray leaves the mirror at his shoulder and ends on the crosshair; the damage line stays from the eye.
- `large_reflect_ray`: `MIRROR_RAY=cast`, 16 ticks, p 2.2, as sent now. The beam leaves at tick 4 = the tick of the damage.
- `reflect_refrain`: `+front@0:80` (stays where it was cast), `MIRROR_FX3=burst` 24 ticks = it breaks. New: one burst of 20 ticks at the middle leaf for each shot it returns; and the zone has to END when the last shot is used up, or it stands there broken and whole at once.
- `double_reflect_refrain`: `MIRROR_ARRAY=cast`, but started at his hand (a) and not 4 blocks ahead; MIRROR_RAY and MIRROR_SHATTER hidden. 22 ticks.
- `mirrors_brigade`: `MIRROR_FRAME=zone*3.57` (r = 5), MIRROR_ARRAY hidden, `MIRROR_SHATTER` hidden; new: one burst of 20 ticks where each shot was turned back, x = the way out (at most 6 every 5 ticks: better at most 3 drawn).
- `mirror_step`: `MIRROR_STEP=burst` 18 ticks at the arrival, x = the way he looks; new: `zone` 18 ticks at the place he left. Needs a second packet from the server (or the old MIRROR_1 prop as the sign for it).
- `reflect_iris`: `MIRROR_FX2=zone` 40 ticks, `MIRROR_FX1=cast` 10 ticks per foe; new: one burst per foe at his middle with the ticks of his paralysis (up to 60), x = from caster to foe, in place of the three mirror props. At most 6 foes: 6 x about 520 faces is over the limit, so only the three nearest cages in full and the rest without back boards and splinters, or let the shared budget thin them out.
- All mirrors stand level on the ground of the caster. When he aims steeply up or down, the cast pages tilt with the aim: keep the frames upright (turn only the ray) when wiring.
- The foe in the glass is a plain brown figure as in the film: in the game draw the real foe's skin or a dark body of its size.
- Own eyes are told by the distance of the eye from the caster (`own`): the game should hand over "first person" itself.
