# 05 Social class, rolls, Fate and other Black Clover systems

Data draft: `data/class_rules.json`. The owner said yes to the table and the odds on 2026-12-23. Nobody has played the numbers yet. Also decided by the owner: the chosen path picks the magic only, the rest is rolled, and class must matter in the whole mod.

## What class does today (from `mana/Heritage.java`)
It already works. Commoner: learning +5 %, no downside. Peasant: +4 health, speed +3 %, stars x1.1, but power x0.96 and cost x1.05. Noble: mastery +5 %, power x1.04, cost x0.97, armor -1. Royalty: luck +1, cost x0.95, but -2 health and stars x0.9.
The table below **replaces** those numbers, behind `class.rework` (false = today's numbers).

## The new table: trade-offs, not a ladder

| Class | Idea | Gets | Pays | Why this size |
|---|---|---|---|---|
| **Commoner** | works hard, learns fast | EP +10 %, mastery +10 %, learning +5 % | spell power x0.97 | the owner's wish. 10 % is as big as the Diamond Kingdom's magicule bonus, so you feel it but it does not break the curve |
| **Peasant** | survives with nothing | max health +10 %, speed +3 %, stars x1.10, hunger 15 % slower | spell power x0.96, cost x1.05 | keeps today's numbers. Health grows with you instead of a flat +4 |
| **Noble** | born to mana | spell power x1.04, cost x0.97, mastery +5 %, mana and aura regen +10 % | armor -1, Hub prices +5 % | nothing is taken from nobles who play today except a few coins |
| **Royalty** | rare, soft hands | luck +1, cost x0.95, regen +10 %, EP +3 %, Hub prices -5 % | health -2, stars x0.90 | a little of all. Slow in rank, because the family name does not count for stars |

After you earn 1,000,000 EP the usual way: Commoner has 1,100,000, Royalty 1,030,000, Peasant and Noble 1,000,000. Noble hits about 7 % harder than Commoner. So: **grow faster or hit harder.**

**Do not raise the maximum magicule for Nobles.** The plan said "+10 % mana pool". In Tensura, EP *is* maximum magicule plus maximum aura. A bigger pool would raise EP itself and open EP gates. Regen does the same feeling without that.

## Where each effect goes in
| Effect | Place in the code |
|---|---|
| EP | Tensura's `MAGICULE_GAIN` and `AURA_GAIN` in `Heritage.socialMods`, **and** `TensuraBridge.addBaseEp` when the target is a player (the Ascendant boss gain skips the attributes, see `BossCoreEvents`) |
| mastery, learning | `ABILITY_MASTERY_GAIN`, `ABILITY_LEARNING_GAIN`, already used |
| grimoire and mod skill mastery that Tensura does not count | one helper `ClassRules.mastery(player, amount)` at the places that add mastery. List them first |
| health, speed, armor, luck, regen | `Heritage.socialMods` (attributes) |
| power, cost, stars | `socialPower`, `socialCost`, `starMult` exist |
| hunger | new small hook. Check `balance/HungerBan` first |
| Hub prices | `ShopRules.price(offer, scale)`: multiply `scale` on the server. The screen must show the same price |

Rules: only for players who have been **accepted** by a grimoire. Today "no class yet" reads as Commoner, so without this check every new player gets +10 % EP for free.
All gain bonuses add up, they do not multiply (`ADD_MULTIPLIED_BASE`, as in `Heritage`). The biggest possible stack: Commoner 10 + Diamond 10 + Slime blood 10 + Fate 5 = **+35 % magicule gain**. For mastery: Commoner 10 + Crimson Lions 10 + Fate 25 for some hours. Mode Ladder and Hell Mode multiply on top, as today.
Settings: `class.rework` (true), `class.strengthPercent` (100, 0 = off, 200 = double).

## How a class is rolled (chosen path, Fate)
Commoner 45, Peasant 30, Noble 20, Royalty 5 in 100. Reason: the series shows few royals and mostly commoners (search summary only). The full trial keeps deciding by answers.
Kingdom: even, 25 each. Blood: use the rule the questionnaire uses for equal scores, no new table.
Leaves: `LeafRoll` with random answers. Real odds with default settings: **three leaves 78 in 100, four leaves 22 in 100, five never.**

## Drawing the class again
Rare and once: the **fourth leaf** at the Mystic (Luck at 50, about six weeks). You see the new class and may keep the old one. The hard way, the Sigil of Rebirth, stays as it is.

## Fate: the gift (yes from the owner)
| Chance | Gift | Note |
|---|---|---|
| 70 | mastery +10 % for 1 hour | counts only while you are online |
| 25 | mastery +25 % for 3 hours, plus one skill page | one more unlocked spell page of your own magic. If that is too strong: only the mastery bonus |
| 5 | EP gain +5 % forever, once per player | if you have it already, you get the middle gift |

Rolled on the server, one time per grimoire. A Reborn player who picks Fate again rolls again. Rebirth costs a nether star and has a 7-day wait, so nobody can farm it cheaply.

## Three paths in one look
| | Full trial | Chosen path | Fate |
|---|---|---|---|
| Magic | answers | **you** | rolled |
| Class, kingdom, blood | answers | rolled | rolled |
| Leaves | answers, best road to four | rolled 78 / 22 | rolled 78 / 22 |
| Gift | none | none | 70 / 25 / 5 |
| Time | about 7 min | about 1 min | seconds |

Same pool of magics on every path: `MagicFlavors.pool()`. The rebirth hook `RebirthWizardHooks.poolFor` may change the pool: ask it too.

## Other Black Clover ideas, judged
| Idea | My verdict | Why |
|---|---|---|
| **1. Social class everywhere** | **first** | small, the owner wants it, code place exists |
| **2. Show the kingdom perks** | second, very small job | they already work, nobody sees them. One card in the status screen |
| **3. Anti-birds in the wild** | third, small and lovely | birds that sit near players with little mana. Pure mood. 6 birds per player at most |
| **4. Stars open comforts** | good, later | 4th daily mission at Intermediate, 2 % off at the Hub per class. Comfort, not power |
| **5. Ceremony Day** | good, later | once per game year all towers glow and new players get their letter without the EP rule. Needs a yes: it touches the 20,000 EP gate |
| 6. Element affinity (your magic's kind is strong or weak against others) | later, test first | touches damage in the whole mod. 107 magics to sort |
| 7. Leaves as a rank for the whole mod | **no** | leaves are rolled. A lucky roll would be better forever in everything |
| 8. Books return to the tower when you are reborn | nice small detail | canon (Grimoire page). Your old book stands on the shelf with your name |
