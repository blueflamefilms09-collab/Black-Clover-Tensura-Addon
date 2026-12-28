# Sand Magic wiring (class SandSpells; page rows are in rows.txt)

## Figures and pictures
* Paint figures (assets/anime_multiverse/paint_figures, built in Blender by models.py): sand_cube, sand_block, sand_sigil, sand_slab, sand_spear, sand_double, sand_cap, sand_coffin, sand_ground (not drawn itself: its face is the ground texture).
* Sheets (tex/): magic_kit_draft.png (the figures' block textures, models.py), magic_own_draft.png (square sand grains for the streams, grain.py).

## Needs code
* sand_spear: the Tensura mud projectile sends no hit effect; play this spell's burst where it lands, and hide the brown mud model (the cast already draws the spear).
* All pages share SAND_FX1/2/3; the client needs the page (a tag in the seed or payload) to choose which drawing to use.
* quicksand_tomb: the tomb stays where the target was when bound; follow the target if it can move.
* sand_wall: the real sandstone blocks snap to the grid, the drawing stands on the exact base point; send the snapped middle and the facing so they cover each other.
* sand_cyclone: the server sends no effect when there is no foe to pull, so the cast shows nothing.

## Sources
* English wiki Sand Magic page was not readable (HTTP 402); search summaries only: Sand Magic derives from Earth Magic, the known user is Alecdora Sandler (Golden Dawn, makes objects and creatures of sand). No spell list found, and no Diamond Kingdom sand mage was confirmed. Japanese search gave no spell names. No sand page in .github/wiki.
* docs/magic/pages15_batch4.md (marks the ten later pages as original), ElementBooks.java and pages15/Batch4.java for what each page does; SandFlow.java for the material.
* So every design here is original, not canon.

## Not happy with
* From behind, at range, sand_spear and sand_bullets get small once they have flown: the braid and rings help, but the hit is far away.
* scouring_sand blades read as two wings from behind and flatter from the side.
* dune_step is seen mostly by others: the caster has already landed at its far end.
* The mirage double walks out of the sheet's side view; from behind and close it reads well.
* Nothing was seen in the game: no movement, sound or multiplayer check.
