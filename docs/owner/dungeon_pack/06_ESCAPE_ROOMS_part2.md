# 06 - Escape rooms, part 2: the other 20

Made by `_tools/gen_pack.py` from `_tools/rooms_data.py`. Every room follows the shared rules in `06_ESCAPE_ROOMS_part1.md` (lock-in, the safety table, the watchdog and Release Rune, fail prices never take brought gear) and `09_RULES_AND_SAFETY.md`. Hints appear after 90 s, 180 s and 300 s without progress; hint 3 always gives the answer.

Rooms in total: 24.

## Index

| # | Room | Reward | Floors |
|---|---|---|---|
| 5 | The Flooded Throne | Djinn Seal (water, storm and ice Djinn only) | 61+ |
| 6 | The Mirror of Kings | Djinn Seal (light, life and mind Djinn) | 81+ |
| 7 | The Radar Maze | One Dragon Ball (if the mod's Dragon Ball rules allow it; else a Dragon Radar charge) | 41+ |
| 8 | The Seven Doors | A Sin weapon (the mod's sinweapons family) | 71+ |
| 9 | The Silent Grove | A spirit blade (the mod's spiritblades family) | 31+ |
| 10 | The Hall of the Chosen | The Valkyrie lance family item | 51+ |
| 11 | The Painted Deck | A Summoner card or Blank Card (the gacha/summoner family) | 21+ |
| 12 | The Beast's Den | A Beast Will core (Beast Will family; a new extra source, the old ones stay) | 61+ |
| 13 | The Smith's Riddle | A Tensura engraving book (an engraving from #tensura:engraving) | 11+ |
| 14 | The Crystal Clock | 3 high-quality magic crystals (needed for Djinn binding) | 21+ |
| 15 | The Star Chart | A Genesis core (the avatar family's rare drop) | 201+ |
| 16 | The Talking Armoury | A sentient item (dungeon/sentient family) | 41+ |
| 17 | The Fitting Room | A gacha armour piece | 21+ |
| 18 | The Library of Leaves | A grimoire page (Black Clover family; opens a page as the mod already does) | 31+ |
| 19 | The Shadow Census | 3 Shadow Cores | 21+ |
| 20 | The Celestial Keys | A Celestial Key (Fairy Tail family) | 41+ |
| 21 | The Seven Star Shrine | A Seven Star hero weapon | 61+ |
| 22 | The Long Table | A household vessel (Legend vessel relic) | 61+ |
| 23 | The Gravity Room | A Saiyan training item (saiyan family) | 41+ |
| 24 | The Forge That Remembers | Relic upgrade material (the relics/upgrade family; never a relic itself: relics stay with bosses) | 31+ |

## 5. The Flooded Throne - Djinn Seal (water, storm and ice Djinn only)

**Story.** A Djinn of water sleeps under a drowned throne room; the water level is its patience.
**Floors.** 61+. **How often.** Shares the Djinn room slot: 1 Djinn room per party per 10 floors, this variant on 1 in 3 of them.

**Layout.**
```
+-----------------------+
| V1     THRONE      V2 |   V1-V4: valves (lever + wheel)
|        (seal)         |   water level falls one step per correct valve
| V3                 V4 |   STEPS: 3 stone steps that rise as the water falls
|  ~~~~ STEPS ~~~~      |
+--------[DOOR]---------+
```

**Steps.**
1. Read the four tide marks on the walls: they show the order the valves were closed long ago.
2. Open the valves in that order; a wrong valve raises the water one step (it reaches the knees at worst, slows you, never drowns: no real water, a slow + bubbles Fx).
3. When the water is gone, the throne shows a whirlpool symbol; stand on the 3 steps in the order of the symbol's arms.
4. The seal rises from the throne.

**Hints.** Hint 1 'The tide forgets the last thing first.' Hint 2 points at the lowest mark. Hint 3 names the order.
**Time.** 15 minutes.
**Solo.** Valves can be turned one at a time.
**Party.** Valves V1 and V4 must be turned together (two players).
**Fail price.** The water floods back (start again) and 60 s of Mining Fatigue; the room keeps the time running.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities; 8 block states; a slow effect on players inside.

## 6. The Mirror of Kings - Djinn Seal (light, life and mind Djinn)

**Story.** In Magi a king must know what he is. The mirror shows each player as the king they could become, and asks them to choose.
**Floors.** 81+. **How often.** Djinn room variant, 1 in 3.

**Layout.**
```
+-------------------+
| [M1] [M2] [M3]    |   M1-M3: mirrors of three kings (warrior, sage, ruler)
|                   |
|   (CROWN DAIS)    |   CROWN DAIS: stand here to choose
+------[DOOR]-------+
```

**Steps.**
1. Each mirror tells a short story of a king; one of them is a lie (the shadow in that mirror does not match the story).
2. Break the lying mirror (a hit).
3. Stand on the dais and choose one of the two true kings; your choice gives a small title, both open the seal.
4. Fight your 'king' reflection (0.3 G), which uses your held weapon.

**Hints.** After 90/180/300 s the Djinn voice points at the shadow.
**Time.** 12 minutes.
**Solo.** As written.
**Party.** Each player stands on the dais once; the reflections fight together.
**Fail price.** Breaking a true mirror: Weakness 60 s and the mirrors re-form.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** 1 reflection per player (at most 4).

## 7. The Radar Maze - One Dragon Ball (if the mod's Dragon Ball rules allow it; else a Dragon Radar charge)

**Story.** A Dragon Ball fell into the dungeon. The radar beeps, but the maze shifts.
**Floors.** 41+. **How often.** 1 in 10 puzzle doors; at most 1 Dragon Ball per party per 50 floors.

**Layout.**
```
+---+---+---+---+---+
|   |   | * |   |   |   a 5x5 grid of small cells with sliding walls
+---+   +---+   +---+   *: the ball (moves when the walls slide)
|       |   |       |   a radar pedestal at the door shows distance only
+---[DOOR]----------+
```

**Steps.**
1. Take the radar from the pedestal: it beeps faster as you get closer.
2. Walls slide every 30 s; plates in the corners stop the slide for 60 s.
3. Reach the ball cell and pick it up.

**Hints.** Hint 1 'Stop the walls first.' Hint 2 lights the corner plates. Hint 3 draws the path.
**Time.** 10 minutes.
**Solo.** Two corner plates can be held with blocks you carry.
**Party.** Each player holds a corner plate; one walks.
**Fail price.** The ball jumps to another cell and 30 s Slowness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities; up to 16 wall block states change every 30 s while players are inside.

## 8. The Seven Doors - A Sin weapon (the mod's sinweapons family)

**Story.** Seven doors, one for each sin. Behind each is a temptation; resist all but one.
**Floors.** 71+. **How often.** 1 in 8 puzzle doors.

**Layout.**
```
+-----------------------------+
| [P] [G] [W] [E] [L] [Gl] [S]|   seven sin doors (pride, greed, wrath, envy, lust, gluttony, sloth)
|                             |
|        (ALTAR)              |
+-----------[DOOR]------------+
```

**Steps.**
1. Each door offers a buff if you take its item (for example Greed: double gold). Taking it locks that door's sin to you.
2. The altar asks for exactly one sin. Players must refuse the other six (open the door, look, leave the item).
3. Bring the one chosen sin's item to the altar; the matching Sin weapon is given.

**Hints.** The altar's riddle names the sin of the hidden weapon.
**Time.** 12 minutes.
**Solo.** As written.
**Party.** Each player may take one sin; the altar asks for the one sin they all agree on (all must stand on the altar).
**Fail price.** Taking a second sin: its buff turns into its curse for 2 minutes (for example Sloth: slowness II). No gear lost.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities; 7 door states.

## 9. The Silent Grove - A spirit blade (the mod's spiritblades family)

**Story.** Spirits only come to those who wait in silence.
**Floors.** 31+. **How often.** 1 in 8 puzzle doors.

**Layout.**
```
+-------------------+
|  T   T   T   T    |   T: trees with spirit lights
|     (POOL)        |   POOL: the blade rests in it
|  T   T   T   T    |
+------[DOOR]-------+
```

**Steps.**
1. Stand still on the moss ring for 20 s (moving or attacking resets it).
2. Spirit lights fly in a pattern between the trees; touch the trees in the same order.
3. Reach into the pool: the blade appears.

**Hints.** After 90/180/300 s.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** All players must stand still at once.
**Fail price.** The lights scatter (start again) and 30 s of Blindness I.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** Lights are Fx; no entities.

## 10. The Hall of the Chosen - The Valkyrie lance family item

**Story.** A valkyrie chooses the brave. Prove courage, not strength.
**Floors.** 51+. **How often.** 1 in 10 puzzle doors.

**Layout.**
```
+---------------------------+
| SHIELD WALL (moving)      |   a moving wall of ghost shields pushes toward the door
|  -> -> -> -> -> ->        |   LANCE: on a plinth behind the wall
|               (LANCE)     |
+--------[DOOR]-------------+
```

**Steps.**
1. Walk toward the shield wall without blocking or attacking; it pushes you back if you do either.
2. Three ghost valkyries ask a yes/no question each (courage questions); answer by standing on Yes or No plates.
3. The wall parts; take the lance.

**Hints.** The right answers are always the brave choice.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** All walk in one line; anyone who blocks pushes all back.
**Fail price.** The wall pushes you to the door; 30 s Weakness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** 3 non-fighting ghosts.

## 11. The Painted Deck - A Summoner card or Blank Card (the gacha/summoner family)

**Story.** A card painter's study; the painting on the wall comes alive if the cards are dealt right. (Miren, the Cardless, would like this room; no Miren appears.)
**Floors.** 21+. **How often.** 1 in 6 puzzle doors.

**Layout.**
```
+-------------------+
| EASEL  [ ][ ][ ]  |   three card stands
|        TABLE      |   DECK: 12 cards
+------[DOOR]-------+
```

**Steps.**
1. Find 12 cards around the room.
2. Lay 3 cards on the stands so their creatures match the easel's painting (a card's rank must be the painting's colour).
3. The painting's creature steps out (0.2 G) and must be beaten; it leaves one card.

**Hints.** After 90/180/300 s.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** Each player picks one stand.
**Fail price.** Cards scatter; 30 s Slowness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** 1 creature.

## 12. The Beast's Den - A Beast Will core (Beast Will family; a new extra source, the old ones stay)

**Story.** A great beast's den; it does not fight, it tests whether you can calm it.
**Floors.** 61+. **How often.** 1 in 10 puzzle doors.

**Layout.**
```
+---------------------+
|  (BEAST, sleeping)  |
|  BONES  FOOD  WATER |
+-------[DOOR]--------+
```

**Steps.**
1. Feed it what it eats (bones show what it ate).
2. Bring water from the stream in a bucket without spilling (sprinting spills).
3. Sit by it for 30 s; it lays down a core.

**Hints.** After 90/180/300 s.
**Time.** 12 minutes.
**Solo.** As written.
**Party.** One feeds, one fetches water.
**Fail price.** It growls and pushes everyone out; 60 s Weakness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** 1 non-fighting beast.

## 13. The Smith's Riddle - A Tensura engraving book (an engraving from #tensura:engraving)

**Story.** A dwarf smith left a forge that only lights for those who read metal.
**Floors.** 11+. **How often.** 1 in 5 puzzle doors.

**Layout.**
```
+-------------------+
| ANVIL  FORGE  ORE |   ORE: 6 ore blocks of different metals
|   RIDDLE PLATE    |
+------[DOOR]-------+
```

**Steps.**
1. The riddle plate names a metal by its traits.
2. Put the right ore in the forge; strike the anvil in the rhythm shown by sparks.
3. Quench in the water trough; the book appears.

**Hints.** After 90/180/300 s.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** One strikes, one works the bellows.
**Fail price.** The forge coughs smoke: 30 s Blindness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities.

## 14. The Crystal Clock - 3 high-quality magic crystals (needed for Djinn binding)

**Story.** A clock of crystals; each hour lights one crystal.
**Floors.** 21+. **How often.** 1 in 5 puzzle doors.

**Layout.**
```
+-------------------+
|     12            |   12 crystals in a circle; a centre hand
|  9   (O)   3      |
|      6            |
+------[DOOR]-------+
```

**Steps.**
1. Set the clock hand to the time written on the wall (in roman numbers).
2. Light the crystals for the hours the riddle names.
3. Take the crystals that fall.

**Hints.** After 90/180/300 s.
**Time.** 8 minutes.
**Solo.** As written.
**Party.** Two hands must turn at once.
**Fail price.** All crystals go dark; 30 s Slowness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities.

## 15. The Star Chart - A Genesis core (the avatar family's rare drop)

**Story.** The ceiling is a sky. Draw the constellation that the Genesis core belongs to.
**Floors.** 201+. **How often.** 1 in 20 puzzle doors.

**Layout.**
```
+-------------------+
|  * . * . * . *    |   a star ceiling; plates on the floor under each star
|  . * . * . * .    |
+------[DOOR]-------+
```

**Steps.**
1. Find the constellation's picture in the room's lore books.
2. Step on the floor plates under its stars in order.
3. Defend the room for 60 s while the core forms (waves of 3 monsters).

**Hints.** After 90/180/300 s.
**Time.** 15 minutes.
**Solo.** As written.
**Party.** Players can split the plates.
**Fail price.** The sky goes dark; 60 s Weakness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** At most 3 monsters at once.

## 16. The Talking Armoury - A sentient item (dungeon/sentient family)

**Story.** The weapons on the walls talk; one lies.
**Floors.** 41+. **How often.** 1 in 10 puzzle doors.

**Layout.**
```
+-------------------+
| W1 W2 W3 W4 W5    |   five talking weapons on racks
|      (PEDESTAL)   |
+------[DOOR]-------+
```

**Steps.**
1. Each weapon says one sentence about which of them is the true sentient one.
2. Exactly one is lying; work out the true one.
3. Put the true one on the pedestal.

**Hints.** After 90/180/300 s.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** Each player can ask one weapon a second question.
**Fail price.** The weapons shout: 30 s Nausea.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities.

## 17. The Fitting Room - A gacha armour piece

**Story.** A tailor's room with mirrors; the armour only fits the one who wears the right set.
**Floors.** 21+. **How often.** 1 in 6 puzzle doors.

**Layout.**
```
+-------------------+
| MIRROR  RACK  MIRROR |
|   (MANNEQUIN)        |
+------[DOOR]----------+
```

**Steps.**
1. Dress the mannequin with 4 pieces from the rack so it matches the painting.
2. The mirrors show the set from behind: fix the one that is wrong.
3. The mannequin hands over a piece.

**Hints.** After 90/180/300 s.
**Time.** 8 minutes.
**Solo.** As written.
**Party.** One dresses, one reads the mirrors.
**Fail price.** Pieces fall; 30 s Slowness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities.

## 18. The Library of Leaves - A grimoire page (Black Clover family; opens a page as the mod already does)

**Story.** Loose grimoire pages fly around a library; catch the ones that belong to your magic.
**Floors.** 31+. **How often.** 1 in 8 puzzle doors.

**Layout.**
```
+---------------------+
| SHELF  SHELF  SHELF |
|   (READING DESK)    |
+-------[DOOR]--------+
```

**Steps.**
1. Pages fly in a circle; catch 4 that show your magic's symbol (or any 4 for a player without a grimoire).
2. Place them on the desk in the order of the page numbers.
3. Read the opened book (hold use for 5 s).

**Hints.** After 90/180/300 s.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** Each player catches their own pages.
**Fail price.** Pages scatter; 30 s Blindness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** Pages are Fx; no entities.

## 19. The Shadow Census - 3 Shadow Cores

**Story.** Count the shadows: one shadow has no body.
**Floors.** 21+. **How often.** 1 in 5 puzzle doors.

**Layout.**
```
+-------------------+
| statues casting   |
| shadows on a wall |
+------[DOOR]-------+
```

**Steps.**
1. Light the 4 lamps to cast the statues' shadows.
2. One shadow has no statue; strike it.
3. Survive 3 shadow knights (0.08 G each).

**Hints.** After 90/180/300 s.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** Each player lights one lamp.
**Fail price.** The lamps go out; 30 s Blindness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** 3 knights.

## 20. The Celestial Keys - A Celestial Key (Fairy Tail family)

**Story.** Lucy's spirit world: 12 gates, 12 zodiac signs.
**Floors.** 41+. **How often.** Fairy Tail room variant, 1 in 3 of them.

**Layout.**
```
+-------------------+
| 12 zodiac gates   |
| in a ring         |
|     (KEY CHEST)   |
+------[DOOR]-------+
```

**Steps.**
1. Each gate has a riddle about its spirit (a bull, a crab...).
2. Open the gates of the 3 signs the star map names.
3. A spirit (non-fighting) gives the key.

**Hints.** After 90/180/300 s.
**Time.** 12 minutes.
**Solo.** As written.
**Party.** Players split the gates.
**Fail price.** Gates shut; 30 s Slowness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** 1 non-fighting spirit.

## 21. The Seven Star Shrine - A Seven Star hero weapon

**Story.** Seven stars, seven weapons; the shrine gives one to who lights the stars in order.
**Floors.** 61+. **How often.** Hero weapon variant, 1 in 3.

**Layout.**
```
+-------------------+
|  *  *  *  *       |   seven star braziers in a dipper shape
|        *  *  *    |
+------[DOOR]-------+
```

**Steps.**
1. Light the braziers in the order of the dipper.
2. Each lit brazier wakes a guardian (0.1 G); beat it before the next.
3. Take the weapon from the 7th.

**Hints.** After 90/180/300 s.
**Time.** 15 minutes.
**Solo.** As written.
**Party.** Two braziers at once.
**Fail price.** All go dark; 30 s Weakness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** 1 guardian at a time.

## 22. The Long Table - A household vessel (Legend vessel relic)

**Story.** A feast for a household; every seat must be filled with the right guest.
**Floors.** 61+. **How often.** Household variant, 1 in 3.

**Layout.**
```
+---------------------------+
| [seat x8 along a table]   |
+-----------[DOOR]----------+
```

**Steps.**
1. Read the 8 place cards.
2. Bring the 8 guest portraits to the right seats.
3. Ring the bell; the host's vessel appears.

**Hints.** After 90/180/300 s.
**Time.** 10 minutes.
**Solo.** As written.
**Party.** Split the portraits.
**Fail price.** Portraits fall; 30 s Slowness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities.

## 23. The Gravity Room - A Saiyan training item (saiyan family)

**Story.** A training room where gravity rises step by step.
**Floors.** 41+. **How often.** 1 in 10 puzzle doors.

**Layout.**
```
+-------------------+
|   (CONTROL PANEL) |
|   training floor  |
+------[DOOR]-------+
```

**Steps.**
1. Gravity rises in 3 steps (slowness I, II, III; jump lower).
2. At each step, hit the 4 lit pads before they go dark.
3. Turn the panel off at step 3.

**Hints.** After 90/180/300 s.
**Time.** 8 minutes.
**Solo.** As written.
**Party.** Pads split.
**Fail price.** Gravity resets; 30 s Mining Fatigue.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities.

## 24. The Forge That Remembers - Relic upgrade material (the relics/upgrade family; never a relic itself: relics stay with bosses)

**Story.** An ancient forge remembers every relic it made; tell it which one you carry.
**Floors.** 31+. **How often.** 1 in 6 puzzle doors.

**Layout.**
```
+-------------------+
| FORGE  MOULDS x6  |
+------[DOOR]-------+
```

**Steps.**
1. Six moulds show the outlines of relic types; put a matching worn relic's outline into the forge (the relic is only shown, not taken).
2. Pump the bellows to the heat shown on the gauge.
3. Take the material.

**Hints.** After 90/180/300 s.
**Time.** 8 minutes.
**Solo.** As written.
**Party.** One pumps, one reads the gauge.
**Fail price.** The forge cools; 30 s Slowness.
**Way out if it breaks.** The shared watchdog and Release Rune.
**Worst case.** No entities.
