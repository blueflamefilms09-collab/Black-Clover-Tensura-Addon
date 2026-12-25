# 09 - Rules and safety

## 1. No flying in the dungeon

**The rule:** nobody flies anywhere in `mega_dungeon` (floors, hidden worlds, escape rooms). Admins in **creative or spectator** are not affected **(owner to confirm)**. Setting: `dungeonNoFlight` (true), plus `dungeonNoFlightCreative` (false = creative is exempt).

**Reuse what exists.** The mod already has **`boss/god/FlightGuard.java`**, the pure class that keeps players grounded in Lucifero's arena. It already handles the hard part: giving flight back correctly to every system that grants it, and not turning a timed-out Djinn flight into permanent flight. The dungeon reuses it per player: the same record, and the same "re-asserted / short stay / inherent" restore rules, with the dungeon dimension as the "arena".

### Every way to fly that was found

| Source | Where (code or id) | Kind |
|---|---|---|
| Vanilla creative / spectator | game mode | inherent (exempt if set) |
| Vanilla elytra (gliding) | `isFallFlying` | glide: stopped (the elytra is still worn, gliding is cancelled) |
| Vanilla riptide trident in rain | movement | not flight; allowed (no rain in the dungeon) |
| Vanilla levitation effect | effect | allowed, but short; the Grappler trait answers it |
| Tensura **Flight** skill | `tensura:flight` | skill flight |
| Tensura **Air Flight** | `tensura:air_flight` | skill flight |
| Tensura **Gravity Flight** | `tensura:gravity_flight` | skill flight |
| Tensura **Gravity Manipulation / Domination** ("fly without hindrance") | `tensura:gravity_manipulation`, `tensura:gravity_domination` | skill flight |
| Tensura winged races (Harpy, dragon kin...) | `tensura:arpy` and others | race flight |
| Tensura **Winged Shoes** item | `tensura:winged_shoes` | item flight |
| Djinn Full Equip / Maso flight | `relics/djinn/DjinnEngine.java` (mayfly + saved flag) | relic flight |
| Relic waves 2, 3, 5, 6, 7, 11, 14, 15 (wings, dragon, feet relics) | `relics/wave/Wave*` (mayfly) | relic flight |
| Devil contracts | `devil/DevilContracts.java` | contract flight |
| Saiyan flight (Bukujutsu) | `saiyan/SaiyanFlight.java` | skill flight |
| Kamui | `skill/KamuiSkill.java` | skill flight |
| Mephisto pact | `skill/PactMephisto.java` | skill flight |
| Summoner moves (riding / flight) | `skill/SummonerMoveRunner.java` | skill flight |
| Jibril (Veldanava) | `entity/veldanava/skills/JibrilState.java` | skill flight |
| Mana Zone flight | `mana/zone/ManaZoneManager.java` | zone flight |
| Grimoire books with flight moves (Air, Wind, Light, Gravity...) | `book/*` | mostly short dashes; any mayfly they set is caught by the same check |

The check does not need this list to be complete. It reads the player's `mayfly` / `flying` flags and elytra gliding every 10 ticks, so a source added later is caught too. The list is there so testers know what to try.

**What the player sees when it is blocked:**
- The chat line (once per minute): *"The dungeon's weight pulls you down."*
- Slow Falling for 3 s (never fall damage).
- A soft grey "weight" particle around the feet for 1 s.
- The flight skill or relic stays on, so it still works the moment you leave the dungeon.

**Cost:** one flag check per dungeon player every 10 ticks. That is nothing.

## 2. No teleporting (escape rooms and hidden worlds only)
Teleporting is allowed on ordinary floors, where the rusher ambush already answers it. It is blocked **only inside an open escape room or a hidden world**:
- **Blocked:** `/tpa`, `/home`, `/spawn`, `/back`, ender pearls, chorus fruit, every Tensura spatial skill (`spatial_motion`...), mod blinks and teleports, rift travel, Kamui.
- **How:** the existing NeoForge teleport events (`EntityTeleportEvent` and the command event) are cancelled for players flagged as in a room or world. Pearls are cancelled at throw.
- **Fully mastered teleport skills** still work in **escape rooms** (not hidden worlds) **(owner to confirm)**. "Fully mastered" = the skill's mastery is at maximum (Tensura's mastery value). A mastered teleport inside a room counts as leaving and **forfeits** the room's reward.
- `/dungeon unstuck` works after a 2-minute wait standing still. Admins: `/multiverse room free <player>`.

## 3. The 50,000 EP gate
See `02` section 6. In short: the gate is on the stairs from 10 to 11, players who are already deeper are grandfathered, each party member is checked on their own, and the setting is `entryEp`.

## 4. Lock-in (escape rooms)
- The room's **one door** closes 10 s after the first player enters, or when the last party member in the doorway steps in.
- Party members who are outside can **knock** (use the door) to be let in during the first 60 s. After that the room is closed to them.
- When the room is solved, the door opens for 60 s for everyone.

## 5. "What if a player..." (all escape rooms, hidden worlds and boss arenas)

| What if a player... | Then |
|---|---|
| logs out inside an escape room | is saved as "in room X". On login: put back at the inside door if the room is still open, otherwise at the floor entry |
| logs out inside a hidden world | is taken out. On login: at the floor entry |
| logs out in a sealed boss arena | today's rule (the arena resets on a wipe; on login they are at the arena door, outside) |
| dies in a room or world | respawns at the floor entry **with all items** |
| is the last one alive inside | the room or world goes on until they solve it, die, or time runs out |
| is left behind when the others solve it and leave | the door stays open 60 s; after that the room resets, and they are put at the door outside (never inside a closed room) |
| sits idle (AFK) in a room for 5 minutes | is moved out to the door; the room goes on for the others |
| crashes, or the server restarts | rooms and worlds are never saved half-solved; on start they are all reset, and flagged players go to the floor entry |
| finds a broken puzzle | the watchdog: no progress for 4 minutes = the Release Rune appears (out, no reward, no fail price); a hidden world counts the broken rule as kept after 60 s |
| runs out of time | the fail price once, then the door opens |
| uses `/dungeon unstuck` | after 2 minutes standing still: out, no reward, no fail price |
| is in a party where someone is under the EP gate | that player stays on floor 10; the party is told |
| tries to fly | grounded (section 1) |
| tries to teleport in a room | blocked (section 2), unless a mastered skill and the owner allows it: then they leave and forfeit |
| gets the Overstay Boss while in an escape room | the Overstay timer **pauses** inside escape rooms and hidden worlds (it cannot enter them); it resumes outside |
| keeps a hidden world door "found" but never goes in | the door forgets after 30 minutes |
| an admin wants to free them | `/multiverse room free <player>` or `/multiverse hidden free <player>` (section in `10`) |

**Nobody can be stuck for good:** every room and world has three ways out besides solving it: the time limit, the Release Rune, and `/dungeon unstuck`. Admins have a fourth.
