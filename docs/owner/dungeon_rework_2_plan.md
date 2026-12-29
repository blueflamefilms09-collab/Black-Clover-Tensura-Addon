# The dungeon rework: one giant dungeon (plan, 2026-12-27)

Ready to build. The rules in `dungeon_pack/00_OWNER_DECISIONS.md` still win where this plan is silent.

## What is true today
- One dimension, one shared copy for everybody (7.50.0), but **still two roads**: Holy and Abyssal, 200 floors each.
- 7.62.0 already changed: rarer rifts, a floor key that moves, hidden puzzle answers, more puzzle kinds, monsters that call for help.

## What it becomes
**One dungeon, 200 floors, one way down.** Holy and Abyssal stay as looks and monster families of floors inside it.

| Part | How it works |
|---|---|
| Forks | Every floor that is not a boss floor has two or three exits: a **safe path** and a **hard path**, some floors also a **cursed path**. The sign at the exit says what is behind it. All paths meet again at the next boss floor. |
| Safe path | Normal monsters, normal loot. |
| Hard path | Elites in the squads, one more puzzle, better chests. Penalty to the next boss floor: less healing. |
| Cursed path | Rare, best loot, relic chance. Penalty to the next boss floor, picked from a list and shown before you go in: no healing from food, half magicule regeneration, monsters see you from further away, or a time limit. |
| Difficulty | Uses the player's own difficulty (Normal, Extra, Hell, Heaven). Hell and Heaven owners find cursed paths more often. |
| Floor key | Every floor asks for the key, and most ask for a second thing (elite, squad, hold a room). |
| Rifts | Skip gates come only from puzzle doors. Rifts by themselves go away, except the way into pocket realms. |

**Nobody loses progress.** A player's new depth is the deeper of their two roads. Saved waypoints on either road lead to the same floor number. The old two-road map stays behind a setting until the owner says it can go.

## Puzzles
Rules, from the research below:
1. Never the same kind twice on a floor (done in 7.62.0), and not one the party solved on the last three floors.
2. The answer is never in the same room. Clues stand in one to three other rooms, and never behind the door the puzzle opens.
3. A clue looks like part of the room: a mural, a statue's pose, a book, bones in a row, a song.
4. After some minutes without progress the room gives one hint, so nobody is stuck for ever.

First change (small): the five kinds that still show their answer in the room get hidden clues: number lock, plate sequence, rune copy, torch order, pit jump.

New kinds, each a room of its own:

| Kind | What the player does |
|---|---|
| Ice path | Slide over ice to the exit; you only stop at walls. |
| Boulder room | Push boulders to clear a way; a lever resets the room. |
| Portal maze | A grid of small rooms joined by portals; murals elsewhere show the right doors. |
| Water board | Levers send water to the right gates. |
| Three spirits | Three spirits speak, only one tells the truth, one chest is real. |
| Two halves | Two players in two rooms; each sees the answer to the other's room. Alone, a mirror spirit plays the second player. |
| Turned statues | Turn statues so they look as they do in a mural two rooms away. |
| Footprints | Sprinkle ash to see the safe tiles for a moment. |
| Monster order | Beat marked monsters in the order a wall painting tells. |
| Stolen piece | A thief runs with the last piece; catch it. |

## Monsters
In groups of six, **pictures first, built only after a yes**. Quality mark: Miren. The names, weapons and fighting roles come from `dungeon_pack/05_MONSTERS.md`.

1. Floors 1 to 20: goblins, skeletons, slimes, wolves, bandits, first knights. **First draft drawn 2026-12-28, waits for the owner's yes:** `docs/previews/monsters/group1_before_after.jpg` (models by script: `tools/dungeon_monsters/group1.py`).
2. Floors 21 to 50: orcs, lizardmen, dead knights, cultists, golems, bats. **First draft drawn 2026-12-29, waits for the owner's yes:** `docs/previews/monsters/group2_before_after.jpg` (models by script: `tools/dungeon_monsters/group2.py`).
3. Floors 51 to 100: holy knights, seraph guards, demons, shadow hunters.
4. Floors 101 to 200: dragonkin, high demons, angels, void beasts.

Every group gets its own body, armour, weapon and idle movement, and fights by role: shield bearers block for casters, hunters go round, healers stay behind, and a leader's death breaks the group for a moment.

## Build order
Every step is a release of its own that can be played.

1. One road: merge Holy and Abyssal, carry over progress, key on every floor. **(built in 7.64.0, setting `floors.oneRoad`)**
2. Forks with safe, hard and cursed paths, their signs, loot and penalties. **(built in 7.67.0, setting `noSkipping.paths`, see `docs/labyrinth/paths.md`; the extra puzzle of a hard path came with 7.68.0; not in it: the time-limit curse, a relic chance)**
3. Hidden clues for the five old puzzles, then the first five new kinds. **(built in 7.68.0, see `docs/labyrinth/puzzles_v2.md` section 9)**
4. Monster group 1 (pictures first), then groups 2 to 4.
5. The other five new puzzle kinds and the escape rooms.
6. Bosses in groups, each one shown first.

## Inspiration the owner named (2026-12-28): Tensura Dungeons Unbound
Owner: "For my dungeons redesigns, I want you to take inspiration from this mod." [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/tensura-dungeons-unbound), read on 2026-12-28. All Rights Reserved: ideas only, never its files,
buildings or textures. The page text was read; its gallery pictures could not be loaded, so nothing here is about how it looks.

| What its page says | Ours today | Approved ("Use all five ideas", 2026-12-28) |
|---|---|---|
| Rooms lock on entry and open when their objective is done | Rooms lock for monster waves (`lockdown`) | More kinds of objective for a locked room: beat the waves, hold a circle, break the crystals, survive a time, kill the marked elite |
| Modifiers change every run | Hard and cursed paths carry a penalty | One modifier for each stretch of ten floors, said on the sign at the start, changing the monsters or the room and not only the player |
| Elites and bosses from across the series | Own monsters, elites, a boss every 10th floor | Goes with monster groups 1 to 4 and the boss groups |
| Over 300 structure possibilities | 704 room pieces, but many feel alike | No more pieces: redo looks per theme so a theme is known at first sight |
| A colosseum in the open world leads to the hub | Rifts and gateways | An own landmark as the entrance, not a colosseum (built in 7.73.0, `docs/labyrinth/entrance.md`) |
| Subordinates fight along | not checked | Check that followers and subordinates go through locks and stairs with their owner |

## Cost and testing
- No new work every tick for the whole dungeon: forks and penalties are read once a second per player on a floor; clues are at most three blocks a puzzle; monster numbers a floor do not go up.
- Admin commands with step 1: go to any floor, pick a path, set or clear a penalty. With step 3: start any puzzle kind, show its clues. Existing: `/multiverse mega goal key`, `/multiverse mega goal answers`.

## Sources of the puzzle research
Search results and summaries only, no game was played for this.
- [Hypixel SkyBlock dungeon puzzle rooms](https://hypixelskyblock.minecraft.wiki/w/Dungeon_Puzzle_Rooms): several puzzle rooms a dungeon, never the same one twice.
- [12 rules for escape room puzzle design](https://thecodex.ca/12-rules-for-escape-room-puzzle-design/) and [escape room design slides](https://courses.fit.cvut.cz/NI-ESC/lectures/files/esc-room-design.pdf): no repeated types, clues may not wait for each other in a circle, hint cards.
- [Puzzle design in the Myst series](https://gamedeveloper.com/design/analysis-puzzle-design-in-the-i-myst-i-series): a fair puzzle has its clue somewhere else in the world.

# Other Veldanava-type menus (owner, 2026-12-27)
The dragon stays in every one of them. Only what he offers changes how it is drawn: skills as today, **relics** as floating relic models, **grimoires** as open books that turn their pages, **characters** as standing cards. Same hall, same boot-up, sounds and idle movement. A picture of each comes before it is built.

Status 7.69.0: ideas 1 (room goals) and 2 (a rule every ten floors) are built. Next: 3 (pictures first), 4, 5 (picture first), and followers through locks and stairs.

## Clearer themes (idea 4, owner: "Build both", built in 7.80.0; see `docs/labyrinth/mega_theme.md`, section 16)
All 27: `docs/previews/dungeon_themes/all_27.jpg`.
Pictures: `docs/previews/dungeon_themes/group1.jpg`, drawn by `tools/labyrinth/theme_dress.py` (not the game). Found: every theme shares the red carpet and the lamps, only the stone changes; about 8 of 27 are near black, 5 near white.
Per theme, over the rooms that exist: own stone, carpet, glass and big lamps; growth in the walls; floor patches; heaps along the walls; things hanging from the roof; a wall crest (56 of the 115 room types have a wall for it); coloured mist.
Build: `RegionThemeProcessor.finalizeProcessing`, once when a room is placed, nothing every tick; the mist is client-only and needs the theme sent when a player changes sector. Never touches chests, mechanisms or markers, 5 blocks round a door or the 7-high lanes; the light never goes down. Setting for the old look; floors already built stay as they are.
Known in the draft: `cell_block_a` gets no dressing (the search for its air starts inside a wall).
