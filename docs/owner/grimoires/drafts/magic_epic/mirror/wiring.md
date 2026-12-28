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
