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
- **The hall (7.67.0):** `/multiverse mode` opens Veldanava's hall with Normal, Extra, Hell and Heaven; it also opens by itself once a boss gave the seal and nobody has struck a blow for five seconds. `LadderRules.door` says which are open and why the others are not; the choice runs the same climb and down as the commands. `modeLadder.hallScreen = false`: chat only.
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

## Three difficulties (7.62.0, owner 2026-12-27)

`threeModes = true` (default) turns the five steps into **Normal -> Extra -> Hell or Heaven**. Old saves: Trial, Purgatory and Abyss count as Extra, Hell stays Hell.

| Difficulty | Foes hit you | Your hits on foes | EP growth | Extra drops | After a death |
|---|---|---|---|---|---|
| Normal | x1 | x1 | 100 % | 0 % | nothing |
| Extra | x1.5 | x0.85 | 80 % -> 130 % | 50 % | 45 s weakness |
| Hell | x2.5 | x0.6 | 20 % -> 150 %, no last level | 100 % | 120 s weakness |
| Heaven | x1.75 | x0.75 | 100 % -> 130 % | 25 % | half of the bar is lost |

- **Slow entry:** the harder numbers come in over 20 minutes (`LadderRules.EASE_MS`).
- **Start:** game rule `animeMultiverseStartMode` 0 Normal (default), 1 Extra, 2 Hell, 3 Heaven, 4 random. Applies once to a player without a saved difficulty.
- **Skills that push:** looked at every five seconds; lists `extraSkills`, `hellSkills`, `heavenSkills`. Borrowed skills and switched-off skills do not push. A player cannot step below a skill they hold. Off: game rule `animeMultiverseModeSkillPush`.
- **All off:** game rule `animeMultiverseModes` or `modeLadder.enabled`.
- **Choosing:** beat a strong boss, then click [Hell] or [Heaven] in the chat (`/multiverse mode climb hell|heaven`).
- **Cost:** about 45 map reads per player every five seconds. No packet, no entity.
- **Veldanava's hall:** Extra gives the skills of Purgatory, Heaven those of Hell.
