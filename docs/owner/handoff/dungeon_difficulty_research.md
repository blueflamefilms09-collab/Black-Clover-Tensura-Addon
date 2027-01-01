# Dungeon difficulty: research and proposals

**For:** the owner. **Answers:** `dungeon_rundown_and_difficulty.md` (sections 7 and 8).
**Code checked:** release 7.22.0 (PR #12 head, `2871926ef`). **Nothing was built, played or timed.** Numbers marked "calculated" come from the code and default settings.
**The one hard rule:** in 5.28.0 the dungeon was made easier because a 20,000 EP player could not survive. Every idea below leaves a 20k player (and anyone weaker) where they are today, unless they choose more.

---

## 1. Short answer

Rank | Idea | Size | Why first
---|---|---|---
1 | **Threat Match**: floors measure the party and push back on strong players only | Medium | Fixes the biggest cause: nothing compares player power with the floor.
2 | **Earned stairs**: each floor has a goal before the stairs open | Small-medium | Stops skipping without "kill everything".
3 | **Elites with affixes from floor 1** | Medium | The good monster design is locked behind floor 401. Bring it forward.
4 | **Ladder steps that add rules**, not only numbers | Small | Lets players pick danger. The hit cap rises only on the step they pick.
5 | **Boss fights that grow with depth** (longer shortest-fight, phase gates) | Medium | Today a strong player's boss fight is ~14 s on every floor.

**Do first, before all five:** the balance log and `/dungeon expect <ep> <floor>` command (rundown idea M). Small. Without it every number below is a guess.

---

## 2. The rundown checked against the 7.22.0 code

The rundown is right on every point I checked. The code wins; here is what I confirmed and the small things I add.

Claim | Code | Result
---|---|---
Depth curves (health +400 %, damage +250 %, half at 300) | `DepthRules.java` HEALTH_MAX 4.0 / DAMAGE_MAX 2.5 / HALF 300 | Confirmed
`dungeonEase` 0.5, already-scaled mobs get 0.5 of that | `DepthConfig` `dungeonEase` 0.5, `shareForScaledMobs` 0.5; `DepthMobs` line 83 multiplies both | Confirmed
Mind floors 6,16,40,100,250,500 | `DepthRules.DEFAULT_MIND_FLOORS` | Confirmed
Hit cap 30 % / boss 50 %, before armour | `DungeonHitCap` on `LivingIncomingDamageEvent` (before armour) | Confirmed
Hit cap runs after the mode ladder | Ladder listener `EventPriority.HIGH`, hit cap `LOWEST` (`EncRegistry` line 33) | Confirmed: on Hell the big hits are still capped at 30 / 50 %
Foundry tiers 200 floors wide, elites from tier 3 | `FoundryScaling.FLOORS_PER_TIER` 200; `FoundryConfig` `eliteTier` 3 | Confirmed (floor 401+)
Boss loses at most 6 %/s, 9 % in last phase | `BossBudgetConfig` `dpsCapFraction` 0.06, `dpsCapFinalPhaseScale` 1.5 | Confirmed (it is global: every boss of the mod)
Guardian base hit capped at 150 | `GuardianScaling.MAX_DAMAGE` 150 | Confirmed
Stairs ask for nothing | `StairTravel.onPad` checks only `MegaDungeon.mayEnter` (Directional Lock) and that the next floor exists | Confirmed
Encounter defaults: DC 17, 1800 ticks, 8 alive | `EncConfig` | Confirmed
Vital Strike 35 % | `DndConfig` `vitalExecute` 0.35 | Confirmed
Long rest 6000 ticks | `SafeConfig` / `RestRules` | Confirmed
EP and late-game multipliers | `BalanceLaw.epScale` = 1 + 2.5 x (log10 EP - 3), cap 12; `LateGameScaling` = 1 + 1.25 x log10(magicule / 10,000), cap 6 | Confirmed (table in section 3 of the rundown matches)

**New things the rundown did not say:**
- **No encounter code reads player power.** The Dungeon Master's roll and budget use floor threat, noise, light and party *size* only (`EncounterRoll`, `EncounterDirector`). So Threat Match is truly new, not a second copy of something.
- **The weekly twists are numbers only:** `thick_hide`, `swift_foes`, `savage_blows`, `armoured`, `keen_senses` (`WeeklyRules.Mod`). None change *how* you fight. Affixes (idea 3) would be the first.
- **A floor card already exists** (`labyrinth/mega/system/FloorCard.java`, with up to 6 mechanics lines). Threat Match and floor goals can be shown there. No new screen needed.
- **Poise, telegraphs and the desperate phase are already one system** (`labyrinth/mega/poise/`). Affixes and boss gates should use it.

---

## 3. The five best ideas

### Idea 1. Threat Match (rundown A)

**What the player sees.** The floor card shows "Recommended: 10,000 EP" and, for a strong party, "Matched: the dungeon answers your power (x2.4)". Monsters there take more hits. Drops are better by the same step.

**How it works.** One number per party per floor, worked out when the party enters a floor and when a monster spawns. Section 4 has the formula and table.
- Monster **health and armour** follow the **party's** power.
- Monster **damage** follows the power of **the player who is hit**. So a weak friend in a strong party takes no extra damage. This is the answer to the "mixed party" risk.
- Only goes up. A party at or below the floor's level, or at or below 20k EP, gets today's numbers exactly.
- Matches only 70 % of the gap, so getting stronger still feels good. Capped at x8 health, x2 damage.
- Better minds: a matched floor uses the mind level of a floor where the party would be "fair", but never more than 2 levels above the floor's own.
- Reward: extra drop rolls and depth loot follow the match, like GW2 changed its rewards so scaled-down players are not punished.

**Works with.** `DepthMobs` (one extra factor where `k` is built, line 83), `EncounterSpawner` (where it already sets threat), `FloorCard`, `DepthDrops`. The hit cap stays last, so no hit can break the 5.28.0 promise.

**Effect.** A 1M EP player on floor 10 meets monsters with ~3.9x health. A 20k player sees nothing new.
**Honest limit.** A 20-damage spell from a 20k player already does ~117, more than a floor-1 monster's 60 health. Threat Match keeps that ratio; it does not stop one-shots that already happen at 20k. That is why ideas 2 and 3 matter too.
**Server cost.** Low. One log and multiply per party per floor, cached; one map read per spawn and per hit.
**Risk.** Players may hold back EP to stay unmatched (not possible: EP only grows). Players may feel punished for growing; the 70 % share and the better drops answer this. WoW's Timewalking moved to scaling enemies up to the player, and players complained most about geared or twinked players killing bosses in seconds in mixed groups; per-player damage plus party health avoids both sides of that.
**Size.** Medium.
**Sources.** GW2 dynamic level adjustment and its reward change; WoW Timewalking 11.0.5 scaling change and forum complaints (section 8).

### Idea 2. Earned stairs (rundown B)

**What the player sees.** The forward stairs glow dark with a line on the floor card: "Goal: break 3 seals (1/3)". When the goal is met they light up with a sound. Different floors have different goals (tick list in section 6).

**How it works.** One saved flag per party per floor. A cleared floor stays open for ever (same rule as cleared rooms today). `StairTravel.onPad` gets one more check after the Directional Lock. Goals reuse what exists: floor quests, lockdown rooms, puzzle rooms, wandering bosses, rifts.

**Keeps weak players safe.** Goals use the floor's own monsters, which are tuned for that floor. Every goal has a **time-out**: after 10 minutes on the floor the stairs open anyway with the floor's first-clear prize lost (the same idea as the 10-minute seal rule today). `/dungeon unstuck` stays. Floors 1-5 use only easy goals.

**Effect.** Ends floor skipping. The rusher ambush can stay as it is.
**Server cost.** Low. One flag, checked only on the stair pad.
**Risk.** Boring if one goal repeats. So rotate them, and never "kill everything" (Hypixel's Catacombs uses keys from marked monsters and secrets for score, not full clears).
**Size.** Small for the lock, medium for the first 6 goals.
**Sources.** Hypixel SkyBlock dungeons (starred mobs drop keys; Wither and Blood doors; score from secrets and speed); DanMachi and SAO boss rooms (section 8).

### Idea 3. Elites with affixes from floor 1 (rundown C)

**What the player sees.** From floor 1, some encounters have one elite with a name plate, a poise bar and 1 affix shown by colour and icon ("Shielding"). Deeper floors bring 2, then 3 affixes. Tick list in section 5.

**How it works.** Reuse the poise and telegraph system and the existing elite flag. Elite count and affix count follow depth **and** Threat Match. Narrow Foundry tiers from 200 floors to 50 (a config value) so the 400 designs show up sooner; no monster is removed.
- Floors 1-49: at most 1 elite per encounter, 1 affix, from the "gentle" group.
- Floors 50-199: 2 affixes. Floor 200+: 3 affixes.
- At most 2 elites alive per party.

**Effect.** Fights change shape, not only length. Strong players must think (kill the shielder first, spread out, stop blinking).
**Server cost.** Low to medium. Affixes are per-mob timers on elites only (a few per party).
**Risk.** Unfair or build-killing affixes. Rules: every affix is warned and has a counter; no affix stops a whole build; no "reflect your damage" (it punishes one build type and teaches nothing).
**Size.** Medium.
**Sources.** WoW Mythic+ affix list and the War Within rework that moved affixes later in the ladder (section 8).

### Idea 4. Ladder steps that add rules (rundown D)

**What the player sees.** The mode screen says what each step adds. Trial: elites get +1 affix. Purgatory: bosses use one extra move. Abyss: long rests need a cleared Safe Zone. Hell: a hunter stalks the floor. The hit cap shown on the floor card: 30 / 40 / 50 / 65 / 80 %.

**How it works.** `LadderRules` already holds per-step arrays; add one for the hit cap share and read it in `DungeonHitCap` (the step comes from the player who is hit). Normal stays exactly 30 %, so nobody is worse off unless they climb.
**Effect.** Danger becomes a choice, like Hades' Heat, which players liked because they pick the conditions and get rewards for them.
**Server cost.** Very low. **Risk.** The climb needs a boss seal already, so no one lands on Hell by accident. **Size.** Small.
**Sources.** Hades Pact of Punishment (section 8); `modeladder/` docs.

### Idea 5. Boss fights that grow with depth (rundown E)

**What the player sees.** Deep bosses last longer against strong players and ask for actions: break a channel, use the arena, interrupt a cast. A soft enrage after a set time.

**How it works.**
- Give **dungeon bosses only** their own damage-per-second share, falling with depth: `share(f) = 0.06 / (1 + f / 200)`. Shortest fight (calculated, before phase breaks): floor 10 ~17 s, 100 ~25 s, 500 ~58 s, 1000 ~100 s. The global `dpsCapFraction` is not touched, so other bosses of the mod stay the same.
- This cap **only bites players who do more than it**, so a weak player's fight is not longer.
- Phase gates use the existing poise / desperation system. Each boss gets gates that fit its character (the boss docs ask for this), not one shared set.
- Raise the 150 base-hit cap only for floors past 100 and only above Normal on the ladder.
**Effect.** A 10M player cannot erase a floor-1000 boss in 14 s.
**Server cost.** Low. **Risk.** Long fights feel like a sponge if there is nothing to do; gates and lair actions fill the time. **Size.** Medium (200 bosses need their gates picked; start with the 20 floor-100 bosses).
**Sources.** Diablo IV Pit (tiers and a timer push strong builds); SAO boss rooms (section 8).

---

## 4. Threat Match: formula and table

**Power of one player** (the same parts the mod already uses for damage):

```
P(player) = epScale(EP) x lateGame(maxMagicule)
epScale   = min(12, 1 + 2.5 x (log10 EP - 3))           (BalanceLaw)
lateGame  = min(6, 1 + 1.25 x log10(maxMagicule/10,000)) (LateGameScaling)
```

Gear is left out in version 1: a Djinn weapon would swing the number too much, and the balance log should tell us how to count it.

**Power of a party** (for monster health and armour):
`P(party) = 0.5 x strongest + 0.5 x average`. A carried weak player does not hide a strong one.

**Floor reference power:**
```
recEP(f)  = 1,000 x f              (shown on the floor card: floor 10 -> 10,000 EP)
P_ref(f)  = P(at max(recEP(f), 20,000) EP)   <- the 20k guard
r         = P(party) / P_ref(f)
```

**The match** (only when r > 1):
```
health and armour  x  min(8, 1 + 0.7 x (r - 1))       (party r)
damage             x  min(2, 1 + 0.15 x (r - 1))      (r of the player who is hit)
extra drops           0.5 x (health factor - 1) rolls
```
Then the hit cap (30 % / 50 %) still runs last.

**Table** (calculated; magicule taken equal to EP, as in the rundown). Each cell: monster health factor / monster damage factor.

Player (P) | Floor 1 (ref 5.85) | Floor 10 (5.85) | Floor 50 (9.83) | Floor 100 (13.5) | Floor 500 (24.2)
---|---|---|---|---|---
1k EP (1.0) | x1 / x1 | x1 / x1 | x1 / x1 | x1 / x1 | x1 / x1
**20k EP (5.85)** | **x1 / x1** | **x1 / x1** | **x1 / x1** | **x1 / x1** | **x1 / x1**
100k EP (13.5) | x1.91 / x1.20 | x1.91 / x1.20 | x1.26 / x1.06 | x1 / x1 | x1 / x1
1M EP (29.75) | x3.86 / x1.61 | x3.86 / x1.61 | x2.42 / x1.30 | x1.84 / x1.18 | x1.16 / x1.03
10M EP (52.25) | x6.55 / x2.00 | x6.55 / x2.00 | x4.02 / x1.65 | x3.01 / x1.43 | x1.81 / x1.17

**The 20k player is x1 on every floor**, and so is everyone weaker. Proof: P_ref is never below P(20k), so r <= 1 for any player at or below 20k EP. A unit test should pin this.

Example: a floor-10 average monster has 80 health today. A 1M solo player meets ~309 health and a 4 x 1.61 = 6-damage hit (the hit cap is not near).

Config (with off switch): `threatMatch.enabled`, `share` 0.7, `healthCap` 8, `damageShare` 0.15, `damageCap` 2, `guardEp` 20000, `epPerFloor` 1000. Admin: `/dungeon threat <player|party>` prints P, P_ref, r and the factors. Game rule for servers that want it off.

---

## 5. Affix tick list

Each one is warned (colour, icon, sound) and has a counter. "Gentle" ones may appear from floor 1.

Tick | Affix | What it does | Counter | Group | Idea from
---|---|---|---|---|---
[ ] | Shielding | Puts a shield on allies within 8 blocks while it lives | Kill it first | Gentle | WoW-style
[ ] | Bursting | Explodes 1.5 s after death, ring warned on the ground | Step out | Gentle | WoW Bursting
[ ] | Bolstering | On death, nearby allies gain health and damage | Kill together, not one by one | Gentle | WoW Bolstering
[ ] | Sanguine | Leaves a pool on death that heals monsters standing in it | Pull monsters out | Gentle | WoW Sanguine
[ ] | Commander | Allies near it are faster; lose it when it dies | Kill it first | Gentle | Squad captain
[ ] | Summoner | Calls 2 small helpers every 15 s | Burst it down | Gentle | Foundry summoner
[ ] | Frost trail | Leaves a slowing trail | Do not chase through it | Gentle | -
[ ] | Twin-linked | Shares health with a partner; both must die within 10 s | Split damage | Medium | Rundown
[ ] | Spiteful | On death, a shade chases the lowest-health player for 6 s | Run, or kill the shade | Medium | WoW Spiteful
[ ] | Unmoving fury | Marks the ground under a player who stands still 3 s | Keep moving | Medium | Rundown
[ ] | Element-wary | After the same element hits it twice, resists it 50 % for 5 s | Switch elements | Medium | Rundown (no reflect)
[ ] | Stalwart | Double poise; immune to knockback until poise breaks | Break poise | Medium | Poise system
[ ] | Mana leech | Its hits drain magicule as well as health | Keep distance | Medium | Tensura theme
[ ] | Blinker | Teleports behind the farthest player every 8 s | Stay grouped | Medium | -
[ ] | Volcanic | Eruptions under players more than 10 blocks away | Close in | Medium | WoW Volcanic
[ ] | Splitter | Splits into 2 smaller copies at half health | Area damage | Medium | -
[ ] | Darkbringer | Puts out light in 10 blocks (raises the Dungeon Master's dark bonus) | Kill it, relight | Medium | Encounter light rule
[ ] | Grappler | Pulls a flying player down (warned beam) | Break line of sight | Against flight | Rundown F
[ ] | Anti-blink field | A visible 6-block ring where teleport and blink fail | Fight outside the ring | Against blink | Rundown F
[ ] | Spreader | Its friends spread out in a formation against area spells | Single-target skills | Against area | Rundown F
[ ] | Silencer | A cast bar; if not interrupted, no spells in an area for 3 s | Interrupt it | Hard | Rundown F
[ ] | Healer-bond | Heals the lowest ally; must die first | Focus it | Hard | Squad healer
[ ] | Summon-hunter | Goes for minions and Shadow Cores first | Guard your minions | Against summons | Rundown F
[ ] | Frenzy | Under 30 % health: faster and harder hitting (uses the desperate phase) | Burst it | Hard | Poise desperation
[ ] | Nemesis | A monster that killed a player gets a name and this affix, and comes back (rundown L) | Revenge | Rare | Rundown L

**Left out on purpose:** reflect-your-damage (punishes one build), "can't heal" (the mod has many healing builds), anything with no warning.

---

## 6. Floor goal tick list

Every goal: shown on the floor card, counted per party, 10-minute time-out (stairs open, first-clear prize lost), `/dungeon unstuck` still works, a cleared floor stays open.

Tick | Goal | What it asks | Reuses | Idea from
---|---|---|---|---
[ ] | Marked hunt | Kill the 1-3 marked elites (they drop the stair key) | Elites, affixes | Hypixel starred mobs
[ ] | Key run | Carry a key from a far room to the stairs through ambushes | Rusher ambush, lockdown | Hypixel Blood Key
[ ] | Hold the point | Stand in a circle for 45 s while waves come | Lockdown waves | -
[ ] | Three seals | Break 3 seals anywhere, any order | Seal / lock blocks | Rundown B
[ ] | Escape the stalker | A wandering boss hunts you; reach the stairs, which open after 2 minutes | Wandering bosses | Rundown B
[ ] | Floor puzzle | Solve the floor's puzzle while monsters come | Puzzle rooms, mechanics | Rundown B
[ ] | Floor quest | Finish the floor's existing quest | Floor quests | Existing
[ ] | Any 3 of 5 | Clear 3 of the floor's 5 combat rooms | Lockdown rooms | -
[ ] | Secrets | Find 3 of 5 hidden caches | Hidden caches | Hypixel secrets
[ ] | Monster Rex | A floor mini-boss sits by the stairs | Foundry captain or wanderer | DanMachi
[ ] | Close the gate | A rift must be closed within 5 minutes, or the next floor gets 1 extra elite (soft penalty, no harm to the Sanctuary) | Rifts | Solo Leveling dungeon break
[ ] | Escort | Lead a lost adventurer NPC to the stairs | Follower code | -

---

## 7. Answers to the research questions (short)

1. **Matching power.** GW2 sets your effective level to the map's level and later changed rewards so scaled-down players are not punished. WoW Timewalking switched in 11.0.5 from scaling players down to scaling enemies up to the player; mixed-level groups and twinks killing bosses in seconds drew the most complaints. Diablo IV's Pit lets players choose tiers (up to 150) with a timer, and a clear in time unlocks higher tiers. Lesson: scale enemies, keep rewards tied to the effort, and treat mixed parties per player for damage. (I did not find a solid source on Path of Exile's scaling.)
2. **Affixes.** WoW keeps a list of active and removed Mythic+ affixes. In The War Within, Blizzard replaced the old set with Xal'atath's Bargain and later moved affixes to start at key level 4, then 5, so entry levels have only the timer. Lesson: no affixes for beginners; add them with depth. I could **not** find Blizzard's stated reason for removing Grievous and Quaking.
3. **Minecraft dungeons.** Apotheosis has "invaders" (monsters with affixes, always dropping loot) and Mob Gateways for planned fights; elites stand behind higher tiers. Vault Hunters uses a vault timer (25 minutes by default, per a fan guide) and loss of items on death, with modifiers that soften it (Afterlife, Beginner's Grace, Casual Mode). Hypixel uses keys and score. I found **no numbers on server speed** for any of them.
4. **Stopping skipping.** Hypixel's keys from starred monsters, wither doors and the Blood Door gate progress without full clears. SAO's boss room on top of each labyrinth is the only way up. -> Idea 2.
5. **Huge damage vs bosses.** The Pit and Mythic+ use timers to make strong players push higher, not to make one fight long. I found no study of liked fight length; this needs the owner's answer (question 6) and the balance log.
6. **Death and extraction.** Dark and Darker: lose everything carried; players and reviewers call it punishing, and an update caused a large player drop. Hades: no loss, difficulty is chosen (Heat). Tensura's own labyrinth uses Ramiris's resurrection bracelet: death sends you out with items kept. Lesson: the mod should never take gear you came with; at most "unsecured loot" of the current run (rundown G), and only on ladder steps the player chose.
7. **Anime dungeons -> floor rules.**
   - DanMachi: a "Monster Rex" floor boss sits in a set room and comes back after a time -> the Monster Rex goal.
   - SAO: boss room at the top of each floor's labyrinth; some rooms lock and stop escape items -> earned stairs; an "anti-escape" affix for boss arenas.
   - Solo Leveling: a gate not cleared in time breaks and monsters get out -> the Close-the-gate goal (soft penalty only).
   - Magi: dungeons appear, must be conquered, and the Djinn's treasure is deeper on the right path -> fits the existing Djinn trials and relics; a "right path" puzzle goal.
   - Black Clover: the dungeon arc is a race between squads, and the dungeon collapses at the end -> a timed escape after the boss. (I could not confirm any special Black Clover dungeon defence rule.)
   - Tensura: Ramiris's labyrinth (up to 100 floors, layout changed every few days, resurrection bracelets) -> supports idea I (repopulated floors) and the "no gear loss" rule.
8. **Groups against flight, blink, area spells, summons.** Grappler, Anti-blink field, Spreader, Summon-hunter in section 5. Use one at a time, always warned, so no build is shut out.

---

## 8. Sources

- Guild Wars 2 Wiki, Dynamic level adjustment: https://wiki.guildwars2.com/wiki/Sidekick
- ArenaNet, Dynamic Leveling Adjustment: https://guildwars2.com/en/news/dynamic-leveling-adjustment/
- Wowhead, Timewalking scales to player level in 11.0.5: https://wowhead.com/fr/news/timewalking-content-will-scale-up-to-player-level-in-patch-11-0-5-no-more-346790
- WoW forums, MoP Timewalking scaling review: https://us.forums.blizzard.com/en/wow/t/1117-mop-timewalking-tuning-and-scaling-review/2126625
- Warcraft Wiki, Mythic+ affix: https://warcraft.wiki.gg/wiki/Mythic%2B_affix and removed affixes: https://warcraft.wiki.gg/wiki/Category:Removed_Mythic_Keystone_affixes
- Blizzard, The War Within dungeon and affix updates: https://us.forums.blizzard.com/en/wow/t/the-war-within-dungeon-and-affix-updates/1874154
- Icy Veins, Pit of the Artificers guide: https://icy-veins.com/d4/guides/the-pit-of-the-artificers-guide ; Maxroll Pit guide: https://maxroll.gg/d4/resources/pit-guide
- Apotheosis (CurseForge): https://www.curseforge.com/minecraft/mc-mods/apotheosis ; Apothic bosses wiki: https://www.minecraft-guides.com/mod/apotheosis/wiki/apothic-bosses/
- Vault Hunters patch 3.18.0: https://wiki.vaulthunters.gg/Patch_Notes/3.18.0 ; fan modifier list (student site, may be old): https://aallen.bitweb1.nwtc.edu/website-coding/projects/08-finalproject/modifiers/index.html
- Hypixel, SkyBlock Patch 0.8 (Catacombs): https://hypixel.net/threads/2851991 ; Dungeon puzzle rooms: https://hypixelskyblock.minecraft.wiki/w/Dungeon_Puzzle_Rooms
- RPG Site, Hades Pact of Punishment: https://rpgsite.net/feature/10287-hades-pact-of-punishment-heat-modifiers-and-how-to-maximize-your-rewards ; Tom's Guide interview: https://www.tomsguide.com/features/hades-exclusive-interview-supergiant
- PC Gamer, Dark and Darker: https://www.pcgamer.com/dark-and-darker-proves-extraction-shooters-dont-have-to-be-shooters-at-all ; update backlash: https://finalboss.io/dark-and-darker-lead-apologizes-for-update-backlash
- Solo Leveling Wiki, Dungeons: https://solo-leveling.fandom.com/wiki/Dungeons
- DanMachi, TV Tropes: https://tvtropes.org/pmwiki/pmwiki.php/Literature/ISItWrongToTryToPickUpGirlsInADungeon
- SAO Wiki, Boss: https://swordartonline.fandom.com/wiki/Boss ; The Skull Reaper: https://swordartonline.fandom.com/wiki/The_Skull_Reaper
- Magi Wiki, Djinn: https://magi.fandom.com/wiki/Djinn
- Black Clover Wiki, Arc 2 (dungeon): https://blackclover.fandom.com/wiki/Arc_2
- Tensura Wiki, Dungeon: https://breezewiki.discard.no/tensura/wiki/Dungeon ; Sportskeeda, season 3 episode 14: https://www.sportskeeda.com/anime/that-time-i-got-reincarnated-slime-season-3-episode-14-rimuru-gets-veldora-ramiris-help-dungeon

---

## 9. What I could not confirm

- **Why** Blizzard removed Grievous and Quaking (the wiki lists them as removed in 10.1.0, with no reason found).
- Why Path of Exile players disliked reflect map mods (I left reflect out anyway).
- Any **server performance** numbers for Vault Hunters, Apotheosis, Hypixel or When Dungeons Arise. I did not research When Dungeons Arise or D&D-style packs in depth.
- What fight length players like (no study found).
- Exact Vault Hunters timer and death rules in the current version (only fan pages and one patch note).
- DanMachi's Goliath respawn time and floor (sources disagree: floor 17 vs 18).
- A special Black Clover dungeon defence rule.
- How magicule compares to EP for real players. The table assumes they are equal, like the rundown.
- Whether the server has changed any default setting (owner question 7).
- Nothing was played. All in-game numbers are calculated.

---

## 10. Questions for the owner

1. How much EP do your players have, and which floors feel too easy?
2. Is it easy because monsters die too fast, because they do not hurt, or because you can run past them?
3. Solo or in parties?
4. Should the dungeon follow the player's power by itself (idea 1), should players choose harder steps (idea 4), or both?
5. May dying cost something? If so: loot from that run, time, or progress on the floor?
6. How long should a normal floor and a boss fight take?
7. Has your server changed any of the settings in section 5 of the rundown?

### Owner's answer: "you pick". These are Claude's picks (change any of them)

1. **Players:** plan for 20k to 1M+ EP; floors 1-100 are the ones that feel too easy.
2. **Why easy:** all three. Fix them in this order: running past (earned stairs), dying too fast (Threat Match health), not hurting (small damage share only).
3. **Solo or parties:** both. Health follows the party, damage follows the person hit.
4. **Self-scaling or chosen steps:** both. Threat Match on by default (it only touches players above 20k EP and above the floor's level); ladder steps add rules for those who want more.
5. **Death cost:** on Normal, nothing new. From Trial up: you lose part of the *unsecured* loot from the current run. Never gear you came with.
6. **Times:** a normal floor 8-12 minutes; the floor goal times out at 10 minutes. A boss about 30 s on early floors, 1-2 minutes on deep floors for strong players.
7. **Settings:** assume the defaults. Everything here works on defaults.

**Build order picked:** balance log + `/dungeon expect` first, then Threat Match, then earned stairs (6 goals: marked hunt, key run, hold the point, three seals, floor quest, any 3 of 5), then gentle affixes (the 7 "Gentle" ones), then ladder rules, then boss depth. Each one its own version and handover.
