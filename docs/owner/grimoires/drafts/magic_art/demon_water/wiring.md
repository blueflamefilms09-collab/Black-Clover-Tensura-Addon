# Demon Water: DemonWaterSpells (15 pages, rows in rows.txt; ultimate not drawn)

## Figures and pictures
Models (models.py, Blender): demon_water_hydran, _seg, _serpent, _claw, _spear, _fin, _jelly, _plate.
Texture: tex/magic_kit_draft.png (holds only these models; bake together with the other magics' art when merging).

## Needs code
- Pages share DEMON_WATER_FX1/2/3 and MAGIC_CIRCLE_EXPLOSION, so each effect needs to carry its page.
- Keep DemonWaterLayer's old look behind a setting, and have it skip the effects drawn here.
- Hydra heads home on the server; the drawing runs straight from its start to its aimed end.
- Server, looks wrong: drowned_chains sends FX2 (a zone shape elsewhere) from the caster's eye to the target, so the old layer draws it at the eye.

## Sources
.github/wiki/demon_water_magic.txt, .github/wiki/spell_hydra_of_darkneros.txt, search summary of the English wiki page "Hydra of Darkneros" (the page itself refused the fetch).
Japanese pages: not fetched. The other 14 spells are the mod's own (docs/magic/pages15_batch2.md, DemonWaterBook.java, DemonWaterArts.java).

## Cost (quads per frame, worst seen)
Single effects 574 to 2121. abyssal_ward 1909 for 12 s per warded player. Hydra at five heads: about 1991 + 5 x 954 + 5 x 1110 = 12,300.

## Not happy with
- Far hits and shot ends (10 to 16 blocks) look small from behind.
- hydra_of_darkneros: necks are plain blocks and loom in a view from behind; a head flying exactly along the look line hides behind the body.
- depth_pressure: the falling rings pass close to a camera standing behind the caster.
- tide_rebirth: the flower fills the lower part of the view.
- Only still pictures were seen: no movement, no game, no second player.
