# Magma Magic (MagmaSpells, 15 pages; rows in rows.txt; ultimate_magma not drawn)

## Figures and pictures
- Made in Blender (bpy, `models.py` with tools/blender/spell_lib.py, pixel textures painted by the same script): magma_rubble (block, obsidian, basalt, lava, slag, flat slab; one per joint), magma_bomb, magma_lance, magma_fist, magma_cone, magma_shard.
- Copy `assets/anime_multiverse/paint_figures/magma_*.txt`. Sheet `tex/magic_kit_draft.png` is this folder's own kit sheet (KIT = NAMES.length - 1): merge or give it its own slot next to the other magics' sheets.
- No own glow picture.

## Needs code
- volcanic_bomb: end the flying drawing where the bolt hits (today it flies on to 30 blocks). Its lob rises up to 2 blocks above the straight hitbox.
- magma_bullet, lava_lance: the Tensura projectile still draws itself, and there is no hit effect of ours; a hit hook would let us add one, and the drawn shot cannot know it was stopped.
- molten_fist: `+burst@3.5` plays on a miss too; a hit hook would be better.
- magma_pool: MAGIC_CIRCLE=hide also hides the cast circle of this page; keep it if the ring should stay.

## Sources
- .github/wiki (no magma page); web search in English and Japanese for Black Clover Magma Magic users and spells: none found.
- docs/magic/pages15_batch1.md and docs/magic/basic_grimoires.md mark these pages as the mod's own.
- Effects, sizes and timing: ElementBooks.java, ElementBook.java, pages15/Batch1.java, ElementFlow.java.

## Not happy with
- slag_shower in flight is small and dull from behind (one of five clots; judge the fan in game). magma_bullet from behind is mostly spatter; lava_lance's wings thin out in the last ticks.
- magma_geyser's column and the lava ropes look smoother than the blocky pieces; pyroclastic_surge can read as rolling rock, not ash.
- supervolcano fills much of the lower view and the sides for its caster.
- Not seen in game: motion, sound, first person, uneven ground.
