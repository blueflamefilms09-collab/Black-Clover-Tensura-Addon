# Game Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqGame. Figures game_pieces, game_fish, game_chest, game_potion, game_gavel, game_stamp, game_button, game_minis, game_hourglass (the draft's Blender models), one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use (the draft's rows, plus the Ultimate). The d20 and the board squares are drawn in code.

| page | rows.txt | what the server could do better |
|---|---|---|
| game_board, monster_toy, trap_squares, health_potion, fog_of_war, loot_drop, boss_arena, random_encounter | one zone | see Needs code |
| temple_shuffle, initiative, dm_verdict | two zones, told apart by radius (under 4: the foe's mark) | marks do not follow the foe |
| warp_tile, skip_turn, combo_chain | a cast | hits are on a timer |
| button_mash | a cast and a burst | |
| ultimate_game | one zone, 220 ticks | still from 100, the pulses from 130 are drawn only |

No page is left out.

## Cost at most
Under 1500 faces for every drawing (checked). No memory taken while drawing, no new entities.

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
- game_board: at radius 16 the rim is far from the pieces; small seen from the middle.
- fog_of_war: the fog is flat soft cubes; movement unseen.
- First person: several zones show only their near squares and rim at the bottom of the view.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). Repo tests not run.
