# Painting Magic, Rill's own pages: wiring
Class `PainterOwnSpells` (art name `painting`, book `book_painting`), rows in rows.txt (11 pages).

## Figures and pictures
Blender through `spell_lib` (models.py): assets/anime_multiverse/paint_figures/painter_*.txt, one kit sheet tex/magic_kit_draft.png (a new entry in `MagicMesh.NAMES`; the class reads it as `NAMES.length - 1`, set `KIT` to the real index when merging). Nothing made in Blockbench.

## Needs code (the rows work without it)
- painted_menagerie: the added zone is sent in the book colour; the current paint colour is not passed on.
- etincelle_rouge: the trail runs its full 38 blocks even if the bolt hit sooner, as today.
- ink_darts: the hit is drawn from MAGIC_CIRCLE_EXPLOSION; a dart that hits nothing before it ends draws none.

## Sources
Looks are original to the mod (the old table marked every page "original").

## Not happy with
- Straight casts (ink darts, etincelle rouge) are small or hidden from right behind once far away.
- wet_paint is flat from far behind; only its strings stand up.
- Not seen in a game: first person, motion, casts when looking up or down, several players.
