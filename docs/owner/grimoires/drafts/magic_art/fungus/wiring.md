# Fungus Magic drawings, wiring

Class: `HqFungus.java` (package vfx.client.flow, all 16 pages of book_fungus, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier 15-page `FungusSpells.java` hand-over.

Figures (made in Blender from `models.py`, the same mushroom figures as before): `assets/anime_multiverse/paint_figures/`.
Picture: `tex/magic_kit_draft.png` (figure atlas plus spore clouds, a mycelium strip and a spore).

Needs code (nothing done, looks only):
- heavy_mr_mushroom: the pin drawing is sent once at the target's feet; it should follow the target.
- puffball_barrage: one drawing shows all five puffballs on the first bolt.
- mycelium_roots: the zone power is a constant; send `10*s` and use `front` without the factor.
- talking_mr_mushroom listens up to `22*k`; the drawing stops at radius 14. Marks over heard foes and Towering
  Mr. Mushroom's fists turning to a real foe need the targets sent.

Sources: `.github/wiki/fungus_magic.txt`, docs/magic/pages15_batch7.md; search summaries of English Black Clover wiki
pages for Towering, Running and Talking Mr. Mushroom. Cap Bounce, Puffball Barrage, Deathcap Garden and the Ultimate
are the mod's own designs.

Not happy with: Mushroom Wall fills the lower half of the caster's view (the real blocks stand there too); Spore Strike's
hit is small at range. Stills only: movement, sound, feel and multiplayer were not checked.
