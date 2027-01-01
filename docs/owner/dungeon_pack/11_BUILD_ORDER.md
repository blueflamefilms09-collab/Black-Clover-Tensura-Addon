# 11 - Build order

Small slices, one release each, most useful first. Each slice: new vs replaced (rule 5), a setting that brings the old way back, pure tests + a self-test, admin commands (rule 23), advancements where it is content (rule 24), and a worst-case cost line (rule 11).

| # | Slice | Release kind | New / Replaces | Old way back | Rough size |
|---|---|---|---|---|---|
| 0 | **Balance log** (done: 7.23.0, local commit `20a3664a1`, not pushed, never compiled) | minor | New | `balanceLog = false` | done |
| 1 | **Threat Match** (research doc section 4) | minor | New | `threatMatch = false` | small: one formula, hooked where monster health and damage are set |
| 2 | **Floor curve + training cap** (`02` section 1) | minor | Replaces nothing (adds on top) | `floorCurve2 = false` | small |
| 3 | **Earned stairs**, 6 goals (`02` section 4) | minor | Replaces the free stairs | `animeMultiverseEarnedStairs = false` | medium: StairTravel gate + 6 goal kinds on existing systems |
| 4 | **No flying** (`09` section 1, reuses `FlightGuard`) | minor | New | `animeMultiverseDungeonNoFlight = false` | small |
| 5 | **Guaranteed squads + elites from floor 1** (`05`) | minor | Replaces "elites from 401" and lowers the DM's extra cap 8 to 4 | `guaranteedSquads = false`, `elitesFromFloor1 = false` | medium |
| 6 | **Overstay timer + the Juggernaut** (`04` part 1 #4) | minor | New (reuses the Juggernaut VFX and heart item) | `animeMultiverseOverstayMinutes = 0` | medium: one boss + a timer |
| 7 | **Escape-room engine + safety + the first 4 rooms** (`06` part 1, `09`) | minor | Replaces "puzzles pay normal loot" for puzzle doors; the 29 puzzle types stay as open puzzles | `escapeRooms = false` | large: lock-in, watchdog, logout/restart handling |
| 8 | **Puzzle door results + Djinn source change** (`08`) | minor | Replaces the random skip-gate rifts and the 3 % vault Seal | `randomRifts = true`, `djinnFromVaults = true` | small |
| 9 | **Layout V2** (`03`) | minor | Replaces the generator for NEW floors only | `layoutV2 = false` | large |
| 10 | **Boss group 1:** Illfang, Erza, Natsu, Lucy, Goblin Champion, Gozul and Mezul (Blockbench models first, owner preview) | minor | Replaces Decennial levels 1-4 on both roads | `bossRosterV2 = false` | large (models, rule 18 preview) |
| 11 | **Hidden worlds engine + the Statue of God + Igris** (`07`) | minor | New | `hiddenWorlds = false` | large |
| 12 | **Boss group 2:** floors 50-100 (both roads) | minor | Replaces Decennial levels 5-10 | same | large |
| 13 | **Mini bosses** (12) | minor | New | `miniBosses = false` | large |
| 14 | **The other 20 escape rooms**, in 4 releases of 5 | minor | New | per room id | medium each |
| 15 | **Other Overstay Bosses and hidden worlds** | minor | New | same settings | medium |
| 16 | **Relic rebalance** (`08`, `relic_changes.json`) | minor | Replaces numbers only | `relicRebalance2 = false` | small, but **only after the owner's yes per relic** |
| 17 | **The 50,000 EP gate** (`02` section 6) | minor | New | `nusmpEntryEp = 0` | small, **last**, after Threat Match is tuned with balance-log data |

**Why this order.** The balance log first, to measure. Then the cheap changes that make the dungeon hard (Threat Match, curve, stairs, no flying, squads). Then the systems that need art (bosses, rooms). The EP gate comes last, because it locks players out and should only come once the data says the floors are right.

**Before every slice:** tell the owner in plain words what will be built (rule 12), show previews of new models and UIs (rules 18, 26), and run the full test sweep.
