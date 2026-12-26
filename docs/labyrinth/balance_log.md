# Dungeon balance log (7.26.0)

**What it is:** a recorder. It changes no game number. It is step 1 of `docs/owner/handoff/dungeon_difficulty_research.md`: measure first, then tune.

**What it writes:** `<world>/anime_multiverse/balance_log.csv`, one row per event, written every 30 seconds and when the server stops.

| kind | when | useful columns |
|---|---|---|
| `kill` | a player kills a monster in the Mega-Dungeon | floor (where it was born), who (monster type), boss, seconds (how long it lived), max_health, ep / magicule (the killer) |
| `death` | a player dies in the Mega-Dungeon | floor, who (what killed them), ep / magicule |
| `floor` | a player leaves a floor (stairs, logout, server stop) | floor, who (player), seconds on the floor, damage_taken, hits_taken, deaths, kills |

**Settings** (`anime_multiverse/labyrinth-mega-depth-server.toml`, section `[depth]`): `balanceLog` (true; false = nothing recorded), `balanceLogMaxMb` (20; writing stops past this size until the file is moved and the server restarts).

**Admin** (permission 2):
- `/multiverse mega balance expect <ep> <floor> [magicule]`: the calculated fight with the server's current settings (magicule defaults to the EP). Also prints what was measured on that floor.
- `/multiverse mega balance summary`: kills, average time alive, boss kills, deaths, damage taken, stays and average EP per floor since the server started.
- `/multiverse mega balance reset`: clears the summary; the file is kept.

**Limits:** kills made by a follower, summon or avatar are not recorded (only the player's own). the "average monster" is a Foundry monster with type multipliers 1, spawned by the Dungeon Master. Time alive restarts if the monster's chunk unloads. The summary is in memory and starts again after a restart; the CSV keeps everything.
**Cost:** one floor read per player in the dungeon per second; one map update per hit on a player and per kill; one file append every 30 s.
