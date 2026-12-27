# No skipping (7.34.0)

From the owner's dungeon pack (`docs/owner/dungeon_pack/`, file 02). Four parts, each with its own off switch.

| Part | Rule | Off switch |
|---|---|---|
| No flying | Nobody flies in the Mega-Dungeon (skills, wings, relics, elytra). A flyer floats down, no fall damage. Creative and spectator may fly. Flight comes back on leaving. | game rule `animeMultiverseDungeonNoFlight`, setting `noFlight` |
| Earned stairs | The stairs on are sealed until the floor's goal is done. Back is always free. They open by themselves after 10 minutes spent on the floor. Not on boss floors. | game rule `animeMultiverseEarnedStairs`, setting `earnedStairs` |
| Squads always there | Fixed rooms per floor always hold a squad of the usual size. A room that can seal seals, the others fight with open doors. Beaten rooms stay beaten. | setting `guaranteedSquads` |
| Elites from floor 1 | The first of those squads are led by an elite: lasts 2.5x longer, hits 1.3x harder, poise bar and desperate phase. | setting `elitesFromFloor1` |

Settings: `anime_multiverse/labyrinth-mega-depth-server.toml`, section `[noSkipping]` (also `eliteHealth`, `eliteDamage`, `stairsOpenAfterMinutes`).

| Floors | 1-10 | 11-50 | 51-100 | 101-200 | 201-400 | 401-700 | 701+ |
|---|---|---|---|---|---|---|---|
| squad rooms | 3 | 4 | 5 | 5 | 6 | 6 | 7 |
| with an elite | 1 | 2 | 2 | 3 | 3 | 4 | 4 |
| goals | 1 | 1 | 1 (2 on every 5th) | 2 | 2 | 2 | 3 |

**Goals** (chosen from the floor's seed, only those the floor can offer): defeat the marked elite; find the floor key (glows, in the room farthest from both stairs); hold the marked room for 45 seconds; beat two squads. The pack's three seals, floor puzzle and monster rex are not in.

**Why the elite numbers are not on the health bar:** other rules of the mod read a maximum health of 300 or more as "this is a boss". Like Threat Match, the hit is divided and the bar goes down slower.

**When is an open squad beaten?** When none of it is left and at least half of it was killed. A squad that was swept away because the party ran off comes back when somebody walks in again.

**Old worlds:** a floor is already open when the floor after the next exists (its party has been on).

**Code:** `mega/goal/` (`StairsGoal` and `GoalText` pure, `DungeonGoals`, `GoalData`, `DungeonFlight`, `GoalCommand`), `mega/lockdown/SquadRooms` (pure) and `GuaranteedSquads`, `mega/enc/FloorElite`. Gate: `StairTravel.use`.

**Admin** (permission 2): `/multiverse mega goal status | done | reset | squad | elite`.

**Worst-case cost:** flight 4 checks a second per player in the dungeon, an abilities packet only when a source switches flight on again (at most 4 a second for that player). Goals once a second per floor with players on it (a few distance checks, one item entity near the key). A squad is 5 to 8 monsters, once per room, only when a player walks in: at most 7 rooms per floor, never by themselves. Elites two tag lookups per hit.

**Self-tests:** `mega.goal`, `mega.flight`. **Test:** `StairsGoalTest`.

## 7.62.0: the key moves, the answers are hidden
- **Floor Key:** up to six rooms far from both stairs can hold it. Every `keyMovesEveryMinutes` (2; 0 = never) it goes to another one, unless a player is within 16 blocks. Admin: `/multiverse mega goal key`.
- **Plate puzzles:** the stone beside the plates is blank; two stones in other rooms of the floor carry half of the order each (`trap/HiddenAnswers`, setting `hiddenAnswers`). They are placed on the first look and removed when the puzzle is solved. Never in a treasure room; a floor without a fitting place keeps the readable stone. Admin: `/multiverse mega goal answers`.
- **Which puzzle room comes:** the open galleries (29 kinds) weigh 25 each, plate rooms 2 to 6 (before: 11 against 9 to 20). A kind never comes twice on a floor (`repeatDecay` 0). Only floors built from now on.
- **Rifts:** one roll per floor every `rollMinutes` (15) instead of one per player every 90 seconds, and none on arriving or after a death.
- **Cost:** a key move is one item removed and one placed; answers are two blocks a puzzle, eight places looked at per click.
