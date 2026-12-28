# Dream Magic: DreamSpells

Art name `dream`, book `book_dream`, 16 pages, rows in `rows.txt` (checked with `test/RowsCheck.java`: 16 rows, 0 bad).
`ultimate_dream` is left to the other system.

## Figures and pictures
- 33 own Blender figures (`models.py`, `bash build.sh`), all in `assets/anime_multiverse/paint_figures/dream_*.txt`:
  sheep1-3, fence, moon, star, pillow, pillowp, pillowb, bear, cake, cage, candy, candyb, macaron, lolly, lollyb, cane, cupcake,
  flower, flowerb, flowerc, shroom, hat, door, eye, walker, witch, seed, petal, cloud, note, zed.
- One sheet: `tex/magic_kit_draft.png` (kit index `NAMES.length - 1`). No separate see-through picture.
- Pastel pink, lilac, sky and mint follow the mod's DreamPaintLayer. Designs are own.
- `imagination_manifestation` picks its drawing from the colour it is sent in (8 things); colour FFF0A0 with power under 1.2 is one falling star.
- `dream_world` / `glamour_world` burst picks from power and colour: over 5 = the dome shattering, under 0.9 = idle starlight,
  colour FF7AC8 = a mind breaking, else a dreamer pulled in (pillows for one, witch hat for the other).

## Needs code
- DreamWorld: the sends in `onServerTick0` (starlight), `mentalBreak` and `end` (shatter, closing swirl) run outside `SpellArts.during`,
  so they keep their old looks. Keep the cast's `SpellArts.Cast` in the Session and wrap those sends.
- imagination_manifestation, FEAST: the cakes are placed 2 blocks before the caster but the effect is sent to the aimed point.
- dream_nightmare_seed: the flight runs its full 38 blocks even after an early hit.
- counting_sheep: one drawing of three sheep follows the first bolt's line; it is timed by hand, not by the bolts.
- slumber_field also sends a MAGIC_CIRCLE at the aimed point; left alone, a row for it would hide the cast circle too.
- Old particle sprays and the temporary blocks (wool bear, wool wall, gold cage) stay and will stand inside the drawings.

## Sources
- `docs/dream_painting_spec.md` (repo; cites the English wiki pages Dream Magic, Glamour World, Dorothy Unsworth) and `docs/magic/pages15_batch3.md`.
- Search summaries, English and Japanese (soapcentral.com, anibase.net, epicdope.com, mangashed.com, thetvdb, renote.net): the dream
  dimension, drowsiness that does not end, the caster shaping it at will, her always being asleep.
- Not fetched: blackclover.fandom.com. The other pages are the mod's own spells, drawn from what their code does.

## Not happy with
- From right behind the caster at 10 blocks the player model hides much of the small hits (sheep, pulled-in dreamer, mind break).
- dream_nightmare_seed in flight is dark and small at long range.
- The night drape of eternal_slumber can read as festive bunting.
- The falling star is over in under a second and barely shows in stills.
- The dome shattering is faint seen from far outside (it is meant to be seen from inside).
- eternal_slumber (2244) and glamour_world's dome (2230) are close to the 2300 face limit.
- Nothing was seen in the game: movement, sound, first person, `front` turning and several casts at once are unchecked.
