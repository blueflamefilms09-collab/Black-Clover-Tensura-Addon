# 02 The Wizard Tower

> **Built in 7.26.0, with the owner's changes from the call of 2026-12-24. Where this page differs, `docs/wizard_tower.md` is right:** everything for the grimoire happens on the bottom floor and the wizard calls you when you walk in; real windows with glowstone behind them; floating candles and flying books; mages who walk in and out; one hidden chest at the very top; ring distance 13 instead of 12. **Dropped:** jump stones (falling inside does no damage instead), the light beam, template pieces (one own structure reads one 75 KB file).

**Version 3, after the owner's call: "ginormous".** Pictures: `06_UI_MOCKUPS/10_tower_outside.jpg`, `06_UI_MOCKUPS/11_tower_gate.jpg`, `06_UI_MOCKUPS/12_tower_inside.jpg`, `06_UI_MOCKUPS/13_star_room.jpg`, `06_UI_MOCKUPS/05_tower_cut_open.png`.

## How big are the others?
| Tower | Size | Where it comes from |
|---|---|---|
| Small tower in our mod today | about 11 wide, 20 to 25 high | `world/GrimoireTowerFeature` |
| Fan build "Black Clover Grimoire Tower" by BHRyuu | 100 x 184 on the ground, 99 high, 107,555 blocks. Inside is mostly not finished | mc-mod.net (schematics), page read |
| Block Clover (mod, NeoForge 1.21.1) | has a Grimoire Tower mission with a tracker, Drouot gives the book. **No size given** | modpackindex.com, page read |
| Black Clover Republic (mod) | tower within 500 blocks of the middle, a person inside. **No size given** | search summary only |
| The anime | a huge plain round tower of light brown brick, wider grey stone ring on top, two gate turrets with red roofs, wide steps | English Fandom picture "Hage Grimoire Tower", looked at only |
| **Our plan** | **111 x 152 on the ground with the road, 139 high, 281,230 blocks** | `blueprints/make_buildings.py` |

So ours is 40 blocks higher than the biggest one I found and has 2.6 times as many blocks. **I found no size for the towers inside other mods.** I did not download any mod to measure it, that needs the owner's OK.

## What it looks like
Shape from the anime, details invented for the mod.
- **The drum:** round, 62 blocks wide, warm brown brick, stone ribs, five rows of tall windows with light behind them.
- **The crown:** a wide grey stone ring that sticks out, a copper edge, a dome with a lamp that you see from far away.
- **The yard:** a round wall with six turrets, two gate turrets, red cone roofs. A road with lamps leads to the gate.
- **The gate:** 13 wide, 18 high, no door that closes. A big clover over it.

## Inside
| Height | Room | People | What you do |
|---|---|---|---|
| 6 | **Great hall**, 49 wide. The middle is open all the way up to the star room, 41 wide. Golden rings in the floor | Tower Wizard in the middle, Tower Keeper at the gate, Moss and Pell at their pots | say hello, hand in pages, **choose your road, the book flies down to you**, ask for the exam |
| 16 to 86 | **Eight galleries of books**, one every 10 blocks, stairs all the way round | none | climb if you like. The hints for the riddles stand here |
| 94 to 133 | **Star room**: night blue walls, stars, a big star globe | the Mystic | weekly tasks |
| 139 | dome lamp | none | closed |

**Nobody has to climb 90 blocks.** Three jump stones (hall, middle gallery, star room) take you up and down. They work from the first visit. No key, no price.

## Where does it stand? My pick: one structure in the Overworld
| Idea | Good | Bad |
|---|---|---|
| **A. One Overworld structure (my pick)** | players really look for it like in the anime; no new dimension; one place on disk; friends meet there | old worlds need the fallback in 01 |
| B. A pocket dimension | same everywhere | that is today's library, and it is the part that felt odd |
| C. A wing in the Hub | easy to find | no journey, and you need the dungeon first |
| D. Only upgrade the small towers | they exist | about one per 240 chunks, so many giants = much more disk |

## How it is placed
Rings around the middle like the Gateway (`worldgen/structure_set/mega_gateway.json`): `concentric_rings`, `count` 1, `spread` 1.
- Gateway: `distance` 5, about 220 to 420 blocks from 0,0.
- **Tower: `distance` 12, about 530 to 1,010 blocks from 0,0.** Two to six minutes on foot. It was 10 in version 2. The tower is wider now and must not touch the Gateway.
- **Test it:** `TowerPlacementTest` asks for 1,000 seeds where Gateway, tower and coliseum stand and fails when two boxes touch.
- As I remember the vanilla code, all ring structures use the same seed for the angle. Then the tower stands **in the same direction as the Gateway, further out**. A nice clue. If it is not true, drop the clue.
- Biomes: plains, meadow, forest, birch forest, taiga, savanna. No ocean, no swamp, no mountains.

**The size is safe for the game, if you do this:**
1. A template may be 48 blocks long at most, so the tower is cut into **21 pieces**. The script does the cutting.
2. **Do not use a jigsaw.** Write a small own `Structure` with 21 `TemplateStructurePiece` at fixed offsets and no rotation. Then every chunk only builds its own slice. That is 58 chunks with about 4,850 blocks each. Nothing is built in one go.
3. The game only looks 8 chunks around the start chunk. Our farthest block is 96 blocks away (6 chunks). Do not make it wider than 120.
4. The foundation goes 8 blocks deep, plus `terrain_adaptation: beard_box`. Look at it on a hill.
5. The top is 139 above the ground. World height is 320, so start only where the ground is under 175.
6. **No chiseled bookshelves, lecterns or banners in big numbers.** They are block entities and cost frames. Plain bookshelves are fine.

## How players find it
No free exact coordinates.
1. **The letter** (Summons item) right-click: "A tower knows your name: about 700 blocks to the north-east."
2. **`/multiverse path tower`**: same line. Reuse `PathCommand.gateway` as it is: 60 s per player, one search per second for the whole server, radius 64 chunks, `PathGuide.compass` and `roughDistance`.
3. **You see it.** 139 blocks stand above every forest.
4. **Beam of light at night**, only for players who hold the letter. Client only, 8 quads. Optional.
5. **People:** Asta and the Hub merchant say one line about it.

`/multiverse locate tower` prints exact coordinates of known small towers today. Keep it. It must not list the great tower for normal players.

## Nobody can break it or lock it
- Reuse the `GatewayGuard` pattern with a tag for the tower: no breaking, no explosions. Also cancel **placing** blocks and fluids inside (the Gateway does not do that yet).
- No door, no chest, no key, no lever that matters.
- No player fights inside the tower box. No mobs spawn (`spawn_overrides` empty for monsters).
- NPCs cannot be hurt, pushed or named. If one is gone, the tower puts it back when a player comes near (check every 5 s, only with a player within 64 blocks).
- The arrival scene is only for you. Others see the book fly, nothing stops them.

## The arrival scene (short)
Today `WizardSystem.flight` moves a book to you in up to about 16 seconds. Keep it, make it 8 seconds: the galleries glow from top to bottom, one book leaves its shelf high up, circles down, opens, your leaves light one by one. Sneak skips it. Shown only to players within 48 blocks.

## The block plan in this pack
`blueprints/nbt/` (only in the zip and the pack folder, not in the repo) holds **21 tower pieces and 21 coliseum pieces, 3.5 MB together**. They are real structure files, made by `blueprints/make_buildings.py`. Repo tools it needs next to it: `nbt.py`, `template.py`, `mega_lib.py` from `tools/labyrinth/`.

**It is a first plan, not a finished build.** Honest list of what is missing: only full blocks and slabs. No stairs, no fences, no trapdoors, no carpets, no furniture, no jump stones, no shapes on the walls smaller than one block. I checked them with a script: all 42 can be read, the block counts match, every block exists in 1.21.1, no piece is longer than 48, no block entities. **Nobody has loaded them into a game.** Way to finish it: load the pieces in a test world, let a builder add the small things by hand, save them again.

## Models and size
Blocky, Minecraft-like. Reuse first.

| Piece | Tool | Size | New or reuse |
|---|---|---|---|
| Tower and coliseum, 42 pieces (`.nbt`) | the script, then by hand in a test world | 3.5 MB now, my guess 4 to 6 MB when finished | new; vanilla blocks |
| Flying books | client drawing, no entities | 0 | reuse the look of `WizardLibrary` books |
| Star globe | Blockbench block model, 40 cubes | 64x64 texture, about 6 KB | new |
| Jump stone | Blockbench block model, 8 cubes | about 2 KB | new |
| Task table with a star chart | Blockbench block model, 14 cubes | 32x32, about 2 KB | new |
| Moss's cups and coin | Blockbench, 4 to 8 cubes | about 2 KB | new |
| Lost Page, item | pixel sprite 16x16 | 1 KB | new |
| Letter | the Grimoire Summons sprite | 0 | reuse |
| Exam broom | Blockbench entity, 10 cubes | 64x32, about 3 KB | new, no ridden broom was found in the code |
| Exam ring, moving mark, seed pot with 6 steps, mana seed | Blockbench, 6 to 16 cubes each | 32x32 each, about 8 KB together | new |

The jar is 482,934,001 bytes today (about 483 MB, cap 500 MB). With this it is **about 487 to 489 MB**. That is already over the 450 MB line of rule 16, the owner knows and said yes on 2026-12-23. Measure the real jar when the pieces are finished.

Music and sounds: reuse vanilla page, bell and amethyst sounds. No new sound files.
