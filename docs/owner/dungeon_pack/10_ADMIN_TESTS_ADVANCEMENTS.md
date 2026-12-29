# 10 - Admin commands, game rules, tests and advancements

Rules 21 and 23: everything new gets an admin way to trigger it, skip its waits and reproduce bugs. All commands need permission 2 and sit under `/multiverse mega ...` (the balance log already uses `/multiverse mega balance`). Game rules are in `NUGameRules` with the `nusmp` prefix.

## 1. Admin commands

| Command | What it does |
|---|---|
| `/multiverse mega boss spawn <id> [floorG]` | spawns any of the 43 bosses at your feet, sized for the floor (default: your floor) |
| `/multiverse mega boss phase <n>` | sets the nearest boss to phase n |
| `/multiverse mega boss mind` | shows the nearest boss's Souls-brain thought as a name tag |
| `/multiverse mega boss list` | lists the bosses of the new roster and their floors |
| `/multiverse mega room open <id>` | builds an escape room next to you (in the dungeon) and starts it |
| `/multiverse mega room solve` / `fail` | solves or fails the room you are in |
| `/multiverse mega room hint` | shows the next hint now |
| `/multiverse room free <player>` | takes a player out of any escape room, no reward, no fail price |
| `/multiverse mega hidden open <world>` | opens a hidden world for you (uses a slot) |
| `/multiverse hidden free <player>` | takes a player out of a hidden world |
| `/multiverse mega hidden slots` | shows the busy pocket cells |
| `/multiverse mega overstay status [party]` | shows the timer |
| `/multiverse mega overstay set <minutes>` | sets your party's time on the floor (to test the warnings) |
| `/multiverse mega overstay summon` / `clear` | brings the floor's Overstay Boss now / removes it |
| `/multiverse mega goal status` / `done` / `reset` | the floor's stairs goal |
| `/multiverse mega elite <trait> [trait] [trait]` | spawns an elite with chosen traits |
| `/multiverse mega squad wake` | wakes the nearest guaranteed squad |
| `/multiverse mega flight test` | shows what grounded you last (which source the check saw) |
| `/multiverse mega gate check <player>` | says whether the EP gate lets a player past floor 10 |
| `/multiverse mega layout plan` | prints the current floor's room graph (to compare with the pictures) |
| `/multiverse mega relic rebalance on\|off` | switches `relicRebalance2` live (no restart) |

## 2. Game rules and settings

| Name | Kind | Default | Old way |
|---|---|---|---|
| `animeMultiverseEarnedStairs` | game rule | true | false = free stairs |
| `animeMultiverseOverstayMinutes` | game rule | 15 (per band in `floors.json`) | 0 = off |
| `animeMultiverseDungeonNoFlight` | game rule | true | false |
| `nusmpEscapeRoomTeleportMastered` | game rule | true (owner to confirm) | false = nothing works |
| `nusmpEntryEp` | game rule | 50000 (owner to confirm) | 0 = off |
| `bossRosterV2` | server config | true | false = today's Decennial bosses |
| `layoutV2` | server config | true | false = today's generator |
| `guaranteedSquads` | server config | true | false = only the d20 roll |
| `elitesFromFloor1` | server config | true | false = from floor 401 |
| `djinnFromVaults` | server config | false | true = the 3 % chest Seal comes back |
| `djinnSourceRate` | server config | 1.0 | - |
| `randomRifts` | server config | false | true = random skip gates come back |
| `relicRebalance2` | server config | true | false = old relic numbers |
| `hiddenWorldsMax`, `escapeRoomsMax`, `overstayMaxAlive` | server config | 4, 20, 6 | - |

## 3. Tests

**Pure tests (JUnit):** `FloorCurveTest` (every curve only rises over floors 1-1000; weak-player cap on 1-10); `LayoutGraphTest` (connected, dead ends have 1 door, IN to OUT at least 4 doors, no two rooms touch); `StairsGoalTest` (timeout, broken goal counts as done); `OverstayTimerTest` (pauses in safe rooms for at most 2 min, resets on stairs, pauses in rooms and worlds); `EscapeRoomSafetyTest` (every case in `09` section 5 as a state machine); `FlightRuleTest` (reuses `FlightGuard` tests: restore rules); `BossSheetTest` (every boss has 6+ moves, tells of 8+ ticks, no shared move set, an ANTI_RUN and an ANTI_FLY move; the same checks `_tools/gen_pack.py` runs); `RelicRebalanceTest` (the old and new numbers of `relic_changes.json`).

**Self-tests (`SelfTests`, CI smoke):** prefixes `mega.roster2`, `mega.room`, `mega.hidden`, `mega.overstay`, `mega.goal`, `mega.flight`, `mega.layout2`. Add them to SMOKE_EXPECT.

**In the game (by hand):** each boss: roll early ten times, block, drink, stand far, fly (it must answer each). Each room: log out, die, restart the server, leave a player behind, break a block of the puzzle, and check the Release Rune. Flight: try every source in `09` section 1. Load: 20 test parties with a bot script, and watch `PerfProbe` and the tick time.

## 4. Advancements (rule 24)
Made through `tools/quests/spec_adv.py`, under the **existing tab of each series**. No new tabs. The titles are in-character quotes. Proposed:

| Tab | Advancement | Quote (title) | Description |
|---|---|---|---|
| Sword Art Online / Aincrad | Beat Illfang | "The first gate was paid for in blood" | Defeat Illfang on floor 10 |
| Sword Art Online | Beat Heathcliff | "So the shield could fall" | Defeat Heathcliff on floor 80 |
| Fairy Tail | Beat Erza | "You have the resolve of a guild" | Defeat Titania's echo |
| Fairy Tail | Beat Natsu | "I'm all fired up!" | Defeat Natsu's echo |
| Fairy Tail | Survive Fairy Law | "Fairy Law spares the friend" | Hide from Laxus's Fairy Law |
| Fairy Tail | Escape room: Guild Hall After Hours | "Show me your mark" | Rebuild the guild mark |
| Solo Leveling | The Statue of God | "Worship the god" | Clear the Temple of Commandments without dying |
| Solo Leveling | Igris | "Survive. Then kneel, or rule" | Defeat Igris by his neck |
| Solo Leveling | Jinwoo | "Arise" | Defeat the Shadow Monarch's echo |
| DanMachi | The Juggernaut | "The Dungeon has noticed you" | Kill an Overstay Boss |
| DanMachi | Overstay escape | "Run, adventurer" | Reach the stairs while the Juggernaut hunts you |
| Tensura / Reincarnated as a Sword | Zegion | "Master's labyrinth will not fall" | Defeat Zegion's echo |
| Tensura | Gozul and Mezul | "Both at once, fool" | Kill the twins within 20 s of each other |
| Overlord (or the D&D / dungeon tab if Overlord has none) | Ainz | "Your stay will be brief" | Defeat Ainz on Abyssal 100 |
| Made in Abyss (or the dungeon tab) | Ozen | "Not yet dead" | Pass Ozen's test |
| Magi | A Djinn room | "Are you worthy to be a king?" | Earn a Djinn Seal from a Djinn room |
| Magi | Judar | "Beat me first, idiot" | Defeat Judar |
| Shared dungeon tab | Earned stairs | "The stairs answer only the worthy" | Finish 10 floor goals |
| Shared dungeon tab | Grounded | "The dungeon's weight pulls you down" | Try to fly in the dungeon |
| Shared dungeon tab | All rooms | "Every lock has a key" | Solve 10 different escape rooms |

**Check first:** which series tabs exist today (`tools/quests/spec_adv.py`). Overlord, Made in Abyss and Goblin Slayer may not have one. Then use the shared dungeon tab rather than making new tabs (rule 24: keep tabs few), and every tab needs its background.
