# The Floating Island dungeon

Status: design only. Labels: **[N 71]** = novel chapter 71, **[A ep3]** = official season 2 still, **[R]** = an episode review or article, **[ORIGINAL]** = made up for the mod.

The exact room plan is in `dungeon_layout.json`, drawn in `dungeon_layout.png`. No source gives sizes or a map, so **every size and the room plan are [ORIGINAL]**. The floor order, enemies, traps and looks follow the sources.

## 1. The story of the place

A floating island circles the border between two kingdoms [N 67]. Its dungeon was a place of cruel experiments, and its master was the Lich [A ep4; R]. After the fight the core blew up and the island broke apart [N 81].

In the mod the island is still whole and the Lich still rules it, as in episodes 1 to 5.

## 2. The island outside

Reference: `refs/ep1_2.webp`.

- A wide rock disc with tall, straight, grey-brown cliffs and stone spikes hanging underneath.
- The top is a hill of sharp pale rock spires, rising to a peak in the middle.
- Between the spires: round trees in green, purple and rust orange.
- White clouds all around, at the level of the cliffs.

| Thing | Blocks |
|---|---|
| Cliffs | `stone`, `andesite`, `tuff`, streaks of `dripstone_block` |
| Spires | `calcite`, `diorite`, `stone`, 12 to 28 high |
| Trees | green `oak_leaves`, purple and orange `terracotta` or coloured leaves from the mod |
| Ground | `grass_block`, `coarse_dirt`, `moss_block` |
| Ruined village at the entrance | `cracked_stone_bricks`, `mossy_cobblestone`; stairs in the middle lead down [N 71] |

Size: top radius 100, bottom radius 60, from y 44 to y 198. Build only a **shell** 3 thick plus the rooms: about 520,000 blocks, or about 9 seconds at the mod's 3000 blocks a tick. Real time will be longer if the time limit per tick is hit. Build it once per world.

**Arrival [N 70]:** about 1000 bone birds and 30 skeleton wyverns defend the sky, and the island fires stone shots. In the mod: a flying approach with at most 24 mobs alive and 4 stone cannons, or a portal for players who cannot fly.

## 3. The four looks inside

| Theme | Floors | Seen in | Walls | Floor | Light |
|---|---|---|---|---|---|
| **Blue stone** | 1 to 6 | `ep2_2`, `ep2_3` | Blue-violet rough stone bricks, many cracks; from floor 4 gold-edged flat pillars and torn banners | Large pale blue slabs in rings | Cold blue, no torches |
| **Roots and chains** | 7, 8 | `ep2_5`, `ep2_6` | Dirty olive stone covered in dark roots or cracks; giant hanging chains | Dark stone with shallow blue-green water | Green-teal |
| **Grudge cavern** | 9 | `ep3_2`, `ep3_5` | Not bricks: dark violet lumps like piled scales or faces | Rolling blue-violet mounds | Violet haze |
| **Circuit hall** | 10 | `ep4_3`, `ep4_4`, `ep4_5` | Curved dark metal-stone with **thin red lines** in right angles, like a circuit; black ducts | Old grey-tan cobble slabs | Red lines plus violet fire |

The stills do not name their floor. Floor 8 and floor 9 match an article about episode 2 and the official episode 3 text; using the blue stone for 1 to 6 is our choice.

| Theme | Blocks |
|---|---|
| Blue stone | `deepslate_bricks`, `cracked_deepslate_bricks`, `blue_terracotta`, `polished_deepslate`; pillars `gold_block` edges on `polished_blackstone`; light `soul_lantern` |
| Roots and chains | `tuff_bricks`, `mud_bricks`, `muddy_mangrove_roots`, `chain`; light `glow_lichen`, `sea_lantern` under water |
| Grudge cavern | `purple_terracotta`, `sculk`, `blackstone`, `amethyst_block` in small spots; own "lump" block made in Blockbench |
| Circuit hall | own **circuit block** (dark stone, red glowing line, connects to its neighbours), `gray_concrete`, `cobbled_deepslate`, floor `cobblestone` with `tuff` |

## 4. Floors

Each normal floor has 11 rooms: stairs in, gallery, side vault, maze, store, monster hall, back passage, **boss room**, treasury, exit corridor, stairs out. Four turned versions keep floors from feeling the same. The boss room has one way in; its other doors open when the boss dies.

| Floor | Boss | Normal enemies | New trap or idea |
|---|---|---|---|
| 1 | **Monster room**: rune circles summon 3 waves [N 71] | Zombie soldiers, skeleton warriors, armour ghouls [N 71] | Ceiling spear [N 71] |
| 2 | **Ogre Zombie** (big horn) with soldiers and zombie rats and dogs [N 73] | Wraiths, ghosts, spectres in a ghost corridor [N 72] | Disguised ghost: looks like a chest or a friendly mob [N 68, 72] |
| 3 | **Deadtiger Skeleton** [N 74] | Skeletons, zombie beasts | Falling floor **[ORIGINAL]** |
| 4 | **Dragonoid Zombie Saber** [N 74] | Armoured undead | Swinging blades **[ORIGINAL]** |
| 5 | **Naga Skeleton** [N 74] | Snake and poison undead | Poison mist room **[ORIGINAL]** |
| 6 | **Orthros Zombie** (two-headed dog) [N 74] | Zombie hounds in packs | Doors lock, pack released **[ORIGINAL]** |
| 7 | **Chimera Skeleton** [N 74] | Mixed beasts | Chain bridge over water **[ORIGINAL]** |
| 8 | **Elder Zombie Greater Spearer**: red-haired undead spear woman with scars [N 74; `ep2_5`] | Spear undead | Chain room: giant chains swing and can be climbed [R] |
| 9 | **Legendary Skeleton**: the skeleton knight [N 74 to 76; `ep1_3`] | Hellhound zombie, naga skeleton, dark paladin [N 74] | Camp: a safe room before the fight |
| 10 | **THE LICH (Nameless)** | His summoned undead | Teleport trap |

Order note: the novel lists the bosses of floors 2 to 8 in this order; only floors 2, 8 and 9 are stated outright.

Build the bosses in this order of effort: 10, 9, 8, 2 as real bosses; 1 as waves; 3 to 7 as **elite mobs** with 2 moves each until the owner wants more.

### Safe rooms
A hanging **skull lantern** keeps undead out [N 71]. Put one in the store room of floors 2, 4, 6, 8 and in the camp of floor 9. Players can rest and respawn there.

### Trap rules
Every trap shows itself: a loose slab, a scrape, a faint violet rune. Nothing kills a full-health player in one hit.

## 5. Floor 9: the skeleton knight

References: `ep1_3`, `ep1_5`, `ep3_2`, `ep3_4`.

- White skull with black straps over one eye, a single red eye, dark horned hood-helmet, black armour with gold lines, torn cloak, a long dark greatsword, violet fire leaking from every joint.
- He rides a skeleton horse with black tattoos on its skull [A ep1].
- **Phase 1:** mounted. Break the horse first [R].
- **Phase 2:** on foot, sword combos. A "magic strike" hits by itself after each swing (Auto Magic Strike 自動魔力撃) [N 76].
- **Phase 3, Unleash Potential** (潜在能力解放): everything turns red and black (`ep3_4`), all stats rise, and his own health drains [N 76]. The player can win by surviving.
- His skill Unleash Potential is Extra class. **It cannot be stolen**, and trying wastes the steal [N 76]. This teaches the steal rules before the Lich.
- His sword Death Gaze has a 3% instant kill in the novel. In the mod: a 3% heavy bleed, never an instant kill.

## 6. Floor 10: the Lich's hall

### The way in
1. Stairs from floor 9 end in a short corridor.
2. Halfway, a rune circle opens under the party and drops them in the hall [N 77]. Leaving by teleport is blocked [N 77]. Show the circle for 1 second.

### The hall
Round, radius 26, 26 high. Cobble floor, curved wall with red lines, black ducts running to the furnace. 8 broken pillars (cover against Soul Drain and spells).

- **Intro:** dark, only a laugh [N 77]. The red lines light up one after another from the furnace to the middle. Rows of white rune circles appear and his undead rise on one knee (`ep4_5`). He floats down behind them in violet fire.
- The red lines are his **status light**: slow pulse in phase 1, fast in phase 2, violet in phase 3. When Untouchable breaks they all go dark for a moment.

### The Grudge Furnace (left side)
The furnace turns the grudge of the dead into the Lich's endless mana. In the novel Jean's undead destroy it, and that weakens him [N 78, 79]; in the anime it is Stephan [R].

In the mod it is **one of the two ways to break Untouchable** (the other is stealing his Space-Time Magic, see `1_LICH_BOSS.md`). It has 3 cores and 2 guards. The door is open during the fight, so a group must choose to split up. A solo player can do it too: the Lich stays in the hall and only sends slow spells through the door.

Look **[ORIGINAL]**: a tall black iron drum with faces pressed into the metal, violet fire in the slits, chains and ducts.

### The Memory Cell (right side)
Opens after the win. A quiet room: pale violet stone, red and blue veins on the floor, floating blue orbs (`ep5_6`). On the floor lies the boy's diary (in the novel and anime it is left to Jean [N 81]). Reading it gives a lore entry and the last reward. No bodies, no torture tools.

## 7. Leaving

When the orbs fade, the red lines go out, the hall shakes and a portal opens. The island does **not** really break. A short far-away scene shows it cracking in two with violet light [N 81], and then it is whole again for the next group **[ORIGINAL]**.

## 8. Server rules

- At most 40 dungeon mobs alive per group, 24 projectiles, 12 grudge wisps.
- Nothing spawns on floors without players.
- No mining or placing inside. Use the mod's existing dungeon guard.
- The build must work in slices and survive a restart halfway.
- One group per island at a time, or separate copies: the owner decides.

## 9. Sources

- Novel [ch 67](https://ncode.syosetu.com/n6006cw/69/), [70](https://ncode.syosetu.com/n6006cw/72/), [71](https://ncode.syosetu.com/n6006cw/73/), [72](https://ncode.syosetu.com/n6006cw/74/), [73](https://ncode.syosetu.com/n6006cw/75/), [74](https://ncode.syosetu.com/n6006cw/76/), [76](https://ncode.syosetu.com/n6006cw/78/), [77](https://ncode.syosetu.com/n6006cw/79/), [78](https://ncode.syosetu.com/n6006cw/80/), [80](https://ncode.syosetu.com/n6006cw/82/), [81](https://ncode.syosetu.com/n6006cw/83/)
- [Official episode pages](https://tenken-anime.com/story.html), [episode 2 article](https://www.aol.com/articles/reincarnated-sword-season-2-episode-095328000.html)
- Episode reviews [1](https://doublesama.com/reincarnated-as-a-sword-season-2-episode-1/), [2](https://doublesama.com/reincarnated-as-a-sword-season-2-episode-2/), [3](https://doublesama.com/reincarnated-as-a-sword-season-2-episode-3/), [4](https://doublesama.com/reincarnated-as-a-sword-season-2-episode-4/), [5](https://doublesama.com/reincarnated-as-a-sword-season-2-episode-5/)

The episodes themselves were not watched for this file. The looks come from the 30 official stills.
