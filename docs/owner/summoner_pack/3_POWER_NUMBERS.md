# Power: from a Unique to God grade

The owner's wish: the Unique starts at the grade of a TR Nightmare unique skill, and the Ultimate ends at **God grade**.

## What the grades mean (read from the settings in the TR Nightmare jar)

| | Unique | God class |
|---|---|---|
| Damage of one hit | middle value 30, upper quarter from 100, a few up to 1,000 | Azathoth: 250 per hit |
| Needed to get it | 30,000 to 500,000, middle value 90,000 | 750,000 up to 35 million |
| Mastery | 1,000 | 50,000 |
| What makes it special | one good trick | breaks rules: ignores resistance, ends weak foes, own power bar, own place |

Two things follow. God grade is **not only bigger numbers**, it must also break rules. And TR Nightmare's damage never grows with EP, while your mod's does. So we keep your formula and use your own God class, which already exists in the code and is just not used here.

## On par with TR Nightmare's God grade (Ultimate only)

The owner asked for this: Summoner of Beginnings must be on par with the God grade ultimates in TR Nightmare. **The Unique, Summoner, keeps its numbers.** Azathoth is the measure; the values are read from the settings in the TR Nightmare 1.0.6.1 jar.

| | Azathoth | Summoner of Beginnings, new | mastered |
|---|---|---|---|
| One hit at 10 million EP | 250 | 251 (General 503, King 754) | 506 (1,012 and 1,518) |
| Ignores resistance | all of it | 20 % | all of it |
| Ends foes under 60 % of your EP | at once | not yet | at once, any health |
| Own power bar | Nihility | Spirit Power 1,000 | 5,000 |
| Mastery | 50,000 | 50,000 | 50,000 |

- Every hit of the Ultimate got 25 % stronger (`GOD_HIT`). Followers 7 and up on the same target count 12 % (was 35 %), so the **whole army together is as strong as before**.
- 16 followers on one target still do far more per round than one Azathoth hit. If that is too much in play, lower `armyPower`; do not touch the Unique.
- Below 10 million EP a new Ultimate hits for less than 250. TR Nightmare opens Azathoth at 40 to 60 million EP.
- The Hell Mode level (file 9) comes on top: 70 % to 125 %.

## The change

`LordOfSummonsSkill.ultimateClass()` returns `GOD` instead of `KING`:

| | KING (today) | GOD (new) |
|---|---|---|
| Most EP growth | x10 | **x12** |
| Price | 3 % of max magicules per 3,000 | 5 % per 4,000 (about a quarter more at high magicules) |
| Mastery | 25,000 | **50,000** |

Existing players must not lose progress: `UltimateClass.rescaleMastery` does this. Check that it runs when the class changes. Setting: `summoner.godClass = true`.

## Damage per hit

From `SummonerPowerRules` and its test (650 checks passed). The server's own factors (mana power, late game, difficulty) come on top and are not in the table.

| Stage (best rank) | EP | Normal | General | King | 16 followers, one round |
|---|---|---|---|---|---|
| Unique, 50 % (E) | 100,000 | 23 | - | - | 216 |
| Unique, mastered (B) | 100,000 | 103 | - | - | 983 |
| Unique, mastered (B) | 1 million | 147 | - | - | 1,393 |
| Ultimate, new (A) | 1 million | 196 | 392 | 588 | 2,703 |
| Ultimate, 50 % (A) | 10 million | 298 | 597 | 895 | 4,116 |
| **Ultimate, mastered (S)** | 10 million | 506 | 1,012 | 1,518 | 6,983 |
| **Ultimate, mastered (S)** | 40 million | **552** | **1,104** | **1,656** | **7,618** |

So the Unique sits at 23 to 150, right inside the TR Nightmare unique range. The mastered Ultimate hits harder than Azathoth's 250 with every single Rank S follower.

Rules behind it:

- `rawHit` x `BalanceLaw.damage(owner, target, raw, fightMastery, GOD or null)`.
- The first 6 followers on one target deal full damage, all others 35 % (Unique) or 12 % (Ultimate). The army stays strong without deleting a boss in one second.
- `finalHit` is never below what the creature does today.
- `armyPower` (0 to 5) in the settings makes everything stronger or weaker with one number.

## God steps

They unlock with the mastery of Summoner of Beginnings. This is where God grade is felt.

| Mastery | Ignores resistance and armour | New rule-breaker | Spirit Power bar |
|---|---|---|---|
| 0 % | 20 % | **Army of One**: followers never hurt each other or allies, and walk through them | 1,000 |
| 25 % | 40 % | **Crushing Presence**: a foe under 80 % of your EP loses 3 % of its max health, at most once a second for the whole army. Bosses and players: 0.3 % | 2,000 |
| 50 % | 60 % | **Divine Verdict**: a follower's hit ends a foe under 60 % of your EP that is below 25 % health. Never a boss, never a player | 3,000 |
| 75 % | 80 % | **King's Territory** (God art below). Verdict now from 50 % health | 4,000 |
| 100 % | 100 % | **Verdict at any health**, like Azathoth. **Growth**: every card fights with Rank S numbers. Rank S cards open | 5,000 |

`killBelow` and `shredBelow` already exist in `UltimateClass` and nothing reads them. These two rules finally use them.

## God arts (cost Spirit Power, not magicules)

The bar fills from kills: 60 for a foe of your own strength, much less for weak ones, 500 for a boss. A magic crystal gives 20 to 400 by quality. Mob farms do not fill it.

| Art | Cost | Wait | Effect |
|---|---|---|---|
| **Grand Muster** | 800 | 60 s | All your cards come out at once, around the target, up to the server's limit |
| **King's Territory** | 2,000 | 180 s | 30 blocks for 30 s. Followers +30 % damage, specials twice as fast. Foes cannot teleport out (players can, after 5 s). Nothing in the world is changed |
| **All Awaken** | 2,500 | 240 s | Every follower in the field uses its awakened move, one after the other, 4 ticks apart |
| **Phoenix Pact** (passive) | 3,000 | 30 min | A deadly hit leaves you at 50 % health with 3 s of protection. Price as in the story: all followers are sent home and half of the blessings are gone for 5 min |
| **Descent of Rion** | 5,000 | 20 min | The old God S comes for 45 s. Five sealed parts open one by one: right arm (strike 12x), left arm (shield for allies), legs (shock wave), torso (heals), head (light beam 20x). Normal hits go on in between |

## Blessings: cards make YOU stronger

Each card in the book gives points (H 1 up to S 9, double with Growth). The bonus gets close to the top value and never passes it.

| Cards of Rank A | Share of the top value |
|---|---|
| 10 | 41 % |
| 30 | 80 % |
| 60 | 96 % |

Top values: health +150 %, attack +100 %, armour +20, speed +50 %, max magicules +60 %, regeneration of magicules +100 %. Which type gives what is in file 2. Slots: 10 at the start, 90 at the end.

## Health

H 40 up to S 900, times command (Soldier 1.5, General 2, King 3), plus growth with EP. Minecraft stops at 1,024 health unless a mod raises the limit. What is above becomes damage reduction, at most 80 %. If your `max_health` limit is higher, put the real limit into `HP_ATTRIBUTE_CAP`.

## Where to connect it

1. `SummonBeast.doHurtTarget`: raw hit, then `BalanceLaw.damage`, then `finalHit`, then `BalanceLaw.cap(target, result)` **last**. Without the last step, "never weaker than today" would get around the 40 % limit against players.
2. `BalanceLaw.damage` adds a small share of a boss's health to **each** hit (`DamageSliver`). With 16 followers this adds up. Count it once a second per target for the whole army.
3. Against a player, all followers together may take at most 40 % of max health per second, not each one alone.
4. Damage source: the follower as direct source, the player as owner. Kills and drops then count for the player.
5. Owner offline or in another world: followers go home. No EP is read from a missing player.
6. One follower looks for a target every 10 ticks, each at a different tick. Awakened moves share one queue.

Add `SummonerPowerRules.java` to `skill/rules/` and the test to the mod's self-tests.
