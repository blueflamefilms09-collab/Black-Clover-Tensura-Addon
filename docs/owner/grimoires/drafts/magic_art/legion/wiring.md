# Legion Magic drawing: LegionSpells

Figures (Blender, models.py with spell_lib; copy out/*.txt to assets/anime_multiverse/paint_figures/, out/magic_kit_draft.png to tex/):
legion_pawn, legion_rook, legion_bishop, legion_queen, legion_rider, legion_lance, legion_banner, legion_brick, legion_merlon, legion_colossus, legion_shield,
legion_sp/sr/sn/sb/sq/sk (small ranks for groups), legion_sqw/sqr/sqb (board squares as blocks). legion_knight and legion_king are built but not drawn.
The picture sheet is 472 of 512 rows. No own picture, no sigil.

Not drawn: legion_chessboard (toggle, has its own modelled board), ultimate_legion.

## Needs code
- The soldier props (MagicPropEntity LEGION_1) are smooth ivory chess shapes, not blocky: draw them with the legion_* figures, or these drawings and the props will look like two different armies.
- gehenna_game also spawns the LEGION_2 board prop (radius about 10.6, top about 0.45 high) over a 7-block radius: it covers the drawn board. Drop it for this page.
- gehenna_game, endless_domination: the server moves its soldiers in 10-tick jumps; the drawn pieces glide, so a prop and its drawing are not in the same place.
- rook_barricade: the drawn wall is straight across the look; the real stone_brick blocks snap to the grid (they differ at diagonal angles and are not covered there).
- end_empress: the extra front zone uses its own look ray; aimed past a creature or at the sky it can stand apart from the server's aim(p, 28).
- endless_domination: the drawn wheel is fixed at radius 4; a modifier that widens the spell does not widen it.
- checkmate_field: the drawn board is a square inside the round hit area of radius 5.

## Sources
- .github/wiki/legion_magic.txt (copy of the English wiki page): armour soldiers shaped like chess pieces, floating, swapping places, merging into a giant, piling into barricades.
- English wiki search summaries for Princia Funnybunny / Legion Magic, Gehenna Game, Endless Domination. The fandom pages themselves were not fetchable (402/403/timeout). Japanese searches added nothing.
- Looks of the lesser pages: the mod's own code (LegionArts, LegionBook, Batch6, ElementBook).

## Not happy with
- From straight behind, legion_strike's lance and pawn_march's middle pawn sit mostly behind the caster; the squares, streamers and the other four pawns carry them.
- muster_soldiers and soldier_snare are modest at 10 blocks.
- end_empress seen from the side is a tall narrow column.
- legion_strike's thrower breaks into specks as he leaves.
