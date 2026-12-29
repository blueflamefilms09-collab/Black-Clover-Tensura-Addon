# Snow Magic drawings, wiring

Class: `HqSnow.java` (package vfx.client.flow, all 16 pages of book_snow, the Ultimate included). Rows: `rows.txt`.
It replaces the earlier 15-page `SnowSpells.java` hand-over.

Figures (made in Blender from `models.py`): `assets/anime_multiverse/paint_figures/`. Picture: `tex/magic_kit_draft.png`
(figure atlas plus snow, ice, snow-patch and flake swatches).

Needs code (nothing done, looks only):
- SnowBook.castCircle is itself a SNOW_FX2 (following, 22 t): filter it before rows.txt, or the SNOW_FX2 rows (Blizzard,
  Whiteout, Garden, Barrier) also draw on every cast circle.
- Golem and crystal props (SnowProps) send their own SNOW_FX3 / SNOW_FX2; SnowPropPainter still draws golem and crystal.
- frost_crystal: the added drawing stands 20 blocks ahead even if the aim was nearer, and lasts a fixed 200 t.
- snow_binding stays where the foe stood.

Sources: docs/magic/pages15_batch2.md, docs/attributes/snow_rebuild.md, book/SnowBook.java; the card: Black Clover wiki
(Fragil Tormenta) and a soapcentral article on Neige, by search summaries. Powder Burst, Barrage, Frostbite Wind,
Avalanche and the Ultimate are original.

Not happy with: Snow Bullet and Barrage are still small from behind near the end of their range; the wind ribbons
(Blizzard, Barrier, Ultimate) look flat up close. Movement, sound, feel and multiplayer were not checked (stills only).
