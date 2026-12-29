# Dice Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqDice. Figures dice_d6 (four colours), dice_d20 (three), dice_chip (three), dice_cup, dice_pin, dice_seven, dice_clover, dice_table, dice_arrow (the draft's Blender models, texels at 0.9, the two unused rune dice left out), one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use (the draft's rows, plus the Ultimate).

| page | rows.txt | what the server could do better |
|---|---|---|
| elemental_dice, fate_die, gamblers_fallacy, snake_eyes, pip_toss, critical_roll, rain_of_dice | a cast and a burst | the faces shown are fixed, not the rolled ones |
| dice_cup_shake, bowling_roll, snare_roll | a cast | bowling's die runs a fixed length |
| double_or_nothing, reroll | a burst | |
| loaded_dice, lucky_seven, craps_table | one zone | Loaded Dice lasts 30 s, drawn once |
| ultimate_dice | one zone, 220 ticks | still from 100; the die falls to 1 at 130 |

No page is left out.

## Cost at most
Under 1100 faces for every drawing (checked). No memory taken while drawing, no new entities.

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
- From right behind the caster the small hits and self effects (reroll, snare) are partly hidden by the body.
- First person: loaded_dice and craps_table show little; the table's rim is the main sign.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). Repo tests not run.
