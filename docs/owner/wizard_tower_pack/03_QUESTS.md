# 03 The Mystic's tasks and what they open

Data draft: `quests.json`. Pictures: `06_UI_MOCKUPS/03_mystic_tasks.png` (everybody), `06_UI_MOCKUPS/09_mystic_devil.png` (only with a devil contract). The owner said yes to it on 2026-12-23. Nobody has played the numbers yet.
The names of the leaves come from the series: the wiki quotes that the three leaves stand for **faith, hope and love**, the fourth for **good luck**, and a devil lives in the fifth (English Fandom, Clover Kingdom page). Using them as marks is **invented for the mod**.

## The leaves
Every player has four numbers from 0 to 100. They never fall.
- **Faith**: you keep your word and finish quiet work.
- **Hope**: you face what is stronger than you.
- **Love**: you help others.
- **Luck**: you let the dice decide.
- **Devil**: **only people with a devil contract have this fifth leaf.** See below.

Most tasks can be done in more than one way. **The way you do it decides which leaf grows.** "How you walk matters more than where."

## Every week: three tasks
- 3 of 15, drawn per player from UUID + week number. A week is 168 real hours (setting).
- Not done? No penalty. New ones come next week. Nobody is locked out.
- All three done in a week: **1 star**.
- Everything works alone. "Others" can be villagers, tower people or followers.

| Task | Ways (marks) | About |
|---|---|---|
| The Lost Pages | give back (Faith 10) / read to Pell first (Love 10) | 8 min |
| The Thief at the Door | beat (Hope 10) / beat and let go (Hope 6, Love 6) | 5 min |
| Night Watch | relight the lantern 5 times (Faith 10) | 8 min |
| A Warm Meal | feed the tower (Love 8) / feed villagers or followers (Love 10) | 6 min |
| Bigger Than You | alone (Hope 10) / with friends (Hope 5, Love 5) | 10 min |
| Keep Your Word | promise 1, 2 or 3 board missions (Faith 4, 7, 10) | 15 min |
| The Wild One | beat an A-rank beast (Hope 8) / watch it for 30 s without hurting it (Love 8) | 10 min |
| The Torn Sky | clear a rift (Hope 10) / with a first-timer (Hope 4, Love 8) | 12 min |
| Three Different Pages | 3 spells, 10 casts each (Faith 8) | 6 min |
| Old Stones | charcoal rubbing in a ruin (Faith 8) | 12 min |
| Ask a Captain | talk to 3 Magic Knights (Love 6) | 5 min |
| Something to Show | earn 2 stars this week (Hope 8) | 15 min |
| **Three Cups** (new) | find the page under Moss's cups 3 times (Luck 8) | 3 min |
| **Let the Dice Walk** (new) | go where the die says (Luck 10) / go your own way (Hope 6) | 5 min |
| **What the River Gives** (new) | catch 5 things and keep them (Luck 8) / give them away (Luck 5, Love 5) | 6 min |

The draw must give at least two different leaves among the three tasks. "The Torn Sky" and "Ask a Captain" are only drawn if the player has been in the dungeon.

## The coin (Luck)
Once a week, after a task, you may flip the Mystic's coin. **It always gives 5 Luck.** Heads: you keep all marks of that task. Tails: you keep half of them. You decide if you want the risk. The server rolls it. It never touches devil marks.

## How long it takes
I let the computer play 3,000 made-up players who do all three tasks every week (`data/check_mystic_weeks.py`, run it again after you change a number): the first leaf is at 20 after about **2 weeks**, at 50 after about **5 weeks**, at 100 after about **11 weeks**. Luck reaches 50 after about 6 weeks. Who skips tasks needs longer.

## What the leaves open

| Leaf | At 20 | At 50 | At 100 |
|---|---|---|---|
| Faith | side quest **The Oldest Book** | **Djinn's whisper** | title + 3 stars |
| Hope | side quest **The Black Market Road** | **A beast noticed you** | title + 3 stars |
| Love | side quest **Pell's Empty Hands** | **A small friend** | title + 3 stars |
| Luck | side quest **The Coin with Two Heads** | **the fourth leaf: draw your social class again, once** | title + 3 stars |
| Devil (contract only) | the price creeps up 10 % slower | your devil rests 15 % shorter | Devil Awakening lasts 10 % longer, title + 3 stars |

In version 2 the class redraw came when all three leaves were at 50. Now it belongs to Luck. The fourth leaf *is* luck in the series.

## The fifth leaf: your devil
**Nobody sees it without a contract.** The server checks `DevilContract.hasContract()`. If there is none, it sends nothing about it: no empty leaf, no lock, no hint. With a contract the clover on the screen has five leaves and there is **one more task each week**, from your devil.

| What it wants | Do what it asks (Devil 10) | Bargain, your way (Devil 6 + 4) |
|---|---|---|
| Your last breath | win a fight on 3 hearts or less | win it with the devil asleep (Faith 4) |
| Food | beat 20 monsters while it is awake | only 12 undead or raiders (Love 4) |
| A real enemy | beat one beast of rank A or better while it is awake | bring a friend (Love 4) |
| To be seen | use 3 different devil arts, 5 times each | never on animals or villagers (Love 4) |
| Silence | play 20 minutes without waking it | and finish one board mission meanwhile (Faith 4) |
| New places | wake it in two different dimensions | wake it beside Moss and hurt nobody for 30 s (Love 4) |

- **Each finished devil task makes the bond better at once:** it counts as 10 minutes of use for the devil's mastery. Hook: `Mastery.used(player, contract, 600, true)`. The daily cap and the curve in `MasteryRules` stay as they are. So all arts, passives and the length of the awakening grow as they do today, only a bit sooner.
- **The three gifts** in the table above come on top. Hooks: one multiplier for the gain in `CorruptionRules.step`, one for `MasteryRules.cooldownSeconds` in `Mastery.ended`, one bonus for `durationSeconds`. With the empty road (04) the longer awakening **adds up**: 25 % + 10 % = 35 %, not more.
- The number is kept **per devil** (`devil_bond`, at most 4 devils). A different devil starts at 0. The old one is remembered, like `masteryStash`.
- Contract ended: the leaf is gone from the screen, the gifts stop.
- The devil's name comes from `WorldDevil`. The old devils without a name are "Your devil".
- The six lines are written for any devil. Later each of the 26 devils in `DevilNpcLines` can get an own line.
- **Not possible today:** a task like "cut one spell out of the air". Only the Zagred fight has such a hook, players have none.

## Beast Wills: today and with the Mystic
**Today (stays):** a Beast Will Core drops from wild beasts of rank A or better, about 0.4 to 2 % per kill with a cooldown of days, or a will is inherited. Up to 8 wills. Each asks for EP.
**New:**
- *A beast noticed you* (Hope 50): the next core roll has twice the chance until one core drops. Hook: one multiplier in the roll of `beastwill/BeastWillDrops`. Rank, cooldown and server drop scale stay.
- *A small friend* (Love 50): one C or B rank will is offered through `BeastWillApi.offer(player, willId, beastName, rank, "tower.small_friend")`. **Use `offer`, not `grant`**: `offer` keeps all checks and works once per key. If the player has 8 wills or too little EP, the offer waits at the Mystic. Which will: same affinity as the player's magic, else a random one of that rank.

## Djinn: today and with the Mystic
**Today (stays):** 36 Djinn, one holder each per server. Seals come from the first kill of a floor boss, cleared rifts, vault chests (3 %), trades. A Djinn is free again after its holder is away for 7 days.
**New:** *Djinn's whisper* (Faith 50): you name one affinity (heat, lightning, water, wind, life, strength, sound, light). The next Seal **you earn anyway** looks among sleeping Djinn of that kind first. None asleep: normal roll. Hook: the three places in `relics/djinn/DjinnSources` that call `HouseholdRules.pickSleeping` pass a list that is filtered first.
**Never promise a Djinn.** On a full server they are all taken.

## Rank and stars
Weekly set: 1 star. Leaf at 100: 3 stars each. That is at most about 4 stars a month plus 12 once (15 with a devil). A class step needs 10 net stars (`starsPerClass`). Use `MultiverseProfile.addStars`, so class rules and promotion stay the same.

## The four side quests
- **The Oldest Book:** three riddles, hints stand in the galleries. Ends with a note about grimoires going back to their tower when the owner dies (canon, Grimoire page).
- **The Black Market Road:** three thieves, then a note that points to **Revchi Salik**. In the anime Revchi wanted to sell a stolen grimoire there. It links the tower to the arena boss that exists.
- **Pell's Empty Hands:** walk Pell to three places. Pell got no book, like Asta at the ceremony. Pell never dies: if hurt, Pell sits down and you start that leg again.
- **The Coin with Two Heads:** Moss has a coin that never shows tails. Win five rounds of the cups, each one faster. You get the coin as a small thing to wear, only for looks.

## Do we use FTB Quests for this?
No, only for showing. FTB progress is shared by the **team**. Tower and exam must be per player. So the truth is in our own record. FTB chapters read our advancements.
Needed change in the existing page `arc02_exam`: the quest with the task *dimension `anime_multiverse:grimoire_library`* gets the task *advancement `anime_multiverse:start/tower_choice`* instead. Teams that finished it keep it. In `tower.mode=LIBRARY` also grant that advancement when the old way ends, so both ways work.
