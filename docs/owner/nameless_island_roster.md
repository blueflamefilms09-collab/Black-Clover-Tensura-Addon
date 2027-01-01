# The Floating Island of the Dead: who is in it, and how they fight

Status of this list: **built** = in the mod now (compiles, passes CI, never seen in a running game); **planned** = in the pack's design, not built yet.
Sources: the owner's pack (`2_FLOATING_ISLAND_DUNGEON.md`, `1_LICH_BOSS.md`) for names, floors and ideas; the English wiki page for Jean du Vix (ten-ken.fandom.com) for Jean. Nothing could not be fetched.

## How the island works today
You meet **Jean du Vix** (NPC), do his favour (put down 12 undead), then sneak-right-click him and he carries your group up to the **Floating Island of the Dead** (an arena where Nameless waits). The old Dungeon Master and the Linked Worlds dimension are removed. The floors below Nameless exist as bosses you can spawn with `/multiverse arc spawn <id>`; the floors' rooms and the stairs between them are **not built yet**.

## Bosses (built)

| Floor | Boss | Id | Health* | Style |
|---|---|---|---|---|
| 10 | **Nameless, King of the Dead** (the Lich) | `nameless_lich` | 24,000 (shows 10,000, see note) | caster, 4 phases |
| 9 | **Legendary Skeleton** (the Skeleton Knight) | `legendary_skeleton` | 9,000 | mounted knight, then sword duelist |
| 8 | **Elder Zombie Greater Spearer** | `elder_zombie_spearer` | 8,000 | spear + chains |
| 2 | **Ogre Zombie** (the Horned Brute) | `ogre_zombie` | 9,500 | slow heavy brute + summoner |

*The game caps max health at 10,000 for every arc boss (a shared Tensura/ManasCore limit), so Nameless shows 10,000 until main decides to lift the cap.

### Shared Souls-like rules (all four)
Every attack **telegraphs** where it will land (a lane, cone or ring) and the spot **locks for the last 8 ticks** (so a dodge is a read, not luck); **heavy moves leave a recovery window**; hits on a player are **capped** at a share of their health (`maxHitPercent`, default 50%: Brutal Souls, so a bad hit can cost half); a **poise bar** staggers them (a stagger gives +50% damage taken); phases never go backwards; effects and queries are bounded (no per-tick world scans).

### Nameless, King of the Dead (floor 10): 4 phases, 16 moves
- **Phase 1 The Untouchable:** attacks pass through him until his lock breaks (steal Space-Time Magic with the System Lady, destroy the 3 furnace cores, or the 15-minute safety timer).
- **Moves, phase 1:** Bone Fist (one huge punch on a locked ring), Chain Lash (two wide chain sweeps), Hell Blast (three explosions in a line), Venom Bullet (a fan of poison bullets), Gravity Pressure (a crushing circle), Overlord Undead Summoning (raises up to 10 undead), Terror (cone of fear), Space Step (a blink).
- **Phase 2 King of the Dead:** Curse Word (a spoken curse that kneels or silences), Four Elements (four timed elemental attacks), Dark Spears (marked spears from below), Grudge Scythe (heavy melee), Soul Drain (beam that drains), Netherworld Gate (a pit of hands).
- **Phase 3 The Great Grudge:** berserk; Great Grudge Sphere (a sphere you must break with six hits), Law of Defilement (tears the grudge from his own undead).
- **Phase 4 Last Grudge:** at 0 health he holds on for 12 s; a blast hits everyone outside the lights.
- **Extras:** Mind Reading (he learns what you use most and dodges it), threat table (chooses whom to fight, punishes kiting and hiding behind cover), grudge pool and wisps, hyper armour while he winds up.
- **Rewards:** every fighter with 1% of his health earns one Veldanava menu pick (a lich/undead skill of your choice) and a 3% roll for the Hollow Sovereign's Sceptre.

### Legendary Skeleton (floor 9): 3 phases, 8 moves
- **Mounted:** Charge (a 14-block rush), Trample (ring), Lance Thrust. His horse is a **guard bar** (120): hits fill it; break it (or reach 75% health) and he is thrown down for 2.5 s (+50% damage).
- **On foot:** Sword Combo (three slashes, each followed by an **Auto Magic Strike** that hits by itself), Overhead Cleave (heavy), Whirl (ring), Magic Strike (a 18-block bolt).
- **Unleash Potential (30% health):** red and black, +50% damage, faster; his own health burns 0.4%/s to a 3% floor; adds Unleashed Rush (dash + two slashes).
- **Death Gaze (his sword):** each sword hit has a 3% chance of a heavy bleed (wither), never an instant kill.

### Elder Zombie Greater Spearer (floor 8): 3 phases, 7 moves
- **Spear:** Thrust, Triple Thrust, Sweep (ring), Leaping Stab (dash + slam).
- **Chains (60% health):** Chain Sweep (two wide arcs), Chain Pull (a chain hooks the first player in a 16-block lane and drags them to her, slowness, then a thrust).
- **Fury (25% health):** Spear Rain (five marks she draws first), +35% damage, faster.
- **Undead regeneration:** 0.3% health/s, only while nobody has hurt her for 8 s (punishes stalling).

### Ogre Zombie (floor 2): 2 phases, 7 moves
- **Brute:** Horn Gore (heavy short lane), Horn Charge (up to 16 blocks), Stomp (ring + slow), Swipe (cone), Rotten Roar (weakness + slowness in 9 blocks), Call the Soldiers (3 zombie soldiers, at most 4 standing).
- **Enraged (50% health):** +30% damage, faster, adds Rubble Fall (five marks). High poise (140).

## Mobs and allies
**Built:** Jean du Vix (quest NPC, base look + armour + Staff of the Dark Master); Nameless's summoned undead (up to 10, framework disciples) and Grudge wisps (up to 12); the Ogre's zombie soldiers (up to 4, fire-resistant, removed with him).
**Planned (from the pack), not built:** floor 1 monster room (rune circles, 3 waves of zombie soldiers, skeleton warriors, armour ghouls); floor 2 wraiths, ghosts, spectres, zombie rats and dogs, the disguised-ghost trap; floor 3 Deadtiger Skeleton (+ skeletons, zombie beasts, falling floor); floor 4 Dragonoid Zombie Saber (armoured undead, swinging blades); floor 5 Naga Skeleton (snake and poison undead, poison mist room); floor 6 Orthros Zombie (zombie hounds in packs, locked doors); floor 7 Chimera Skeleton (mixed beasts, chain bridge); floor 9 camp (safe room), hellhound zombie, naga skeleton, dark paladin; the furnace room and Memory Cell of floor 10.

## What I will improve next (the "mass improvement" pass)
See the reply: a shared Souls-style upgrade for the four bosses (combo chains with feints, a gap-closer against kiting, hyper armour on heavy moves, party scaling, new moves per phase, intro and defeat moments), then the missing floor bosses as elite mobs with two moves each.

## Souls-like improvement pass (added)
- All three floor bosses now use a shared threat brain (`FloorBrain`): they pick targets by damage dealt, may go for a weak (<50% hp) player, and when a player keeps away they use their gap-closers instead of waiting.
- New moves: Knight **Death Gaze** (long red lane, wither), Spearer **Chain Snare** (cone, slow + pull), Ogre **Body Slam** (leap, wide ring, knock-up).
- Feints: the last hit of the Knight combo, Spearer triple thrust and similar chains sometimes comes late, so mashing a dodge gets punished.
- Knight has a poise bar (stagger on foot, hyper armour while casting). Ogre and Spearer keep their existing poise.

## Drops and advancements (added)
- Legendary Skeleton, Elder Spearer: each qualifying fighter (max 16) rolls once at 5% for the boss's own weapon (Death Gaze / Elder's Spear), engraved. The Ogre has no weapon drop yet.
- Advancements (Bosses tab, in-character quotes): The Necromancer's Favour (Jean carries you up), The Knight Who Would Not Lie Down, The Elder's Chains, Horn and Hunger; King of the Dead and the Sceptre were already there.
- Cost: one roll per fighter per death, no ticking work.

## How to test in game (admin, permission 2)
- `/multiverse nameless_boss floor knight|spearer|ogre` spawns a floor boss where you stand.
- `/multiverse nameless_boss spawn` spawns Nameless; `status`, `breaklock`, `clear`.
- `/multiverse nameless_boss jean reset|finish|island|progress <player>`: skip or inspect Jean's quest, or go straight to the island.
- `/multiverse nameless_boss grantpick|sceptre|menu|picks <player>`: rewards.
- Normal route: find Jean du Vix, take his favour, kill undead mobs, sneak-right-click Jean.

## Floor elites (added): floors 1, 3, 4, 5, 6, 7
One elite per floor, two telegraphed moves each, Souls rules (lane/cone/ring shown first and locked for the last 8 ticks, hits capped by Brutal Souls, poise stagger with a riposte window, threat-table targeting, a gap-closer when you kite, +20% damage and shorter pauses under 40% health). Spawn with `/multiverse arc spawn <id>` or the admin list.
| Floor | Elite (id) | Health | Move 1 | Move 2 |
|---|---|---|---|---|
| 1 | Zombie Captain (`zombie_captain`) | 4,000 | Rending Cleave (cone) | Ground Pound (ring, slow) |
| 3 | Deadtiger Skeleton (`deadtiger_skeleton`) | 5,500 | Pounce (leap + ring) | Claw Rake (cone, weakness) |
| 4 | Dragonoid Zombie Saber (`dragonoid_zombie_saber`) | 6,000 | Saber Rush (lane) | Drake Breath (cone, fire) |
| 5 | Naga Skeleton (`naga_skeleton`) | 6,500 | Venom Lance (lane, poison) | Constrict (ring, slow) |
| 6 | Orthros Zombie (`orthros_zombie`) | 7,000 | Twin Maul (leap + ring) | Hollow Howl (ring, weakness) |
| 7 | Chimera Skeleton (`chimera_skeleton`) | 8,000 | Gore Charge (lane) | Chimera Breath (cone, wither) |
Skins are recolours of the floor-boss skins (honest placeholder; hand-painted ones come later). Worst case per move: 1 foe query (12 victims), 1 dash, no spawns.

## The floors themselves (added: structure builder)
`dungeon_layout.json` (the pack's original room plan) is turned into `DungeonLayoutData.java` by `tools/nameless_dungeon/gen_layout.py`. `DungeonPlan` (pure) answers what block-kind belongs at any cell; `DungeonBuilder` places it, themed per floor (blue ashlar = deepslate + lapis, blue ashlar gold = + gold, rooted chains = mud, grudge cavern = blackstone, circuit hall = polished blackstone + red nether brick), 3,000 blocks a tick, one job per world, 4 queued server-wide, only on loaded ground.
- Admin: `/multiverse nameless_boss dungeon build <1-10>` (centre where you stand), `dungeon populate <1-10>` (puts that floor's elite/boss where you stand), `dungeon status`.
- Safe rooms: a hanging soul lantern in the store room of floors 2, 4, 6, 8 and the camp of floor 9 (decoration only for now: it does NOT yet keep undead out).
- Floor 10: round hall radius 26, the Grudge Furnace (a blast furnace for now) and the Memory Cell (a respawn anchor for now).
- NOT done: stairs between floors, traps (falling floor, poison mist, chain bridge, teleport trap), the monster-room waves and magic circles, real furnace cores, the skull-lantern undead repel, and an automatic full build of all ten floors inside the arena dimension (floors are built one at a time by an admin).

## The Grudge Furnace cores (added)
When the fight starts, three crying-obsidian cores stand on a ring (radius 11) round Nameless. Breaking all three breaks his Untouchable lock (the second way besides stealing Space-Time Magic); each break shows a burst and a sound. They are removed when the fight ends or he is removed, and only the exact stored positions count, so your own crying obsidian is never a core. Cost: 3 blocks per fight. The old 15-minute safety timer stays.

## Stairs between floors (added)
Each floor's stairs room has a one-block ladder shaft at its centre (a hole in the slab, a hole in the ceiling of the floor below, a ladder and a wall pillar behind it). `/multiverse nameless_boss dungeon build_all` builds all ten floors one under the other from where you stand (floor 1 at your feet, about 150 blocks of depth, one job at a time at 3,000 blocks a tick), with the ladders in. A single `dungeon build <n>` leaves the holes but adds no ladder. Traps and the monster-room waves are still not built.

## Nameless intro and defeat (added)
At the start of the fight every player within 60 blocks gets the title card NAMELESS / King of the Dead, a Wither groan and a ring of hell fire; when he falls, THE LICH FALLS / The dead are free with a deep groan. Cost: at most 16 packets pairs, once each. Music is still not done.

## The island arena, redone for character (added)
Same footprint and fight rules, now: six tall broken watch-towers on the rim (gold bands, a rune block, a soul lantern on top), a jagged crown of bone blocks on the rim wall, eight rune spokes from the dais, a ring of glowing crying obsidian round the dais, patches of soul soil and sculk on the ground, twelve bone spikes in a ring, and scattered graves (a low wall, often with a skeleton skull on it). Low-end friendly: only static blocks, no entities, no animated blocks, a handful of light sources (the crying obsidian ring and the lanterns), about 14,000 blocks built once per site, no per-tick work. An arena already built in a world is repaired to the new look the next time someone enters it (arena build version 2; the other arenas only get missing blocks laid back, which is nothing).

## Traps (added)
Each trap is shown by a marker block and only tiles the builder (or the admin command) laid and saved with the world can trigger, so vanilla copper in trial chambers does nothing; a player standing on a marker triggers it (one block lookup per player every 10 ticks).
- **Floor 3, falling floor** (weathered copper tiles in the gallery): a gravel scrape, 0.7 s later the 3x3 patch drops into a 5-block pit (a few hearts of fall damage, never lethal at full health).
- **Floor 5, poison mist** (oxidized copper tiles): poison and slowness while you stand on them.
- **Floor 7, chain bridge**: the gallery becomes a water pit with a three-wide mud-brick-slab bridge and chain posts (blocks only; no swinging yet).
- **Floor 10, teleport trap** (exposed copper plate in the corridor): throws you into Nameless's hall (80-tick cooldown per player).
Built automatically with the floor (`dungeon build` / `build_all`). Admin test tiles: `/multiverse nameless_boss dungeon trap falling|poison|teleport` lays one 4 blocks east of you.
Not done: swinging blades and arrow traps. Tiles laid by the earlier build (a85c521ae) are not saved and are inert until the floor is rebuilt.

## Safe rooms and the monster room (added)
- **Safe circle** (copper block tiles under the skull lantern, floors 2, 4, 6, 8, 9): while you stand on it, undead lose you as a target and cannot pick you up. Bosses are not turned away.
- **Floor 1 monster room** (chiseled deepslate circle): stepping on it raises three waves (4, 5, 6 zombies and skeletons, 10 s apart); the room then rests 5 minutes. At most 4 rooms at once on a server.
- Admin: `/multiverse nameless_boss dungeon trap safe|waves`.
