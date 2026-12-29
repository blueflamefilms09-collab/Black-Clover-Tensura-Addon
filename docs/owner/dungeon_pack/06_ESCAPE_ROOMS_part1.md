# 06 - Escape rooms, part 1: the first 4

Part 1 of the escape-room file. It holds 4 of the planned 24, one for each of the four reward types the owner named first.

| # | Room | Reward type | Floors |
|---|---|---|---|
| 1 | The Djinn's Question | A Djinn Seal | 31+ |
| 2 | The Household Hearth | A household vessel | 21+ |
| 3 | The Sword That Waits | A hero weapon | 11+ |
| 4 | The Guild Hall After Hours | A Fairy Tail weapon | 11+ |

## The rules every escape room follows (short; the full version is in `09` in part 2)

**Lock-in.** The door closes behind the last player to enter (or after 10 s, whichever comes first). Inside, these are **blocked**: `/tpa`, `/home`, `/spawn`, `/back`, ender pearls, chorus fruit, every mod and Tensura teleport skill, rift travel and `/dungeon unstuck` (that one has a 2-minute delay, see below). **Fully mastered** teleport skills still work, if the owner says yes **(owner to confirm)**. The player sees the line *"The room holds you. Solve it, or wait for the seal to break."*

**Nobody is ever stuck for good.**
| Case | What happens |
|---|---|
| Logout inside | The player is saved as "in room X". On login: if the room is still open, they are put back at its door inside. If it was closed or reset, they go to the floor entry. |
| Death inside | Respawn at the floor entry with the items (`keepItemsOnDeath` inside escape rooms, the same as the pocket tombs). The room keeps going for the others. If nobody is left alive inside, the room resets after 12 s. |
| Server restart or crash | Rooms are never saved half-solved. On start, every room is closed and reset, and every player whose saved state says "in a room" is put at the floor entry. |
| A player left behind (the others solved it and left) | The door stays open for 60 s after the room is solved, for everyone. |
| A puzzle that breaks (a part does not answer, a block is missing, an exception) | A watchdog checks the room every 5 s. If no step moved forward for 4 minutes and a player is inside, the room offers the **Release Rune** (a glowing tile by the door): step on it and you are out, with no reward and no fail price. The admin log gets a line with the room id. |
| Too long | Every room has a hard limit (its "time"). When it runs out, the fail price is paid once, and the door opens. |
| Anything else | `/dungeon unstuck` still works inside, after a 2-minute wait while standing still. Admins: `/multiverse room free <player>`. |

**Fail price.** Each room has one (below). It is **never** a loss of brought gear (the owner's pick in the research doc), and never death from full health.

**Party size.** Every room has a solo and a party version. The party version adds steps that need two people at once, so nobody stands idle.

---

## 1. The Djinn's Question - Djinn Seal

**Story.** In *Magi*, a Djinn waits at the bottom of its dungeon and judges whether a would-be king is worthy before it binds itself to a Metal Vessel, which then bears an eight-pointed star. Sources: [Magi wiki, Djinn](https://magi.fandom.com/wiki/Djinn), [Magi wiki, Metal Vessel](https://magi.fandom.com/wiki/Metal_Vessel), [Magi wiki, Djinn Equip](https://magi.fandom.com/wiki/Djinn_Equip). **Could not confirm** a fixed canon "trial" procedure (the wiki excerpts do not describe one), so the steps below are my design in that spirit. In the room, a sleeping Djinn's voice asks you three questions. The answers are not words but **acts**.
**Reward.** One **Djinn Seal** (the existing item) of a sleeping Djinn. The Djinn ledger decides which one, so there is still one of each Djinn. If all 36 are taken: a God-grade relic chest instead.
**How often.** At most one Djinn room per party per 10 floors, from floor 31. Floors 31-100: 1 in 4 puzzle doors on a floor that has one. This replaces the 3 % vault chest Seal (`DjinnSources.vaultSeal`; keep it behind `djinnFromVaults = true` for the old way).

**Layout** (25 x 25, three rings around a sealed jar):
```
+-------------------------+
|  A    outer ring     B  |   A, B, C, D: four altars, each lit by a different act
|   +-----------------+   |
|   | 1  middle ring 2|   |   1, 2: two weighing scales (party: one player on each)
|   |   +---------+   |   |
|   |   |  (JAR)  |   |   |   JAR: the Djinn's vessel, an eight-pointed star on it
|   |   +---------+   |   |
|   | 3            4  |   |   3, 4: a mirror and a well
|   +-----------------+   |
|  C                   D  |
+-----------[DOOR]--------+
```

**Steps.**
1. **"What do you give?"** The four altars each ask for a gift: food, a weapon, magicules (5 % of max EP, drawn by the altar), and a piece of gear. You must light **three** of the four. Whichever one you hold back is "the thing you will not give", and the Djinn remembers it (it only changes its last line, no stats).
2. **"What do you weigh?"** The two scales: put items on them until they balance. The hint on the wall is "A king weighs both sides". Solo: one scale and a counterweight lever. Party: two players stand on the two plates at the same time.
3. **"Who are you?"** The mirror shows a shadow copy of the player (0.3 G health, copies their held weapon). Beat it. Party: each player meets their own copy, and the copies swap targets every 10 s.
4. The jar's star glows, and the Seal is given to the player who lit the most altars (ties: the first).

**Hints.** Each step has 3 hints, written on the walls in Djinn script; a plain-English line appears after 90 s, 180 s and 300 s of no progress. Hint 3 always says exactly what to do.
**Time.** 15 minutes.
**Fail price.** The Djinn turns away: you lose the altar gifts already given (food and the magicules; the weapon and the gear are returned) and get Weakness for 60 s. No Seal.
**Way out if it breaks.** The general watchdog and the Release Rune. If the Djinn ledger refuses at the end (all Djinn taken in the meantime), the God-grade chest is given instead.
**Worst case.** 1 mirror shadow per player (at most 4 per party), 20 rooms open server-wide (`escapeRoomsMax`) = 80 entities. Blocks: the room is part of the floor (built once with the floor), and only 4 altar block states and 2 lever states change.

---

## 2. The Household Hearth - household vessel

**Story.** In the mod, a Djinn's **household** shares a lesser summon with up to two allies (`DjinnHousehold`). The vessels of a household are bound by trust. This room is a home that has gone cold: you must light it again **together**.
**Reward.** A **household vessel**: a Metal-Vessel-grade item (Legend) that can host a household bond. **Open question:** the mod has no separate "household vessel" item today (household is a bond, not an item). Either (a) the reward is a Legend vessel relic picked from the existing vessel list, or (b) part 2 designs a new item. My advice: (a), no new item.
**How often.** Floors 21+, 1 in 6 puzzle doors.

**Layout** (21 x 15, three rooms in a row joined by doors):
```
+-------+-------+-------+
| HALL  | KITCH | HEARTH|
| plates| pots  |  fire |
| (x4)  | (x3)  | (cold)|
+--[D]--+--[ ]--+--[ ]--+
```

**Steps.**
1. **Set the table.** 4 plates, each with a name card. Each card names a thing a guest likes (a hint: "the hunter" likes meat). Put the right food on each plate. Party: each player can only carry one plate at a time.
2. **Cook.** 3 pots need 3 ingredients from the hall's shelves in the order of a recipe page. The page is torn into 3 pieces, hidden in the hall.
3. **Light the hearth.** The fire lights only while **two** heat stones are held on its two sides at once. Solo: one stone plus a pressure plate weighed down with the cooked meal. Party: two players.

**Hints.** Wall writing after 90/180/300 s, as above.
**Time.** 12 minutes.
**Fail price.** The food used is lost, and a 2-minute "cold" debuff: slowness I. Nothing else.
**Way out if it breaks.** The watchdog and the Release Rune.
**Worst case.** No entities. 7 block states change. The pressure plate is checked once a second only while the room is open.

---

## 3. The Sword That Waits - hero weapon

**Story.** A hero's weapon left in stone, waiting for someone worthy, like a sword in a stone. The mod's hero weapons each have a hero; the room is themed to the weapon it holds. It takes **many sets of hands** to free it, so the party must work as one.
**Reward.** One **hero weapon** from the mod's hero-weapon list (with its engravings, rule 6). Not one the player already has, if possible.
**How often.** Floors 11+, 1 in 5 puzzle doors.

**Layout** (27 x 27, a cross):
```
          [N]
           |
   [W]---(STONE)---[E]
           |
          [S]---[DOOR]
```
- STONE: the sword in its stone, with 4 chains running to the 4 arms.
- N, E, S, W: one trial room at the end of each arm, each with a lever that loosens one chain.

**Steps.**
1. **N, Strength:** push a heavy block down a 9-block track within 30 s (it slides back if you stop).
2. **E, Speed:** hit 6 targets that light up in turn, before each one goes dark (2 s each).
3. **S, Wisdom:** the hero's 3 deeds are painted on the wall out of order; press the plates in the right order (the order follows the hero's story).
4. **W, Will:** stand on the plate for 20 s while a ghost knight (0.4 G health) attacks you; it disappears at the end. Party: one stands, the others guard.
5. When all 4 chains are loose, the player who pulls the sword gets it.

**Solo vs. party.** Solo: everything in order, with more time. Party: the 4 arms can be done at the same time, and N needs two players.
**Hints.** After 90/180/300 s, as above.
**Time.** 15 minutes solo, 10 for a party.
**Fail price.** The chains tighten again (back to step 1 of the room) and 30 s of Mining Fatigue. Leaving or timing out costs nothing more.
**Way out if it breaks.** The watchdog and the Release Rune. If the reward list is empty (the player has every hero weapon), they get a Legend relic chest.
**Worst case.** 1 ghost knight per room. 20 rooms open = 20 entities. 1 moving block entity (step 1). 10 block states change.

---

## 4. The Guild Hall After Hours - Fairy Tail weapon

**Story.** A Fairy Tail guild hall at night, empty and dusty. The guild mark is in pieces on the floor. In *Fairy Tail*, the guild mark is a bond. Rebuild it and the hall opens its armoury.
**Reward.** One Fairy Tail weapon from the mod's Fairy Tail family (the frost and fire weapons, Erza's swords, and so on). **To check in part 2:** the exact list (my search only found `fairy_glitter_gauntlets` and two Fairy Tail-themed worn relics; it needs a full read of the item registry).
**How often.** Floors 11+, 1 in 5 puzzle doors.

**Layout** (31 x 21, one big hall, a bar, a request board, a back armoury):
```
+------------------------------+
| BOARD   tables    tables  BAR|
|  [?]   [T] [T]   [T] [T]  ===|
|                              |
|      (GUILD MARK on floor)   |
|   [T] [T]   [T] [T]          |
+--[DOOR]--------------[ARMOURY]+
```

**Steps.**
1. **The request board:** 5 jobs pinned up. Each one names an object hidden in the hall ("the drink Cana never finished" = a bottle under the bar).
2. **Each object found** is a piece of the guild mark. Put it on the floor mark (5 pieces, like a jigsaw: each piece fits in only one place).
3. **The last request** says *"Show your mark."* Every player in the room must stand on the finished mark at once. Solo: you stand on it, and a guild ghost (a non-fighting figure) stands with you.
4. The armoury opens.

**Hints.** After 90/180/300 s. The bartender ghost says the hint (a figure that talks, so the hint is part of the room, as the escape-room guides advise: [CTU Prague lecture](https://courses.fit.cvut.cz/NI-ESC/lectures/files/esc-room-design.pdf), [ClueQuest, linear vs non-linear](https://cluequest.co.uk/blog/entry/linear-vs-non-linear-escape-rooms-moving-forward-may-take-you-backwards)).
**Time.** 12 minutes.
**Fail price.** The pieces scatter back (as in a new room), and 60 s of Blindness I ("the lights go out"). Nothing else.
**Way out if it breaks.** The watchdog and the Release Rune.
**Worst case.** 1 ghost (no AI, no fighting) per room. 20 rooms open = 20 entities. 6 block states change.

---

## Why these rooms work as escape rooms (design notes)

- **Linear inside each step, open between steps** where a party is big enough (room 3's arms). A strictly linear room leaves players stuck and bored, so the design mixes both, with a single choke point at the end for the big moment ([CTU Prague lecture](https://courses.fit.cvut.cz/NI-ESC/lectures/files/esc-room-design.pdf)).
- **Every puzzle can be solved from its clues alone;** the hints only make it faster. Hint 3 always gives the answer, so nobody is stuck on one idea ([The Codex, 12 rules](https://thecodex.ca/12-rules-for-escape-room-puzzle-design/), [Room Escape Artist, dos and don'ts](https://roomescapeartist.com/2016/07/17/the-room-escape-artist-dos-and-donts/)).
- **Hints are part of the theme** (Djinn script, a ghost bartender), not a menu.
- **Party steps need two players at once,** so nobody stands idle while one player does everything.
