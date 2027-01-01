# Dungeon storage and weight lane (NOT STARTED: the owner will start it)

Paste this into the new chat when the owner says go. Read `CLAUDE.md` first (all rules bind; rule 22: no Opus, ask before costly runs).

## The problem (owner, 2026-12-23, relayed by players)
Every time a player goes into the dungeon, new dimensions seem to be made and kept, so server storage keeps growing, and nobody found a way to delete them without breaking something.
**Unverified:** I (MAIN) did not confirm this in the code. First job: find out if it is true.

## Job 1: find the facts (no changes)
1. Which dimensions the mod makes at runtime vs. which are fixed data (`data/anime_multiverse/dimension/*.json`: 14 files; `docs/owner/dimensions_guide.md`). Search `labyrinth/mega/*`, `labyrinth/gate/LabyrinthTravel`, `HubTravel`, arena/trial/linked-world code for anything that creates a level per player, per run or per floor.
2. Where region files (`region/*.mca`), `data/*.dat` and chunk data of each dungeon dimension grow, and how much per player-visit (measure on a test world with the CI smoke or a local dedicated server if one can run; otherwise estimate from the generator).
3. Report: what grows, how fast, worst case with N players, and what is safe to delete (a floor not visited for X days) without breaking saves.

## Job 2: fix it, bounded and server-friendly (rules 9, 11)
Options to price and propose (do not build before the owner picks): reuse one shared level and wipe/regenerate floors on a timer or when empty; generate floors in a bounded pool (cap per server); unload and prune idle floors; per-visit instances kept in memory and never saved; admin command to prune (`/dungeon prune ...`, permission 2) and a server setting for the cap. Old worlds must keep loading (rule 2).

## Job 3: lighter on computers
Formats and settings that make the dungeon cheaper: fewer and smaller structure templates, chunk/entity budgets (`perf` package), lower spawn caps, LOD/culling on the client, no per-tick world scans. State the worst-case cost in the doc.

## Building help the owner mentioned
"Mods you can use for building": propose build tools (for example WorldEdit-style or structure-block workflows) and say which can run in this cloud session; do not install or upload anything without the owner's yes.

## Hand-over
Doc in `docs/owner/handoff/dungeon_storage.md`, branch `claude/lane-dungeon-storage`, no version or CHANGELOG edits (MAIN does those). Admin command or game rule for anything testable (rules 21, 23).
