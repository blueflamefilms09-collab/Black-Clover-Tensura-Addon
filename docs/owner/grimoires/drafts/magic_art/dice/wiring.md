# Dice Magic: DiceSpells

Art name `dice`, book `book_dice`, 15 pages, rows in `rows.txt` (checked with `test/RowsCheck.java`: 15 rows, 0 bad).
`ultimate_dice` is left to the other system.

## Figures and pictures
- 18 own Blender figures (`models.py`), in `assets/anime_multiverse/paint_figures/dice_*.txt`: d6, d6r, d6g, d6s (slit snake eyes as pips),
  d20, d20g, d20r, rune, runec, chipr, chipg, chipk, cup, pin, seven, clover, table, arrow.
- One sheet: `tex/magic_kit_draft.png` (kit index `NAMES.length - 1`).
- `models.py` also writes `d20.txt`: the turns that lay each d20 face on top (copied into `DiceSpells.D20`).
- Rolls read from the effect: Elemental Dice shows the higher d6 face (from the element colour); a d20 shows 20 (gold) or 1 (red),
  otherwise runes, so a wrong number is never shown.

## Needs code
- Give MagicArt the VfxPayload seed: the d20 model has all 20 faces and the d6 all 6, but only the colour arrives now.
- critical_roll and double_or_nothing do not send their dice in the effect at all.
- snake_eyes: the trail flies its full 38 blocks after an early hit.
- craps_table also sends a MAGIC_CIRCLE at the aimed point; left alone, a row for it would hide the cast circle too.

## Server (bug, minor)
- DiceBook.gamblersFallacy: after a natural 1 ("ends the streak") the later two d20s are still rolled, shown and can fumble again
  (`if (bonus[0] < 0) return;` comes after `showD20` and the fumble test). No damage is dealt by them.

## Sources
- `.github/wiki/dice_magic.txt` (repo copy of the English wiki; it names only Gambler's Fallacy), `docs/magic/pages15_batch6*.md`,
  `book/DiceBook.java`, `book/pages15/Batch6.java`, the approved `DiceFlow.java`.
- One English and one Japanese web search found no page on the spell itself. Nothing fetched from blackclover.fandom.com.
- The other 14 pages are the mod's own spells, drawn from what their code does.

## Not happy with
- From right behind the caster at 10 blocks the player model still hides much of the small hits (pip_toss, rain_of_dice) and
  the landing of casts; side views are fine.
- craps_table is flat by nature; the two thrown dice carry it from behind.
- bowling_roll's die goes behind the caster's body for part of the run; the pins are small.
- pip_toss hit: a standing die face; its three pips are small from 14 blocks.
- double_or_nothing's two thrown dice are large in the caster's side view.
- The element eruption of elemental_dice is timed inside the cast (16 to 34), not by the server's blast.
- Nothing was seen in the game: movement, sound, first person, several casts at once and real frame cost are unchecked.
