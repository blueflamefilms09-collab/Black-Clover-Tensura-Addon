# Cotton and Food Magic: CottonSpells

Art name `cotton`, book `book_cotton`, 18 pages, rows in `rows.txt` (checked with `test/RowsCheck.java`: 18 rows, 0 bad).
`ultimate_cotton` is left to the other system.

## Figures and pictures
- 28 own Blender figures (`models.py`, `bash build.sh`), all in `assets/anime_multiverse/paint_figures/cotton_*.txt`:
  sheep, sleeper, lamb, boxer, fist, wolfup, wolflo, jaws, fork, knife, tuft, roast, bread, soup, rice, heart, candy, candyb, zed, yarn, boll,
  cloudlet, moon, page, quilt, bighead, peek, patch.
- One sheet: `tex/magic_kit_draft.png` (kit index `NAMES.length - 1`). No separate see-through picture.
- Designs are own; the sheep follows the mod's CottonSheepEntity (cream wool, pale face, curled horns).

## Needs code
- sleeping_sheep_strike: the boxing burst stands where the caster's block ray lands (up to 14), not on the target; send it from the server at the target when the sheep lands (about tick 22).
- sheep_bondage: same, send the burst at the bound foe (about tick 22); now it can wrap empty air when the aim is past the foe.
- sleeping_sheep_strike, sheep_bondage, sheep_cook, cotton_cloud: the living sheep / cloud entities are still shown next to the drawings.
- cotton_ball_toss: the fist flies its full 38 blocks even after an early hit; the cast would need to end at the hit.
- wool_wall: the drawing sits on the real wool blocks; if a block cannot be placed the fluff still shows there.
- Old server particle sprays and magic circles (castCircle, grimoire circles) are untouched.

## Sources
- Japanese Wikipedia, ブラッククローバーの登場人物 (Charmy's entry): cooking sheep, the giant punching sheep, wrapping in cotton, the wolf that devours magic.
- `.github/wiki/food_magic.txt` (repo copy): Food Magic, Glutton's Banquet.
- Search summaries (comicbook.com, epicdope.com): the wool tears open to show a yellow-eyed wolf.
- The other 11 pages are the mod's own spells (`docs/magic/pages15_batch7.md`), and `fluffy_sheep_cushion` follows the mod's description.
- Not fetched: blackclover.fandom.com Cotton_Magic (HTTP 402).

## Not happy with
- From right behind the caster at 10 blocks, the player model hides most of the hits (bite, volley, parade and toss bursts are small there).
- wool_volley's hit is small (five a cast, so kept light).
- cotton_ball_toss reads as a fat fluffy fist from the side; from behind it is mostly a wool block with a thumb.
- wool_wall could not be seen with its real blocks in the film, only the fluff round them.
- cotton_spring's coil is kept low so the leaper can see; it was not seen with a moving player.
- Nothing was seen in the game: movement, sound and several casts at once are unchecked.
