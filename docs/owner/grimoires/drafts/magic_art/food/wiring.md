# Food Magic: FoodSpells

Art name `food`, book `book_food`, 16 pages, rows in `rows.txt` (checked with `test/RowsCheck.java`: 16 rows, 0 bad).
No ultimate or worn form in the list, so none was left out.

## Figures and pictures
- 29 own cube figures (`models.py`, `bash build.sh`), all in `assets/anime_multiverse/paint_figures/food_*.txt`:
  drum, fork, knife, pie, plate, rotten, fly, fishbone, platter, cloche, roast, bowl, bread, apple, cheese, cake, cupcake,
  candle, table, omurice, chili, jug, pancake, heart, plus, moon, jaws, wolf (8 joints), pup (the wolf's head, 2 joints).
- One sheet: `tex/magic_kit_draft.png` (kit index `NAMES.length - 1`). No separate see-through picture.
- Made by script with the repo's `tools/blender/spell_lib.py`, not modelled by hand in Blender or Blockbench.

## Needs code
- `FlowDraw` lifts a spell-art burst that FOLLOWS its caster twice (`worn ? a.y + 1` and then `AT.translate(0, art ? 1 : ..)`). full_stomach is
  therefore wired as a zone. If that is fixed, nothing here changes; any other following burst in other magics is affected today.
- glutton_s_banquet: the wolf stands where the zone is (4 blocks ahead) and does not turn with the eaten shots; spell trails are its own, the eaten
  shots only get a fork stab each.
- mana_munch: the flight runs its full 38 blocks even when the bolt hits early.
- syrup_flood: the field's own MAGIC_CIRCLE (80 ticks) keeps its old look under the pool; a row for it would redraw the cast circle too.
- banquet_table: the tables lie along the caster's look (`front`); no seats or eating, drawing only.
- silver_platter: the platter is drawn in front, but the server eats shots from every side.
- full_stomach: the drawing is the 2 seconds of the gulp; nothing stays for the 30 seconds of the buff.

## Sources
- `.github/wiki/food_magic.txt` and `.github/wiki/spell_glutton_s_banquet.txt` (repo copies of the English wiki: a giant wolf with fork and
  knife stabs and drags spells into its mouth). `docs/magic/pages15_batch2.md` (mana_munch, restoring_plate).
- Search summaries, English and Japanese (comicbook.com, sportskeeda): the giant pot, food that carries mana and heals, wolves that devour spells.
- Not fetched: blackclover.fandom.com (HTTP 402). The other pages are the mod's own spells, drawn from what their code does.

## Not happy with
- The sauce and cream splashes are smooth sheets with little texture; they are the least Minecraft-like parts.
- Casts seen from straight behind are small after the first ticks (the shot flies away along the eye line).
- The wolf is half hidden behind the caster's body in third person, and about 5 blocks tall it takes much of the view ahead for 3 seconds.
- Nothing was seen in a game; all pictures are from the film tool.
