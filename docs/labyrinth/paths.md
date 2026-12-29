# Safe, hard and cursed paths (7.67.0; after a boss only since 7.90.0)

**7.90.0 (owner):** the question comes only on the stairs down from a boss floor, when the boss is dead; the next floor normally forms once the reward is taken, so it comes after it (whoever walks past the reward is asked too) ("Would you like to add a modification?"), and the choice lasts up to and with the next boss floor. Before the first boss nobody is asked. A hard path also gives +1 luck, +10 % melee damage and +2 armour, a cursed one +2, +20 % and +4, while it lasts and only inside the dungeon (luck raises the grade of gear in chests). Asked on every floor, for one floor, as before: `[noSkipping] pathsEveryFloor = true`.

Step 2 of `docs/owner/dungeon_rework_2_plan.md`. On open stairs Veldanava's hall opens with the paths (`hall/HallServer.paths`): the chosen one leads down when the hall has closed, Esc stays on the floor until the player steps on the stairs again. With `noSkipping.pathHallScreen = false`, or for a player whose game cannot show it, the lines in chat are used: click one, or stand still for 15 seconds for the safe path. No choice on the way into or out of a boss floor (every 10th).

| Path | The next floor | Penalty, until the next boss floor is behind the player |
|---|---|---|
| Safe | as before | none |
| Hard | every guaranteed squad has an elite; one more gear roll in each chest the player opens | all healing 25 % weaker |
| Cursed (1 floor in 4; 1 in 2 for a player on Hell or Heaven) | every squad an elite; two more gear rolls, and every chest rolls as a treasure chest | one of three, named before the choice: health does not come back by itself; magicules come back half as fast; monsters notice the player from 1.5x as far |

- The floors are shared, so path, loot and penalty belong to the **player**. A squad gets its elite when somebody on a hard or cursed path is in the room when it wakes, and then everybody there fights it.
- Which floors offer a cursed path, and which curse, comes from the floor's seed: walking back does not roll again. Penalties survive death and logout and act only inside the dungeon. The food bar is never touched (`hunger_ban.md`).
- Settings: `anime_multiverse/labyrinth-mega-depth-server.toml`, `[noSkipping]`: `paths` (false = as before), `pathWeakerHealing`, `pathWatchedRange`.
- Admin (permission 2): `/multiverse mega path status <player>`, `set <player> safe|hard|cursed [wounds|drained|watched]` (on the floor they stand on), `clear <player>`.
- Since 7.68.0 a floor walked on a hard or cursed path holds one puzzle more (`hardPathExtra` in `mega/puzzles/weights.json`). Not built: a time-limit curse (the Overstay Boss is one already), a relic chance (relic sources are the owner's call), a screen for the choice (picture first).
- Worst case: one tag read and one attribute look a second a player, a tag read per heal and per look of a monster, one action-bar line a second for a player on the stairs. At most one elite a squad; no extra monsters, entities or packets.
- Code: `mega/path/PathRules` (pure, `PathRulesTest`), `DungeonPaths`, self-test `mega.paths`; hooks in `StairTravel.goOn`, `GuaranteedSquads.onWave`, `ChestLootModifier.add`.
