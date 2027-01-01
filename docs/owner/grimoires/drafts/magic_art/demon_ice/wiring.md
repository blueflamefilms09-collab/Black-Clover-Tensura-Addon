# Demon Ice Magic: DemonIceSpells

15 pages, rows in `rows.txt` (checked with `test/RowsCheck.java`: 15 rows, 0 bad). `ultimate_demonice` is left to the other system.

## Figures and pictures
- 9 own Blender figures (`models.py`), in `assets/anime_multiverse/paint_figures/demon_ice_*.txt`:
  head (horned frost skull), splinter, lance, jaw, fang, hand, comet, tree, horn.
- One sheet: `tex/magic_kit_draft.png`. No separate see-through picture.
- Family look: black-navy ice with rime-white edges, horned and fanged shapes, slit eyes that open. Own designs.

## Needs code
- black_comet: the real meteor entity (MeteorFall, `demon_ice.black_comet`) falls at a random angle on top of the drawn comet.
  Skip the meteor for this spell (the old delayed path) or drop the comet part of the drawing.
- demonic_frost_body: the effect follows the player but does not turn with the body, so wings, horns and tail wheel round him.
  A real worn form needs worn-model code.
- shards / fangs: only the first bolt of the volley is drawn (`!`); the fan in the drawing does not follow walls or early hits.

## Sources
- `.github/wiki/demon_ice_magic.txt` (repo copy, general description only); `docs/magic/basic_grimoires.md` and
  `docs/magic/pages15_batch2.md`: these pages are the mod's own, no anime spell of that name.
- Search summaries of blackclover.fandom.com (Lilith; Nacht vs. Lilith and Nahamah) and a Japanese search: Lilith uses
  barrages of shards, waves of frost and blizzards. The fandom page itself could not be fetched (HTTP 402).
- Every spell's shape comes from what its code does.

## Not happy with
- From right behind the caster at 10 blocks the player model hides much of the small hits (shards, soul shatter, fangs,
  lance) and the frozen-soul block.
- The lance from behind is a star of collars; the shaft itself only shows from the side.
- frost_wave seen from the side is a plain sheet with a few dark spots.
- glacier_slide's lingering floor eye cannot be seen at a low angle.
- absolute_zero and eternal_winter are wide: from inside, their nearest pieces run off the screen edges. eternal_winter
  (2136) is the closest to the 2300 face limit.
- Nothing was seen in the game: movement, first person, `front` turning and several casts at once are unchecked.

## Later repairs
- Shard hit is now a six-armed snowflake that turns to the viewer; the lance hit is a ward of hexagonal panes pierced by the lance (rows: DEMON_ICE_FX3=frontburst).
- Frost wave has white ridges and blades on its back, the lance has heavier collars with hoops, the frozen-soul block is larger with a pointed cap.
