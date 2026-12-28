# World Tree Magic: wiring

Class `WorldTreeSpells`, art name `world_tree`, book `book_world_tree`, 21 pages. Rows are in `rows.txt`. Seen only in the film pictures, not in a game.

## Figures and pictures
- `assets/anime_multiverse/paint_figures/world_tree_*.txt` (11, source `models.py`, Blender).
- `tex/magic_kit_draft.png` -> its own name (`magic_kit_world_tree`), appended to `MagicMesh.NAMES`; point `KIT` at it (`NAMES.length - 1` is for the film only).

## Needs code
- magic_tree_descent: the real tree is there from tick 0, the drawn one lands about tick 28; grow it late.
- budding_of_yggdrasil: the shot snatch and the big ring are both `TREE_ROOTS`, told apart by size < 2; a snatch near the ground is drawn on the ground, not on the shot.
- mistilteinn_seed / sapling_lance: the flight goes on after an early hit.
- william_magic_warding_ash: nothing is sent where a shot is swallowed; canopy does not follow the caster.
- canopy_shelter / spirit_light_tree: stand where cast, do not follow; canopy lasts 30 ticks against a 160 tick buff.
- william_mistilteinn_blade and mistilteinn_seed pick the drawing by tick counts (17, 13): keep them.

## Sources
ja wiki summaries (renote 14074) and English fandom search summaries for the names; looks are the mod's own design. Blade and barrage: names only.

## Not happy with
- Living Root Wall is now mangrove brown, still busy; from the side it is a stack of blocks.
- Root Spring's coil hides the caster's legs for the first moments.
- Seed, sapling hit and thorn hit stay modest from 10 blocks away.
