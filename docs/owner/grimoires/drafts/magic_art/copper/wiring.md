# Copper Magic: wiring

Class `CopperSpells` (15 pages). Rows: `rows.txt` (tested sheet: `copper.sheet`).

## Figures and pictures
- Models (`models.py`, run `bash build.sh`): copper_bits, copper_clapper, copper_mace, copper_rod, copper_mast, copper_coil, copper_hammer, copper_jaw, copper_pylon -> `assets/anime_multiverse/paint_figures/`.
- Picture sheet `tex/magic_kit_draft.png` (read as NAMES[length-1]); give it this magic's own name in NAMES when merging.

## Needs code
- Galvanic Edge: the arc on each melee hit is sent from the damage event, outside a cast, so it keeps the old look unless that send is tagged `galvanic_edge` (then `COPPER_FX1=cast` draws it).
- Copper Wire Bind / Plating Restoration: drawn where the target stood when sent; they do not follow a moving body.
- Copper Bulwark: the lash drawing starts at the wall point the server sends; nothing else needed. The real blocks are not duplicated by the drawing.
- ultimate_copper: not drawn (other system).

## Sources
- `.github/wiki/copper_magic.txt` (repo copy of the English wiki).
- Red Shine Mace: web search summaries of https://blackclover.fandom.com/wiki/Red_Shine_Mace and /Ben_Benfunk (direct fetch refused, HTTP 402); Japanese search gave nothing. Not seen: the anime frames themselves.
- All other spells are the mod's own (docs/magic/basic_grimoires.md, pages15_batch4.md, book code).

## Not happy with
- Bulwark lash and field link are thin seen end-on (they are short pulses between other bodies).
- Copper Plating, Wire Bind and the Copper Strike hit are small seen straight from behind, because they sit on one body.
- Galvanic Edge's arch goes very bright from the side.
- Only filmed in the drawing harness, not in the game: first person, movement feel and daylight glow are not checked.
