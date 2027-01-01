# Prompt for the other Claude: the Dungeon Rework Pack (research and design, a zip, no mod code)

Copy everything below the line into the other Claude. Give it the repo (or the zip of the source) and `npc_skin_guide/`.

---

You are working for the owner of the NeoForge 1.21.1 mod **Multiverse of Anime** (repo `blueflamefilms09-collab/Black-Clover-Tensura-Addon`, needs Tensura Reincarnated). The owner talks by voice in simple words; keep replies short and plain. **Read `CLAUDE.md` first: its 26 rules bind you.** You have the real internet and image search: use them, that is why this job is yours.

## Your job
Make ONE zip, `dungeon_rework_pack.zip`, that lets another Claude session rebuild the mod's dungeon without guessing. **Documents, tables, mock-up pictures, study pictures and data files only. Do NOT change the mod's code.**

The goal in one line: **a dungeon that is truly hard, gets harder with every floor, feels like a real place with walls and hallways, and has bosses and puzzle rooms people want to go to.**

## Read these first (do not repeat work that is done)
- `docs/owner/handoff/dungeon_rundown_and_difficulty.md` (how the whole dungeon works today; section 10 says where the code and docs are).
- `docs/owner/handoff/dungeon_difficulty_research.md` (five ideas; "Threat Match" is built, four are not) and `docs/labyrinth/threat_match.md`.
- `docs/owner/handoff/dungeon_storage.md` (the storage problem is already fixed: empty chunks are no longer saved, 162 MB down to 9.2 MB in a test).
- `docs/labyrinth/`: `puzzles_v2.md`, `rifts.md`, `rift_pockets.md`, `lockdown_ambush.md`, `decennial_bosses.md`, `decennial_roster.md`, `dungeon_bosses_audit.md`, `dungeon_bosses_rework.md`, `dungeon_bosses_rework2.md`, `rooms_rebuilt.md`, `mega_v2_gen2.md`.
- `docs/relics_of_many_worlds.md` and part 4 (relics and Djinn).
- `npc_skin_guide/` (`00_START_HERE.md`, `01_SKINS.md`, `02_ARMOUR.md`, `03_COMBAT_AI.md`).

## The dungeon today (facts from the code)
- One dimension, `mega_dungeon`. Hub on floor 0, two roads (Holy up, Abyssal down), 1,000 floors in total, each party has its own copy. After one floor a party is locked to its road.
- A floor has about 28 rooms: 34 % corridors, 24 % combat, 20 % lore, 14 % puzzle or hazard, 8 % safe. Ordinary stairs need no kills and no key, so players can run past everything.
- Monsters come by chance: a d20 roll every 5 seconds, a 90 second pause, at most 8 alive per party. 400 monster designs. Elites only from floor 401.
- A boss every 10th floor: 200 named bosses in 36 halls, 2 to 4 phases. The owner says they feel like "AI slop": weak AI, ugly abilities.
- 29 puzzle types. They never lock anyone in and pay normal loot, so nobody goes to them.
- Skip gates ("rifts") open near players at random and jump 3 to 5 floors, never past a boss floor. Rare ones lead to 13 separate "pocket tombs".
- Djinn: 36, held in Seals. Seals come from three old floor bosses (once per world each), rare vault chests, and cleared pocket tombs (6 %).
- **Not found in the code:** a flight ban, an EP needed to enter, or a monster that hunts players who stay too long.
- A new dimension cannot be made while the server runs. "Mini dimensions" have to be built as separate, far-away pockets inside `mega_dungeon`, each with its own sky, fog and rules. The pocket tombs already work this way.

## What the owner wants (work these out in full)
Lines marked **DECIDED** were settled by the owner on 2026-12-24: build on them, do not reopen them. Lines marked (confirm) are not final: write your recommended answer and mark it "owner to confirm".
1. **Harder every floor.** Never easier than the floor before. Give a curve for monsters, elites, bosses and traps from floor 1 to the end.
2. **No flying in the dungeon, for anyone** (confirm: admins in creative excepted). List every way to fly in this mod, Tensura and vanilla, and what the player sees when it is blocked.
3. **Real walls and hallways.** Closed rooms joined by corridors, doors and turns; no room bleeding into the next.
4. **Guaranteed monsters** on every floor instead of a chance.
5. **The Overstay Boss.** One per floor band, far stronger than the floor, comes when a party stays too long and drives them on. Warnings, timing, how it hunts, how to escape it, what killing it pays.
6. **DECIDED: one dungeon, not two roads.** Show how the Holy and Abyssal floors, themes and bosses fit into one road (nothing is removed), and what happens to parties already on a road: they must not lose their progress.
7. **Puzzle rooms become real escape rooms.** Locked in when you enter, no warp, no `/tpa`, no teleport until it is solved (confirm: only fully mastered teleport skills may work). **Safety is a must:** what happens on logout, crash, death, server restart, a player left behind, a puzzle that breaks. **DECIDED: a player who logs out or crashes inside comes back outside the room, and the room resets.** Say what happens to party members still inside. Nobody may ever be stuck for good.
8. **One kind of escape room per reward type:** Djinn, household vessels, hero weapons, Fairy Tail weapons, and one for each other big item family in the mod. Basic relics stay with the bosses.
9. **What a puzzle door leads to. DECIDED: a mini boss room is the most common result, and a skip gate is rarer than 25 %** (skipping floors makes the dungeon easier); the rest is a chest. Propose the exact numbers. Skip gates then appear only here.
10. **Djinn no longer drop from relic loot.** They come from their own rooms; a hidden mini boss has a chance, about 35 %, of a Djinn core. **DECIDED: a "Djinn core" is the Djinn Seal the mod already has;** do not invent a new item.
11. **Hidden bosses in their own small worlds,** like the Double Dungeon in Solo Leveling: a huge room, written rules you must obey, a deadly price for breaking them.
12. **All dungeon bosses redesigned:** floor bosses, mini bosses, hidden bosses, Overstay Bosses.
13. **Relics:** nerf the ones that are too strong and take the EP boosts out, because everyone only wants those. List each relic you would change with old and new numbers. Never remove a relic.
14. **DECIDED: entry needs 50,000 maximum EP** (not current EP), and the rule that keeps the dungeon easy for players under 20,000 EP goes away. Say what changes in the difficulty curve, what happens to weaker players already inside, and whether a strong friend may bring them in (confirm).

## Bosses: who they can be
- The owner named **Erza, Natsu, Gray, Lucy** (Fairy Tail) and **Sung Jinwoo** (Solo Leveling; Igris fits a hidden boss) as examples. Suggest at least 25 more from series that fit: Fairy Tail, Solo Leveling, DanMachi, Magi, Tensura, Sword Art Online, Overlord, Goblin Slayer, Made in Abyss, D&D and others, plus original ones.
- **Never:** Asta or any other Black Clover character (they belong to the quest line), and not Lucius.
- For each: why they are in a dungeon at all (an echo, a trial, a memory), so it does not feel random.

## Research to do
Look at what makes fights and dungeons good: D&D dungeon design, traps, lairs and legendary actions; the Double Dungeon, instant dungeons and Jinwoo against Igris; DanMachi's floors, monster parties and the Juggernaut; Magi's dungeons and how a Djinn tests people; Aincrad's floor bosses; Tensura's own labyrinth; real escape room design; the best Minecraft dungeon and boss mods and hard games (telegraphs, punish windows, phases, enrage). English wiki first, Japanese wiki as the fallback. Give the link for every fact and picture. Say what you could not open. Mark guesses as guesses.

## What the zip must contain
1. **`01_PLAN.md`**: the new dungeon in plain words, two pages at most, for the owner to read.
2. **`02_FLOORS_AND_DIFFICULTY.md` + `floors.json`**: floor bands, themes, guaranteed monsters, elites, the curve, the stairs rule (what must be done before you may go on), and how the two roads become one.
3. **`03_LAYOUT.md`**: how rooms, walls, hallways and doors fit; at least 10 floor plans as pictures; room and hallway sizes.
4. **`04_BOSSES.md` + `bosses.json`**: one sheet per boss: who, where, look (with study pictures), weapon, arena, 2 to 4 phases, at least 6 different moves each with its warning, its counter and its cooldown, how the AI picks a move and a target, how it treats parties, runners and flyers, what it drops. No two bosses may share a move set. First set: 20 floor bosses, 12 mini bosses, 6 hidden bosses, 5 Overstay Bosses. Then say how the other floor bosses would follow in groups.
5. **`05_MONSTERS.md`**: rosters per floor band, squads that work together, elites with special traits from floor 1.
6. **`06_ESCAPE_ROOMS.md` + `escape_rooms.json`**: at least 24 rooms: reward type, story, layout picture, steps, hints, fail price, time, solo and party version, the way out when something breaks.
7. **`07_HIDDEN_WORLDS.md`**: the double-dungeon rooms: rules, how the player learns them, how you find the way in, size, how many can exist at once.
8. **`08_REWARDS_AND_RELICS.md` + `relic_changes.json`**: what drops where, Djinn, EP, the relic nerf list.
9. **`09_RULES_AND_SAFETY.md`**: no flying, no teleporting, the 50,000 EP gate, lock-in, every "what if a player..." case.
10. **`10_ADMIN_TESTS_ADVANCEMENTS.md`**: an admin command or game rule for every new thing (spawn a boss, open a room, skip a wait, free a player), what to test, advancements under the right series tab with in-character quotes.
11. **`11_BUILD_ORDER.md`**: small slices, one release each, the most useful first; what is new and what replaces something; a setting that brings the old way back for each.
12. **`refs/`**: study pictures with their links. Marked "study only, never put in the mod".
13. **`README_FOR_CLAUDE.md`**: how to use the pack, what is missing, the open questions for the owner with your recommended answers.

## Rules that decide if the pack is usable
- **No lag on a public server.** For every boss, room and monster rule give the worst case: how many entities, blocks changed, packets per second and particles, with 20 parties in the dungeon at once. No world scans, no unlimited spawns, a hard limit on open pockets, everything cleaned up when players leave, die or log out. It must not grow the save file.
- **Looks:** Minecraft player-model design, blocky, pixel textures. **Miren, the Cardless is the bar;** match or beat her. Never copy a skin, model or texture file from another mod or site.
- **Never remove** Djinn, relics, Beast Will or Black Clover content. Old bosses stay behind a setting.
- Every damage, health, EP and drop number is a **proposal** until the owner says yes.
- No paid tools or credits without an exact price and the owner's yes. Before any long or costly run, tell the owner its size and wait for a yes. Use Sonnet (medium); no Opus or many-agent runs unless the owner says so.
- Never send the owner's name, email or private details to any site.

## How to work
Tell the owner your plan in plain words first. Then send the pack in parts: `01_PLAN.md`, the first 6 boss sheets and the first 4 escape rooms, and **wait for the owner's comments** before writing the rest in the same style. At the end, report in simple English: what is in the zip, what you could not find, and which decisions the owner still has to make.
