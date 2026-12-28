# Snow Magic (SnowSpells)

Figures (boxes placed by script, unwrapped and baked in Blender as a Python module via tools/blender/spell_lib.py, models.py; snow faces are shaded by side, not by the bake): snow_ball, snow_block, snow_pine, snow_friend, snow_house.
Copy out/*.txt (also in assets/anime_multiverse/paint_figures/) into the mod's paint_figures. Picture: tex/magic_kit_draft.png, snow figures use it (give it its own sheet name, other magics have a file of the same name). Rows: rows.txt.

## Needs code
- SnowBook.castCircle is itself a SNOW_FX2 (following, 22 t): filter it before rows.txt, or the SNOW_FX2 rows (Blizzard, Whiteout, Garden, Barrier) draw on every cast circle.
- Golem and crystal props (SnowProps) send their own SNOW_FX3 / SNOW_FX2 (spawn, golem slam, crystal pulse every 80 t, end): hide them or let them take a drawing; they lie on top of the new ones. SnowPropPainter still draws golem and crystal.
- snow_binding stays where the foe stood: should follow the target.
- Snow Bullet and barrage: the trail is sent at full range and is not cut when the shot hits.
- frost_crystal and the golem live longer with EP; the added drawing is a fixed 200 t.

## Sources
No snow page in .github/wiki; fandom fetch refused (HTTP 402). Search summaries of the English Black Clover Wiki (Snow Magic, Neige, Fragil Tormenta, chapters 40-42); docs/magic/pages15_batch2.md; docs/attributes/snow_rebuild.md; SnowFlow.java. Powder Burst, Barrage, Frostbite Wind, Avalanche: original.

## Not happy with
- Bullet at long range is still small from behind (it is 16+ blocks off); the muzzle star, the ring and the orbiting balls carry the look.
- Frost Crystal is still thin from behind compared with its side view; Snow Barrier's sweeping bands and flakes still stand in the sky (lower and thinner than before).
- Frostbite Wind's ice blades are lost in its powder from behind.
