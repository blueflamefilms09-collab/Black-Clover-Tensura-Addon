# Mega-Dungeon declutter (5.14.0)

Owner request: declutter the dungeon dimension and make it less detailed, because it takes a lot of storage on the server; fewer doors, light sources and unused block entities, and no empty chests or barrels.

## What the audit found (706 room templates, `data/anime_multiverse/structure`)
Block entities are saved in the region files and every extra block kind widens a chunk section's palette, so these were the cost drivers: 5,755 block entities in the templates (5,110 chiseled bookshelves, 284 chests with a loot table, 182 blast furnaces, 43 lecterns, 42 smokers, 40 furnaces, signs, 6 dispensers; 1,979 barrels and 77 chests had no contents at all), about 115,000 chains, 25,000 sea lanterns, 14,000 lanterns, 3,500 trapdoors, 8,000 cobwebs, 9,000 carpets and 7,800 banners and skulls, plus cracked stone variants.

## What was built
A placement-time `StructureProcessor`, `anime_multiverse:declutter`, first in `worldgen/processor_list/mega_interior.json` (every Mega-Dungeon room uses that list). Pure decisions in `DeclutterRules`; shares and switches in the server config `anime_multiverse/labyrinth-mega-declutter-server.toml`. The template files are not edited, so the old look is one switch away (`enabled=false`) and worlds do not break.

| Block | Rule |
| --- | --- |
| chest, barrel, trapped chest, shulker box | not placed when empty (no items, no loot table) and no rest marker names it; a container with a loot table stays |
| chiseled bookshelf | plain bookshelf |
| furnace, blast furnace, smoker, dispenser, dropper | plain wall block, unless a hearth marker names it |
| lectern, decorated pot, flower pots | not placed |
| doors (vanilla) | 34% kept, both halves together; the mod's Gatekeeper doors never touched |
| trapdoors | 25% kept |
| lanterns, torches, candles, campfires, light blocks | 40% kept by column; sea lantern, shroomlight, froglight, glowstone become wall when removed |
| hanging chains | 50% kept by column, never less than the lights' share, so a kept lantern keeps its chain; horizontal chains untouched |
| cobwebs, banners, skulls | 30% kept; vines and lichen by column; carpets in 4x4 patches |
| cracked deepslate / stone bricks and tiles | plain block |

## Measured on the real templates (`DeclutterTemplatesTest`, rules applied to every block of the 706 files, no marker)
Block entities 5,755 -> 332; empty containers 2,056 -> 0; loot-table containers 284 -> 284; sea lanterns 25,251 -> 10,502; lanterns 14,246 -> 6,040; soul lanterns 3,361 -> 1,391; shroomlights 5,907 -> 2,291; iron doors 120 -> 40; iron trapdoors 3,096 -> 885; chains 115,648 -> 63,356; cobwebs 8,305 -> 2,438. The saved size of a floor was NOT measured in a game; the block-entity and palette reductions are what shrink it.

## Not included (honest limits)
* Floors already generated keep their saved blocks. To reclaim their space the floors have to be regenerated (not done here: it would delete player builds and progress).
* The rift pockets, the hub plaza, the puzzle and mechanic props (placed by code) and the Mega-Dungeon's world-gen biome are untouched.
* Not seen in a game: darkness of rooms with 40% of the lights, and rooms where a removed door leaves an open archway, are judged from the numbers only. Raise `lightShare` / `doorShare` if a room feels too dark or open.

## Cost (rule 11)
One identity-set lookup per template block while a room is built (the rule switch runs only for the few block kinds it knows); no tick work, no packets, nothing stored. It never adds a block or a block entity.
