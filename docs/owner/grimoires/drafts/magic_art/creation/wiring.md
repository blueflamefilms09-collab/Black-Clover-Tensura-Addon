# Creation Magic: wiring

Code: CreationSpells.java (16 pages; own `Made` loader, because a made thing is cut at the height it has been filled to and draws its own edges as a plan). Rows: rows.txt.
Figures: assets/anime_multiverse/paint_figures/creation_*.txt, built by models.py (bash build.sh), modelled in Blender through spell_lib.
Sheet: tex/magic_kit_draft.png (first 248 of 512 rows); has to be merged with the other folders' sheets, the figure UVs point into it.
Test: test/RowsCheck.java, 16 rows, 0 bad (largest: cage 2147 faces at size 6; 1865 at its own size).

## Needs code
- created_crystal_armor: the buff lasts 200 ticks, the drawing 50; a worn layer is needed for the plates to stay on the body and follow it.
- created_blade: the Tensura aura slash entity is still drawn beside the crescent; hide its renderer for this page.
- wind_hawk, created_arrows: only the first bolt's effect is drawn, so all hawks / arrows go to its target; a bolt number (and each bolt's target) would let each go its own way.
- painted_menagerie: the leaping wolves are drawn at 0 / 120 / 240 degrees at radius 1.5 (where the server spawns them, if the zone is not turned); the real wolves are not painted.
- created_chains: the drawing stays where it was sent if the bound foe moves or dies.
- created_wall: the real quartz blocks stay 160 ticks, the drawing 44; unmaking cubes when the blocks go would need an effect from the block removal.
- created_cage: MAGIC_CIRCLE=hide may hide the cast circle too.

## Sources
- English Black Clover wiki, search summaries only (File:Climbing_Coelacanth page: general Creation Magic text, crystal armour, hawk of wind streams). No page text for the coelacanth spell; a Japanese search found nothing on it.
- docs/magic/pages15_batch2.md, page descriptions and the book code. The other 13 pages are the mod's own, looks are original.

## Not happy with
- Straight behind, at 10 blocks and more, hawks, arrows and chains get small or go behind the caster once they are away.
- The hawk is pale and reads as stacked blocks from the side.
- The colossus stands close round the caster: the middle of the view is free, the sides are full for two seconds.
- Not seen in the game: movement, first person, blocks under the wall, following effects.
