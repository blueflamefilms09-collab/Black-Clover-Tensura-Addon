# Takeover system and skill reworks

Design only, 2026-12-16. Nothing here is coded or tested in game.
Tags: **[jar]** read from class/method names, text or config of the jar; **[inferred]** my reading of those names, not confirmed from code; **[mod]** seen in our 5.49.1 source; **[design]** ours.

## 1. Rules on other people's work

| Mod | Licence found | What we do |
|---|---|---|
| TR Nightmares 1.0.6.6 | jar says MIT; CurseForge and Modrinth pages say **All Rights Reserved** | follow the stricter one: no code, text, icons or names. Ideas only. **Not a dependency**, no soft link either |
| Tensura 2.0.1.4 | All Rights Reserved, no reuse of assets or derivatives without permission | it **is** our dependency: call its registered skills and public methods; write our own class, name, text and icon. Copy no code or textures |

Method bodies of Nightmares were not decompiled. If you want their real code, ask the authors; written permission settles it. (Not legal advice.)

## 2. How Nightmares does its takeover

Skill *Auto Battle Mode* (modes Copilot and Control) and *Ego Management* (mode Awaken).

- It is **not** driving your body. It spawns a **stand-in**, a Tensura `CloneEntity` marked with the owner's UUID, and moves the player's view to it (`spawnAwakenClone`, `syncPlayerPov`, `restorePlayerPov`) [jar names, inferred].
- The stand-in has a fight brain with five states: approach, pressure, defensive, retreat, finisher, each held a minimum of 3 to 5 ticks so it does not flicker [jar].
- It builds a list of usable skills, scores them against the target, remembers what it used last, notices when damage has stalled, dodges projectiles, and has special answers for bosses [jar names].
- It says its plan out loud before a fight and rates itself afterwards [jar names].
- Session state is stored in tags on the player and the clone; the wiki says you must **rejoin the world** to leave.

**Worth learning from:** the five states with minimum hold times, the damage-stalled check, the spoken plan. **Worth doing better:** leaving at any time, no stuck state, no second body carrying a copy of your gear.

## 3. Our version: one brain, two bodies [design]

### 3.1 Parts

| Part | Job |
|---|---|
| `TakeoverSession` | one per player UUID, in memory only: who drives, end tick, target, state, last action. **Never saved**, so a rejoin or crash can never leave you stuck |
| `TakeoverBrain` | pure logic, no Minecraft types: takes a snapshot (distances, health shares, usable skills), returns one intent. Unit-testable |
| `Body` (two versions) | **Own body:** the real player. **Stand-in:** a Tensura clone or the Shishou entity |
| `TakeoverNet` | server to owner: steering intent. Client to server: "give it back" |

### 3.2 Which body for what

| Use | Body | Why |
|---|---|---|
| **Authority Transfer, Control** | own body | your real health, mana, armour and cooldowns; nothing to duplicate; death is simply death |
| Copilot | own body, no steering | she only casts support skills |
| Shishou fighting alone | his existing entity | already in the mod |
| Shadow Regent, Puppeteer (section 5) | stand-in | you stay free while it fights |

### 3.3 Own body: how it moves

A player's movement belongs to their own client, so the server cannot simply walk them.

1. Server brain runs every 10 ticks (5 while Unleashed) and sends one small intent: direction, strafe, jump, look target.
2. The owner's client feeds that into normal movement input and turns the view at most 25 degrees per tick. Vanilla movement checks stay on.
3. Attacks and skills are run **by the server**: a normal player attack when in reach and the swing is charged, or the skill's own press / hold / release calls. The mod already does this for mobs in `TensuraCaster` [mod]; it takes a `Mob`, so a player version is needed.
4. If the client has not moved as told for 40 ticks, the server ends the session.

### 3.4 Fight loop

| State | When | Does |
|---|---|---|
| Approach | target out of range | close in, or stay at range if a ranged skill is ready |
| Press | in range, healthy | best-scoring attack |
| Guard | health below 50% or big attack coming | barrier, step aside |
| Withdraw | health below 25% or 4+ enemies within 6 blocks | move away, heal |
| Finish | target below 20% | strongest ready skill |

- Hold a state at least 5 ticks; Guard and Withdraw may interrupt anything.
- Skill score = expected damage x chance to land, minus mana share, minus 30% if used last time. If the target lost no health in 100 ticks, ban the last skill for 200 ticks and try another type.
- Target search: at most once per 10 ticks, 24 blocks, 32 candidates, 3 sight checks.

### 3.5 Hard limits

She **never**: breaks or places blocks, opens containers, drops or trades items, eats, enters portals, uses summon, transform, teleport-home or sacrifice skills, or any skill not ticked on the **Orders** screen.
She **never attacks** allies, tamed animals, villagers, or players (except one who hit you within 10 s, and only if the server allows PvP).
Before each step she checks 3 blocks ahead for lava, fire and drops over 3 blocks.

### 3.6 Leaving

Press the mode again, or hold any movement key for 0.5 s. It also ends on: time up, no Authority, death, logout, dimension change, spectator mode, a cutscene, the sword leaving your hands, or the silence stage.
Every path goes through **one** `end(reason)` method that clears the session and tells the client. The client also clears itself on logout.
Ending never heals, refunds or moves you. Cooldown 60 s after a full run.

### 3.7 Config

`takeover.enabled`, `takeover.control.enabled`, `takeover.maxSeconds` (30), `takeover.allowPvpReply` (true), `takeover.maxSessions` (10 per server), `takeover.skillDenyList`.

### 3.8 Tests before release

Leave by each of the 11 exits; log out mid-session and rejoin; die mid-session; two players at once; high ping; standing on a cliff and beside lava; keep-inventory off; a client that ignores the intents.

## 4. Nightmares ideas worth a version of our own

211 unique, ultimate and extra skills were listed and their descriptions skimmed. These suit the mod best. Names and rules are ours.

| Our skill | Idea behind it | How ours works |
|---|---|---|
| **Second Opinion** | an inner voice that argues back | System Lady and Shishou comment on your plan; see `SHINSO_SPEECH_AI.md` |
| **Marionette Hour** | possess a mob and steer it | 20 s in a weakened non-boss mob's body; pain over 30% of its health throws you out. Uses section 3 |
| **Covenant Beast** | one named, bound partner | bind one tamed creature; it returns from death after 10 min and learns one of your skills per 10 levels |
| **Grudge Ledger** | stronger against what beat you | each foe type that killed you adds 4% damage against it, at most 20%; winning clears the page |
| **Checkpoint Heart** | auto-save and rewind | stores health, mana and position every 10 s; once per 20 min a killing blow rewinds you up to 10 s. Never items, so nothing can be duplicated |
| **Arrow of Direction** | control of direction | for 4 s, projectiles that reach you turn back at half damage; melee pushes slide off |
| **Equal Exchange** | alchemy with a fair price | turns blocks into same-value blocks from one table; no gain loops, a test proves it |
| **Frame Dancer** | moving in planned frames | mark 6 points, then dash through them striking; each blow 15% stronger |
| **Thread Allocator** | doing several things at once | hold two toggle skills at full effect, then rest for the same time |
| **Workshop Mind** | taking machines apart | break an item into parts and a 5% chance at its recipe |
| **Kindness of Giving** | making passive blessings | craft up to 3 small blessings and give them to allies; they end when the giver logs out |
| **Covenant of the Pack** | a pack that strengthens you | each living companion gives 2% to one stat, at most 16% |
| **Story of the Land** | a world map ability | reveals only places you have visited; travel to marked ones at a mana cost per 100 blocks |
| **Quiet Verdict** | an executioner who makes no sound | below 15% health, non-boss, after 5 s unseen: one silent strike |

**Skipped:** direct copies of named Nightmares skills, anything that deletes player skills permanently, and unlimited instant kills.

## 5. New skills merged from Tensura's own

We ship one skill of our own that calls the Tensura skills named here. Ids are from the 2.0.1.4 jar.

| Our skill | Built from | Result |
|---|---|---|
| **Strategist's Crown** | `great_sage` + `commander` + `heavenly_eye` | mark a target: allies focus it, see it through walls for 8 s and hit 10% harder |
| **Thousand-Step Guard** | `observer` + `seer` + `instant_move` | one automatic side-step every 6 s, then your next hit is a critical |
| **Shadow Regent** | `body_double` + `shadow_motion` + `shadow_bind` | a shadow copy fights for 20 s; press again to swap places |
| **Devourer's Forge** | `predator` + `degenerate` + `godly_craftsman` | eat a weapon, move one of its enchantments to the one you hold |
| **Mirror Bastion** | `multilayer_barrier` + `reflector` + `guardian` | shields allies within 8 blocks; 25% of absorbed damage returns as one wave |
| **Law Breaker's Word** | `law_manipulation` + `anti_skill` + `magic_jamming` | a 6-block circle where enemy skills cost double for 8 s |
| **Sky Verdict** | `megiddo` + `sniper` + `thought_acceleration` | slow aim, then up to 8 sunbeams on marked foes |
| **Storm Weaver** | `black_lightning` + `sticky_steel_thread` + `weather_manipulation` | lay threads, then lightning runs along them |
| **Reversal Hymn** | `reverser` + `musician` + `healer` | a pulse that turns allies' debuffs into buffs |
| **Severed Horizon** | `severer` + `dimension_cutter` + `spatial_domination` | one long cut that stays in the air 3 s |
| **Last Candle** | `survivor` + `tuner` + `unyielding` | survive one fatal blow at 1 health, then 5 s to win or die |
| **Puppeteer** | `bewilder` + `possession` + `thought_communication` | Marionette Hour's grown-up form: steer up to 3 weak mobs |
| **Open Arsenal** | `infinity_prison` storage + `thrower` + `spatial_storage` | throw stored weapons from rifts; they return to storage |

**Merge rules**
1. Look each skill up in Tensura's registry by id. If one is missing (a Tensura update), that part switches off and the log says so once; the game still starts.
2. The player must own and have mastered every part. Parts are **kept**, not eaten.
3. Costs: the sum of the parts' costs x 0.8. Cooldown: the longest part's, plus 25%.
4. Our damage rules stay the last word, including the 40% PvP cap.
5. Where a Tensura skill cannot be called cleanly from outside, write our own effect instead of copying its code.

**Useful public pieces in Tensura [jar]:** `BodyDoubleSkill.summonClone`, `CloneEntity.copyStatsAndSkills / copyEquipments / setSkill / setStatic`, `PossessionSkill.canPossess`, the tags `clones`, `no_mind_control`, `no_possession` (respect all three).
**Danger:** the clone can copy an inventory (`copyInventory`). Never use that for our stand-ins: give them visual gear that cannot drop, or items will duplicate.

## 6. Build order

1. `TakeoverBrain` with its unit tests
2. Copilot (no steering, low risk)
3. Control on the player's own body, behind a config switch, off until tested with two real players
4. Shadow Regent, the first stand-in
5. Two merged skills (Mirror Bastion, Strategist's Crown) to prove the merge rules, then the rest

## 7. Sources

`trnightmare-1.0.6.6-neoforge-1.21.1.jar`, `tensura-neoforge-2.0.1.4.jar`, our source at 5.49.1, the Nightmares wiki (Auto Battle Mode), and both mods' project pages. Numbers in sections 3 to 5 are my starting values, not tested.
