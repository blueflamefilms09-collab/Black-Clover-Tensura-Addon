# Skills of Allen's party

**From the story:** the class, the extra skill and the divine skills, read in the author's chapters 130, 499, 560, 690 and 691. **My design:** the Minecraft effects, the grades and the numbers.

Three kinds, as the owner asked:

- **Extra only**: small, everyone can learn it.
- **Unique only** or **Ultimate only**.
- **Unique → Ultimate**: the Unique is mastered, then a task opens the Ultimate.

In the story each hero is born with one **extra skill**. So in the mod the extra skill is the way in: you learn it first, and it becomes the first move of the Unique.

| Hero | Extra skill (story) | How to get it in the mod | Unique | Ultimate | Kind |
|---|---|---|---|---|---|
| **Krena** | Limit Break | win 10 fights under 30 % health | Sword Saint | **Heavenly Rider Emperor** | Unique → Ultimate, KING |
| **Dogora** | Full Might | deal 500 damage in one axe hit | Berserk Axe | **Annihilation Emperor** | Unique → Ultimate, KING |
| **Cecile** | Small Meteor | use 200 spells in a thunderstorm | Great Mage | **Magic Emperor** | Unique → Ultimate, LORD |
| **Keel** | Drops of God | heal 5,000 health of others | Saint | **Holy Emperor** | Unique → Ultimate, LORD |
| **Sophie** | Great Spirit Manifestation | tame or befriend 4 elemental creatures | Spirit Caller | **Spirit Master** | Unique → Ultimate, KING |
| **Formar** | Arrow of Light | 10 hits in a row beyond 40 blocks | Eagle Bow | **Bow Emperor** | Unique → Ultimate, LORD |
| **Merle** | Combine (right arm) | repair a golem 50 times | Golem Pilot | **Magic Rock Emperor** | Unique → Ultimate, KING |
| **Luke** | Hell of Hunger | survive 3 days with an empty food bar | Curse Spirit User | **Onmyoji** | Unique → Ultimate, LORD |
| **Rosalina** | Mermaid Songstress | play 5 music discs under water | Song Princess | **Song Emperor** | Unique → Ultimate, LORD |
| **Igunomas** | Overlord's Fierce Slash | beat 3 sea bosses | **Fish World King** | - | **Unique only** |
| **Shia** | none found; Beast King form | beat 20 foes with bare hands | - | **Beast God Fist** | **Ultimate only**, KING |

Pelomas (merchant) and Helmios (hero) are named in the story, but I did not read a full skill sheet for them. They are not in this list, so nothing is invented as fact.

## What each one does

Damage is the raw number for `BalanceLaw.damage`. Every hit must go through it with the right class.

### Krena: Sword Saint → Heavenly Rider Emperor
- Extra, Limit Break: +25 % damage and speed for 10 s, then 5 s of weakness. At Ultimate: no weakness.
- Unique: Slash (14), Flying Sword (12, 24 blocks), Phoenix Break (20, fire trail), Healing Sword (hits heal 10 %).
- Ultimate: **Dragon Aura** (+40 % all for 20 s), **Rider and Dragon as One** (rides a dragon follower, dive 45), **Super Charge** (line of 20 blocks, 35), **Dimension Cut** (28, ignores 50 % armour), **Karma Flight** (the more damage she took in 10 s, the harder the next hit, up to x2.5).
- Tie-in: with a Summoner in the team she may ride his Dragon.

### Dogora: Berserk Axe → Annihilation Emperor
- Extra, Full Might: the next hit x3, costs 20 % health.
- Unique: Heavy Blow (16), Blast Break (14, area), Slaughter (6 x 5).
- Ultimate: **Exploding Flame Strike** (50, area, sets ablaze), **Formation Breaker** (removes shields and barriers), **Asura Double Hit** (2 x 22). Passive: fire heals him, 50 % more damage at mastery.

### Cecile: Great Mage → Magic Emperor
- Extra, Small Meteor: 24, area 5, waits 60 s.
- Unique: fire, ice, lightning and light bolts (10 each), changed with the scroll wheel.
- Ultimate: **Store Magic** (stand still up to 10 s: next spell up to x3), **Sharpened Mind** (+30 % for 20 s), **Abyss** (pulls foes in, 4 per second), **Great Meteor** (60, 3 s warning on the ground).

### Keel: Saint → Holy Emperor
- Extra, Drops of God: full heal for one ally, waits 5 min.
- Unique: Heal, Cleanse, Holy Wall (takes 60 damage), Undead Break (18).
- Ultimate: **Divine Herb Garden** (field of 12 blocks for 20 s, heals 5 % per second and stops bad effects), **Cure-All**, revives one fallen ally (10 min). Passive: 30 % less damage taken, 30 % more healing.

### Sophie: Spirit Caller → Spirit Master
- Extra: one great spirit for 20 s (water, wind, earth or wood).
- Unique: two small spirits, each with one element.
- Ultimate: four great spirits at once, **Blessing of the Spirit God** (team +30 %, 20 s), **Spring of Life** (spirits and allies refill health and magicules), **Prayer Dance**.
- Use the follower code of the Summoner for the spirits. Do not write it a second time.

### Formar: Eagle Bow → Bow Emperor
- Extra, Arrow of Light: 18, goes through 5 foes.
- Unique: Far Sight (zoom, marks), Fire Dragon Shot (16), Hard Shot (armour -20 %).
- Ultimate: **Endless Quiver**, **Gale and Lightning** (draws at once for 10 s), **Clear Mirror** (next 5 arrows cannot miss), **Barrage** (30 arrows x 3), **Falling Star Arrow** (55).

### Merle: Golem Pilot → Magic Rock Emperor
- Extra: golem arm, +6 punch, pulls foes in.
- Unique: sits in a golem (own health bar 200), Rocket Arm (14), Vibration Fist (12), Cold Shell (slow).
- Ultimate: **Descent of the Dungeon Master** (golem 3 times as large, 60 s), **Super Combine**, Eye Beams (6 per tick group), Light Wall, **Rail Cannon** (65, 2 s charge).

### Luke: Curse Spirit User → Onmyoji
- Extra, Hell of Hunger: foes within 8 blocks get hungry and weak, 10 s.
- Unique: acid, poison, darkness. Each leaves a mark; 3 marks burst for 15.
- Ultimate: **Yin and Yang** (foes -20 %, allies +20 %, 20 s), **Wall of the Spirit God**, **Poison Swamp Wave**, **Killing Seal** (a talisman that repeats 30 % of all damage after 5 s). Never ends a boss at once.

### Rosalina: Song Princess → Song Emperor
- Extra: song that stops foes for 2 s (bosses 0.5 s).
- Unique: Cheer (+10 % attack), March (+15 % speed), Hymn (heals 2 % per second). One song at a time.
- Ultimate: two songs at once, **High Song** (+40 % attack and magic, 15 s), **Dance in the Sky** (dodge 30 %), Requiem (undead and spirits: 8 per second).

### Igunomas: Fish World King (Unique only)
- Extra, Overlord's Fierce Slash: 20, wide arc.
- Three-step thrust (3 x 7), Leg Sweep, Water Dragon Break (18). In water: +30 % on everything, breathes there.

### Shia: Beast God Fist (Ultimate only)
- Six animal forms as a combo: Wind Claws (5 x 8), Panther (30, dash), Tiger (25, ignores armour), Bear (armour -30 %), Wind God (24, lifts up), **Endless Exploding Fists** (12 x 6).
- **Beast God Form**: 30 s, 1.3 times as large, +50 % attack, half waiting times.
- How to get it: master any fist or body skill, then beat 100 foes without a weapon.

## Team bonus

Two different skills from this file in one party: +3 % each, at most +15 %. With a Summoner of Beginnings in the party: his blessings reach the others at 20 %.

## Good order

Krena, Dogora and Cecile first. Then Sophie, because she reuses the Summoner's code. Then the rest, one at a time.
