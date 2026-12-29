# 01 - The new dungeon, in plain words

The Dungeon Rework Pack. This is a design. No mod code was changed. Every number is a **proposal** until the owner says yes. Lines marked **(owner to confirm)** were said out loud and are not final.

## The goal in one line
A dungeon that is truly hard, gets harder on every floor, feels like a real place with walls and hallways, and has bosses and puzzle rooms people want to go to.

## What changes, in ten points

1. **Harder every floor, never easier.** Monsters, elites, bosses and traps all climb on one curve, and every floor is at least as hard as the one before it. Threat Match (planned, **not built yet**, see the README) raises the floor for strong players. Players at 20,000 EP are never worse off than they are today.
2. **You must earn the stairs.** The stairs stay shut until the floor's goal is done. The goal is one of six: clear the marked hall, kill the floor's elite, light 3 shrines, carry the key, survive the wave, or solve the gate puzzle. Running past everything stops working.
3. **Guaranteed monsters.** Every floor has fixed squads in fixed rooms, so you always meet them. The random d20 roll stays, but only as extra pressure on top.
4. **Elites from floor 1.** Today elites start at floor 401. They will start at floor 1 with one trait, then two traits from floor 101, and three from floor 401.
5. **Real walls and hallways.** Closed rooms with stone walls, joined by real corridors with doors and turns. A room never runs into the next one. Floor plans come in `03_LAYOUT.md`.
6. **The Overstay Boss.** If a party stays too long on one floor, the dungeon sends its own hunter (the **Juggernaut** for floors 1-100; one per band of floors). You get three warnings, then it comes. You can run to the stairs, hide in a safe room for a short while, or kill it for a big prize.
7. **No flying in the dungeon** for anyone except admins in creative or spectator mode **(owner to confirm)**. A flyer is gently put down, sees "The dungeon's weight pulls you down", and gets Slow Falling, never fall damage. The full list of ways to fly comes in `09_RULES_AND_SAFETY.md`.
8. **Puzzle rooms become real escape rooms.** The door locks when you go in. Warps, `/tpa` and teleports are blocked until the room is solved. Only fully mastered teleport skills still work **(owner to confirm)**. Safety comes first: a room can never trap anyone for good. Logout, death, a crash, a restart and a broken puzzle each have a fixed way out, described in every room sheet.
9. **One kind of escape room per reward.** Djinn, household vessels, hero weapons, Fairy Tail weapons, and one for each other big item family. Basic relics stay with the bosses. A solved puzzle door leads on to 25 % a skip gate, 25 % a mini boss room, 50 % a chest **(owner to confirm)**. My advice: keep those numbers, but never give a skip gate on the floor just before a boss floor, and give a party that already got a skip gate on this floor a chest instead.
10. **Hidden bosses in their own small worlds**, like the Double Dungeon in Solo Leveling. You get a huge room with written rules you must obey, and breaking them is deadly. They are built as far-away pockets inside `mega_dungeon`, the same way the pocket tombs already work, with a hard limit on how many are open at once.

## Bosses
All dungeon bosses get new sheets: 20 floor bosses, 12 mini bosses, 6 hidden bosses and 5 Overstay Bosses in the first set. Each has 2 to 4 phases and at least 6 moves, and every move has a warning, a counter and a cooldown. No two bosses share a move set. They run on the mod's own Souls brain (`SoulsBossMind`), so they learn whether you roll early or block, but they stay fair: every attack shows a warning of at least 8 ticks, and they never read your keys.

Who they are: Fairy Tail (Erza, Natsu, Gray, Lucy...), Solo Leveling (Igris, the Statue of God...), DanMachi, Magi, Tensura, SAO, Overlord, Goblin Slayer, Made in Abyss, D&D and original ones. Each one has a reason to be in the dungeon: it is an **echo** (the dungeon copies a hero it has seen), a **trial** (a test set by a Djinn or a god), or a **memory** (a fight from the past, played again). **No Black Clover characters and no Lucius** as new bosses.

The first 6 sheets are in `04_BOSSES_part1.md`: Illfang (floor 10), Erza (floor 20), Gray (mini boss), the Juggernaut (Overstay Boss), the Statue of God and Igris (hidden bosses).

## Djinn and relics
- Djinn no longer drop from relic chests. Each comes from its own escape room, plus a hidden mini boss with about a 35 % chance of a **Djinn Seal**. The "Djinn core" the owner named is the mod's existing **Djinn Seal** item; I checked this in `docs/relics_of_many_worlds.md`. Today the vault chests give a Seal 3 % of the time; that source would close.
- Relics that are too strong get nerfed, and the EP lift on relics gets cut. No relic is removed. The full old-vs-new list comes in `08_REWARDS_AND_RELICS.md`.

## One dungeon or two roads? (owner to confirm)
My advice: **keep the two roads** (Holy up, Abyssal down), but make them really different: different bosses, themes and rewards, so the choice matters. Parties that are already on a road keep their road and their floor. Merging into one road would break every saved floor and the Directional Lock. This gets a full comparison in `02_FLOORS_AND_DIFFICULTY.md`.

## Entry needs 50,000 EP (owner to confirm)
Today's balance protects players under 20,000 EP. My advice: make the 50,000 EP gate apply to floor 11 and deeper, not to the dungeon itself. Floors 1-10 stay open as a training ground with today's safety. Players already deeper than floor 10 with less EP keep their access ("grandfathered"), so nobody loses progress.

## No lag
Each boss and room sheet gives its worst case with 20 parties in the dungeon at once: entities, blocks changed, packets per second and particles. There are no world scans and no unlimited spawns. Open pockets have a hard limit. Everything is cleaned up on leave, death or logout, and nothing grows the save file.

## How it gets built
In small slices, one release each, most useful first. Each slice gets a setting that brings the old way back. The order is in `11_BUILD_ORDER.md`. Short version: balance log (done, 7.23.0) -> Threat Match -> earned stairs -> elites from floor 1 -> no flying -> the Overstay Boss -> the first escape rooms -> the new bosses, in groups.
