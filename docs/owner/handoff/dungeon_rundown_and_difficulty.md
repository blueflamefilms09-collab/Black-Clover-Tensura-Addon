# The dungeon: how it works today, why it feels too easy, and what to research

**For:** the Claude who will research dungeon improvements. **From:** the owner, who says the dungeon is not hard enough.
**State:** release 7.22.0 (its dungeon code is the same as in 7.21.0). Everything here was read from the code, the data files and the docs. **Nothing was played or timed.** Numbers marked "calculated" come from the formulas and default settings; a server may have changed its own settings.
**Your job:** research, then propose. Do not build anything until the owner picks (section 8 says what to send back).

## 1. Short answer

The dungeon has a lot of content: 200 bosses, 400 monster designs, 1,000 room mechanics, 368 encounters. The problem is not a lack of things. These are the main reasons it feels easy:

1. **Monsters grow with the floor number only. Players grow with EP, magicules and gear.** Nothing compares the two.
2. **Ordinary floors can be skipped.** The stairs ask for no kills, key or quest.
3. **The hard parts start too deep.** Elite monsters with poise and super armour start at floor 401, and monster tiers are 200 floors wide.
4. **A strong player's boss fight is about as short on floor 1000 as on floor 10,** because a boss can lose 6 % of its health a second at any depth.
5. **Safety nets stack up.** Hits are capped, falls are rescued, sealed rooms can be released, and dying costs little.

The best fix is not "more health and damage". It is, in this order: **scale to the party's real power, make each floor ask for something, and bring the interesting monsters to floor 1.**

**One warning.** In 5.28.0 the owner had the dungeon made easier because "a player with 20,000 EP cannot live through the dungeons". Undoing that would break weak players again. New difficulty must follow the player's power or a step they choose.

## 2. How the dungeon works

### 2.1 The way in
- One **Gateway** stands in the Overworld (`/multiverse path gateway` points to it). It leads to **Floor 0, the Sanctuary**: safe, with a merchant, where players can build.
- From there two roads go on: **Holy** (floors +1, +2 ...) and **Abyssal** (floors -1, -2 ...), planned to 1,000 on each side. The default limit (`mega.maxSectors`) is 1,000 floors per party for **both roads together**. After clearing 1 floor of a road, the **Directional Lock** closes the other one.
- Each party (an FTB team, or a solo player) has **its own copy** of the floors. Floors are never re-rolled: a floor made once stays the same.

### 2.2 A floor
- About **28 rooms** (a boss floor has 8 more), built from room templates in about 27 themes.
- Aimed mix: 34 % corridors and links, 24 % combat, 20 % lore, 14 % puzzle or hazard, 8 % safe.
- An ordinary floor has at most 1 set-piece hall, 1 trial, 1 trap room and 1 puzzle room, at least 1 treasure room, and an extra Safe Zone. The way out is at least **4 doorways** from the way in.
- Up to **4 mechanics** per floor come from a library of 1,000 (floor modifiers, puzzles, hazards, combat gimmicks, risk and reward, boss rules, traversal, party).
- The dungeon's blocks cannot be broken.

### 2.3 Going on
- **Ordinary floor:** step on the forward stairs and you are on the next floor. The code checks only the Directional Lock and whether the next floor is built.
- **Every 10th floor is a boss floor.** Altar, Guardian, Mana Core, Gatekeeper door, vault with the **Crucible of Choice** (take one of up to 3 relics; the rest crumble and a catastrophe starts), then the stairs.
- Rifts can open near players and jump 3 to 5 floors. Rare pocket rifts lead to a hidden boss or a puzzle vault.

### 2.4 Where the fights come from

| Source | How it works |
|---|---|
| **Dungeon Master** | Every 5 s it rolls a d20 plus bonuses (depth, noise, darkness, party size) against 17. On a success it buys monsters from a budget. Then it waits 90 s (less when the party is loud, never under 20 s). At most **8 live monsters per party**. They appear 24 to 48 blocks away, after a warning cue. |
| **Squads** | Encounters form groups of 5 to 8: tanks, damage, flankers, healers, with a captain and morale. |
| **Room lockdown** | Treasure rooms and set pieces lock behind the party until the waves die; so do about a third of ordinary halls from floor 2. A cleared room stays cleared **for ever**. |
| **Ambush for rushers** | Leaving live monsters behind, moving over 8.5 blocks/s, teleporting or escaping a lockdown builds "heat", then a squad appears ahead. At most 3 per 10 minutes. |
| **Wandering bosses** | 10 % chance per check, at least 5 minutes apart, announced. They hunt by sight and hearing. |
| **Weekly twists** | 1, 2 or 3 shared monster twists, but only from floors 30, 70 and 100. |

### 2.5 Monsters
- 400 "Mob Foundry" designs, 80 per tier. Ten types: brute, skirmisher, archer, caster, assassin, tank, support, summoner, flier, charger. They have abilities with floor warnings.
- **Tier 1 is floors 1-200, tier 2 is 201-400,** and so on.
- **Elites** (a poise bar, super armour, a desperate phase under 30 % health) are tier 3 and up, so **floor 401+**. Before that only squad captains have them.
- Monster "minds" improve at floors 6, 16, 40, 100, 250 and 500: memory, alerting, flanking, regrouping, closing down, hunting.
- Monsters do not fight each other (`dungeonPassive`).

### 2.6 Bosses
- **200 named bosses,** one per 10 floors on each road, in 36 themed halls. Each has 2 to 4 phases, 1 or 2 lair actions, a signature move and helpers (at most 14 alive, 48 a fight). A phase change is 2 seconds of invulnerability.
- They also have a D&D layer: legendary resistances and actions, breath, frightful aura, and more.
- The arena seals. A wipe resets it after 12 seconds.
- Reward by level: special, rare, unique, legend, god, then genesis from level 93.

### 2.7 Survival, death and rewards
- **Rests:** a short rest is 10 s for 40 % health and magicules (3 per long rest). A long rest is 30 s for everything, every 5 minutes, with a small ambush chance. Outside safe rooms, natural healing runs at a quarter.
- **Death:** I found no dungeon penalty of its own (item loss follows the world's rules). The deepest floor is remembered, so the Gateway takes you back there. The mode ladder adds up to 120 s of weakness.
- **Falling into the void** costs 4 damage and puts you back.
- **Sealed rooms:** a release rune appears after 60 s, and any seal opens after 10 minutes (boss arenas have their own longer limits).
- **Rewards:** quests on every non-boss floor give stat points (up to 30 per stat, only active in the dungeon) or Shadow Cores that raise up to 3 minions. Also graded gear, boss relics, and first-clear prizes with a 15-minute par time.

### 2.8 The mode ladder (7.18.0)
Each player picks Normal, Trial, Purgatory, Abyss or Hell. Foes hit x1 / 1.25 / 1.5 / 2 / 2.5; your hits do x1 / 0.9 / 0.8 / 0.7 / 0.6; more drops. It changes numbers only. No floor, monster or boss move depends on it.

## 3. The real numbers (calculated, default settings)

An average Foundry monster spawned by the Dungeon Master (before its type's multiplier), and the Guardian:

| Floor | Monster health (with the x2.5 buffer) | Monster hit | Boss health (effective) | Boss base hit |
|---|---|---|---|---|
| 1 | 60 | 3 | - | - |
| 10 | 80 | 4 | 1,660 | 29 |
| 50 | 186 | 7 | 7,260 | 96 |
| 100 | 224 | 10 | 14,260 | 150 (the cap) |
| 200 | 294 | 12 | 28,260 | 150 |
| 400 | 550 | 22 | 56,260 | 150 |
| 1000 | 2,786 | 87 | 140,260 | 150 |

What players bring:

| Player | EP multiplier (mastered skill) | Late-game multiplier (max magicule) | Together, when both are at that level |
|---|---|---|---|
| 1,000 | x1 | x1 | x1 |
| 100,000 | x6 | x2.25 | x13.5 |
| 1,000,000 | x8.5 | x3.5 | x30 |
| 10,000,000 | x11 | x4.75 | x52 |

Grimoire spells get another x1.75. Weapon hits run from 20-30 (normal) to 260-350 (genesis), and Djinn weapons do 2,000 or more a swing.

**What this means.** A 20-damage spell from a 1M player does about 600. That kills an average monster in one hit on every floor down to about 400. Its answer is a 22-damage hit.

## 4. Why it feels too easy

Ordered by how much I think each one matters.

1. **No link between player power and floor.** See section 3. A strong player walks through hundreds of floors that were tuned for someone else.
2. **Floors can be skipped.** Lockdowns only catch those who enter the locked rooms. The rusher ambush is the only answer, and it is capped.
3. **The growth is slow, then halved.** The depth bonus reaches half its maximum at floor 300. `dungeonEase` 0.5 halves it, and Dungeon Master and Foundry monsters get half of that again.
4. **The good monster design is out of reach.** Elites from 401, twists from 30, smart behaviour from 16 to 500. Most players may never see them.
5. **Bosses have a shortest fight, and it is short.** Losing 6 % a second (9 % in the last phase) means about **14 seconds** at least, plus armour, 2 s per phase change and any second life. Floor depth does not change this. More boss health only slows weak players.
6. **Boss base damage stops growing at about floor 82,** at 150.
7. **The hit cap is softer than it looks.** One monster hit is limited to 30 % of your health (boss 50 %), and this is applied **before** your armour reduces it. It also runs after the mode ladder, so on Hell the big hits are still capped at the same 30 % and 50 %.
8. **The Vital Strike undoes the health buffer.** Any hit worth 18 % of a monster's health removes at least 35 % of it.
9. **Few enemies, long breaks.** 8 alive at most, 90 s between encounters, and a warning first. One area spell can end it.
10. **Little to lose.** Full heal every 5 minutes, falls rescued, no run to fail, deepest floor kept.
11. **Floors do not change.** Same layout, and cleared rooms stay cleared, so going back is a walk.

## 5. Settings to try now (no new build)

In `world/serverconfig/anime_multiverse/`. **These hit weak players too.** Copy the folder first, change one group at a time, and play the same floor before and after.

| File `anime_multiverse/labyrinth-...-server.toml` | Setting | Now | Try |
|---|---|---|---|
| `mega-depth` | `dungeonEase` | 0.5 | 1.0 |
| `mega-depth` | `hitCapShare` / `bossHitCapShare` | 0.30 / 0.50 | 0.45 / 0.70 |
| `mega-depth` | `mindFloors` | 6,16,40,100,250,500 | 2,5,10,20,40,80 |
| `mega-enc` | `encounterDc` | 17 | 14 |
| `mega-enc` | `baseCooldownTicks` | 1800 | 900 |
| `mega-enc` | `maxLiveMobsPerParty` | 8 | 12 (more server load) |
| `mega-foundry` | `eliteTier` | 3 | 1 (makes **every** Foundry monster an elite: a test, not a final value) |
| `dnd` | `vitalExecute` | 0.35 | 0.20 |
| `mega-safe` | `longRestCooldownTicks` | 6000 | 18000 |

For bosses, `anime_multiverse/boss-budget-server.toml` has `dpsCapFraction` (0.06; 0.03 would double the shortest fight). **It changes every boss of the mod,** not only the dungeon's.

## 6. Ideas for big improvements

My proposals, not decisions. "Cost" is my guess at server load. Every idea needs an off switch, an admin command and a game rule where one makes sense (CLAUDE.md).

### First: the three that change the most

**A. Floors that measure the party ("Threat Match").**
When a party enters a floor, work out one power number from EP, max magicule and gear. Compare it to the floor's recommended power, shown on the floor card.
- Stronger than the floor: monsters gain health, armour, better minds and elite affixes. Raise damage much less.
- Weaker than the floor: today's numbers. Never harder than now.
- Limit the match (say 70 % of the power gap) so getting stronger still feels good.
- Reward follows the matched level, or strong players will feel punished.
- Cost: low. One calculation per party per floor, used when a monster spawns.
- Risk: strong and weak friends in one party. Research how other games solve this.

**B. Stairs that must be earned.**
Seal the forward stairs until the floor's goal is met. Rotate goals so it is not always "kill everything": hunt a marked elite, carry a key through ambushes, hold a point, break three seals in any order, escape a stalker, solve the floor's puzzle under pressure.
- The floor quests and mechanics already exist and could become the lock.
- Must keep a way out for stuck parties, as `/dungeon unstuck` does now.
- Cost: low. One saved flag per floor.

**C. Elites and affixes from floor 1.**
One elite in some encounters early, more with depth. Each has 1 to 3 readable affixes that change **how** you fight, not just its health: shields its allies until killed, explodes on death, punishes standing still, reflects the element used twice in a row, links health with a partner.
- Reuse the poise, telegraph and weekly twist systems. Also narrow the tiers from 200 floors to about 25-50.
- Cost: low to medium. Cap elites alive per party.

### Next: make fights and runs better

**D. Dungeon steps tied to the mode ladder.** Each step adds something new, not only numbers: Trial adds an affix, Purgatory gives bosses a new move, Abyss limits rests, Hell adds a hunter. Let the hit cap rise by step (for example 30 / 40 / 50 / 65 / 80 %) so danger is a choice.

**E. Bosses that test skill.** Give the dungeon's bosses their own shortest fight time that grows with depth (15 s on floor 10, 2-3 minutes at 1000). Add phase gates that need an action: break a channel, split the party, use the arena, interrupt a cast. Add an enrage timer. Raise the 150 damage cap for deep floors. CLAUDE.md and the boss docs ask for moves that fit each character, so do not give all 200 the same new set.

**F. Squads that answer strong players.** Healers that must die first, casters that silence, grabbers for fliers, spread formations against area spells, anti-blink zones. Use a few at a time and always warn, so no build is shut out.

**G. Expeditions with stakes.** An optional run: pick a modifier, go down several floors, and loot stays "unsecured" until you leave through an exit. Dying loses part of the **unsecured** loot, never gear you came with. Going deeper raises both reward and risk.

**H. Attrition.** On higher steps, long rests need a cleared Safe Zone and are limited per 10 floors. The dungeon grows more alert the longer you stay.

### Later: reasons to come back

**I. Floors that change.** Repopulate cleared floors weekly, with new modifiers and encounters in the same layout (new layouts would cost disk space: see `dungeon_storage.md`).
**J. Weekly challenge floor** with fixed rules, a timer and a leaderboard.
**K. Traps and puzzles with teeth.** Combine them with fights, and make failing cause a fight or a harder route instead of a small hit.
**L. A nemesis.** A monster that kills a player gets a name, a rank and an affix, and hunts that party later.

### Needed for all of it: measuring
**M. Balance log and simulator.** Record time to kill, damage taken, deaths, floor time and party power per floor. Add an admin command that prints the expected fight for a given EP and floor. Without this, every tuning step is a guess. Small to build, and I would do it **first**.

**Suggested order:** M, then A, B, C together, then D and E, then the rest.

## 7. Questions to research

Give sources. For anime and manga facts, use the English wiki first and Japanese sources if that is thin (CLAUDE.md rule 10).

1. **Matching player power:** how do World of Warcraft (Mythic+ and Timewalking), Diablo (Greater Rifts, The Pit), Guild Wars 2 (level scaling) and Path of Exile do it? What did players hate? How do they treat parties with mixed levels?
2. **Affixes:** which ones are seen as fair and fun, and which were removed, and why? List 20-30 that would work in Minecraft.
3. **Minecraft dungeons:** Vault Hunters, Dungeons and Dragons-style packs, Apotheosis elites and gateways, When Dungeons Arise, Hypixel SkyBlock Dungeons. What keeps strong players challenged? What did it do to server speed?
4. **Stopping floor skipping** without boring "kill all" rules.
5. **Boss fights against players who do huge damage:** phase gates, damage caps, enrage, stagger bars. Which feel fair? What fight length do players like, solo and in a group?
6. **Death penalties and extraction:** Hades, Dark and Darker, Vault Hunters, Souls games. Where is the line between tense and annoying?
7. **Anime dungeons:** the Dungeon and its floor bosses in DanMachi, the floors of Sword Art Online, gates in Solo Leveling, dungeons and Djinn trials in Magi, Black Clover's dungeons, Tensura's labyrinth under Tempest. What rule makes each one dangerous, and can it become a floor rule here?
8. **Enemy groups against flight, blinking, area spells and summons:** good examples, fair counters.

## 8. What to send back

One file, `docs/owner/handoff/dungeon_difficulty_research.md`, in plain, short English:
- The 5 best ideas, ranked. For each: what the player sees, how it works with the systems above, expected effect, server cost, risk, size (small / medium / large), and sources.
- For idea A: a formula, with a table for players of 1k, 20k, 100k, 1M and 10M EP on floors 1, 10, 50, 100 and 500. **The 20k player must not be worse off than today.**
- A list of affixes and floor goals, ready for the owner to tick.
- What you could not confirm.

Rules: read `CLAUDE.md` first. Do not build, delete or change versions. Do not propose removing Black Clover, Beast Will, Djinn or relics. Do not add a second system where one exists: check section 2 first.

## 9. Questions for the owner

1. How much EP do your players have, and which floors feel too easy?
2. Is it easy because monsters die too fast, because they do not hurt, or because you can run past them?
3. Solo or in parties?
4. Should the dungeon follow the player's power by itself (A), or should players choose harder steps (D), or both?
5. May dying cost something? If so: loot from that run, time, or progress on the floor?
6. How long should a normal floor and a boss fight take?
7. Has your server changed any of the settings in section 5?

## 10. Where things are

Code is under `src/main/java/com/newuniverse/nusmp/`, data under `src/main/resources/data/anime_multiverse/mega/`.

| Topic | Code | Docs in `docs/labyrinth/` |
|---|---|---|
| Stairs, travel | `labyrinth/mega/travel/StairTravel.java`, `MegaTravel.java` | `mega_v2.md`, `mega_v2_gen2.md` |
| Encounters | `labyrinth/mega/enc/EncounterDirector.java`, `EncounterRoll.java`, `EncounterSpawner.java` | `mega_enc.md` |
| Depth growth, hit cap | `labyrinth/mega/enc/DepthRules.java`, `DepthMobs.java`, `DungeonHitCap.java` | `depth.md` |
| Monsters, elites | `labyrinth/mega/foundry/FoundryScaling.java`, `labyrinth/mega/poise/` | `foundry.md`, `poise_desperation.md` |
| Lockdown, rusher ambush | `labyrinth/mega/lockdown/` | `lockdown_ambush.md` |
| Squads | `labyrinth/squad/` | `squads_and_loot.md` |
| Guardian, 200 bosses | `labyrinth/mega/guard/GuardianScaling.java`, `labyrinth/mega/decennial/` | `mega_guard.md`, `decennial_bosses.md` |
| Boss damage-per-second cap | `boss/budget/` | |
| Health buffer, Vital Strike | `labyrinth/dnd/vital/` | `f3_vital.md` |
| Rests, seals | `labyrinth/mega/safe/`, `labyrinth/mega/lock/` | `mega_safe.md` |
| Room mechanics | `labyrinth/mega/mechanics/` | `mechanics.md` |
| Player damage | `balance/BalanceLaw.java`, `LateGameScaling.java` | `docs/damage_scaling.md` |
| Mode ladder | `modeladder/LadderRules.java`, `ModeLadder.java` | `docs/mode_ladder.md` |
