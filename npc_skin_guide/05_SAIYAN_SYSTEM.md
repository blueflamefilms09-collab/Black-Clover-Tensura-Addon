# The Saiyan System: 12 unique skills, 12 God ultimates, one pop-up

The owner's order, in short: the current Saiyan system is bad. Saiyan skills become **uniques that evolve into God-grade ultimates, fully OP, with passives**. Main characters only, **at most 12 uniques and 12 ultimates, 24 in total**. It must be set up like the **Shinso skill**: one pop-up window, not menus and bars on the screen.

| File | What it is |
|---|---|
| `saiyan_skills/SAIYAN_SKILLS_TABLE.md` | All 24 skills to read: passives, actives, numbers, how to get and awaken them |
| `saiyan_skills/saiyan_pairs.json` | The same for the code |
| `saiyan_skills/make_pairs.py` | Writes both and checks the rules. Change numbers here only |
| `menu_system/` | The window, its packets and a preview tool. See `06_POPUP_MENUS.md` |
| `images/saiyan_system_menu.png` | How the window looks |

**The owner approved these twelve characters on 2026-12-16. Do not ask again and do not swap any.** (He approved the characters; the numbers and effects are still a design.) Goku, Vegeta, Gohan, Goten, Trunks, Future Trunks (in the mod, rebuild) and Bardock, Broly, Vegito, Gogeta, Goku Black, Kefla (new). The nine non-Saiyan Dragon Ball skills (Piccolo, Krillin, the androids, Tien, Yamcha, Chiaotzu, Roshi, Bulma) are not part of the twelve and stay as they are.

## 1. Rules for the 24 skills

- **Each unique:** 3 passives, 3 actives. **Each ultimate:** 5 passives, 5 actives, the last one a finisher with a wait of 120 s or more.
- **Class.** The ultimates use `UltimateClass.GOD` (today `DbSkill` returns LORD). That brings the ep cap 12, 50,000 mastery, the kill and shred thresholds and the milestones the mod already has. Use them. Do not write a second scaling.
- **Damage.** The table holds raw damage. Final = raw x unique or class scaling x form x Kaio-ken x passives. Passives of one skill are ADDED together, then multiplied once. Settings: `saiyan.damageFactor` (1.0) and `saiyan.pvpFactor` (0.5).
- **Gods against players.** `nusmpGodTierAffectsPlayers` and its rule stay: a player loses a share of life and is not erased. "Kills at once", "seals" and "turns into a sweet" never work on players or bosses; the table gives the weaker effect.
- **Cost** is a share of maximum Ki, so it stays fair at every Battle Power.
- **Limits stay:** 24 targets, 24 projectiles, 200 ticks of lock, finite rays, no search larger than the skill's range.
- **Telegraph.** Every finisher has a charge of at least 1.5 s that others can see and hear. OP is fine. Invisible is not.
- **Code.** Extend `DbRules.Spec`/`DbSkill`/`DbMoves`/`DbPassives`. All actives use move types that exist (`prim` in the table). Most new work is in the passives: one small pure class `SaiyanPassiveRules` (numbers and state, no Minecraft classes) and one event class that calls it.

## 2. Getting and awakening

1. A player with Saiyan blood sees all twelve paths in the tab **Paths**, with the condition and his progress.
2. Condition met: the unique is his. He may own several, but only ONE path is active. Switching costs nothing and is possible out of combat once every 10 minutes (setting).
3. Mastery of the unique to 100%: the button **Awaken the ultimate** lights up.
4. The trial (table, "Awaken the ultimate") runs on the server, with a visible timer and progress. Failing costs nothing but time: try again after 5 minutes.
5. Success: cutscene of 4 to 6 s (aura, hair, name of the ultimate), the unique is replaced by the ultimate through `SkillEvolution`. Passives that share a name grow. They do not stack.
6. Points: one for every 10% mastery of the active skill. Each passive and active has 3 levels (100%, 115%, 130% of its numbers).

**Old worlds.** The ids `db_goku` ... and `db_goku_unique` ... stay, so owners keep their skills. `saiyan_prodigy` stays registered and opens the window. Battle Power, forms, mastery, Zenkai and training are only shown in a new place: nothing is reset. Test with a save made in 6.34.0.

## 3. The window

Press the Saiyan System key or use the skill: the window pops up. Fighting keeps working while it is closed, and the screen stays empty.

| Tab | Shows | A click does |
|---|---|---|
| Status | Battle Power and rank, Ki, stamina, mastery, form, Zenkai, points, skills in use | Awaken the ultimate |
| Skills | The active skill's passives and actives with levels | Spend a point |
| Forms | All 17 forms in order, mastery, what is missing | Choose the form for the transform key |
| Arts | Every technique | Put it into a quick slot |
| Training | Physical, Ki, Martial, Divine; today's cap | - |
| Paths | The twelve pairs, conditions, progress | Make it the active path |
| Log | The last 64 events | - |

**Keys.** Today there are 22 Saiyan keys. Keep five: *Saiyan System* (window), *Transform* (tap = chosen form, hold = power down), *Ki* (hold = charge, double tap jump = flight), *Use art* (hold to charge), *Next art*. The other old keys stay registered but unbound, so nobody's settings break.

**On the screen** only this stays: a small Ki line while charging, flying or under 25% Ki, and short notices (new form, Zenkai, skill ready). Both fade after 3 seconds. Setting `saiyan.oldHud` (off) brings the old HUD back.

## 4. Forms

The values in 6.34.0 stay: they work and players know them. Damage, defence, Ki drain, cooldown and mastery time of each form are in `saiyan/SaiyanForms`. The way to each form:

| Form | Needs Battle Power | Zenkai | Training | Comes from |
|---|---|---|---|---|
| Kaio-ken | 3,000 | 0 | Martial 40 | - |
| False Super Saiyan | 12,000 | 0 | Ki 40 | - |
| Super Saiyan | 20,000 | 1 | Physical 60 | - |
| Super Saiyan Full Power | 40,000 | 1 | - | Super Saiyan 60% |
| Super Saiyan 2 | 80,000 | 2 | Ki 120 | Super Saiyan 50% |
| Super Saiyan 3 | 400,000 | 3 | Ki 250 | Super Saiyan 2 50% |
| Super Saiyan 4 | 1M | 4 | Physical 400 | Super Saiyan 2 70% |
| SS4 Full Power | 3M | 5 | - | Super Saiyan 4 60% |
| SS4 Limit Breaker | 8M | 6 | special flag | SS4 Full Power 80% |
| Super Saiyan God | 1M | 4 | Divine 20, ritual | - |
| Super Saiyan Blue | 2M | 5 | Divine 40 | God 60% |
| Perfected Blue | 6M | 6 | - | Blue 80% |
| Blue Kaio-ken | 4M | 5 | Martial 400 | Blue 60% |
| Ultra Instinct Sign | 5M | 6 | Martial 300 | Blue 50% |
| Perfected Ultra Instinct | 8M | 7 | Divine 60 | Sign 100% |
| True Ultra Instinct | 10M | 8 | Martial 800 | Perfected 100% |

What a transformation must feel like: 1.2 to 2.5 s; the ground cracks and dust rises (no blocks broken), hair rises (`HairFlow`, ki = 1), one shock wave, sound, then the form. Weaker foes are pushed back. A second press during a known form changes instantly (mastered forms). Being hit does not cancel it, but damage taken during it is halved, not zero.

## 5. How every ability must work

| Ability | Full behaviour |
|---|---|
| Ki Blast | Tap. Two hands in turn. Homes in slightly. 5 per second at most |
| Rapid Ki Barrage | Hold. 8 per second, spread grows, drains Ki, stops when you are staggered |
| Kamehameha and every beam | Hold: charge in 4 steps with sound. Release: the beam grows out of the hands at 4 blocks per tick, stays 1 to 3 s, can be steered slowly. Moving is slow while firing |
| Beam clash | Two beams meet: the meeting point moves by charge, Ki and how fast both press. The loser takes both |
| Ki Wave, Ki Barrier, Deflection | Push around you / dome that costs Ki for what it stops / 6-tick window that sends a projectile back to its owner |
| Vanish | At the moment a blow lands: appear behind the attacker. Costs stamina. Three in a row at most |
| Instant Transmission | To the foe you look at, a block you look at (64), or a player or place sensed. Never into blocks, never out of an arena |
| Afterimage | Copies that mobs attack; they vanish when hit |
| Rock, Scissors 'N' Paper | 3-step combination: fist (stagger), eyes (blind 1 s), palm (throw) |
| Meteor Combination, Dragon Fist, God Bind | As they are, with a tell, a hit reaction and a camera shake the player can turn off |
| Spirit Bomb | Gathers from living things and from allies who agree. 4 to 20 s. Being staggered makes it smaller and does not cancel it. Never breaks blocks unless the server allows it |
| Ki flight | Double tap jump. Speed by tier. Sprint = burst with a ring. Runs out gently: sinks, never drops |
| Senses | Outline by Ki strength, 16 to 128 blocks by tier. Hidden and god Ki is not shown. Updates every 10 ticks |
| Ki Suppression | Hides you from Senses and NPC scouters, halves damage while on |
| Energy Transfer | Hold on an ally: Ki flows over |
| Warrior's Counter, Combat Instinct, Ki Reinforcement | Stance / dodge while low / armour and fists for Ki |
| Gravity Training | 10 to 500 times gravity in a room. Gives Physical training. Only affects players who agreed |
| Giant Ki Avatar | As it is. Ends on leaving the dimension |
| Zenkai | Nearly dying and surviving raises Battle Power. Own attacks and repeated deaths to the same player give nothing |
| Great Ape | Full moon and tail. Berserk until mastered: allies are attacked, so warn them. Losing the tail ends it |
| God ritual | Five other Saiyans (players or the mod's Saiyan NPCs), hands linked, 10 s |
| Kaio-ken | Stages 1 to 5. Strain hurts you slowly and never kills you from full life |
| Ultra Instinct | Dodges by itself with stamina. What the rules mark as undodgeable hits. Attackers see a clear "dodged" |

Every one of them: checked on the server (owned, cost, cooldown, state), works for two players at once, stops on death, logout, change of dimension and loss of the skill, has a sound and a particle effect with a limit, and has an English text that says what it does.

## 6. NPCs and bosses

Goku and other Saiyan NPCs use the same moves through the brain in `03_COMBAT_AI.md`. Give each active a `SoulsMove`: Kamehameha = windUp 30, tags ULTIMATE and ROLL_CATCH; Instant Transmission = GAP_CLOSE, PUNISH; Galick Gun = GUARD_BREAK; Afterimage = DEFENSIVE. Bosses transform at their phase limits. They do not use instant kills, seals on players or a second life more often than their own rules allow.

## 7. Copy this prompt

```
Read 00_START_HERE.md, 05_SAIYAN_SYSTEM.md, 06_POPUP_MENUS.md, 04_SAIYAN_HAIR.md and saiyan_skills/SAIYAN_SKILLS_TABLE.md.

Rebuild my Saiyan system: 12 unique skills that evolve into 12 God-grade ultimate skills, with all passives and actives from the table, in ONE pop-up window built like my Shinso skill. Fully OP, main characters only.

1. First open the live source: DbRules, DbSkill, DbMoves, DbPassives, SaiyanProdigySkill, SaiyanProdigyHub, SaiyanForms, SaiyanNet2, SaiyanClient, SkillEvolution, UltimateClass, shishou/system/*. The guide was checked against 6.34.0. Where the source differs, the source wins: tell me.
2. The 12 characters are approved. Show me your plan in plain words and wait for my yes.
3. Build in this order, with a working build after each step:
   a) the window, its packets and the server view, with today's data
   b) the rules class for the 24 skills, with tests
   c) the 6 rebuilt pairs, then the 6 new pairs
   d) paths, trials, awakening cutscene
   e) abilities and beam clash from section 5
   f) hair shapes and flowing hair from 04_SAIYAN_HAIR.md
   g) fewer keys, old HUD off
4. Never delete old skills, ids or saved data. Every new behaviour has a setting that brings the old one back.
5. Before you say done: run all tests and the server self-tests, load a save from the old version, test with two players, and check that 10 Saiyans fighting do not lag. Tell me honestly what you could not test.
```
