# Legion Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqLegion. Figures legion_* (the draft's Blender models: soldiers, rider, lance, banner, rook blocks, colossus, shield, chess knight; texels at 0.62; the king and square props are not all used), one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is the draft's, unchanged.

| page | rows.txt | what the server could do better |
|---|---|---|
| legion_strike, pawn_march, knight_gambit | a cast and a burst | |
| muster_soldiers, commanders_banner, rook_barricade | one front drawing | |
| blink_castling | a cast and a zone | |
| soldier_snare, gehenna_game, checkmate_field | one zone | see Needs code |
| endless_domination | a cast and a zone | |
| end_empress | a cast and a front drawing | |
| bishops_reach, queens_charge | a cast | |

No page is left out.

## Cost at most
Under 2000 faces for every drawing (checked). No memory taken while drawing, no new entities.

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
- First person: the area pages drawn round the caster in the film tool (snare, checkmate, End Empress) put figures close to the eye; in the game they stand on the foe or ahead.
- From straight behind, the lance and the middle pawn sit mostly behind the caster.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front). The first-person fixes of the last round were not looked at again. Repo tests not run.
