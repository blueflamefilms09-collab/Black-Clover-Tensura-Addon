"""Escape rooms of part 2 as data (gen_pack.py renders them). One reward family per room kind; all numbers are proposals.
Every room inherits the shared safety rules (06 part 1, 09): lock-in with one door, logout/death/restart/left-behind handling,
the 5-second watchdog with the Release Rune after 4 minutes without progress, a hard time limit, /dungeon unstuck after 2 minutes.
"""

GENERAL_BREAK = "The shared watchdog and Release Rune."

PART1 = [
    dict(id="djinn_question", name="The Djinn's Question", reward_type="djinn_seal", reward="Djinn Seal", floors="31+", sheet="06_ESCAPE_ROOMS_part1.md#1"),
    dict(id="household_hearth", name="The Household Hearth", reward_type="household_vessel", reward="Household vessel (Legend vessel relic)", floors="21+", sheet="06_ESCAPE_ROOMS_part1.md#2"),
    dict(id="sword_that_waits", name="The Sword That Waits", reward_type="hero_weapon", reward="Hero weapon", floors="11+", sheet="06_ESCAPE_ROOMS_part1.md#3"),
    dict(id="guild_after_hours", name="The Guild Hall After Hours", reward_type="fairy_tail", reward="Fairy Tail item", floors="11+", sheet="06_ESCAPE_ROOMS_part1.md#4"),
]

ROOMS = []


def room(**kw):
    kw.setdefault("broken", GENERAL_BREAK)
    ROOMS.append(kw)


room(id="flooded_throne", name="The Flooded Throne", reward_type="djinn_seal", reward="Djinn Seal (water, storm and ice Djinn only)", floors="61+",
     often="Shares the Djinn room slot: 1 Djinn room per party per 10 floors, this variant on 1 in 3 of them.",
     story="A Djinn of water sleeps under a drowned throne room; the water level is its patience.",
     layout="""
+-----------------------+
| V1     THRONE      V2 |   V1-V4: valves (lever + wheel)
|        (seal)         |   water level falls one step per correct valve
| V3                 V4 |   STEPS: 3 stone steps that rise as the water falls
|  ~~~~ STEPS ~~~~      |
+--------[DOOR]---------+""",
     steps=["Read the four tide marks on the walls: they show the order the valves were closed long ago.",
            "Open the valves in that order; a wrong valve raises the water one step (it reaches the knees at worst, slows you, never drowns: no real water, a slow + bubbles Fx).",
            "When the water is gone, the throne shows a whirlpool symbol; stand on the 3 steps in the order of the symbol's arms.",
            "The seal rises from the throne."],
     hints="Hint 1 'The tide forgets the last thing first.' Hint 2 points at the lowest mark. Hint 3 names the order.",
     fail="The water floods back (start again) and 60 s of Mining Fatigue; the room keeps the time running.", minutes=15,
     solo="Valves can be turned one at a time.", party="Valves V1 and V4 must be turned together (two players).",
     worst="No entities; 8 block states; a slow effect on players inside.")

room(id="mirror_of_kings", name="The Mirror of Kings", reward_type="djinn_seal", reward="Djinn Seal (light, life and mind Djinn)", floors="81+",
     often="Djinn room variant, 1 in 3.", story="In Magi a king must know what he is. The mirror shows each player as the king they could become, and asks them to choose.",
     layout="""
+-------------------+
| [M1] [M2] [M3]    |   M1-M3: mirrors of three kings (warrior, sage, ruler)
|                   |
|   (CROWN DAIS)    |   CROWN DAIS: stand here to choose
+------[DOOR]-------+""",
     steps=["Each mirror tells a short story of a king; one of them is a lie (the shadow in that mirror does not match the story).",
            "Break the lying mirror (a hit).",
            "Stand on the dais and choose one of the two true kings; your choice gives a small title, both open the seal.",
            "Fight your 'king' reflection (0.3 G), which uses your held weapon."],
     hints="After 90/180/300 s the Djinn voice points at the shadow.", fail="Breaking a true mirror: Weakness 60 s and the mirrors re-form.", minutes=12,
     solo="As written.", party="Each player stands on the dais once; the reflections fight together.", worst="1 reflection per player (at most 4).")

room(id="radar_maze", name="The Radar Maze", reward_type="dragon_ball", reward="One Dragon Ball (if the mod's Dragon Ball rules allow it; else a Dragon Radar charge)", floors="41+",
     often="1 in 10 puzzle doors; at most 1 Dragon Ball per party per 50 floors.",
     story="A Dragon Ball fell into the dungeon. The radar beeps, but the maze shifts.",
     layout="""
+---+---+---+---+---+
|   |   | * |   |   |   a 5x5 grid of small cells with sliding walls
+---+   +---+   +---+   *: the ball (moves when the walls slide)
|       |   |       |   a radar pedestal at the door shows distance only
+---[DOOR]----------+""",
     steps=["Take the radar from the pedestal: it beeps faster as you get closer.",
            "Walls slide every 30 s; plates in the corners stop the slide for 60 s.",
            "Reach the ball cell and pick it up."],
     hints="Hint 1 'Stop the walls first.' Hint 2 lights the corner plates. Hint 3 draws the path.", fail="The ball jumps to another cell and 30 s Slowness.", minutes=10,
     solo="Two corner plates can be held with blocks you carry.", party="Each player holds a corner plate; one walks.",
     worst="No entities; up to 16 wall block states change every 30 s while players are inside.")

room(id="seven_doors", name="The Seven Doors", reward_type="sin_weapon", reward="A Sin weapon (the mod's sinweapons family)", floors="71+",
     often="1 in 8 puzzle doors.", story="Seven doors, one for each sin. Behind each is a temptation; resist all but one.",
     layout="""
+-----------------------------+
| [P] [G] [W] [E] [L] [Gl] [S]|   seven sin doors (pride, greed, wrath, envy, lust, gluttony, sloth)
|                             |
|        (ALTAR)              |
+-----------[DOOR]------------+""",
     steps=["Each door offers a buff if you take its item (for example Greed: double gold). Taking it locks that door's sin to you.",
            "The altar asks for exactly one sin. Players must refuse the other six (open the door, look, leave the item).",
            "Bring the one chosen sin's item to the altar; the matching Sin weapon is given."],
     hints="The altar's riddle names the sin of the hidden weapon.", fail="Taking a second sin: its buff turns into its curse for 2 minutes (for example Sloth: slowness II). No gear lost.", minutes=12,
     solo="As written.", party="Each player may take one sin; the altar asks for the one sin they all agree on (all must stand on the altar).",
     worst="No entities; 7 door states.")

room(id="silent_grove", name="The Silent Grove", reward_type="spirit_blade", reward="A spirit blade (the mod's spiritblades family)", floors="31+",
     often="1 in 8 puzzle doors.", story="Spirits only come to those who wait in silence.",
     layout="""
+-------------------+
|  T   T   T   T    |   T: trees with spirit lights
|     (POOL)        |   POOL: the blade rests in it
|  T   T   T   T    |
+------[DOOR]-------+""",
     steps=["Stand still on the moss ring for 20 s (moving or attacking resets it).",
            "Spirit lights fly in a pattern between the trees; touch the trees in the same order.",
            "Reach into the pool: the blade appears."],
     hints="After 90/180/300 s.", fail="The lights scatter (start again) and 30 s of Blindness I.", minutes=10,
     solo="As written.", party="All players must stand still at once.", worst="Lights are Fx; no entities.")

room(id="hall_of_the_chosen", name="The Hall of the Chosen", reward_type="valkyrie_lance", reward="The Valkyrie lance family item", floors="51+",
     often="1 in 10 puzzle doors.", story="A valkyrie chooses the brave. Prove courage, not strength.",
     layout="""
+---------------------------+
| SHIELD WALL (moving)      |   a moving wall of ghost shields pushes toward the door
|  -> -> -> -> -> ->        |   LANCE: on a plinth behind the wall
|               (LANCE)     |
+--------[DOOR]-------------+""",
     steps=["Walk toward the shield wall without blocking or attacking; it pushes you back if you do either.",
            "Three ghost valkyries ask a yes/no question each (courage questions); answer by standing on Yes or No plates.",
            "The wall parts; take the lance."],
     hints="The right answers are always the brave choice.", fail="The wall pushes you to the door; 30 s Weakness.", minutes=10,
     solo="As written.", party="All walk in one line; anyone who blocks pushes all back.", worst="3 non-fighting ghosts.")

room(id="painted_deck", name="The Painted Deck", reward_type="summoner_card", reward="A Summoner card or Blank Card (the gacha/summoner family)", floors="21+",
     often="1 in 6 puzzle doors.", story="A card painter's study; the painting on the wall comes alive if the cards are dealt right. (Miren, the Cardless, would like this room; no Miren appears.)",
     layout="""
+-------------------+
| EASEL  [ ][ ][ ]  |   three card stands
|        TABLE      |   DECK: 12 cards
+------[DOOR]-------+""",
     steps=["Find 12 cards around the room.", "Lay 3 cards on the stands so their creatures match the easel's painting (a card's rank must be the painting's colour).",
            "The painting's creature steps out (0.2 G) and must be beaten; it leaves one card."],
     hints="After 90/180/300 s.", fail="Cards scatter; 30 s Slowness.", minutes=10, solo="As written.", party="Each player picks one stand.",
     worst="1 creature.")

room(id="beasts_den", name="The Beast's Den", reward_type="beast_will", reward="A Beast Will core (Beast Will family; a new extra source, the old ones stay)", floors="61+",
     often="1 in 10 puzzle doors.", story="A great beast's den; it does not fight, it tests whether you can calm it.",
     layout="""
+---------------------+
|  (BEAST, sleeping)  |
|  BONES  FOOD  WATER |
+-------[DOOR]--------+""",
     steps=["Feed it what it eats (bones show what it ate).", "Bring water from the stream in a bucket without spilling (sprinting spills).",
            "Sit by it for 30 s; it lays down a core."],
     hints="After 90/180/300 s.", fail="It growls and pushes everyone out; 60 s Weakness.", minutes=12, solo="As written.", party="One feeds, one fetches water.",
     worst="1 non-fighting beast.")

room(id="smiths_riddle", name="The Smith's Riddle", reward_type="engraving", reward="A Tensura engraving book (an engraving from #tensura:engraving)", floors="11+",
     often="1 in 5 puzzle doors.", story="A dwarf smith left a forge that only lights for those who read metal.",
     layout="""
+-------------------+
| ANVIL  FORGE  ORE |   ORE: 6 ore blocks of different metals
|   RIDDLE PLATE    |
+------[DOOR]-------+""",
     steps=["The riddle plate names a metal by its traits.", "Put the right ore in the forge; strike the anvil in the rhythm shown by sparks.",
            "Quench in the water trough; the book appears."],
     hints="After 90/180/300 s.", fail="The forge coughs smoke: 30 s Blindness.", minutes=10, solo="As written.", party="One strikes, one works the bellows.",
     worst="No entities.")

room(id="crystal_clock", name="The Crystal Clock", reward_type="magic_crystal", reward="3 high-quality magic crystals (needed for Djinn binding)", floors="21+",
     often="1 in 5 puzzle doors.", story="A clock of crystals; each hour lights one crystal.",
     layout="""
+-------------------+
|     12            |   12 crystals in a circle; a centre hand
|  9   (O)   3      |
|      6            |
+------[DOOR]-------+""",
     steps=["Set the clock hand to the time written on the wall (in roman numbers).", "Light the crystals for the hours the riddle names.",
            "Take the crystals that fall."],
     hints="After 90/180/300 s.", fail="All crystals go dark; 30 s Slowness.", minutes=8, solo="As written.", party="Two hands must turn at once.", worst="No entities.")

room(id="star_chart", name="The Star Chart", reward_type="genesis_core", reward="A Genesis core (the avatar family's rare drop)", floors="201+",
     often="1 in 20 puzzle doors.", story="The ceiling is a sky. Draw the constellation that the Genesis core belongs to.",
     layout="""
+-------------------+
|  * . * . * . *    |   a star ceiling; plates on the floor under each star
|  . * . * . * .    |
+------[DOOR]-------+""",
     steps=["Find the constellation's picture in the room's lore books.", "Step on the floor plates under its stars in order.",
            "Defend the room for 60 s while the core forms (waves of 3 monsters)."],
     hints="After 90/180/300 s.", fail="The sky goes dark; 60 s Weakness.", minutes=15, solo="As written.", party="Players can split the plates.",
     worst="At most 3 monsters at once.")

room(id="talking_armoury", name="The Talking Armoury", reward_type="sentient_item", reward="A sentient item (dungeon/sentient family)", floors="41+",
     often="1 in 10 puzzle doors.", story="The weapons on the walls talk; one lies.",
     layout="""
+-------------------+
| W1 W2 W3 W4 W5    |   five talking weapons on racks
|      (PEDESTAL)   |
+------[DOOR]-------+""",
     steps=["Each weapon says one sentence about which of them is the true sentient one.", "Exactly one is lying; work out the true one.",
            "Put the true one on the pedestal."],
     hints="After 90/180/300 s.", fail="The weapons shout: 30 s Nausea.", minutes=10, solo="As written.", party="Each player can ask one weapon a second question.",
     worst="No entities.")

room(id="fitting_room", name="The Fitting Room", reward_type="gacha_armour", reward="A gacha armour piece", floors="21+",
     often="1 in 6 puzzle doors.", story="A tailor's room with mirrors; the armour only fits the one who wears the right set.",
     layout="""
+-------------------+
| MIRROR  RACK  MIRROR |
|   (MANNEQUIN)        |
+------[DOOR]----------+""",
     steps=["Dress the mannequin with 4 pieces from the rack so it matches the painting.", "The mirrors show the set from behind: fix the one that is wrong.",
            "The mannequin hands over a piece."],
     hints="After 90/180/300 s.", fail="Pieces fall; 30 s Slowness.", minutes=8, solo="As written.", party="One dresses, one reads the mirrors.", worst="No entities.")

room(id="library_of_leaves", name="The Library of Leaves", reward_type="grimoire_page", reward="A grimoire page (Black Clover family; opens a page as the mod already does)", floors="31+",
     often="1 in 8 puzzle doors.", story="Loose grimoire pages fly around a library; catch the ones that belong to your magic.",
     layout="""
+---------------------+
| SHELF  SHELF  SHELF |
|   (READING DESK)    |
+-------[DOOR]--------+""",
     steps=["Pages fly in a circle; catch 4 that show your magic's symbol (or any 4 for a player without a grimoire).",
            "Place them on the desk in the order of the page numbers.", "Read the opened book (hold use for 5 s)."],
     hints="After 90/180/300 s.", fail="Pages scatter; 30 s Blindness.", minutes=10, solo="As written.", party="Each player catches their own pages.",
     worst="Pages are Fx; no entities.")

room(id="shadow_census", name="The Shadow Census", reward_type="shadow_core", reward="3 Shadow Cores", floors="21+",
     often="1 in 5 puzzle doors.", story="Count the shadows: one shadow has no body.",
     layout="""
+-------------------+
| statues casting   |
| shadows on a wall |
+------[DOOR]-------+""",
     steps=["Light the 4 lamps to cast the statues' shadows.", "One shadow has no statue; strike it.", "Survive 3 shadow knights (0.08 G each)."],
     hints="After 90/180/300 s.", fail="The lamps go out; 30 s Blindness.", minutes=10, solo="As written.", party="Each player lights one lamp.", worst="3 knights.")

room(id="celestial_keys", name="The Celestial Keys", reward_type="fairy_tail", reward="A Celestial Key (Fairy Tail family)", floors="41+",
     often="Fairy Tail room variant, 1 in 3 of them.", story="Lucy's spirit world: 12 gates, 12 zodiac signs.",
     layout="""
+-------------------+
| 12 zodiac gates   |
| in a ring         |
|     (KEY CHEST)   |
+------[DOOR]-------+""",
     steps=["Each gate has a riddle about its spirit (a bull, a crab...).", "Open the gates of the 3 signs the star map names.", "A spirit (non-fighting) gives the key."],
     hints="After 90/180/300 s.", fail="Gates shut; 30 s Slowness.", minutes=12, solo="As written.", party="Players split the gates.", worst="1 non-fighting spirit.")

room(id="seven_star_shrine", name="The Seven Star Shrine", reward_type="hero_weapon", reward="A Seven Star hero weapon", floors="61+",
     often="Hero weapon variant, 1 in 3.", story="Seven stars, seven weapons; the shrine gives one to who lights the stars in order.",
     layout="""
+-------------------+
|  *  *  *  *       |   seven star braziers in a dipper shape
|        *  *  *    |
+------[DOOR]-------+""",
     steps=["Light the braziers in the order of the dipper.", "Each lit brazier wakes a guardian (0.1 G); beat it before the next.", "Take the weapon from the 7th."],
     hints="After 90/180/300 s.", fail="All go dark; 30 s Weakness.", minutes=15, solo="As written.", party="Two braziers at once.", worst="1 guardian at a time.")

room(id="long_table", name="The Long Table", reward_type="household_vessel", reward="A household vessel (Legend vessel relic)", floors="61+",
     often="Household variant, 1 in 3.", story="A feast for a household; every seat must be filled with the right guest.",
     layout="""
+---------------------------+
| [seat x8 along a table]   |
+-----------[DOOR]----------+""",
     steps=["Read the 8 place cards.", "Bring the 8 guest portraits to the right seats.", "Ring the bell; the host's vessel appears."],
     hints="After 90/180/300 s.", fail="Portraits fall; 30 s Slowness.", minutes=10, solo="As written.", party="Split the portraits.", worst="No entities.")

room(id="gravity_room", name="The Gravity Room", reward_type="saiyan_gear", reward="A Saiyan training item (saiyan family)", floors="41+",
     often="1 in 10 puzzle doors.", story="A training room where gravity rises step by step.",
     layout="""
+-------------------+
|   (CONTROL PANEL) |
|   training floor  |
+------[DOOR]-------+""",
     steps=["Gravity rises in 3 steps (slowness I, II, III; jump lower).", "At each step, hit the 4 lit pads before they go dark.", "Turn the panel off at step 3."],
     hints="After 90/180/300 s.", fail="Gravity resets; 30 s Mining Fatigue.", minutes=8, solo="As written.", party="Pads split.", worst="No entities.")

room(id="forge_that_remembers", name="The Forge That Remembers", reward_type="relic_upgrade", reward="Relic upgrade material (the relics/upgrade family; never a relic itself: relics stay with bosses)", floors="31+",
     often="1 in 6 puzzle doors.", story="An ancient forge remembers every relic it made; tell it which one you carry.",
     layout="""
+-------------------+
| FORGE  MOULDS x6  |
+------[DOOR]-------+""",
     steps=["Six moulds show the outlines of relic types; put a matching worn relic's outline into the forge (the relic is only shown, not taken).",
            "Pump the bellows to the heat shown on the gauge.", "Take the material."],
     hints="After 90/180/300 s.", fail="The forge cools; 30 s Slowness.", minutes=8, solo="As written.", party="One pumps, one reads the gauge.", worst="No entities.")
