# 02 - Floors and difficulty

The data is in `floors.json`. Every number is a proposal.

## 1. The curve: harder every floor, never easier

The new multipliers sit **on top of** today's growth (`DepthRules`, `FoundryScaling`) and on top of Threat Match (planned, not built). They only ever add to it.

| Floor | Monster health | Monster damage | Trap hit (share of max health) |
|---|---|---|---|
| 1 | x1.08 | x1.04 | 6.3 % |
| 10 | x1.30 | x1.14 | 8.4 % |
| 50 | x1.63 | x1.28 | 12.2 % |
| 100 | x1.90 | x1.39 | 14.3 % |
| 200 | x2.38 | x1.58 | 16.5 % |
| 400 | x3.25 | x1.91 | 18.9 % |
| 700 | x4.51 | x2.39 | 20.8 % |
| 1000 | x5.75 | x2.86 | 22.0 % |

Formulas (f = the floor number without its sign):
- Monster health: `1 + 0.004 f + 0.25 log10(1+f)`
- Monster damage: `1 + 0.0015 f + 0.12 log10(1+f)`
- Trap hit: `min(30 %, 6 % + 2.4 % x log2(1 + f/10))`

**Why this shape.** A straight line part keeps every floor a little harder. A log part makes the first 100 floors climb fast, which is where players feel it. Damage grows slower than health, so fights get longer rather than one-shot, and the hit cap (30 %, bosses 50 %) still stops one-shots.

**Never easier, proven.** All three functions only rise. A JUnit test (`FloorCurveTest`) must check `value(f+1) >= value(f)` for floors 1-1000, the same way `BalanceExpectTest` already does for today's numbers.

**Weak players are safe.** In the training band (floors 1-10) the new multipliers are capped at x1.0 for a player at or below 20,000 EP, so they see exactly today's numbers. That keeps the 5.28.0 promise.

**Elites, bosses and traps all follow:**
- **Elites:** more per floor and more traits (table below).
- **Floor bosses:** health in G and damage in H (see `04`). G and H already rise with the floor, so every boss is stronger than the one before it on the same road.
- **Traps:** more per floor, and they hit harder (table above).

## 2. Floor bands

| Band | Floors | Holy theme | Abyssal theme | Guaranteed squads | Elites | Traits per elite | Traps | Stairs goals | Overstay (min) | Overstay Boss |
|---|---|---|---|---|---|---|---|---|---|---|
| Training | 1-10 | Aincrad's first floors | Goblin warrens | 3 x 3-4 | 1 | 1 (gentle) | 2 | 1 | 15 | Juggernaut |
| Low | 11-50 | Fairy Tail guild ruins, sky bridges | Tensura labyrinth upper floors | 4 x 4-5 | 2 | 1 | 3 | 1 | 15 | Juggernaut |
| Mid | 51-100 | The edge of the Abyss (shafts) | A great tomb (Nazarick-style) | 5 x 4-6 | 2 | 1 | 4 | 1 (2 on every 5th) | 14 | Juggernaut |
| Deep | 101-200 | Sky citadels | Demon foundries | 5 x 5-6 | 3 | 2 | 4 | 2 | 13 | Beretta |
| Abyss | 201-400 | Crystal sanctums | Drowned temples | 6 x 5-7 | 3 | 2 | 5 | 2 | 12 | Crimson Splitjaw |
| Legend | 401-700 | Celestial courts | Hell pits | 6 x 6-8 | 4 | 3 | 5 | 2 | 11 | The Patient Eye |
| Genesis | 701-1000 | Throne of light | Qliphoth roots | 7 x 6-8 | 4 | 3 | 6 | 3 | 10 | The Second Party |

## 3. Guaranteed monsters

- When a floor is built, the generator picks **N combat rooms** (N = "guaranteed squads" above) and writes a squad into each one as a marker (the squad's roster id and size). Nothing spawns yet.
- When a player enters that room, the squad wakes (the existing lockdown-wave code) and the room seals until the squad dies. A cleared room stays cleared forever (today's rule).
- **The d20 Dungeon Master stays**, but only as extra pressure: it can still add wanderers, but at most 4 live extra monsters per party (down from 8), because the fixed squads now give the main fights.
- Each band has its own rosters (see `05_MONSTERS.md`).

**Worst case:** one squad is awake per room. A party is usually in one room, at most two (on a doorway). 20 parties x 2 rooms x 8 monsters = 320 monsters, plus 4 x 20 = 80 wanderers. That is the same order as today's cap (8 per party plus room lockdowns), because squads only wake when a player walks in.

## 4. The stairs rule (earned stairs)

The stairs are locked until the floor's goal is done. The goal is shown on the floor card (`FloorCard`, which already exists) and in the boss bar.

The six goals of the first release (from the research doc's list of 12):

| Goal | What you must do |
|---|---|
| Marked hunt | Kill the floor's marked elites (1-3). They drop the stair key. |
| Key run | Carry a key from a far room to the stairs. Carrying it causes ambushes. |
| Hold the point | Stand in a circle for 45 s while waves come. |
| Three seals | Break 3 seals anywhere on the floor, in any order. |
| Floor puzzle | Solve the floor's open puzzle room (not an escape room) while monsters come. |
| Monster Rex | Beat a mini-boss that sits by the stairs. |

**Safety for the goals:**
- After 10 minutes the stairs open anyway, but the first-clear prize is lost. That timeout is shorter than the Overstay timer, so the hunter never comes for a party that cannot finish.
- A cleared floor stays open for that party.
- `/dungeon unstuck` always works.
- A floor whose goal breaks (an elite falls out of the world, a seal block is missing) is checked every 10 s. Goals that can no longer be done count as done.
- Setting: `earnedStairs = false` brings back today's free stairs.

## 5. One road or two? (owner to confirm)

| | Two roads (today) | One road |
|---|---|---|
| Choice | A real choice at floor 1 (Holy or Abyssal) | No choice |
| Content | 2 x 100 boss slots per 1,000 floors, so more variety | Half as many floors to fill |
| Saves | Nothing changes | Every saved floor below 0 is lost or must be moved. The Directional Lock, `maxSectors` and first-clear records all need a migration |
| Parties already on a road | Keep their road | Abyssal parties must be moved, a big risk |
| Work | Small: make the roads more different | Large, and it risks breaking worlds |

**My advice: keep two roads.** Make them feel different. **Holy** is heroes and trials: Fairy Tail, SAO, Made in Abyss's White Whistles, Solo Leveling's hunters. **Abyssal** is monsters and villains: Overlord's tomb, the Tensura labyrinth, Goblin Slayer's goblins, D&D fiends. A setting `roadMode = one_road` can exist for **new worlds only**. Parties that are already on a road keep their road, floor and lock, and nothing is rebuilt.

## 6. The 50,000 EP gate (owner to confirm)

- **My advice:** the gate is on the stairs from floor 10 to 11, not on the dungeon door. Floors 1-10 stay a training ground with today's numbers, so new players can still learn the dungeon.
- A player below 50,000 EP who tries the floor-10 stairs is stopped by a line: *"The dungeon will not let you deeper. Come back with 50,000 EP."*
- **Grandfathered:** a party whose deepest floor is already past 10 keeps going, so nobody loses progress.
- In a party, each player is checked on their own. The ones under the gate stay behind, and the party is told.
- Setting: `entryEp` (0 = off). The default is 50,000 if the owner says yes.
- **What changes:** today's numbers protect players under 20,000 EP, and that protection stays on floors 1-10. From floor 11 the dungeon may assume 50,000 EP, which is what lets Threat Match and the new curve be properly hard there.
