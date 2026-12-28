# Game Magic wiring

Table of effects: rows.txt. Class: GameSpells (15 pages; ultimate_game is drawn by the ultimate system, not here).

## Pictures used
- Paint figures (models.py, built in Blender by build.sh): game_pieces, game_fish, game_chest, game_potion, game_gavel, game_stamp, game_button, game_minis, game_hourglass.
  Copy assets/anime_multiverse/paint_figures/* and merge the kit sheet tex/magic_kit_draft.png as for the other magics (build.sh makes it).
- Kit textures only otherwise (MOON, SOFT, FLAME). Pixel digits and signs are drawn from bit rows in the class.

## Left alone on purpose
- DICE_D20 roll of monster_toy, initiative and dm_verdict: it shows the real rolled number.
- castCircle everywhere, except boss_arena where MAGIC_CIRCLE=hide also hides it (same shape as the field's circle).

## One effect, two drawings
temple_shuffle, initiative, dm_verdict, trap_squares: the zone method picks by radius (above 3.5 = round the caster, else on the foe or the square). Keep the numbers in rows.txt.

## Needs code
- monster_toy: the entity that rises (PaintedConstruct giant / beast / knight) is not the toy fish; give it the toy look if it should stay after tick 20 (game_fish can serve).
- skip_turn: the cage stands where the foe was at the cast; to follow a foe it needs the target id.
- initiative / dm_verdict: the marks on beaten foes stay where sent; no following.
- game_board: show each piece's saving throw result (blessed / cursed) on the entity; the server sends nothing at the throw.
- trap_squares: the armed squares are invisible after the set-up; if the owner of the board should see them, send an owner-only effect.
- combo_chain: the five hits are drawn on a timer, not on real hits.

## Server code faults seen
- bug (server): random_encounter's board is sent through Pages15Kit fx(), which clamps GAME_BOARD power to 4, while it hurts within 6 blocks (rows.txt makes the drawing 6 again).
- bug (client, FlowDraw): a burst that follows the caster is lifted twice (feet + 2).
- GameBook comment places Gifso in the Spade Kingdom; he is the high priest of the Seabed Temple (comment only).

## Sources
- blackclover.fandom.com/wiki/Gifso and /wiki/Temple_Shuffle (page blocked, search summaries only)
- dotgg.gg Black Clover M Gifso guide, anibase.net character page, gamerch.com/bclover-mobile/780741 (search summaries)
- docs/magic/pages15_batch6.md (nine pages are the mod's own, no canon), GameBook.java, pages15/Batch6.java

## Not happy with
- game_board: at radius 16 the rim pieces are small from the middle of the board.
- fog_of_war: the fog is see-through cubes and reads more like blocks than smoke.
- warp_tile: the gates hide behind the caster's body late in the leap; the two tiles carry it.
- initiative (foe): the red ban cards are crowded seen from very close.
- health_potion: small seen from far; no liquid stream, only drops.
- Nothing seen in the game; movement judged from five stills per drawing.
