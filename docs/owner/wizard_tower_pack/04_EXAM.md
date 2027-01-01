# 04 The Magic Knights Entrance Exam

Data draft: `data/exam_rules.json`. Squad gifts: `data/squad_gifts.json`. Pictures: `06_UI_MOCKUPS/14_coliseum_outside.jpg`, `06_UI_MOCKUPS/15_coliseum_inside.jpg`, `06_UI_MOCKUPS/04_exam_result.png` (result), `06_UI_MOCKUPS/06_exam_card_strength.png` and `06_UI_MOCKUPS/07_exam_card_seed.png` (the card before a test). Length: about 10 to 20 minutes (guess).

**Version 2, after the owner's call of 2026-12-23:** you really do every test. You fly, you plant and grow a seed, and you fight a random person from the anime who uses a real grimoire, until one of you is at 1 health.
**Version 3, same day:** a giant coliseum, 25,000 EP to enter, and every squad gives you a gift.

## What the anime does (English Fandom: exam page and arc page)
- Six months after the ceremony, in a big arena. **Anti-birds** peck at people with little mana.
- The nine captains watch. **William Vangeance** leads the exam and makes the brooms with his tree magic.
- Tests: fly a broom, blast a wall, hit a moving target, create something, make a seed grow, then a **duel** with a partner of your choice.
- **Sekke Bronzazza** duels Asta and loses. **Salim Hapshass** challenges Yuno and loses at once.
- Then each name is called. Captains who want you **raise a hand**. More than one: you choose. None: you failed. Yuno gets all nine. Asta gets none, until Yami tests his will and takes him.
- Royals do not have to take it (Magic Knights page).

## In the mod
**Ask for it:** the Tower Keeper, the gate of the coliseum, or `/multiverse exam`. You need a grimoire, **25,000 EP** and 25 spell casts.
**Why 25,000:** the grimoire comes at 20,000. So you have 5,000 EP to learn your book before somebody tests you. **Decided by the owner on 2026-12-23.** Setting `exam.minEp`, check it like `Ceremony.hasEnoughEp`. Below it the Keeper says: "The exam opens at 25,000 EP. You have 21,300. Learn your book first."
**Alone:** starts at once. **Together:** the first player opens it, friends within 32 blocks have 60 seconds to join, up to 8.

**All five tests are played, in this order. None can be skipped.** Before each one a card tells you in plain words what to do and how points work. The clock starts only when you press "I am ready", or after 45 seconds when others wait for you.

| # | Test | What you do | Points |
|---|---|---|---|
| 0 | Anti-birds | walk in. Few birds = much mana. Only for fun | 0 |
| 1 | Broom flight | fly through 8 rings in 90 s | 15 |
| 2 | Strength of magic | break the 5 rings of the wall with your strongest spell | 15 |
| 3 | Aim | 10 moving marks in 45 s, with a **training bolt that everybody gets** | 15 |
| 4 | Growing the seed | plant a mana seed and grow it with your mana, 60 s | 15 |
| 5 | The duel | fight a random rival until one of you is at 1 health | 40 |

"Create something with magic" from the anime is left out. A computer cannot judge it fairly.

### 1. Broom flight
- The server looks: **can you fly?** `getAbilities().mayfly`, or the attribute `NeoForgeMod.CREATIVE_FLIGHT` is above 0. `DevilContracts` asks the same way. That covers races, wings and skills in one check.
- **Yes:** you may fly with your own wings, or take the broom. **No:** you get the broom.
- To check when building: a Tensura race whose flight is a skill that is switched off reads as "cannot fly". Then the card says "Switch on your flight, or take the broom".
- The course is a loop around the arena: 8 rings, 4 to 26 blocks high, inside radius 38. The next ring glows, an arrow at the edge of the screen shows where it is.
- Leave the course for 5 seconds: you are put back at the last ring. Fall: the same, no damage.
- Fair for both: own flight is held to the speed of the broom while the test runs. Teleports do not count a ring, you must cross it.
- Broom: a small ridden thing. Look where you want to go, Forward speeds up, Sneak brakes. Nobody has to learn new keys.

### 2. Strength of magic
What the player reads: **"Hit the wall with your strongest spell. You get one practice hit. Then three tries, and only the best one counts. The wall knows your level. It is as hard for you as for everybody else."**
- The wall has five rings, one inside the other. A good hit breaks more of them, from the outside in. Each broken ring is 3 points. **You see your result on the wall, no number to understand.**
- Behind it: rings break at 40, 60, 80, 100 and 125 percent of a usual strong hit for somebody with your EP ("par", see the end).
- Healers and barrier mages: any spell that does damage works. The devil's arts and weapon skills count too.

### 3. Aim
Ten marks fly in fixed curves. The server works out where each one is, the game only draws them. Hit = 1.5 points.

### 4. Growing the seed
- You get a **mana seed**. Put it into the pot yourself (right click). It is a thing for the exam only, it leaves your bag at the end.
- Then feed it: **hold Use on the pot to pour your mana into it**, 2 percent of your magicules a second, or **cast any spell of your grimoire at it**.
- The seed drinks and rests in turns. **Leaves up = thirsty, pour now. Leaves down = full, wait.** Drinking lasts 2 to 4 seconds, resting 1 to 3, never the same twice.
- Five steps: sprout, small plant, big plant, young tree, full bloom. Each step is 3 points. Pour while it rests for more than half a second: it goes back one step.
- Plant magic mages get a bigger flower, not more points.

### 5. The duel
- **The game picks your rival by chance.** You do not choose. Never the same one twice in a row.
- The rival is as strong as you (same EP) and has a **real grimoire**. They cast the same pages a player with that magic casts, pay mana for them and have cooldowns.
- **Whoever is at 1 health first has lost.** Nobody dies: the server stops every blow at 1 health, for both. After 6 minutes the one with the higher share of health wins.
- **Win: 40 points. Lose: up to 28**, by how much health you took from the rival.
- Everything you own is allowed, except other people: no pets, summoned helpers from outside, no healing from friends. Totems do not go off and are not used up. No item is lost, no Weakness after it.

| Rival | Chance in 100 | Magic (book in the mod) | How they fight | Look |
|---|---|---|---|---|
| Sekke Bronzazza | 20 | bronze (`BronzeBook`) | hides behind bronze, cheap trick when low | **new skin** |
| Salim Hapshass | 16 | lightning (`LightningBook`) | loud, keeps far away | **new skin** |
| Klaus Lunettes | 16 | steel (`SteelBook`) | careful, spears from the middle | in the mod |
| Leopold Vermillion | 16 | flame (`FireBook`) | runs at you | in the mod |
| Magna Swing | 14 | flame (`FireBook`) | throws fireballs, never backs off | in the mod |
| Luck Voltia | 12 | lightning (`LightningBook`) | very fast, close, laughs | in the mod |
| Yuno | 6 | wind (`WindBook`) | the hard one, all distances | in the mod |

Canon: Sekke and Salim are the duels of the exam in the anime. Klaus, Leopold, Magna and Luck were already knights that day, so in the mod they are "knights who help out as examiners" (**invented for the mod**; that they were knights already is from memory, I did not look up their pages).

**Good news for the builder:** the mod already lets a non-player cast real pages. `avatar/cast/SimulatedPlayerCaster` does it for Avatars. It takes an `AvatarEntity`, and an avatar that implements `HasGrimoire` hands over its own book. So try first: `ExamRivalEntity extends AvatarEntity implements HasGrimoire`, book from `NUSkills.bookFor(magic).createDefaultInstance()`, open pages with `PageBits` and `PageTier` (copy how `aptitudeSources` does it). Check that nothing of the pet side comes along: no owner, not tameable, never saved, no naming, no drops, no EP. `ArcNpcEntity` cannot be used, it cannot be hurt.

## The empty road (some people have no feeling for mana)
Like Asta. **3 of 100 players**, rolled once, at the seed test of their first exam, and kept forever.
- In the exam: the seed does not move, whatever you pour. The captains whisper. A line comes up: *"Nothing. Not even a sprout."* You get 0 points here, and at the wall and in the duel fists and weapon count as well as spells.
- If you win the duel, or stand your ground in the last question, **Yami raises a hand in any case**.
- After the exam you are asked once: **take the empty road, or not?** Not = a normal player, as if nothing happened. So nobody is punished by a dice roll.

| If you take it | Number (proposal) | Where in the code |
|---|---|---|
| a new devil contract starts with more mastery | 25 % in place of 10 %, so the second art is open at once | `Mastery.of`, `DevilConfig.masteryStart()` |
| your bond with the devil grows faster | x2 | the rate in `MasteryRules.gain` |
| Devil Awakening lasts longer | x1.25 | the awakening time in `MasteryRules` |
| devils come to you more often | x3 (2 % becomes 6 % per roll) | `DevilCalling` |
| **the price:** your own spells cost more | +10 % | `socialCost` in `Heritage` |

- **You keep your grimoire and your magic.** Taking magic away from somebody who played for hours would be cruel.
- It gives **no** anti-magic by itself. The game rule `antiMagicEventOnly` stays the boss there.
- The daily cap of devil mastery stays. So x2 is strong, but nobody is done in a day.
- Switch: `exam.emptyRoadPercent` (3, 0 = off).

## The captains
Each captain likes different things (`taste_percent`) and has a line (`raises_hand_at`). I ran the numbers with a small script (`data/check_exam_hands.py`, run it again after you change a number):

| Kind of player | Points | Hands | Who |
|---|---|---|---|
| star pupil | 98 | 9 | all nine, like Yuno |
| good at everything, won the duel | 78 | 6 | all but Golden Dawn, Silver Eagle, Blue Rose |
| average, lost a close duel | 59 | 1 | Black Bull |
| strong fighter, bad at the small tests, won | 56 | 1 | Black Bull, like Asta |
| careful, lost the duel early | 57 | 3 | Blue Rose, Aqua Deer, Coral Peacock |
| the empty road, won the duel | 67 | 2 | Black Bull, Green Mantis |
| new to games, lost | 33 | 0 | the last question |

With 20,000 made-up players (skill around 62 of 100) about **1 in 6 got no hand** in the first round, and about **1 in 6 got all nine**. The made-up players are my guess, so test with real people and move `raises_hand_at`.

## Nobody raises a hand
**The last question** (like Yami with Asta): Yami asks you one thing, then you must stay on your feet for 60 seconds against him holding back. Done: the Black Bull raise a hand. Not done: the exam is over, try again after 20 minutes. No limit on tries.

## What you win
- **Your squad:** you pick one squad that raised a hand. It is saved as `exam.squad`, shown in your status and in the Hub talk, **and it gives you the gift of that squad** (next part). It does not touch player squads. Those are FTB parties and stay the players' own choice. If you make or join one, the look of your invited squad is offered first (`SquadStyle`).
- **Stars, once:** 1 or 2 hands = 1, 3 to 5 = 2, 6 to 8 = 3, all nine = 5. A class step needs 10.
- **Robe** of that squad: only cosmetic. The Black Bull robe exists. The others: recolour it, no new model.
- Not happy with your squad? Take the exam again and pick another hand. No stars the second time. The old gift goes, the new one comes.
- Rank: you start as **5th Class Junior Magic Knight**, like everybody in the series.

## Every squad has a gift
Small, and always about missions and the Mystic's tasks. The owner said yes to all nine on 2026-12-23. Numbers: `data/squad_gifts.json`.

| Squad | Captain | What you get |
|---|---|---|
| Golden Dawn | William Vangeance | finish a mission in half its time: 1 extra star |
| Silver Eagle | Nozel Silva | beasts of rank A or better count as 3 kills in missions |
| Crimson Lion Kings | Fuegoleon Vermillion | mastery +10 % for 15 minutes after each finished mission |
| Blue Rose Maidens | Charlotte Roselei | your missions have half as much time again (45 minutes, not 30) |
| Black Bull | Yami Sukehiro | below half health your kills count twice in missions |
| Aqua Deer | Rill Boismortier | once a week you may swap one of the Mystic's tasks for a new one |
| Green Praying Mantis | Jack the Ripper | every fourth kill in a mission counts twice |
| Purple Orca | Kaiser Granvorka | Hub prices 5 % lower for one game day after a finished mission |
| Coral Peacock | Dorothy Unsworth | the Mystic's coin never costs you marks, tails or not |

- Hooks: `MissionBoard.credit` (count a kill as more, extra star), `MissionBoard.take` (time), `ABILITY_MASTERY_GAIN` like in `Heritage` (Crimson), `ShopRules.price` (Orca), the tower's own draw and coin (Deer, Peacock). The board pays the same stars for a mission, only faster. Only Golden Dawn pays one more, at most 5 a day because of `BOARD_PER_DAY`. **Count that before release:** stars drive the rank.
- Gains add up with class and kingdom, they do not multiply. Crimson 10 % + Commoner 10 % = 20 %.
- The ideas fit the captains, but they are **invented for the mod**.
- `SquadStyle` says today: "a style is cosmetic, it changes no number". That stays true for player squads. The gift hangs on `exam.squad`, not on the player squad. Else friends would all have to be in the strongest one.
- Settings: `exam.squadGifts` (true), `exam.squadGiftPercent` (100, 0 = off, 200 = double).

## Existing knights
Today everyone is a 5th Class Junior from the start. New rule: **before the exam the label says "Applicant"**. Only the label. Stars, missions, Hub and squads all keep working, nothing gets locked. Everyone who already plays (see 01) counts as passed. They have no squad yet, so no gift. They may take the exam once to get one.

## Where it happens: the coliseum
The anime shows a round stone coliseum with two rows of arches, seats inside, a captains' balcony and a statue with a light on the rim (English Fandom picture "Magic Knights entrance exam venue", looked at only).
**Our plan: 147 x 147 blocks, the wall 38 high, the statue up to 60, 328,274 blocks.** Two rows of 28 arches, 16 rows of seats, a covered walk, a big south gate, a balcony with nine seats and the nine banners. The floor has radius 41 with **eight duel rings**. Script and pieces: see 02, "The block plan in this pack". The same honest list counts here: a first plan, not a finished build.

**It stands in the Overworld, and you really walk in.** Ring structure like the tower, `distance` 22, about 970 to 1,850 blocks from 0,0. `/multiverse path coliseum` gives the soft hint. The Keeper takes you there at once if you ask, so nobody has to walk.

**But the exam itself runs in a copy.** Why: one building can hold one exam. With 30 players waiting that would be a queue of hours.
- You walk through the dark tunnel of the gate and come out in a copy of the same coliseum in the dimension that exists (`anime_multiverse:arc_arena`). It looks the same, so it feels like one building.
- **At most 4 exams at once, 8 players each.** The rest waits on the stands, sees its number, and may watch a running exam.
- The four copies have their own places, 512 blocks apart, away from the places of `ArenaGrid` (its cells are 256 wide, the widest arena today is 81, ours is 147). They are built once and used again and again. Nothing grows.
- **Never build a copy in one tick.** `ArcArenaBuilder.place` does that today for small arenas. 328,274 blocks at once would freeze the server. Build 2,000 blocks per tick. That is about 8 seconds, hidden in the 60 seconds of joining. Only the first exam in each copy needs it.
- `ReturnBook` brings everybody back to the gate.

**Eight players at once:** flight, wall, aim and seed run for all at the same time. In the duel each pair gets its own ring, radius 12. **Only the two in a ring can hurt each other**, a wide spell passes through everybody else. Blocks cannot be broken, as in the other arenas.
Rings, marks and the wall are drawn by the game and worked out by the server. They are no entities. So one exam has at most 9 captains, 8 rivals, 8 brooms and 8 pots, that is 33.
**The crowd on the stands is drawn by your own game** (flat little figures, at most 200, off beyond 64 blocks). No entities.

**The captains really sit there:** William Vangeance (Golden Dawn), Nozel (Silver Eagle), Fuegoleon (Crimson Lions), Charlotte (Blue Rose), Yami (Black Bull), Rill (Aqua Deer), Jack (Green Mantis), Kaiser (Purple Orca), Dorothy (Coral Peacock). Each under the own banner, each says one line when the hand goes up.

**Careful:** `ArcArenaDirector` thinks "one boss per place". The exam needs its own small director (`exam/ExamSession`) and must not start boss fights. Log out during the exam: 2 minutes to come back, then it ends without a penalty.

## Reused and new
| Part | State |
|---|---|
| arena dimension, travel, way back, block guard | reused, the exam gets its own four places |
| coliseum | **new** building, block plan in this pack |
| nine squad gifts | **new**, on top of the mission board and the Mystic |
| Yami, William, Nozel, Fuegoleon, Charlotte, Jack, Dorothy as people | reused looks, sit on the stand |
| Rill Boismortier and Kaiser Granvorka | **new** people (only names in `SquadStyle` today) |
| `KnightRank`, `MultiverseProfile`, `addStars`, `SquadStyle` | reused |
| casting real grimoire pages (`SimulatedPlayerCaster`, `HasGrimoire`) | reused, today only Avatars use it |
| Klaus, Leopold, Magna, Luck, Yuno | reused looks, new fighting body |
| devil mastery and devil offers | reused, get one multiplier each |
| Revchi Salik | reused as he is: tower story, not in the exam |
| 5 tests, broom, mana seed, rivals, empty road, score, hands, screens, director | **new** |
| advancement `arcs/entrance_exam` (today it fires after the questionnaire) | kept as it is; a new one `arcs/exam_passed` comes after it |

`docs/magic_knights.md` lists the entrance exam under "not in this release". So this is **new**, not a replacement.

## The two hardest parts
1. **The wall's "par".** How hard is a usual strong hit at 20k, 100k, 1M EP? I do not have it. The builder logs 20 hits at five EP sizes (`/multiverse exam par`) and puts the middle value in the table. Until then: par = the player's practice hit, and the rings break at 60, 80, 100, 115 and 130 percent of it.
2. **Is a rival with your EP a fair fight?** An Avatar thinks slower than a person, but its spells hit as hard as yours. Nobody has tried it. `ep_share` in `data/exam_rules.json` is the knob. Goal: a normal player wins about half of the duels, in 1 to 3 minutes.
