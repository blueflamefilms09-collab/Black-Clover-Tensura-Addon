# Mode ladder: Normal -> Hell (7.10.0)

Owner prompt: `hell_mode_progression_prompt.md`. Owner answers: all five guesses accepted (per player with an admin cap; step down free once a day but the step's progress is lost; a boss trial to climb; five named steps; the Summoner's Hell Mode stays as it is and the two never stack).

Code: `modeladder/LadderRules` (pure numbers, `LadderRulesTest`), `ModeLadder` (server hooks and commands), `ModeLadderConfig`, `ModeLadderSelfTests` (`modeladder.*`).

## Steps

| Step | Foes hit you | Your hits on foes | EP growth (bar empty -> full) | Extra drops | Weakness after death |
|---|---|---|---|---|---|
| Normal | x1 | x1 | 100 % | 0 % | none |
| Trial | x1.25 | x0.9 | 80 % -> 120 % | 25 % | 30 s |
| Purgatory | x1.5 | x0.8 | 60 % -> 140 % | 50 % | 60 s |
| Abyss | x2 | x0.7 | 40 % -> 160 % | 75 % | 90 s |
| Hell | x2.5 | x0.6 | HellRules curve 20 % -> 150 %, no last level | 100 % | 120 s |

- **Bar:** every kill by the player gives points with the Summoner's Hell rule (`HellRules.points`: weak foes almost nothing, bosses x20). Trial needs 3,000, Purgatory 9,000, Abyss 25,000. Hell uses Hell levels (`HellRules.need`) and never ends; level 100 gives the hidden advancement.
- **Climb:** beat a boss (`BalanceLaw.isBoss`) with at least half your max EP while on your step -> trial seal -> `/multiverse mode climb`. The server cap `maxStep` is respected.
- **Down:** `/multiverse mode down`, once per 24 real hours; the progress of the step you leave is lost. EP is never touched.
- **Extra drops:** a roll per kill; on success every stackable drop is given twice. One-of-a-kind items (stack size 1: gear, relics) are never copied.
- **Not counted:** players, the player's own followers and relic allies, mobs from spawners. PvP damage is never changed.

## Summoner Hell Mode

Untouched (no Summoner file edited). The ladder writes its own modifier `anime_multiverse:mode_ladder` on Tensura's `MAGICULE_GAIN` and `AURA_GAIN`. If the Summoner's `anime_multiverse:hell_mode` modifier is there, the ladder's amount is chosen so the total is the **lower** of the two factors; without it the total is the ladder's own factor. They never multiply.

## Settings and admin (rules 21, 23)

- `anime_multiverse/mode-ladder-server.toml`: `modeLadder.enabled` (true; false = the old game), `modeLadder.maxStep` (4 = Hell).
- Players: `/multiverse mode`, `/multiverse mode climb`, `/multiverse mode down`.
- Admins (level 2): `/multiverse mode get <player>`, `set <player> <normal|trial|purgatory|abyss|hell|0-4>`, `reset <player>`, `seal <player>` (gives the seal and clears the step-down wait).
- `/skilltest` is not affected.

## Saves

Player persisted data, key `anime_multiverse_mode_ladder` {step, level, points, seal, lastDown}; survives death and logout. No entry (old saves) = Normal. A UUID cache is dropped at logout.

## Advancements (challenges tab, via `tools/quests/spec_adv.py`)

`mode_trial`, `mode_purgatory`, `mode_abyss`, `mode_hell`, `mode_hell_100` (hidden). Trigger `anime_multiverse:event`, keys `mode.entered` (arg = step name) and `mode.hell_level` (arg `100`). Only these five files and their lang keys were written; the generator was not re-run in full.

## Worst-case cost (rule 11)

Per player per second: two attribute reads and at most two writes. Per hit: one map read. Per kill: two EP reads, and on a drop roll one copy of the drop list (stackable items only). No world scan, no chunk load, no packet, no spawned entity beyond copied drops.

## Not done / caveats

- Not played in a game. Built without a local Gradle build (CI is the build); the pure rules were compiled and their test passed locally.
- No screen or HUD yet: waiting for the owner's mock-up. No GuideBook line (owner not asked yet).
- Dungeon floors and realms keep their own numbers; no floor is locked behind a step yet.
