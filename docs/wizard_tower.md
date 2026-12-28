# The great Grimoire Tower (7.26.0)

One giant tower stands in the Overworld of every new world, 420 to 1,250 blocks from the middle. It is 113 x 153 blocks on the ground with its road and 139 high. The small towers and the wizard's library stay.

Pictures: [gate](previews/wizard_tower/gate.jpg), [windows](previews/wizard_tower/window.jpg), [hall](previews/wizard_tower/hall.jpg), [looking up](previews/wizard_tower/look_up.jpg), [the stairway](previews/wizard_tower/stairs.jpg), [the hidden chest](previews/wizard_tower/secret.jpg), [the mages](previews/wizard_tower/mages.jpg). They are drawn from the real block plan and the real models, not taken in a game.

## For players

1. Your **Grimoire Summons** (right-click) or `/multiverse path tower` tells you the direction and about how far it is, never the exact place.
2. Walk in through the gate. **The Tower Wizard calls you from the end of the hall**, with a bubble over his head.
3. Walk up the short stairway to him. The ceremony begins without a click: the three roads (`tower_choice.md`) open. Your grimoire comes flying down from a high shelf.
4. **Nobody has to climb.** Everything you need is on the bottom floor. The stairs go up past eight galleries of books to a star room. If you fall inside the tower, you take no damage.
5. **Something is hidden at the very top.** One chest, one item, one per world: whoever finds it first has it.

Mages (Mage A, Mage B, ...) come up the road, read at the tables and shelves and leave again. Candles hang in the air, and books fly or turn their own pages.

Sneak and right-click any Tower Wizard: he takes you to his library, as the letter did before.

## The rules in the tower

- Nobody can break it, build in it or burn it: not by hand, by explosion, piston, fire, water, spell or enderman. The net is in the world's block writers (`mixin/LevelGuardMixin`, `LevelChunkGuardMixin`), the same place that guards the dungeons.
- No monsters appear in it, and players cannot hurt each other in it.
- If the wizard is gone, a new one comes within 5 seconds of a player being near.
- The hidden chest is a plain chest with one real item and **no loot table**. Lootr turns chests with a loot table into one per player, so it has nothing to change here. (Not tried with Lootr in a game.)

## Old worlds

Land that was already explored has no great tower. The letter then leads to the nearest small tower, and without one it carries you to the library, so nobody gets stuck. If the tower's place was not explored yet, it appears there; where only a part of the place was explored, the tower is cut off at that edge. An admin can put one anywhere: `/multiverse tower place`.

## Settings

Server, `anime_multiverse/multiverse-server.toml`, section `tower`:

| Setting | Default | What it does |
|---|---|---|
| `mode` | `TOWER` | `TOWER`: the letter tells the way. `LIBRARY`: exactly as before 7.26.0, and new worlds get no great tower. `BOTH`: right-click tells the way, sneak and right-click carries you to the library |
| `unbreakable` | true | false: an ordinary building |
| `mages` | 5 | 0 to 8 |
| `brightInside` | true | invisible lights in the hall, on the galleries and in the star room, also in a tower that stands already; false takes them out again |
| `flyAsLight` | false | true: the grimoire that chose you comes as a book of light, false: your own book floats down |
| `secretItem` | `anime_multiverse:forbidden_library_key` | read when the tower is made |

Your own screen, `anime_multiverse/tower-client.toml`: `books` (28, 0 to 40), `lightBooks` (true: every other one is a book of light, cheaper to draw) and `candles` (true).

## Admin

| Command | What it does |
|---|---|
| `/multiverse tower where` | the exact place |
| `/multiverse tower jump` | puts you on its road |
| `/multiverse tower place`, then `place confirm` | builds one around you, one chunk every 2 ticks. **What stands there is gone** |
| `/multiverse tower forget` | the tower near you is only blocks from now on (nothing is removed) |
| `/multiverse tower edit on`, `off` | lets everyone change it until `off` or a restart |
| `/multiverse tower secret` | fills the hidden chest again |
| `/multiverse tower light on`, `off` | bright inside, or only the candles; within a few seconds while somebody is in the tower |
| `/multiverse tower call <player>` | the wizard calls this player again |

Events for quests: `tower.letter`, `tower.found`, `tower.secret`. Advancements: `start/tower_letter`, `start/tower_found`, `start/tower_secret` (hidden).

## How it is built

- `docs/owner/wizard_tower_pack/blueprints/make_buildings.py` is the plan. `python make_buildings.py game <file>` writes `data/anime_multiverse/wizard_tower/tower.bin` (75 KB); `wizard/tower/TowerPlan` reads it. Change the script, never the file.
- `TowerStructure` is an ordinary structure on one ring (`worldgen/structure_set/great_tower.json`), so `/locate structure anime_multiverse:great_tower` works too. The Gateway stands on an inner ring; in the simulation of random worlds the two touched in 1 of about 12,000.
- It is built after villages and other structures of the land, so a village on the same spot makes room for it. Small towers and library ruins are not placed where it stands.
- `TowerPlanTest` walks the plan: from the road to the wizard, to every place where a mage reads, and up all stairs to the hidden chest.
- **The people** (7.41.0, approved by the owner): Mage A to H and the Tower Wizard, painted by `docs/previews/avatar_looks/bodies/make_tower_npcs.py` (`game` writes the files). Table `wizard/tower/TowerFolk`: look ids and the magic of each grimoire. `client/wizard/TowerBooks` gives each one a real `GrimoireItem`, drawn by the players' own `GrimoireFloatClient`. `/multiverse tower mages [reading]` shows all eight. Client option `bossLooks.guideNpcLooks = false`: the earlier looks, without these books.

## Cost, worst case

- **Making it:** 58 chunks, each writes only its own part, about 4,900 blocks. Once per world. The search for its place runs once per server start, when somebody first asks.
- **Server, per block change anywhere:** one check of a list with one entry (far away: two subtractions). No lookups in the world.
- **Server, per player:** every 10 ticks the same check. In the tower also: every 5 seconds one look for the wizard and one for the mages.
- **Entities:** 5 mages at most (setting up to 8) per tower, only while a player is within 160 blocks; never saved, gone after 5 minutes or when nobody is near. They look for a way at most once per second each.
- **Network:** one packet of 9 bytes when you come near and one when you leave. Books and candles are never sent.
- **Client:** only in the tower or in front of its gate. At most 80 candles with 11 faces and 28 books with 42 faces: under 2,100 faces a frame, less for everything behind you. Frames were not measured in a game.
- **Grimoires of the people:** closed at most 420 faces, open 760, 94 from 24 blocks, none from 64; at most 8 mages and the wizard. No packets.
- **Probes:** `s.wizard.tower`, `c.wizard.tower`. **Tests:** `TowerPlanTest`, `PathGuideTest`, self-tests `tower.find`, `tower.guard` and `tower.mages`, `GuideLooksTest`.

## Not in this slice

The Mystic and their tasks, the exam, and the new characters (Tower Keeper, Moss, Pell).
