# Black Clover Tensura Addon (`nusmp`): all design packs in one file
Combined 2026-12-09. Each part is the full master design file of one pack. Wiki references, images and layout maps are in the matching zip.
## Contents
1. Seabed Temple Master  (from `seabed_temple/`)
2. Witches Forest Master  (from `witches_forest/`)
3. Game Magic Master  (from `game_magic/`)
4. Black Bulls Base Master  (from `black_bulls_base/`)
5. Elf Reincarnation Master  (from `elf_reincarnation_arc/`)


---

<!-- ===== seabed_temple/SEABED_TEMPLE_MASTER.md ===== -->

# Seabed Temple — Master Design & Build File (Black Clover Tensura Addon, mod id `nusmp`)

Hand this whole folder to the Claude session that edits the mod. Files:

| File | What it is |
|---|---|
| `SEABED_TEMPLE_MASTER.md` | **This file.** Canon summary, full dimension layout, NPCs, the Temple Battle Royale game, rewards, and the code (JSON + Java) to build it. |
| `SEABED_TEMPLE_WIKI_REFERENCE.md` | Raw source: 99 Black Clover wiki pages (Seabed Temple, Arc 5, Temple Battle Royale, every priest, Vetto, every spell used, chapters 55-71, episodes 38-51), cleaned to plain text. Search it when you need an exact detail. |
| `refs/` + `refs/index.json` | 171 reference images (anime/manga stills of the city, temple, priests, masks, spells, fights). `index.json` says which wiki page each came from. **Reference only — do not ship these in the mod.** |
| `seabed_layout.png` | Top-down + side-section layout map of the dimension drawn from the numbers in §3. |

Source: Black Clover Fandom wiki (CC BY-SA 3.0), fetched 2026-12-09 through the MediaWiki API. Anything marked **[MOD]** is a gameplay addition, not canon.

---

## 1. Canon summary (what must feel right)

**Name:** Seabed Temple (海底神殿 *Kaitei Shinden*), "Underwater Temple" in VIZ/Funimation. One of the **Grand Magic Zones** (強魔地帯, places where mana runs wild), on the ocean floor **east of the Clover Kingdom**, reached from the beach town **Raque**.

**Protection:** a ring of extremely strong currents plus a **magical water barrier**. The currents **weaken on the night of the full moon**, which is the only time visitors can get through. Even then there is a **mana whirlpool** right before the barrier (Asta cut it with his Anti-Magic sword after Yami threw him out of the bubble).

**Inside the barrier there is air.** Asta lands and is surprised he can breathe. The Black Bulls float down on Charmy's cotton to the city.

**The city:** several **stone, tiered structures**, the **temple proper dominating the skyline**, lit by **unknown means** (no sun, it glows), with **floating bubbles of water drifting between the buildings**. People live in houses there. Citizens are cheerful, friendly, and swarm visitors to greet them. They wear **clothes with scale patterns**; priests wear **scale-pattern hooded robes and masks of sea animals**.

**Religion:** they worship the **Sea God, Leviathan** — a giant blue serpentine sea dragon with fins along head and body, two long horns, **ten aqua eyes**, huge toothed jaws. The priests' magic is practised "in service of the Sea God". (Leviathan much later becomes Noelle's familiar, a small sea-serpent form.)

**Inside the temple:** a **maze of tunnels** leading to different **landscapes**: a **solution cave** (limestone cave), a **sand garden**, a **mangrove forest**, "and others".

**The people can't go to the surface** (Clover Kingdom). The high priest lets a priest go up if they win the game. Kahono and Kiato both dream of going up (idol singer / dancer everyone wants to see).

### The family (all priests are one family; all have Senior-Magic-Knight-level mana and sense mana; Gifso can read thoughts)

| Who | Role / mask | Age / height | Magic | Spells |
|---|---|---|---|---|
| **Gifso** | High Priest (grandfather). Old, wrinkled, long outward eyebrows & moustache, beard below the waist, **extremely long hair that levitates**. Big coat, large black-trimmed collar. Playful, loves games, gets serious when his grandkids are hurt. | 88 / 150 cm | **Game Magic** — oversee & manipulate events inside an area he has poured mana into for years; teleport anyone inside it; create obstacles/monsters; watch everything via **magic projections**; can make fake limbs. Can make the rules but **cannot end a game early**. | **Monster Toy** (huge monster fish, several at once), **Temple Shuffle** (summons N priests, swaps them with N visitors to random places in the maze; sets rules) |
| **Gio** | Priest, Gifso's son, Kiato & Kahono's father. **Hammerhead shark mask**, white hooded robe. Short black hair, long back ponytail, goatee. Strongest priest, "mana as deep as the ocean". Polite, apologises for the game. | 53 / 188 cm | Water Magic + Creation | **Sea God's Hammer** (giant water forearm + hammer floating above him, mirrors his arm swing, horizontal or vertical), **Sea God's Shield** (huge floating water shield; blocks Lightning) |
| **Kahono** | Priestess, **dolphin mask**. Slender, red eyes, dark-red ponytail with seashells, gold chain + whale pendant, white scale dress, red belt, grimoire bag on left hip. Wants to be an idol. Charges 100 yul for a heal. | 15 / 157 cm | **Song Magic** (+ Healing) | **Mother Lullaby** (sleep; blockable by a defensive spell), **Destruction Beat** (voice → destructive soundwaves), **Rhythm Cushion** (big air cushion, stops someone mid-air unharmed), **Heal Lullaby** (water bubbles gather on wounds, heal + restore stamina) |
| **Kiato** | Priest, **swordfish mask**, light hooded robe, dark hair. Dual-sword dancer; enters a **trance** while dancing so his moves are unreadable. Wants to be the dancer the whole kingdom wants to see. | 17 / 176 cm | **Butoh (Dance) Magic** + swordsmanship | (attacks through dance), Union spells below |
| Kiato + Kahono | Union | — | Song powers up Butoh | **Sea God Slash** (song wraps his swords in huge auras → shockwaves + flying slashes; it is also an act of worship), **Sea God's Descent** (anime: underwater, dancer swims over target, song drives him down with huge force, shockwave hits a group) |
| Four lesser priests | Masks incl. **anglerfish** (beaten by Vanessa) and others (beaten instantly by Asta, Magna, Luck, Gauche) | — | unspecified | — |
| **Leviathan** | Sea God, giant blue sea dragon, 10 eyes | — | immense mana | (Noelle's later Sea Dragon spells take his look) |

### The Temple Battle Royale (chapters 59-73, episodes 42-50)
1. Visitors enter the temple → a **giant monster fish** (Monster Toy) attacks at the door as a test.
2. Gifso greets them, already knows what they want (reads minds), says "play my game to get it".
3. **Temple Shuffle**: priests appear; everyone (except the visitor who is "too strong" — Yami) is teleported to random spots in the maze. Gifso explains the rules by projection. He watches with the excluded player and **interferes to keep it fun** (sends Monster Toy fish).
4. Players **cannot leave their area until the game is finished**.
5. Win → the **winner gets any wish within the high priest's power**. A priest who wins gets to go to the surface.
6. **Mid-game invasion:** **Vetto** (Eye of the Midnight Sun, "Despair") and three members smash in during the full moon. Abari traps Yami + Gifso in **Different Dimension Sphere**. Gifso **changes the rules**: unlimited time, win = defeat the invaders. Zarick (**Chain Magic**: Heavy Chain, Scorpio Chain) and Zuta (**Vine + Trap Magic**: Bind Vine, mana-draining trap) roam.
7. Vetto: **Beast Magic** (Bear Claw, Rhinoceros Armor, Cheetah Charge, unnamed whale), Reinforcement, Seal Magic → after Noelle's **Sea Dragon's Roar** rips off his arm he opens his **third eye** → **Demon Beast Magic** (two magic circles appear): **Hydra's Regrowth** (regrows limbs; stopped by severing his mana flow = Anti-Magic wounds don't heal), **Chimera's Roar** (horned-lion head blast), **Demon Porcupine's Stingers** (quills in all directions). Weak point in canon: once Anti-Magic is stuck in him his armour of mana fades.
8. Yami escapes and cuts him in half with a dimension-cutting slash. Nero has already found the **Magic Stone**. Gifso didn't even know it was there (he read their minds to find what they wanted). Wish granted = the stone. The citizens cheer the Bulls for a whole day; Gifso promises a feast next time.

**Magic stones** (canon): **eleven** ancient elf jewels that amplify magic power and multiply spells; humans who over-use them risk the curse **Weg** and losing humanity; only elves/devils use them fully. Eye of the Midnight Sun was collecting them.

---

## 2. How it maps onto the mod

| Canon thing | Mod object |
|---|---|
| The undersea zone | Dimension `nusmp:seabed_temple` (own `dimension_type`, own biome, own sky/fog client effects like `DreamSkyClient`) |
| Currents + full moon | Entry rule: open only on **full moon nights** (`level.getMoonPhase()==0` and night) from an **ocean or beach biome**; otherwise "The currents are too strong." |
| Getting down | 3 ways: (a) **Water Magic** users cast *Sea Dragon's Cradle* (new WATER spell) while standing in ocean water on a full moon; (b) craftable **Tidecall Conch** [MOD] used in ocean on full moon; (c) the `/nusmp seabed` admin command. Party within 8 blocks goes too (like Dream World's caught list). |
| Mana whirlpool at the barrier | First thing on arrival: a **Mana Whirlpool** obstacle (entity) blocking the Barrier Gate. Break it with Anti-Magic (1 hit) or 400 total damage. |
| Air inside the barrier | Inside the dome is air; outside the dome is real water (chunk-gen feature). |
| Floating water bubbles | `FloatingBubbleEntity` [MOD-cosmetic]: drifting 2-4 block water spheres (display entity / particles), touching one gives Water Breathing + Dolphin's Grace 30 s. |
| "Lit by unknown means" | `dimension_type.ambient_light 0.55`, glowing blocks (sea lanterns, glow lichen, custom `glowing_scale_brick`) everywhere, no sun. |
| Citizens in scale clothes | `SeabedCitizenEntity` (villager-like, 8 texture variants, dialogue lines, they swarm & greet newcomers) |
| Priests | `TemplePriestEntity` with a `Priest` enum (GIO, KAHONO, KIATO, ANGLER, + 3 lesser) — friendly in town, combatants in the game |
| Gifso | `GifsoEntity` (non-combat game master, levitating hair animation). Runs the `TempleBattleRoyale` state machine |
| The game | `TempleBattleRoyale` server class: Temple Shuffle → arenas → rules → wish |
| Vetto invasion | Optional "**Despair Night**" variant: on the 2nd+ clear of the game, 25% chance (or always if a player carries a Magic Stone fragment) Vetto boss + Zarick + Zuta invade mid-game |
| Wish | Wish menu (screen) with canon-flavoured choices, incl. **Magic Stone (Sea)** |
| Leviathan | Endgame: **Sea God's Shrine** at the temple peak; after clearing Despair Night, Water-magic players can attempt the **Leviathan Trial** for a familiar/skill (Noelle's later canon). [MOD] |

**Tensura tie-in:** Magic Stone = a high-tier item that grants +magicule cap / spell multiplier (hook into whatever `BalanceLaw`/Tensura EP system you use), with a **Weg** risk for non-elf/demon races if overused (canon curse).

---

## 3. Dimension layout (all coordinates are in `nusmp:seabed_temple`)

![layout](seabed_layout.png)

**World:** single shared city at the origin (not instanced). Build height 0-256. **Sea floor** sand at **Y 40**. Dome centre **(0, 40, 0)**, **radius 128** (hemisphere, top at Y 168). Outside the dome everything from Y 41 to Y 200 is **water**; dome shell = `nusmp:sea_barrier` (translucent, blue shimmer, blocks entities and water, lets light through).

```
                         N (-Z)
                          │
         Mangrove     Kelp-Coral   Solution
          Forest        Hall         Cave        (maze arenas, UNDER the temple, Y 8-36)
              ╲           │          ╱
   W (-X) ── Barrier Gate (-128,41,0) ════ Grand Stair ════ TEMPLE (0,·,0) ══ Sea God's Shrine (top)
   arrival                                                       │
   Whirlpool                                             Sand Garden, Sunken Shrine, Abyss Pit
                          │
                         S (+Z)
```

### 3.1 Rings (top-down, distance r from centre)

| Ring | r (blocks) | Floor Y | Contents |
|---|---|---|---|
| Outer sea | > 128 | 40 (sand, kelp, coral, seagrass, sea pickles) | Real water. Fog hides beyond ~96 blocks. Spawns: tropical fish, cod, squid, glow squid, dolphins, rare guardian-like "current serpents" [MOD]. **The Currents**: invisible push zone r 128-160 that shoves anyone outward unless full moon or Anti-Magic. |
| Barrier | 128 | — | Shell of `sea_barrier`, 2 thick. **Barrier Gate** at (-128, 41..53, 0), a 9×13 arch of prismarine + `glowing_scale_brick`, with the **Mana Whirlpool** sitting in it on arrival. |
| Tier 1 — Lower Town | 80-120 | 41 | ~40 houses (5×5 to 9×9, 2 storeys): prismarine-brick walls, dark-prismarine roofs, scale-pattern banners, sea lantern windows, kelp gardens, coral planters. Market lane along the west road (fish, pearls, scale cloth). Citizens. Floating bubbles drift here. |
| Tier 2 — Middle Terrace | 50-80 | 49 (8-block retaining wall, 4 stairways N/E/S/W) | Larger homes, the **Priests' Quarters** (Gio's house, Kahono & Kiato's rooms, a song stage, a dance floor), bath house, **Rest Hall** (where players can sleep — bed_works false, so use a "Rest" block that heals and sets spawn). |
| Tier 3 — Upper Plaza | 22-50 | 57 | Ceremonial plaza, Leviathan statue (5-block-wide serpent coil, 10 glowing eyes), **festival square** (citizens gather & cheer after a win), offering bowls. |
| **Temple** | 0-22 | 57 → 120 | Stepped ziggurat: 5 tiers (22, 18, 14, 10, 6 half-width) each 12 high, prismarine + quartz + gold trim, scale-pattern facade. **Grand Stair** on the west face. Entrance hall at Y 57 (west). Throne room at Y 69 (Gifso). Projection hall (where Gifso watches) at Y 81: a ring of 8 "projection" panels showing each arena. Top platform Y 117-120 = **Sea God's Shrine**. |
| Under-temple maze | under r 0-60 | 8-36 | The **maze of tunnels** + 6 arenas (§3.2). Reached only by Temple Shuffle (teleport) or the sealed **Maze Door** in the entrance hall (opens after your first game, for free practice / re-runs). |

**Lighting:** no sky light. `ambient_light: 0.55` makes everything readable; place sea lanterns every ~8 blocks along roads, glow lichen on walls, shroomlights inside houses.

**Water bubbles:** 30 `FloatingBubbleEntity` wander in r 20-120, Y 45-100.

### 3.2 The maze and its six arenas (Y 8-36)

Tunnels: 5 wide × 6 tall, prismarine bricks with glowing scale inlays every 6 blocks, ~3 dead ends per arena, 2 Monster Toy spawn alcoves per tunnel segment. The maze is a ring tunnel at r ≈ 30 with spokes to the arenas.

| # | Arena (canon ✔ / mod ✚) | Centre (x, z) | Size | Floor Y | Feel / blocks | Default priest |
|---|---|---|---|---|---|---|
| A1 | **Sand Garden** ✔ | (40, 0) | 40×40, 14 high | 10 | Raked sand (sand + `suspicious_sand` decor), stone islands like a zen garden, cacti-coral, open = ranged fights | **Anglerfish Priest** (beaten by Vanessa) |
| A2 | **Solution Cave** ✔ (limestone) | (-40, 0) | 36×36, 20 high | 10 | Dripstone + calcite + pointed dripstone, shallow pools, narrow paths, dark (only glow lichen) | **Kahono** (dolphin) — song echoes; sleep fog |
| A3 | **Mangrove Forest** ✔ | (0, 40) | 44×44, 18 high | 10 | Mangrove roots/logs/mud, water 1 deep, fireflies particles, cramped | **Kiato** (swordfish) — trance dance |
| A4 | **Kelp-Coral Hall** ✚ | (0, -40) | 40×40, 16 high | 10 | Waist-high water, coral blocks, kelp | **Gio** (hammerhead) — hammer & shield |
| A5 | **Sunken Shrine** ✚ | (28, 28) | 28×28, 14 high | 10 | Old broken prismarine shrine, pillars to hide behind | Lesser priest (Octopus mask) |
| A6 | **Abyss Pit** ✚ | (-28, -28) | 28×28, 24 high, pit to Y 4 with Rhythm-Cushion-style bounce pads | 10 | Vertical, ledges | Lesser priest (Jellyfish mask) |

Every arena has an **Arena Seal** (a ring of `sea_barrier` across its doorways) that closes while a game runs: **canon rule — you can't leave your area until the game is finished.**

### 3.3 Spawn / arrival flow
1. Arrive in `Sea Dragon's Cradle` bubble animation → placed at **(-150, 60, 0)** *outside* the barrier, inside a temporary air bubble (Water Breathing 60 s + Conduit Power).
2. Swim/float 20 blocks east to the **Barrier Gate**; the **Mana Whirlpool** blocks it (pulls players in, spins them, 2 dmg/s). Break it.
3. Pass the barrier → you land in air on the **West Road** at (-120, 41, 0). First visit: 10-15 citizens run up and greet you (chat lines), then one leads you to the temple ("You want the High Priest!").
4. Leaving: a **Return Current** block at the Barrier Gate (and Finral-style Spatial magic, ender pearls are fine) sends you back to where you came from (store a Return like `DreamWorld.Return`). If you die, normal respawn.

---

## 4. NPCs (full roster with stats, AI, drops)

HP/damage assume vanilla scale; multiply with your Tensura EP scaling as with other bosses.

### 4.1 Gifso — High Priest (`nusmp:gifso`)
- **Never fights.** Invulnerable, `isPushable=false`, floats 0.3 blocks, hair is an animated bone that sways up.
- **Throne room** (Y 69) idle; moves to the **projection hall** while a game runs.
- **Dialogue**: greets ("Visitors! It has been so long!"), reads your mind ("You're after… a stone? Hmm, so that's it."), offers the game. Right-click → **Game Menu** screen: *Start Temple Battle Royale*, *Rules*, *Practice (single arena)*, *Wish (if earned)*.
- **Powers in game:** Temple Shuffle, Monster Toy every 45-90 s into a random occupied arena (stronger if a player is winning too easily — "to make it more fun"), projections (each arena shows on his panel; spectators watch via a camera-swap), rule change on invasion.
- **Excludes the strongest:** if a player's EP is > 3× the strongest priest's, Gifso says "You're too strong — it wouldn't be fun!" and puts them in the projection hall as a spectator (canon Yami). They get pulled into the invasion phase by breaking the Different Dimension Sphere.

### 4.2 Priests (`nusmp:temple_priest`, variant field)

| Variant | HP | Armor | Melee | Magic (MagicType) | Behaviour |
|---|---|---|---|---|---|
| **GIO** (hammerhead) | 320 | 10 | 12 | WATER + CREATION | Keeps distance 6-10. **Sea God's Hammer** every 8 s: summons a hammer display-entity above, telegraph 1 s (ghost arc), vertical slam = 18 dmg in 3×8 line + knockback up; horizontal sweep = 14 dmg 120° arc r 7. **Sea God's Shield** when a projectile or Lightning is coming: 3 s, blocks 100% from front, **Lightning does 0**. Opens with an apology line. |
| **KAHONO** (dolphin) | 180 | 4 | 4 | SONG (new) + healing | Stays at range 10-14. **Mother Lullaby** (3 s channel, notes particles, target in 12 blocks gets Sleep = Slowness 255 + Blindness + can't attack for 6 s; any *defensive spell*/shield item blocks it). **Destruction Beat** (cone 10 blocks, 10 dmg + knockback, breaks player barriers ×3 dmg). **Rhythm Cushion** catches herself/allies from falls & knockback. **Heal Lullaby** on allies under 40% (bubbles, 6 HP/s for 5 s). Will catch a **player** knocked flying too if she likes them (friendship flag). |
| **KIATO** (swordfish) | 260 | 6 | 9 (dual swords) | BUTOH (exists in your `MagicType`) | Melee dancer. **Trance**: after 3 hits his attack timing randomises (300-900 ms windups, no telegraph), +30% dodge chance vs melee. Mid-fight line "My dream is to be a dancer everyone in the kingdom wants to see!". If a player **mirrors** him (keeps hitting during his windup gaps 5 times) he says "Copying my dance with your muscles?!" and loses trance for 10 s (canon Asta). |
| KIATO + KAHONO together | — | — | — | Union | When both are within 16 blocks of each other and one is below 50%: **Sea God Slash** — Kiato's swords get huge blue auras, 3 flying slashes (22 dmg each, pierce), shockwave ring 8 blocks. Underwater (Kelp-Coral Hall water) they can do **Sea God's Descent** (dive slam, 26 dmg AoE r 6). |
| **ANGLER** (anglerfish) | 140 | 4 | 6 | lure light (MagicType LIGHT, "Lure") | Lantern lure blinds (Blindness 3 s) then ambush lunge. |
| **OCTOPUS / JELLYFISH / (2 more)** lesser | 100 | 2 | 5 | ink cloud / sting | Fodder priests — canon "four priests easily beaten". |

All priests: **Senior-Magic-Knight mana** = high magicule pool; **mana sense**: they ignore Invisibility; masks drop as cosmetic helmets (`dolphin_mask`, `swordfish_mask`, `hammerhead_mask`, `anglerfish_mask`).

On defeat in a game priests **don't die**: at 1 HP they kneel ("You win this round!"), get Glowing, and are teleported to the Rest Hall. In town they are friendly and have dialogue + small quests (Kahono: "Pay 100 yul and I'll heal you"; Kiato: dance-off minigame).

### 4.3 Citizens (`nusmp:seabed_citizen`)
- 8 skins: scale-pattern tunics in teal, coral pink, sand gold, deep blue; some with fish-fin hair ornaments.
- 40 HP, passive, panic-flee from hostiles. **Greeting swarm** on a player's first arrival. **Cheer** after any player wins a game: all citizens within 64 blocks gather at the festival square for 1 in-game day, play note particles, say "A day has come when we're thanked!".
- Trades (like villager offers, use emeralds or your yul currency): scale cloth, pearls, prismarine, *Sea Lantern Bread* [MOD food: Water Breathing 2 min], fish, kelp tea.
- One angry-faced citizen gives the canon line: *"You want the High Priest!"* (make his face texture deliberately scowling.)

### 4.4 Invaders (Despair Night)

**Vetto** (`nusmp:vetto`) — boss, bossbar *"Vetto — Despair"* (purple), 900 HP, armor 14, follow range 48.
| Phase | Trigger | Moves |
|---|---|---|
| 1 Beast | start | **Bear Claw** (giant bear-paw aura on arms, 16 dmg, breaks shields/swords: damages held weapon 50 durability), **Cheetah Charge** (dash 20 blocks, telegraphed by cheetah-leg aura), **Rhinoceros Armor** (takes 75% less for 5 s; rhino aura), **Whale** (unnamed — wide body-slam shockwave), **Boulder throw** (non-magic projectile, canon "weak to long-range attacks with no mana" — Anti-Magic can't cut it). Passive: **mana armour** = 60% DR against *all non-Anti-Magic* damage. Taunts about despair. |
| 2 Third Eye | HP < 40% (or any single hit ≥ 120 — canon Noelle's Roar) | Third eye opens, two magic circles behind him. **Hydra's Regrowth**: heals 30% once per 20 s **unless** he has an **Anti-Magic wound** (any Anti-Magic hit in last 10 s → no regen; canon "severing the magic currents"). **Chimera's Roar** (horned-lion head beam, 28 dmg, 2 s telegraph). **Demon Porcupine's Stingers** (quills in all directions, 10 dmg each, 12 quills). Mana armour rises to 75%. |
| 3 Despair Blast | HP < 10% | Kneels, charges a self-destruct like Licht's (8 s, huge mana glow, burns Thread-type restraints). Players must burst him down or he blows a 20-block crater (blocks restored after, it's a fixed city). |
Drops: **Vetto's Third Eye** (relic: once per day regrow from 0 → 30% HP with a Demon Beast aura; Weg-style curse: −2 max HP per use for 1 hour), Beast Magic grimoire page, 2 Magic Stone fragments.

**Zarick** (`nusmp:zarick`): Chain Magic (your `CHAIN` type) — **Heavy Chain** (weighted chain swing, 12 dmg, slowness), **Scorpio Chain** (stinger-tipped chain grab, pulls player 8 blocks). 260 HP. Roams the tunnels.
**Zuta** (`nusmp:zuta`): Vine + Trap — places invisible **trap circles** (step in → Bind Vine roots you 4 s and drains 10 magicules/s); uses a "sleeping decoy" (a fake citizen/priest asleep in the tunnel = trap bait, canon Charmy decoy). 220 HP.
**Abari** (cutscene only): casts **Different Dimension Sphere** around Gifso + any spectator. Sphere = barrier with 600 HP; breaks instantly to Anti-Magic or Spatial/dimension-slash skills.

### 4.5 Leviathan, Sea God (`nusmp:leviathan`) [MOD endgame, canon look]
Giant serpent (multi-part entity, 60 blocks long), blue, fins along the body, two long horns, **ten aqua eyes**, huge jaws. Lives in the **outer sea** around the dome; appears at the **Sea God's Shrine** when summoned. **Leviathan Trial** (Water-magic user, after Despair Night clear): survive 3 waves (Tidal Coil, Ten-Eye Gaze = Glowing + Weakness, Sea God's Roar beam) → reward: skill **Sea God Contract** (Water spells take the Sea God's look; +40% Water damage; summon mini-Leviathan familiar like Noelle's).

---

## 5. Temple Battle Royale — rules engine

State machine on the server (`TempleBattleRoyale`), one game at a time; queue others in the throne room.

```
IDLE → LOBBY (Gifso menu, up to 8 players join within 30 s)
     → DOOR_TEST (Monster Toy fish attacks in the entrance hall; must kill it)  // canon prologue
     → SHUFFLE (Temple Shuffle VFX; each player + one priest → a random arena; extras share arenas 2v1)
     → PLAYING  (timer 10 min; arenas sealed; Gifso interferes every 45-90 s)
         ├─ a player defeats their priest  → that arena unseals; player may roam the maze & help others
         ├─ a player is "defeated" (HP would drop to 0) → saved at 1 HP, put to sleep, moved to Rest Hall, out of the game
         ├─ [Despair Night roll] at 3-6 min → INVASION
         └─ all priests beaten → WIN ; time out with ≥1 priest standing → LOSS (priest wins, says he's going to the surface)
INVASION: Gifso: "I'm changing the rules! No time limit. Defeat the invaders and I'll grant your wish!"
          arena seals drop; Vetto + Zarick + Zuta spawn; defeated priests revive at 50% and fight WITH players
          → win when Vetto is defeated (Zarick/Zuta optional for bonus)
WIN → WISH screen for every player still in the game → FESTIVAL (citizens cheer 1 day) → IDLE
```

**Wish menu** (one pick per win; canon "anything within the high priest's power"):
1. **Magic Stone (Sea)** — once per player ever; only offered after a Despair Night win (canon). Later wins: **Magic Stone Fragment**.
2. **Priest's Blessing** — learn one priest spell as a skill: *Heal Lullaby*, *Rhythm Cushion*, *Sea God's Shield*, *Trance Step* (Butoh dodge).
3. **Sea God's Favor** — permanent: Water Breathing + Dolphin's Grace while in water.
4. **A feast** — 32 Seabed food + full heal + 3 days of Luck (canon: "we'll throw you a feast next time").
5. **Mask** — a priest mask cosmetic helmet of your choice.

---

## 6. Items, blocks, skills to add

| ID | Type | Notes |
|---|---|---|
| `nusmp:sea_barrier` | block | Translucent, `noOcclusion`, blocks entities & fluids, unbreakable (−1 hardness), emits light 6, animated blue-white shimmer texture. Anti-Magic can open a 3×3 hole for 5 s (canon: Asta cuts the barrier). |
| `nusmp:glowing_scale_brick` (+ stairs, slab, wall) | block | Prismarine-coloured bricks with a fish-scale pattern, light 10. |
| `nusmp:scale_tile` | block | Floor tile, overlapping scales, teal/gold variants. |
| `nusmp:return_current` | block | At the gate; right-click → go home. |
| `nusmp:rest_shell` | block | Giant clam "bed": sets spawn in the dimension, heals. |
| `nusmp:magic_stone_sea` | item | One of the 11 magic stones. +25% spell damage multiplier & +15% max magicules while in inventory (only 1 counts). **Weg risk**: if user is human-type and casts > 50 spells within 10 min → Weg curse (Wither I + −4 max HP for 10 min). Elves/demons immune. |
| `nusmp:magic_stone_fragment` | item | Crafting (9 → nothing; used in grimoire upgrades). |
| `nusmp:tidecall_conch` | item | Use in ocean on full moon → Cradle transport. Recipe: nautilus shell + heart of the sea + 4 prismarine crystals. |
| `nusmp:dolphin_mask`, `swordfish_mask`, `hammerhead_mask`, `anglerfish_mask` | armor (helmet) | Cosmetic + small bonus (Kahono's: +10% healing given; Kiato's: +5% dodge; Gio's: +2 armor; Angler's: Night Vision underwater). |
| `nusmp:scale_robe` | armor (chest) | Priest robe; set bonus with a mask: Water Breathing. |
| `nusmp:sea_lantern_bread`, `kelp_tea` | food | Seabed foods. |
| `nusmp:vetto_third_eye` | relic | See Vetto drops. |
| Skills | Black Clover skills | **SONG** MagicType (new: "Song Magic", word "Melody", soul "FANTASY", HitEffect.SLOW, ParticleTypes.NOTE). Spells: Mother Lullaby, Destruction Beat, Rhythm Cushion, Heal Lullaby. **WATER** additions: Sea Dragon's Cradle (transport bubble), Sea God's Hammer, Sea God's Shield. **BUTOH**: Trance Step, Sea God Slash (union). |

---

## 7. Code

Package suggestion: `com.newuniverse.nusmp.seabed`. Everything follows patterns already in your repo: `book/DreamWorld.java` (void dimension + code-built arena + Return record + login return), `client/DreamSkyClient.java` (custom sky/fog), `world/NUWorldgen.java` (features), `entity/NUEntities.java` (entity registry + `attributes(EntityAttributeCreationEvent)`), `entity/ZagredBossEntity.java` (boss with `ServerBossEvent` + phases).

### 7.1 Data files

`src/main/resources/data/nusmp/dimension_type/seabed_temple.json`
```json
{
  "ultrawarm": false,
  "natural": false,
  "coordinate_scale": 1.0,
  "has_skylight": false,
  "has_ceiling": false,
  "ambient_light": 0.55,
  "fixed_time": 18000,
  "monster_spawn_light_level": 0,
  "monster_spawn_block_light_limit": 0,
  "piglin_safe": false,
  "bed_works": false,
  "respawn_anchor_works": false,
  "has_raids": false,
  "logical_height": 256,
  "min_y": 0,
  "height": 256,
  "infiniburn": "#minecraft:infiniburn_overworld",
  "effects": "nusmp:seabed_temple"
}
```

`src/main/resources/data/nusmp/dimension/seabed_temple.json` — flat world: bedrock, stone, sand floor at Y 40; **features on** so the biome's ocean-fill feature runs.
```json
{
  "type": "nusmp:seabed_temple",
  "generator": {
    "type": "minecraft:flat",
    "settings": {
      "biome": "nusmp:seabed_sea",
      "layers": [
        { "block": "minecraft:bedrock", "height": 1 },
        { "block": "minecraft:deepslate", "height": 15 },
        { "block": "minecraft:stone", "height": 18 },
        { "block": "minecraft:sandstone", "height": 3 },
        { "block": "minecraft:sand", "height": 4 }
      ],
      "lakes": false,
      "features": true,
      "structure_overrides": []
    }
  }
}
```
(Layers sum to 41 → top solid block is Y 40.)

`src/main/resources/data/nusmp/worldgen/biome/seabed_sea.json`
```json
{
  "has_precipitation": false,
  "temperature": 0.6,
  "downfall": 0.0,
  "effects": {
    "sky_color": 1381717,
    "fog_color": 1590390,
    "water_color": 2532036,
    "water_fog_color": 466230,
    "ambient_sound": "minecraft:ambient.underwater.loop",
    "additions_sound": { "sound": "minecraft:ambient.underwater.loop.additions.rare", "tick_chance": 0.0111 },
    "particle": { "options": { "type": "minecraft:bubble" }, "probability": 0.004 },
    "music": { "sound": "minecraft:music.under_water", "min_delay": 12000, "max_delay": 24000, "replace_current_music": false }
  },
  "spawners": {
    "water_creature": [
      { "type": "minecraft:squid", "weight": 4, "minCount": 1, "maxCount": 4 },
      { "type": "minecraft:dolphin", "weight": 2, "minCount": 1, "maxCount": 2 }
    ],
    "water_ambient": [
      { "type": "minecraft:tropical_fish", "weight": 25, "minCount": 8, "maxCount": 8 },
      { "type": "minecraft:cod", "weight": 10, "minCount": 3, "maxCount": 6 }
    ],
    "underground_water_creature": [ { "type": "minecraft:glow_squid", "weight": 6, "minCount": 2, "maxCount": 4 } ]
  },
  "spawn_costs": {},
  "carvers": {},
  "features": [
    [], [], [], [], [], [], [], [], [], [],
    ["nusmp:seabed_ocean_fill"]
  ]
}
```
(features list index 10 = `TOP_LAYER_MODIFICATION` step; runs after everything else.)

`src/main/resources/data/nusmp/worldgen/configured_feature/seabed_ocean_fill.json`
```json
{ "type": "nusmp:seabed_ocean_fill", "config": {} }
```
`src/main/resources/data/nusmp/worldgen/placed_feature/seabed_ocean_fill.json`
```json
{ "feature": "nusmp:seabed_ocean_fill", "placement": [] }
```

### 7.2 Ocean fill feature (water outside the dome, kelp/coral floor)

`world/SeabedOceanFillFeature.java` — register in `NUWorldgen.FEATURES` as `"seabed_ocean_fill"`.
```java
package com.newuniverse.nusmp.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Fills one chunk with sea water outside the Seabed Temple dome (r 128 around 0,40,0) and decorates the sea floor. */
public class SeabedOceanFillFeature extends Feature<NoneFeatureConfiguration> {
    public static final int FLOOR_Y = 40, TOP_Y = 200, DOME_R = 128;

    public SeabedOceanFillFeature(Codec<NoneFeatureConfiguration> c) { super(c); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rnd = ctx.random();
        int cx = ctx.origin().getX() & ~15, cz = ctx.origin().getZ() & ~15;
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
            int x = cx + dx, z = cz + dz;
            long h2 = (long) x * x + (long) z * z;
            for (int y = FLOOR_Y + 1; y <= TOP_Y; y++) {
                long d2 = h2 + (long) (y - FLOOR_Y) * (y - FLOOR_Y);
                if (d2 <= (long) (DOME_R + 2) * (DOME_R + 2)) continue;      // inside dome + shell: leave air (shell placed by SeabedTemple builder)
                p.set(x, y, z);
                level.setBlock(p, water, 2);
            }
            if (h2 > (long) DOME_R * DOME_R) decorateFloor(level, p.set(x, FLOOR_Y + 1, z), rnd);
        }
        return true;
    }

    private static void decorateFloor(WorldGenLevel level, BlockPos.MutableBlockPos p, RandomSource r) {
        float f = r.nextFloat();
        if (f < 0.06f) {                                   // kelp column
            int h = 4 + r.nextInt(14);
            for (int i = 0; i < h; i++) level.setBlock(p.above(i), Blocks.KELP_PLANT.defaultBlockState(), 2);
            level.setBlock(p.above(h), Blocks.KELP.defaultBlockState(), 2);
        } else if (f < 0.14f) level.setBlock(p, Blocks.SEAGRASS.defaultBlockState(), 2);
        else if (f < 0.16f) level.setBlock(p, switch (r.nextInt(5)) {
            case 0 -> Blocks.TUBE_CORAL_BLOCK; case 1 -> Blocks.BRAIN_CORAL_BLOCK; case 2 -> Blocks.BUBBLE_CORAL_BLOCK;
            case 3 -> Blocks.FIRE_CORAL_BLOCK; default -> Blocks.HORN_CORAL_BLOCK; }.defaultBlockState(), 2);
        else if (f < 0.165f) level.setBlock(p, Blocks.SEA_PICKLE.defaultBlockState(), 2);
    }
}
```
Registration line in `NUWorldgen`:
```java
public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SEABED_OCEAN_FILL =
        FEATURES.register("seabed_ocean_fill", () -> new SeabedOceanFillFeature(NoneFeatureConfiguration.CODEC));
```

### 7.3 Client sky/fog (`client/SeabedSkyClient.java`)
Copy the shape of `DreamSkyClient` (it registers `nusmp:dream` effects). Register `nusmp:seabed_temple`:
```java
@SubscribeEvent
public static void effects(RegisterDimensionSpecialEffectsEvent e) {
    e.register(ResourceLocation.fromNamespaceAndPath("nusmp", "seabed_temple"),
        new DimensionSpecialEffects(Float.NaN, false, DimensionSpecialEffects.SkyType.NONE, false, true) {
            @Override public Vec3 getBrightnessDependentFogColor(Vec3 c, float b) { return new Vec3(0.05, 0.22, 0.36); }
            @Override public boolean isFoggyAt(int x, int z) { return true; }      // thick fog: you are on the sea floor
        });
}
```
Plus a `ViewportEvent.RenderFog` handler: in this dimension, when the camera is **inside** the dome set fog start 24 / end 110 (hazy blue city), outside the dome (camera in water) let vanilla water fog run. Add a gentle **caustics** overlay later (shader is optional).

### 7.4 The dimension controller (`seabed/SeabedTemple.java`)
Mirrors `DreamWorld`: holds `DIMENSION` key, entry rules, Return record, one-time city build in batches.

```java
package com.newuniverse.nusmp.seabed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class SeabedTemple {
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("nusmp", "seabed_temple"));
    public static final Vec3 ARRIVAL = new Vec3(-150.5, 60, 0.5);    // outside the barrier, in a temp air bubble
    public static final Vec3 TOWN_GATE = new Vec3(-119.5, 41, 0.5);  // just inside the Barrier Gate
    private static final String RETURN = "nusmp_seabed_return";

    private SeabedTemple() {}

    /** Canon: the currents only weaken on the night of the full moon. Anti-Magic users may force it (they cut the whirlpool). */
    public static boolean currentsOpen(ServerLevel overworld, ServerPlayer p, boolean antiMagic) {
        boolean night = overworld.isNight();
        boolean fullMoon = overworld.getMoonPhase() == 0;
        boolean atSea = p.level().getBiome(p.blockPosition()).is(BiomeTags.IS_OCEAN)
                     || p.level().getBiome(p.blockPosition()).is(BiomeTags.IS_BEACH);
        return atSea && ((night && fullMoon) || antiMagic);
    }

    /** Sea Dragon's Cradle / Tidecall Conch: take the caster + party (8 blocks) down. */
    public static boolean descend(ServerPlayer caster, List<ServerPlayer> party, boolean antiMagic) {
        MinecraftServer server = caster.getServer();
        ServerLevel sea = server.getLevel(DIMENSION);
        if (sea == null) { caster.displayClientMessage(Component.literal("The sea will not open (nusmp:seabed_temple is missing)."), true); return false; }
        if (!currentsOpen(server.overworld(), caster, antiMagic)) {
            caster.displayClientMessage(Component.literal("The currents are too strong. Wait for the full moon."), true);
            return false;
        }
        SeabedCityBuilder.ensureBuilt(sea);          // builds the city over several ticks the first time
        SeabedArrival.spawnWhirlpoolIfMissing(sea);  // the mana whirlpool at the Barrier Gate
        for (ServerPlayer p : party) {
            saveReturn(p);
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 60, 0, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 20 * 60, 0, false, false));
            p.changeDimension(new DimensionTransition(sea, ARRIVAL.add(p.getRandom().nextGaussian(), 0, p.getRandom().nextGaussian()),
                    Vec3.ZERO, 90f, 0f, DimensionTransition.DO_NOTHING));   // yaw 90 = face east, toward the gate
        }
        return true;
    }

    public static void ascend(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompound(RETURN);
        ServerLevel back = p.getServer().overworld();
        Vec3 pos = Vec3.atBottomCenterOf(back.getSharedSpawnPos());
        if (!t.isEmpty()) {
            ResourceKey<Level> dim = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("dim")));
            ServerLevel l = p.getServer().getLevel(dim);
            if (l != null) { back = l; pos = new Vec3(t.getDouble("x"), t.getDouble("y"), t.getDouble("z")); }
        }
        p.getPersistentData().remove(RETURN);
        p.changeDimension(new DimensionTransition(back, pos, Vec3.ZERO, p.getYRot(), p.getXRot(), DimensionTransition.DO_NOTHING));
    }

    private static void saveReturn(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        t.putString("dim", p.level().dimension().location().toString());
        t.putDouble("x", p.getX()); t.putDouble("y", p.getY()); t.putDouble("z", p.getZ());
        p.getPersistentData().put(RETURN, t);
    }

    public static boolean in(net.minecraft.world.entity.Entity e) { return e.level().dimension() == DIMENSION; }
}
```

### 7.5 City builder (`seabed/SeabedCityBuilder.java`)
Builds the whole city **once** into the saved world, spread over ticks so the server doesn't freeze. A `SavedData` flag (`seabed_city_v1`) remembers it is done; bump to `v2` to rebuild after layout changes.

```java
package com.newuniverse.nusmp.seabed;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

/** Places the Seabed Temple city (dome shell, three tiers, temple, maze) in job batches, ~40k blocks per tick. */
public final class SeabedCityBuilder {
    public static final int CX = 0, CZ = 0, FLOOR = 40, DOME_R = 128;
    private static final Deque<Consumer<ServerLevel>> JOBS = new ArrayDeque<>();
    private static boolean queued;

    public static void ensureBuilt(ServerLevel sea) {
        SeabedSavedData data = SeabedSavedData.get(sea);
        if (data.cityVersion >= 1 || queued) return;
        queued = true;
        JOBS.add(SeabedCityBuilder::domeShell);           // §3.1 barrier, slices by Y so each job is small
        JOBS.add(l -> ring(l, 80, 120, FLOOR + 1, SeabedPalette.TOWN_FLOOR));
        JOBS.add(l -> terrace(l, 50, 80, FLOOR + 9));     // tier 2 retaining wall + floor + 4 stairways
        JOBS.add(l -> terrace(l, 22, 50, FLOOR + 17));    // tier 3
        JOBS.add(SeabedHouses::placeAll);                 // ~40 lower-town houses from a seeded list (fixed seed = same city every server)
        JOBS.add(SeabedTempleStructure::place);           // 5-tier ziggurat, throne room, projection hall, shrine
        JOBS.add(SeabedMaze::place);                      // ring tunnel r30 Y8-36 + 6 arenas (§3.2)
        JOBS.add(SeabedDecor::lights);                    // sea lanterns on roads, glow lichen, banners
        JOBS.add(l -> { SeabedSavedData.get(l).cityVersion = 1; SeabedSavedData.get(l).setDirty(); queued = false; });
    }

    /** Call from ServerTickEvent.Post: runs one job per tick. */
    public static void tick(ServerLevel sea) { if (!JOBS.isEmpty()) JOBS.poll().accept(sea); }

    private static void domeShell(ServerLevel l) {
        BlockState barrier = SeabedBlocks.SEA_BARRIER.get().defaultBlockState();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int r2o = (DOME_R + 1) * (DOME_R + 1), r2i = (DOME_R - 1) * (DOME_R - 1);
        for (int x = -DOME_R - 1; x <= DOME_R + 1; x++)
            for (int z = -DOME_R - 1; z <= DOME_R + 1; z++)
                for (int y = 0; y <= DOME_R + 1; y++) {
                    int d2 = x * x + z * z + y * y;
                    if (d2 > r2o || d2 < r2i) continue;
                    l.setBlock(p.set(CX + x, FLOOR + 1 + y, CZ + z), barrier, 2);
                }
        // shortcut: this is one ~200k-block job; split by x-slices into 16 jobs if it hitches on your server
    }

    private static void ring(ServerLevel l, int rIn, int rOut, int y, BlockState floor) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -rOut; x <= rOut; x++) for (int z = -rOut; z <= rOut; z++) {
            int d2 = x * x + z * z;
            if (d2 < rIn * rIn || d2 > rOut * rOut) continue;
            l.setBlock(p.set(x, y - 1, z), floor, 2);
        }
    }

    private static void terrace(ServerLevel l, int rIn, int rOut, int topY) {
        BlockState wall = SeabedPalette.WALL, top = SeabedPalette.PLAZA_TILE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -rOut; x <= rOut; x++) for (int z = -rOut; z <= rOut; z++) {
            int d2 = x * x + z * z;
            if (d2 > rOut * rOut) continue;
            for (int y = FLOOR + 1; y < topY; y++) l.setBlock(p.set(x, y, z), d2 > (rOut - 1) * (rOut - 1) ? wall : Blocks.STONE.defaultBlockState(), 2);
            l.setBlock(p.set(x, topY - 1, z), top, 2);
        }
        SeabedDecor.stairways(l, rOut, topY);           // N/E/S/W 5-wide stairs
    }

    private SeabedCityBuilder() {}
}
```
`SeabedPalette` = block constants: `WALL = prismarine_bricks`, `PLAZA_TILE = nusmp:scale_tile`, `TOWN_FLOOR = smooth_sandstone`, `TRIM = gold_block / glowing_scale_brick`, `ROOF = dark_prismarine`. `SeabedHouses`, `SeabedTempleStructure`, `SeabedMaze`, `SeabedDecor` are straightforward procedural placers with the numbers in §3; **alternative**: build the temple + maze by hand once in a creative world, save them with Structure Blocks as `.nbt` (`data/nusmp/structure/seabed/temple.nbt`, `maze_ring.nbt`, `arena_sand_garden.nbt`, …) and place them with `StructureTemplateManager.getOrCreate(id).placeInWorld(...)` — much easier to make pretty. Structure files max 48×48×48 each, so split the temple into 4 quadrant pieces.

### 7.6 Game state machine (`seabed/TempleBattleRoyale.java`)
```java
package com.newuniverse.nusmp.seabed;

public final class TempleBattleRoyale {
    public enum Phase { IDLE, LOBBY, DOOR_TEST, SHUFFLE, PLAYING, INVASION, WISH, FESTIVAL }
    public enum Arena {
        SAND_GARDEN(40, 0), SOLUTION_CAVE(-40, 0), MANGROVE_FOREST(0, 40),
        KELP_CORAL_HALL(0, -40), SUNKEN_SHRINE(28, 28), ABYSS_PIT(-28, -28);
        public final int x, z; Arena(int x, int z) { this.x = x; this.z = z; }
        public net.minecraft.world.phys.Vec3 spawn(boolean priestSide) { return new net.minecraft.world.phys.Vec3(x + (priestSide ? 8 : -8) + .5, 10, z + .5); }
    }
    static final int GAME_TICKS = 20 * 60 * 10, LOBBY_TICKS = 20 * 30;

    Phase phase = Phase.IDLE;
    long phaseStart;
    final java.util.List<java.util.UUID> players = new java.util.ArrayList<>();
    final java.util.Map<java.util.UUID, Arena> placed = new java.util.HashMap<>();
    final java.util.Set<java.util.UUID> out = new java.util.HashSet<>();      // defeated players (saved at 1 HP)
    final java.util.EnumMap<Arena, java.util.UUID> priestIn = new java.util.EnumMap<>(Arena.class);
    boolean despairNight;
    long nextInterference;

    // Lifecycle (call from a ServerTickEvent.Post when level == SeabedTemple.DIMENSION):
    //  LOBBY     : players right-click Gifso → join; after LOBBY_TICKS or Gifso "Start" → DOOR_TEST
    //  DOOR_TEST : spawn one Monster Toy fish (nusmp:monster_toy, 120 HP) in the entrance hall; when dead → SHUFFLE
    //  SHUFFLE   : VFX ring on everyone, 2 s, then teleport each player to a random Arena (shuffle list),
    //              spawn/teleport the arena's default priest (Kahono → SOLUTION_CAVE etc.), close arena seals.
    //              Players whose EP > 3x strongest priest go to the projection hall as spectators (canon Yami).
    //              despairNight = server.overworld().getMoonPhase()==0 && random < 0.25 (always on the 3rd+ clear)
    //  PLAYING   : every 45-90 s Gifso sends Monster Toy fish to the arena where a player has the most HP left.
    //              Priest reaches 1 HP → kneels, unseal arena, line "You win this round!".
    //              Player would die (LivingDamageEvent.Pre, in an arena) → cancel, set 1 HP, sleep, move to Rest Hall, add to out.
    //              All priests down → WISH. Timer over → LOSS (priest line: "I'm going to the surface!").
    //              despairNight && elapsed in [3,6] min → INVASION
    //  INVASION  : broadcast Gifso: "I'm changing the rules! No time limit — defeat the invaders and I'll grant your wish!"
    //              drop all seals, spawn Vetto at Arena.KELP_CORAL_HALL (he crashes through the ceiling), Zarick + Zuta in tunnels,
    //              Different Dimension Sphere around Gifso + spectators; beaten priests revive at 50% as allies.
    //              Vetto dead → WISH (Magic Stone becomes available)
    //  WISH      : open WishScreen for each player still in the game; pick one; → FESTIVAL
    //  FESTIVAL  : citizens gather at festival square for 24000 ticks; → IDLE
}
```
Death-save hook (NeoForge 1.21.1):
```java
@SubscribeEvent
public static void onDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre e) {
    if (!(e.getEntity() instanceof ServerPlayer p) || !SeabedTemple.in(p)) return;
    TempleBattleRoyale g = SeabedGames.current();
    if (g == null || !g.players.contains(p.getUUID()) || g.out.contains(p.getUUID())) return;
    if (e.getNewDamage() >= p.getHealth()) { e.setNewDamage(p.getHealth() - 1f); g.knockOut(p); }
}
```

### 7.7 Entities (register in `NUEntities`)
```java
public static final DeferredHolder<EntityType<?>, EntityType<GifsoEntity>> GIFSO = ENTITIES.register("gifso",
    () -> EntityType.Builder.of(GifsoEntity::new, MobCategory.MISC).sized(0.6f, 1.6f).clientTrackingRange(10).build("gifso"));
public static final DeferredHolder<EntityType<?>, EntityType<TemplePriestEntity>> TEMPLE_PRIEST = ENTITIES.register("temple_priest",
    () -> EntityType.Builder.of(TemplePriestEntity::new, MobCategory.MISC).sized(0.6f, 1.9f).clientTrackingRange(10).build("temple_priest"));
public static final DeferredHolder<EntityType<?>, EntityType<SeabedCitizenEntity>> SEABED_CITIZEN = ENTITIES.register("seabed_citizen",
    () -> EntityType.Builder.of(SeabedCitizenEntity::new, MobCategory.CREATURE).sized(0.6f, 1.9f).build("seabed_citizen"));
public static final DeferredHolder<EntityType<?>, EntityType<MonsterToyEntity>> MONSTER_TOY = ENTITIES.register("monster_toy",
    () -> EntityType.Builder.of(MonsterToyEntity::new, MobCategory.MONSTER).sized(2.4f, 1.6f).build("monster_toy"));
public static final DeferredHolder<EntityType<?>, EntityType<VettoEntity>> VETTO = ENTITIES.register("vetto",
    () -> EntityType.Builder.of(VettoEntity::new, MobCategory.MONSTER).sized(0.8f, 2.4f).clientTrackingRange(12).build("vetto"));
public static final DeferredHolder<EntityType<?>, EntityType<ManaWhirlpoolEntity>> MANA_WHIRLPOOL = ENTITIES.register("mana_whirlpool",
    () -> EntityType.Builder.of(ManaWhirlpoolEntity::new, MobCategory.MISC).sized(6f, 12f).build("mana_whirlpool"));
// + ZARICK, ZUTA (sized 0.6 x 1.9), FLOATING_BUBBLE (MISC, 2x2, no AI), LEVIATHAN (multipart, later)
```
In `attributes(EntityAttributeCreationEvent e)`:
```java
e.put(GIFSO.get(), PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0.2).build());
e.put(TEMPLE_PRIEST.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 320).add(Attributes.ARMOR, 10)
        .add(Attributes.ATTACK_DAMAGE, 12).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 32).build());   // per-variant values set in finalizeSpawn
e.put(SEABED_CITIZEN.get(), PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.5).build());
e.put(MONSTER_TOY.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120).add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, 0.32).build());
e.put(VETTO.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 900).add(Attributes.ARMOR, 14)
        .add(Attributes.ATTACK_DAMAGE, 16).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.FOLLOW_RANGE, 48)
        .add(Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
e.put(MANA_WHIRLPOOL.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
```

`TemplePriestEntity` outline:
```java
public class TemplePriestEntity extends PathfinderMob {
    public enum Priest {
        GIO("Gio", "hammerhead", 320, 10, 12), KAHONO("Kahono", "dolphin", 180, 4, 4), KIATO("Kiato", "swordfish", 260, 6, 9),
        ANGLER("Anglerfish Priest", "anglerfish", 140, 4, 6), OCTOPUS("Octopus Priest", "octopus", 100, 2, 5),
        JELLYFISH("Jellyfish Priest", "jellyfish", 100, 2, 5);
        public final String name, mask; public final int hp, armor, dmg;
        Priest(String n, String m, int hp, int a, int d) { name = n; mask = m; this.hp = hp; armor = a; dmg = d; }
    }
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(TemplePriestEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> COMBAT = SynchedEntityData.defineId(TemplePriestEntity.class, EntityDataSerializers.BOOLEAN);
    private boolean trance; private int danceHits, mirrored;   // Kiato
    private long nextSpell;

    // registerGoals(): in town → RandomStroll + LookAtPlayer; when COMBAT: per-variant goals
    //   GIO    : KeepDistanceGoal(6,10) + SeaGodHammerGoal(160 ticks) + SeaGodShieldGoal(react to incoming projectile / lightning skill)
    //   KAHONO : KeepDistanceGoal(10,14) + MotherLullabyGoal + DestructionBeatGoal + HealAllyGoal + RhythmCushion (fall/knockback reaction)
    //   KIATO  : MeleeAttackGoal + TranceController (randomised windups after 3 hits; mirror detection)
    //   union  : SeaGodSlashGoal when Kiato & Kahono within 16 and one < 50% HP
    // hurt(): if COMBAT and damage would kill → setHealth(1), kneel animation, TempleBattleRoyale.priestDown(this); return false
    // mana sense: override isInvisibleTo / target selection to ignore MobEffects.INVISIBILITY
}
```
Spell VFX: reuse your `VfxSpawn`/`VfxShape` system — add shapes `SEA_GOD_HAMMER`, `SEA_GOD_SHIELD`, `MUSIC_NOTES_RING`, `SLEEP_LULLABY`, `DOLPHIN_SOUNDWAVE`, `BUTOH_TRANCE_TRAIL`, `SEA_GOD_SLASH`, `MONSTER_TOY_SPAWN`, `TEMPLE_SHUFFLE`, `BEAST_AURA_{BEAR,RHINO,CHEETAH,WHALE}`, `THIRD_EYE`, `CHIMERA_ROAR`, `PORCUPINE_STINGERS`, `HYDRA_CIRCLES`.

`VettoEntity`: copy `ZagredBossEntity`'s skeleton (PHASE data accessor, `ServerBossEvent` purple NOTCHED_10, cooldown map). Key rules:
```java
@Override public boolean hurt(DamageSource src, float amount) {
    // No shared "is this Anti-Magic damage" helper exists yet: treat it as Anti-Magic when the attacker has the Anti-Magic book.
    boolean anti = src.getEntity() instanceof Player pl && com.newuniverse.nusmp.antimagic.AntiMagic.book(pl).isPresent()
                && !com.newuniverse.nusmp.antimagic.AntiMagic.isMagic(src);
    if (anti) antiWoundUntil = level().getGameTime() + 200;                        // blocks Hydra's Regrowth for 10 s
    if (!anti) amount *= (phase() >= 2 ? 0.25f : 0.40f);                            // mana armour
    if (rhinoUntil > level().getGameTime()) amount *= 0.25f;
    if (phase() == 1 && (getHealth() - amount < getMaxHealth() * 0.4f || amount >= 120f)) openThirdEye();
    return super.hurt(src, amount);
}
```

### 7.8 Event wiring checklist
- `NUWorldgen.FEATURES` += `SEABED_OCEAN_FILL`.
- `NUEntities` += entities + attributes; renderers in client setup (use a humanoid model + per-variant texture; Gifso with a hair bone).
- `NeoForge.EVENT_BUS`: `ServerTickEvent.Post` → `SeabedCityBuilder.tick(sea)` + `SeabedGames.tick(sea)`; `LivingDamageEvent.Pre` → death save; `PlayerEvent.PlayerLoggedInEvent` → if a game was running and player is in an arena, move to Rest Hall.
- Client: `RegisterDimensionSpecialEffectsEvent` + `ViewportEvent.RenderFog`.
- Commands: `/nusmp seabed go|leave|rebuild|game start|game stop|despair`.
- Lang keys for every entity/item/block + all dialogue lines (§8).
- Advancements: *Through the Currents* (enter), *Mana Whirlpool* (break it), *Game On!* (start a game), *Wish Granted*, *Despair Eater* (beat Vetto — Asta's canon title), *Sea God's Chosen* (Leviathan Trial).

---

## 8. Dialogue (short canon-flavoured lines; paraphrased, not quoted)

- **Citizens (swarm):** "Visitors from the surface!" / "Welcome, welcome!" / angry one: "…You want the High Priest!"
- **Gifso:** "Ho ho! Guests! It's been ages." / "You're looking for… a stone, aren't you? My eyes are a little special." / "If you want it, you'll have to play with me!" / "You're far too strong — it wouldn't be any fun. Watch with me." / "Rule change! No time limit — beat the invaders and I'll grant any wish within my power!" / after win: "Next time you come, we'll throw you a feast."
- **Gio:** "Forgive the High Priest's little game. I'll end this quickly." / "Sea God's Hammer!"
- **Kahono:** "Let's be friends! …That'll be 100 yul for the healing." / "We're friends — and friends can still fight with everything they've got." / "Mother Lullaby~"
- **Kiato:** "My dream is to be a dancer the whole kingdom wants to see!" / "You're copying my dance… with your muscles?!" / "Kahono — our promise!"
- **Vetto:** "Despair is all that's left for you." / "Show me your despair." / third eye: "Thank you… for calling me out this far." / "DESPAIR!"
- **Festival:** "A day has come when we're the ones thanking someone!"

---

## 9. Assets to make (textures/models/sounds)

| Asset | Notes (see `refs/`) |
|---|---|
| `sea_barrier` | animated 16×16×8 frames, pale-blue ripple with white highlights |
| `glowing_scale_brick`, `scale_tile` | fish-scale pattern, teal + gold trim (refs: city stills, Episode 42) |
| Citizen skins ×8 | scale-pattern clothes |
| Priest skins + masks | dolphin (pink/white), swordfish (long bill), hammerhead (T-head), anglerfish (lure lamp); white hooded robe with red edges, pink scale sleeves (Kahono's description) |
| Gifso | very long levitating white hair, long outward eyebrows & moustache, waist-length beard, big black-trimmed collar coat |
| Gio | hammerhead mask, black hair long rear ponytail, goatee |
| Monster Toy fish | big toothy toy-like fish, slightly cartoonish |
| Vetto | tall, bandages/beast aura; third eye on forehead in phase 2 |
| Leviathan | blue serpent, fins, two horns, ten aqua eyes |
| Sounds | underwater ambience (vanilla), lullaby hum (Kahono), drum beat (Destruction Beat), whoosh (Temple Shuffle), roars |

---

## 10. Build order (what to do first)

1. Data JSONs (§7.1) + `SeabedOceanFillFeature` → `/execute in nusmp:seabed_temple run tp @s 0 60 0`: you should see a sand floor, an air dome and sea outside.
2. `sea_barrier` + scale blocks + `SeabedCityBuilder` (dome + tiers) → walk the city.
3. Temple + maze (procedural or `.nbt` pieces).
4. Entry: `SeabedTemple.descend` + Tidecall Conch + full-moon rule + whirlpool + Return Current.
5. Citizens + Gifso (dialogue, game menu).
6. Priests + `TempleBattleRoyale` (no invasion yet) + wish screen.
7. Vetto / Zarick / Zuta + Despair Night.
8. Song Magic type + priest-spell skills + masks.
9. Leviathan trial (endgame).

---

## 11. The Descent: the portal works like canon (dive deep into the ocean)

This replaces the "Tidecall Conch teleports you" shortcut in §2/§7.4 as the **main** way in. In canon you can't just open a door: you go **out to sea, on the full moon, down through the currents, past a mana whirlpool, and cut through a water barrier** on the sea floor. The portal is that whole journey.

### 11.1 The Abyssal Whirlpool (overworld structure)
- **Where:** generates in **deep ocean** biomes (`#minecraft:is_deep_ocean`), structure spacing 48 chunks / separation 16, so roughly one per 750 blocks. A **Raque Shore Shrine** (small beach shrine with a Seabed-scale mosaic and a lectern map) generates on the nearest beach within 300 blocks and points to it (a map item `seabed_chart` in the lectern = an explorer map to the whirlpool).
- **What it is:** on the sea floor (Y ≈ 30), a **ring of 8 broken prismarine pillars** (r 10) with glowing scale tiles, and in the middle a **Vortex Core** block (`nusmp:seabed_vortex_core`, block entity). From the core a **whirlpool column** rises to the surface:
  - **Day / not full moon:** a faint swirl of bubbles at the surface (visible clue). Inside the column the current **pushes you up and out** (upward velocity 0.4/tick, sideways spin). You physically **can't get down**. Message: *"The currents are too strong."*
  - **Full-moon night (canon):** the column glows blue-white and becomes a **downward spiral current**: swimming into it pulls you down in a corkscrew (down 0.25/tick, spin around the axis). At the surface a ring of **glowing foam** appears (r 6), visible from far away at night.
- **The Descent sequence** (inside the column, full moon):
  1. **Rough Currents** (surface → Y 60): random sideways shoves (canon "rough current"). Breath drains ×2 unless you have Water Breathing, a Sea Dragon's Cradle bubble, or Conduit Power.
  2. **The beautiful view** (Y 60 → 40): the column calms, bioluminescent particles, fish schools swirl around you. You get **Night Vision 30 s** (the scenic moment).
  3. **Mana Whirlpool** (Y 40 → floor): a hostile **Mana Whirlpool** entity spawns at the core (same entity as §3.3, 400 HP). It **holds you in place spinning** (no descent) and does 2 dmg/s until it's broken. Break it with damage, or **one Anti-Magic hit** (canon: Yami threw Asta at it and he cut it).
  4. **The barrier** (floor): the Vortex Core shows a water-barrier dome (r 4). Touching it with the whirlpool broken → **transfer** to `nusmp:seabed_temple` at **ARRIVAL** (§3.3), already past the outer whirlpool: you land **just inside the Barrier Gate** in air (canon: "Asta is surprised he can breathe"). The in-dimension whirlpool in §3.3 is skipped for players who came through the Descent.
- **Party travel:** anyone within 6 blocks of the person who touches the barrier goes too (canon: the whole squad in one bubble).
- **Water-magic shortcut (canon Noelle):** a Water Magic user casting **Sea Dragon's Cradle** at the surface of a full-moon whirlpool makes a bubble for up to 8 people that rides the column down automatically. Air inside, no breath drain, current shoves cancelled; the Mana Whirlpool still has to be broken.
- **Off full moon:** an **Anti-Magic** user can force the column for 30 s by striking the Vortex Core from above with a Demon-Slayer-type sword hit on the surface swirl (canon: Anti-Magic breaks the barrier). It costs them heavy stamina (Hunger III 30 s).
- **Coming back:** the **Return Current** block at the Barrier Gate (§3.3) sends you up the column and out at the surface above the whirlpool you came down (stored in your Return tag), with Water Breathing 30 s.

### 11.2 Blocks / entities / items for the Descent
| ID | Type | Notes |
|---|---|---|
| `nusmp:seabed_vortex_core` | block + block entity | Ticks the column: every 2 ticks, for entities in a cylinder r 4 from the core up to sea level, applies the current (up or down by moon state) + spin; spawns particles; owns the Mana Whirlpool spawn; handles the barrier touch → transfer. Unbreakable. |
| `nusmp:abyssal_whirlpool` | structure (single-piece jigsaw, `.nbt` ruins ring 25×12×25) | `structure_set` spacing 48 / separation 16, biomes `#minecraft:is_deep_ocean`, step `surface_structures`, terrain adaptation `beard_box` off |
| `nusmp:raque_shore_shrine` | structure | beach, small; lectern with `seabed_chart` |
| `nusmp:seabed_chart` | map item | explorer map with a whirlpool decoration (`MapDecorationTypes` custom or reuse `OCEAN_MONUMENT`) |

### 11.3 Code: the Vortex Core block entity tick
```java
public class SeabedVortexCoreBlockEntity extends BlockEntity {
    private static final double R = 4.0;
    private UUID whirlpool;                       // the Mana Whirlpool guardian for this core (per opening)
    private long brokenUntil;                     // after it's destroyed, the barrier is open for 2 min

    public static void serverTick(Level level, BlockPos pos, BlockState state, SeabedVortexCoreBlockEntity be) {
        if (level.getGameTime() % 2 != 0) return;
        ServerLevel sl = (ServerLevel) level;
        boolean open = sl.isNight() && sl.getMoonPhase() == 0 || be.forcedUntil > sl.getGameTime();
        int top = sl.getSeaLevel();
        AABB column = new AABB(pos.getX() - R, pos.getY(), pos.getZ() - R, pos.getX() + R + 1, top + 2, pos.getZ() + R + 1);
        Vec3 axis = Vec3.atBottomCenterOf(pos);
        for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, column, LivingEntity::isInWater)) {
            Vec3 d = e.position().subtract(axis);
            Vec3 tangent = new Vec3(-d.z, 0, d.x).normalize().scale(0.18);                  // the spin
            double vy = open ? -0.25 : 0.4;                                                 // canon: currents only weaken on the full moon
            if (open && be.whirlpoolAlive(sl) && e.getY() < pos.getY() + 12) vy = 0;        // held by the Mana Whirlpool
            if (open && e.getY() > top - 24 && e.getRandom().nextFloat() < 0.08f)           // rough currents near the top
                tangent = tangent.add(e.getRandom().nextGaussian() * 0.5, 0, e.getRandom().nextGaussian() * 0.5);
            e.setDeltaMovement(tangent.x, vy, tangent.z); e.hurtMarked = true;
            if (!open && e instanceof ServerPlayer p && e.tickCount % 40 == 0)
                p.displayClientMessage(Component.literal("The currents are too strong. Wait for the full moon."), true);
            if (open && e.getY() < pos.getY() + 40 && e.getY() > pos.getY() + 20 && e instanceof ServerPlayer p)
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false));     // the beautiful view
            if (open && e.getY() < pos.getY() + 14 && be.whirlpool == null) be.spawnWhirlpool(sl, pos);
            if (open && !be.whirlpoolAlive(sl) && e.getY() < pos.getY() + 3 && e instanceof ServerPlayer p
                    && Math.abs(d.x) < 2 && Math.abs(d.z) < 2) {
                SeabedTemple.descendThroughVortex(p, pos);                                  // saves Return = surface above this core; party within 6 goes too
            }
        }
        be.particles(sl, pos, top, open);
    }
    // whirlpoolAlive: whirlpool UUID → sl.getEntity(uuid) alive; spawnWhirlpool: MANA_WHIRLPOOL at pos.above(8), store uuid;
    // when it dies: brokenUntil = now + 2400, whirlpool = null (respawns next opening)
}
```
`SeabedTemple.descendThroughVortex(p, corePos)` = `saveReturn` with the surface position above the core + `changeDimension` to `TOWN_GATE` (§7.4) for `p` and every player within 6 blocks, plus the World Event hook below.

---

## 12. World Event: "Full Moon over the Seabed Temple" (opt-in)

When the Seabed Temple opens, the whole server is invited, and **each player chooses** whether to take part.

### 12.1 Trigger
The event starts when **either**:
- the **first player of the night enters** `nusmp:seabed_temple` (through the Descent or any other way) during a **full moon**, or
- an operator runs `/nusmp seabed event start`.

Only one event at a time; cooldown = until the next full moon (8 in-game days).

### 12.2 The invitation (opt-in)
- **Server-wide broadcast** (all dimensions), with clickable chat buttons:
  > 🌊 **The currents around the Seabed Temple have weakened!** *(player)* has reached the temple. High Priest Gifso invites everyone to the **Temple Battle Royale**!  
  > **[JOIN]** **[DECLINE]** **[WHERE?]** *(5 min to answer)*
- Buttons run `/nusmp seabed event join|decline|where` (a `ClickEvent.RUN_COMMAND`). Also a **toast + bossbar** "Seabed Temple Event: 04:59 to join" shown only to players who haven't answered. **Decline** hides it for this event; nobody is forced in.
- **JOIN** gives you the **Moon Current** status for the event:
  - If you're **already in the dimension**: you're added to the roster.
  - If not: you choose (second click) **[DIVE]** or **[CRADLE]**:
    - **DIVE** (the real journey): you get a **Current Compass** (points to the nearest Abyssal Whirlpool) + Water Breathing 3 min + Dolphin's Grace. You must physically do the Descent (§11). The **Mana Whirlpool is already broken** for event joiners (the first player broke it), so it's just the swim + currents. **Bonus reward** for arriving by DIVE (+1 roll on the reward table: you earned it).
    - **CRADLE** (convenience; needs to be in the Overworld or any ocean-having dimension): a **Sea Dragon's Cradle** bubble forms around you, you rise, a 6-second cinematic (camera locked in the bubble: sinking through blue water, the bright barrier below), then you arrive at the Barrier Gate. No bonus roll.
- **WHERE?** prints the coordinates of the nearest whirlpool and draws a particle trail for 20 s.
- Joining closes **5 min** after the broadcast (late arrivals can still enter the dimension but are spectators in Gifso's projection hall until the next round).

### 12.3 Event flow (scales to the number of joiners, N)
| Phase | Time | What happens |
|---|---|---|
| **0 Gathering** | 5 min join window | Joiners arrive; citizens swarm/greet them at the West Road (§3.3); a **countdown bossbar** for everyone in the dimension; Gifso waits at the temple entrance |
| **1 The Door Test** | when the window closes | Gifso: *"Let's see if you're fit to play!"* → **N/2 + 1 Monster Toy fish** attack in the entrance hall (canon prologue). Everyone fights together |
| **2 Temple Shuffle** | — | Teams: **joiners vs priests**. Priest count = `min(N, 7)` (Gio, Kahono, Kiato, Angler, Octopus, Jellyfish + 1 more lesser); extra joiners share arenas 2v1. Players with EP > 3× Gio go to the **projection hall** as spectators (canon Yami) and are released in Phase 4 |
| **3 Battle Royale** | 8 min | §5 rules: arenas sealed, knock-outs not deaths, **live scoreboard** (sidebar: *Black Bulls 3 : 1 Priests*-style, using "Visitors" vs "Temple"), Gifso's interference every 60 s, Game Voice announcements to all participants |
| **4 Despair Night** | at minute 3-5 (100% if N ≥ 4, else 50%) | Vetto + Zarick + Zuta crash in; **Different Dimension Sphere** traps Gifso and the spectators; Gifso: *"Rule change! No time limit!"*; knocked-out players **revive at 50%** (they're needed); priests fight alongside. Vetto HP scales: `900 × (1 + 0.35 × (N − 1))`. Spectators break out when Vetto drops below 50% (canon: Yami escapes late) |
| **5 Wish & Festival** | after Vetto dies | Every participant still in the event picks a **wish** (§5) + gets the participation rewards below; **citizens' festival** in the plaza for 1 in-game day (music, food stalls, fireworks of bubbles) |
| **Fail** | all joiners knocked out, or Vetto alive after 20 min | Vetto takes the Magic Stone (*"Despair."*), the event ends; partial rewards for damage dealt |

Leaving mid-event (logout / Return Current) = you forfeit the wish but keep damage-based loot.

### 12.4 Event rewards (on top of boss drops in §13)
- **Participation:** 1× `seabed_token` per 2 min alive in the event (currency for the citizen market / priest masks).
- **Top scorer** (most knock-outs): title *"Despair Eater"* (canon epithet for Asta) + a Monster Toy pet (cosmetic fish that follows you).
- **DIVE arrivals:** +1 roll on the Vetto loot table.

### 12.5 Code sketch (`seabed/SeabedEvent.java`)
```java
public final class SeabedEvent {
    public enum Phase { IDLE, GATHERING, DOOR_TEST, SHUFFLE, ROYALE, DESPAIR, WISH, FESTIVAL }
    static Phase phase = Phase.IDLE;
    static long phaseEnds, lastFullMoonDay = -1;
    static final Set<UUID> joined = new HashSet<>(), declined = new HashSet<>(), dove = new HashSet<>();
    static final ServerBossEvent joinBar = new ServerBossEvent(Component.literal("Seabed Temple Event"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);

    /** Called from PlayerChangedDimensionEvent when someone arrives in the Seabed Temple. */
    public static void onArrive(ServerPlayer p, boolean viaDive) {
        MinecraftServer s = p.getServer();
        long day = s.overworld().getDayTime() / 24000L;
        if (phase == Phase.IDLE && s.overworld().getMoonPhase() == 0 && day != lastFullMoonDay) start(s, p);
        if (joined.contains(p.getUUID()) && viaDive) dove.add(p.getUUID());
    }

    static void start(MinecraftServer s, ServerPlayer first) {
        phase = Phase.GATHERING; phaseEnds = s.overworld().getGameTime() + 20 * 60 * 5;
        lastFullMoonDay = s.overworld().getDayTime() / 24000L;
        joined.clear(); declined.clear(); dove.clear(); joined.add(first.getUUID());
        Component msg = Component.literal("🌊 The currents around the Seabed Temple have weakened! ").withStyle(ChatFormatting.AQUA)
            .append(first.getDisplayName()).append(" reached the temple. Gifso invites everyone to the Temple Battle Royale! ")
            .append(button("[JOIN]", "/nusmp seabed event join", ChatFormatting.GREEN))
            .append(" ").append(button("[DECLINE]", "/nusmp seabed event decline", ChatFormatting.RED))
            .append(" ").append(button("[WHERE?]", "/nusmp seabed event where", ChatFormatting.YELLOW));
        for (ServerPlayer p : s.getPlayerList().getPlayers()) { p.sendSystemMessage(msg); if (p != first) joinBar.addPlayer(p); }
    }

    static Component button(String label, String cmd, ChatFormatting c) {
        return Component.literal(label).withStyle(st -> st.withColor(c).withBold(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd))
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(cmd))));
    }

    /** /nusmp seabed event join → in the dimension: roster; elsewhere: offer DIVE / CRADLE. */
    public static void join(ServerPlayer p) {
        if (phase != Phase.GATHERING) { p.sendSystemMessage(Component.literal("The joining window is closed.")); return; }
        joined.add(p.getUUID()); joinBar.removePlayer(p);
        if (SeabedTemple.in(p)) return;
        p.sendSystemMessage(Component.literal("How will you go down? ")
            .append(button("[DIVE]", "/nusmp seabed event dive", ChatFormatting.AQUA)).append(" (bonus reward) ")
            .append(button("[CRADLE]", "/nusmp seabed event cradle", ChatFormatting.BLUE)));
    }
    // dive(p): give current_compass pointed at nearest abyssal_whirlpool (StructureManager / ChunkGenerator.findNearestMapStructure),
    //          Water Breathing 3600 ticks, Dolphin's Grace; mark the whirlpool "broken" for this event so joiners only swim.
    // cradle(p): VfxShape.SEA_DRAGON_CRADLE around p, 120-tick cinematic (Levitation + fixed camera), then SeabedTemple.descendThroughVortex-equivalent.
    // tick(server): bossbar progress = remaining/window; at phaseEnds advance phases per §12.3; scale Vetto HP by joined.size().
}
```
Register `/nusmp seabed event join|decline|where|dive|cradle|start|stop` under your existing `command` package, permission level 0 for the player buttons, 2 for start/stop.

---

## 13. Boss & elite drops (grimoires, weapons, relics) — based on each enemy

**Every fighter who dealt ≥ 5% of the boss's HP gets their own roll** (Zagred-style, see `item/BossRelics.java` `K_LOOT` pity mask). Each "pick one of" list also has a **pity mask**: you never get a duplicate until you've seen them all.
**Grimoires** use your existing `GrimoireItem.createCanon(CanonBook)`. Add the new `CanonBook` entries below. A dropped boss grimoire is tagged `BossDrop:1` and binds as described in §13.4.

### 13.1 Vetto — "Despair" (Eye of the Midnight Sun, Beast Magic)
| Drop | Chance | What it does |
|---|---|---|
| **Vetto's Grimoire** (three-leaf, black/purple, Beast Magic) | 12% per fighter, **guaranteed** first kill on the server | Beast Magic book (`BOOK_BEAST`) with Vetto's look; see §13.4 |
| **Bear Claw Gauntlets** (weapon, new `MagicWeaponItem.Kind.BEAR_CLAW`, NETHERITE, +5, speed −2.4) | pick-1 | Ability **Bear Claw**: purple bear-paw aura swipe, 3-block arc, damages the target's held weapon/shield 50 durability (canon: it shredded Asta's sword hold). Passive: +15% damage vs anything blocking |
| **Hydra Fang** (weapon, dagger, `Kind.HYDRA_FANG`, DIAMOND, +2, −1.6) | pick-1 | Ability **Hydra Bite**: lunge 6 blocks, poison II 4 s; every hit heals you 1 HP (Hydra's regrowth) |
| **Vetto's Third Eye** (relic, already in §4.4) | pick-1 | once per day regrow 0 → 30% HP with a Demon Beast aura; −2 max HP per use for 1 h |
| **Despair Cloak** (`RobeItem` variant, chest) | 25% | +4 armor; when you drop below 30% HP, nearby foes get Weakness I 5 s ("Despair") |
| **Magic Stone fragment** | 2 guaranteed | the Seabed's stone (canon MacGuffin); crafting / Leviathan summon |
| **Beast Magic grimoire page** | 50% | +1 mastery page for Beast books |

### 13.2 Priests and other Seabed enemies
| Enemy | Drops |
|---|---|
| **Gio** (hammerhead, Creation) | **Sea God's Hammer** (`Kind.SEA_GOD_HAMMER`, NETHERITE, +7, −3.4): ability **Hammer Fall**, aimed vertical slam, 3×8 line, 18 dmg; **Gio's Grimoire** (Creation, 6%) · `hammerhead_mask` 30% |
| **Kiato** (swordfish, Butoh) | **Twin Swordfish Blades** (`Kind.SWORDFISH_TWINS`, DIAMOND, +3, −1.6, offhand copy auto-equipped): ability **Trance Dance**, 4 s of randomised fast hits + 30% dodge; **Kiato's Grimoire** (Butoh, 6%) · `swordfish_mask` 30% |
| **Kahono** (dolphin, Song) | **Lullaby Shell** (relic): use, 8-block Sleep cone on foes (Slowness IV + Blindness 4 s), 60 s cd; **Songbird Choker** (carried): your heals +20%; **Kahono's Grimoire** (6%; Song isn't a `MagicType` yet → add `SONG` or map to `WATER` "Sea Song") · `dolphin_mask` 30% |
| **Kiato + Kahono (both beaten in one game)** | bonus: **Sea God Slash** scroll, a one-use item that teaches the union slash as a Butoh/Song page |
| **Angler** | **Lure Lantern** (offhand light source; right-click: Blindness 3 s on mobs in 6, 30 s cd) · `anglerfish_mask` 30% |
| **Zarick** (Chain) | **Scorpio Chain** (`Kind.SCORPIO_CHAIN`, whip, reach 6): ability **Sting Pull**, pull a target 8 blocks + Poison I; **Zarick's Grimoire** (Chain, 8%) |
| **Zuta** (Vine/trap) | **Trap Seeds** ×4 (throwable: place a Bind-Vine trap circle that roots 4 s); **Zuta's Grimoire** (Plant, 8%) |
| **Monster Toy** fish | `seabed_token` ×1-2, fish scales (crafting) |
| **Mana Whirlpool** (Descent guardian) | **Whirlpool Core** (crafting) ×1 guaranteed; 10% **Current Charm** (carried: no current shoves, swim speed +30%) |
| **Gifso** (never fights) | **Gifso's Grimoire** (Game Magic, three-leaf, blue/gold) as a **Wish** option after your **3rd Grand Game win**; **Toy Prosthesis kit**; **Monster Toy whistle** (summon a rideable toy fish, 10 min cd) as the "top scorer" reward |
| **Leviathan, Sea God** [MOD] | **Leviathan Horn Trident** (`Kind.LEVIATHAN_TRIDENT`, NETHERITE +8: thrown, returns, summons a 3-block water column on hit), **Ten-Eyed Scale** chestplate (Water Breathing + Dolphin's Grace while worn), **Sea God's Grimoire** page (Water: *Sea God's Wrath*), 6 Leviathan Scales |

### 13.3 New `CanonBook` entries
```java
// Spade-side / Eye of the Midnight Sun & Seabed (append, like the 0.34 entries)
VETTO("Vetto", "THREE_LEAF", "BEAST", 0x2A1A3A, 0x8A40C0, 0x0A0510, BookMotif.TATTERED),        // Third Eye, Beast Magic
ZARICK("Zarick", "THREE_LEAF", "CHAIN", 0x3A3A44, 0xB0B0C0, 0, null),
ZUTA("Zuta", "THREE_LEAF", "PLANT", 0x2A4A2A, 0x8AAA50, 0, null),
GIFSO("Gifso", "THREE_LEAF", "GAME", 0x2A2A6A, 0xE8C04A, 0, null),                             // matches BookPalette GAME colours
GIO("Gio", "THREE_LEAF", "CREATION", 0x2A4A6A, 0x9AC8E8, 0, null),
KIATO("Kiato", "THREE_LEAF", "BUTOH", 0x3A6AA0, 0xE8E8F0, 0, null),
KAHONO("Kahono", "THREE_LEAF", "WATER", 0x5AA0D8, 0xF0E8F8, 0, null),                          // Song → WATER until a SONG type exists
```

### 13.4 Binding rules for dropped grimoires (so it isn't "free second magic")
- `createUnbound` normally needs creative/op to bind. Boss drops carry `BossDrop:1`, which lets a **survival player** bind it when:
  - they have **no grimoire yet** → it becomes their grimoire (their magic is that boss's magic). Or:
  - they already have one → it binds as a **Trophy Grimoire**: it can't be cast from, but **using it** teaches **one page** of that magic as a **guest page** in your own book (1 guest page max per book; a new one replaces the old). Or it can be **offered at Gifso's / the Witch Queen's** for a full re-roll (see the Witches' Forest pack).
- Implementation: in `GrimoireItem`'s bind path, allow when `data(stack).getBoolean("BossDrop")`; trophy mode = put `Trophy:1` and on `use` call `GuestPages.add(player, magic, pageIndex)` (NEW; one `CompoundTag` on the owned grimoire: `GuestMagic`, `GuestPage`).

### 13.5 Drop code (shared helper, NEW `item/BossLoot.java`)
```java
public final class BossLoot {
    /** Per-fighter rolls. damageLog = UUID → damage dealt (keep it in the boss entity, like ZagredBossEntity). */
    public static void drop(LivingEntity boss, Map<UUID, Float> damageLog, Table table) {
        ServerLevel level = (ServerLevel) boss.level();
        float need = boss.getMaxHealth() * 0.05f;
        for (var en : damageLog.entrySet()) {
            if (en.getValue() < need || !(level.getPlayerByUUID(en.getKey()) instanceof ServerPlayer p)) continue;
            List<ItemStack> out = new ArrayList<>(table.guaranteed(p));
            if (p.getRandom().nextFloat() < table.grimoireChance() || firstServerKill(level, table.id())) {
                ItemStack g = GrimoireItem.createCanon(table.book());
                GrimoireItem.data(g).putBoolean("BossDrop", true);   // survival binding allowed (§13.4)
                out.add(g);
            }
            out.add(pity(p, table.id(), table.pickOne()));            // never a duplicate until all seen
            for (var c : table.chance()) if (p.getRandom().nextFloat() < c.chance()) out.add(c.stack().copy());
            for (ItemStack s : out) if (!p.getInventory().add(s)) p.drop(s, false);    // straight into the inventory: no loot stealing
            p.sendSystemMessage(Component.literal("Loot from " + boss.getName().getString() + ": " + out.size() + " items").withStyle(ChatFormatting.GOLD));
        }
    }

    static ItemStack pity(ServerPlayer p, String id, List<ItemStack> pool) {
        String key = "nusmp_pity_" + id;
        int mask = p.getPersistentData().getInt(key), all = (1 << pool.size()) - 1;
        if (mask == all) mask = 0;
        List<Integer> open = new ArrayList<>();
        for (int k = 0; k < pool.size(); k++) if ((mask & (1 << k)) == 0) open.add(k);
        int pick = open.get(p.getRandom().nextInt(open.size()));
        p.getPersistentData().putInt(key, mask | (1 << pick));   // persistent data survives death if copied in PlayerEvent.Clone, as Zagred's does
        return pool.get(pick).copy();
    }

    public record Chance(ItemStack stack, float chance) {}
    public interface Table {
        String id(); CanonBook book(); float grimoireChance();
        List<ItemStack> guaranteed(ServerPlayer p); List<ItemStack> pickOne(); List<Chance> chance();
    }
    static boolean firstServerKill(ServerLevel level, String id) { /* SavedData flag "nusmp_first_kill_<id>"; set and return true once */ return false; }
}
```
Call `BossLoot.drop(this, damageLog, SeabedLoot.VETTO)` from `VettoEntity.die(...)` (server side). Turn `dropCustomDeathLoot` off for bosses so nothing drops on the floor twice.
New weapons: add `BEAR_CLAW, HYDRA_FANG, SEA_GOD_HAMMER, SWORDFISH_TWINS, SCORPIO_CHAIN, LEVIATHAN_TRIDENT` to `MagicWeaponItem.Kind` (same constructor: tier, damage, speed, ability name, description, cooldown, anti-magic flag) and register in `NUItems` like the other kinds; each ability goes in the `use` switch.


---

<!-- ===== witches_forest/WITCHES_FOREST_MASTER.md ===== -->

# Witches' Forest — Master Design & Build File (Black Clover Tensura Addon, mod id `nusmp`)

Hand this whole folder to the Claude session that edits the mod. Files:

| File | What it is |
|---|---|
| `WITCHES_FOREST_MASTER.md` | **This file.** Canon summary, the dimension layout, every NPC (witches, the Queen, golems, invaders), the quests/events, items, and the code (JSON + Java). |
| `WITCHES_FOREST_WIKI_REFERENCE.md` | Raw source: ~85 Black Clover wiki pages (Witches' Forest, Arc 6, Invasion of the Witches' Forest, Witch Queen Ursula Bloodlord, Dorothy, Vanessa, Dominante, Mariella, Fanzell, Mars, Ladros, Fana, Salamander, named witches, every spell used, chapters 82-102, episodes 56-66), cleaned to plain text. |
| `refs/` + `refs/index.json` | Reference images (forest, palace, throne room, Witch Queen, golems, witches, Salamander, fights). **Reference only — do not ship them in the mod.** |
| `witches_forest_layout.png` | Top-down + side layout map of the dimension, drawn from §3. |

Source: Black Clover Fandom wiki (CC BY-SA 3.0), fetched 2026-12-09 through the MediaWiki API. **[MOD]** = gameplay addition, not canon. The Seabed Temple pack (`../seabed_temple/`) uses the same code patterns; build that one first if you haven't — several classes here copy its shape.

---

## 1. Canon summary

**Name:** Witches' Forest (魔女の森 *Majo no Mori*), "Forest of Witches" (VIZ/Funimation). A **forest Grand Magic Zone** and a **small independent country of witches**, in **neutral ground west of the border between the Clover and Diamond Kingdoms**.

**Look & structure**
- **Giant trees.** Witches' **homes and shops are up in the canopies**.
- **Flying brooms** are the normal way to travel; there are also **simple suspension bridges** and **large branches shaped into walkways** between buildings and trees.
- At the very centre: the **Witch Queen's palace, built into the side of a massive tree trunk**.
- **Throne room:** throne on a **raised level** so she looks down on visitors; a **leafless tree behind the throne where her (black) birds roost**; **two stag skulls set in wreaths, with flames burning between the antlers**, on the wall under the throne.
- A **great stone wall** circles the central forest. Main entry = **large fortified wooden gate**. Dominante knows a **secret passage**.
- The Queen **canvases the entire forest with her mana**: she senses everything inside.
- **Security Golems**: cute floating creatures that **sense intruders, call others, and swarm**. There are also **giant Security Golems** that rise out of the forest. Dominante later **modified them into exploding proximity mines**. In a side story they kept attacking the large magical beasts near the forest.

**People & law**
- Population = **women only**, with special magic like **curses** and **familiars**.
- Witches **may not live outside the forest**. Those who leave are **fugitives** (Vanessa, Dominante).
- **Men and other non-witches are forbidden** from entering.
- Vanessa was "the most important person to the Queen" (the Queen wanted Vanessa's fate-changing power and kept her caged as a child).

**The Witch Queen — Ursula Bloodlord** ("mother of all witches", 100+ years, 170 cm)
- Tall, slim, **pink hair under a white conical wide-brim hat** (layered, black feather band), **teal eyes, three dark-blue teardrops under each eye, blue lips, long sharp blue nails**. **Light-green layered dress, each skirt layer with a big red eyespot**, high neck, long sleeves, large hoop skirt.
- **Blood Magic** (generate/manipulate blood; congeal into weapons/creatures/restraints; control people & animals through their blood once she has used her magic on them; **Water Magic weakens blood's ability to harden**).
  - **Puppet Bloodflow** — control someone she has used magic on; they feel intense pain, eyes go white; can be **bottled** and used remotely or handed to someone else.
  - **Curse-Breaking Blood Cocoon** (Blood + Healing) — veins of blood from her finger wrap the target in a dark orb and heal the wound; **dispels ancient curses, mends shattered bones, reinforces limbs**; the transfusion also **lets her control the healed body**; can be bottled.
  - **Scaffold of Fresh Blood** (Blood Creation) — floods the ground with blood, bubbles rise, **crucifixes** come up and bind everyone in range (wrists + stomach).
  - **Lifeblood Scythe** (Blood Creation) — a giant blood scythe swung by hand.
  - **Door of Fate** (compound, with Finral + Dorothy + Vanessa, later) — giant rune-array portal that reaches far beyond normal range.
  - **Bird control** — a flock of **black birds**: blocks attacks, grabs and carries people (pulled Vanessa in through the gate), she can **appear out of a flock**.
  - **Immense mana** comparable to elves: covers the whole forest; overwhelmed Ladros' absorption; releasing it blew a hole in her throne-room wall; froze Noelle with fear.
- Personality in this arc: cold, controlling, "disciplines" Vanessa, makes deals (heals Asta's arms in exchange for Vanessa's servitude + the Anti-Magic swords), then concedes when the **Red Thread of Fate** beats her. Afterwards gives the **Magic Stone**, explains elves/magic stones, tells Vanessa the forest is still her home.
- **Later canon:** after spending most of her power on **Judgment Day** she steps down; **Dorothy Unsworth** (Dream Magic, Glamour World, ex-captain of Coral Peacock) becomes the new **Witch Queen**.

**Named witches**
| Witch | Look | Magic |
|---|---|---|
| **Vanessa Enoteca** | tall, wavy pink hair, purple eyes | **Thread Magic**: **Red Thread of Fate** (red-thread **cat**; touching a target changes the outcome of the next event in the user's favour; only for people she cares about; only reacts to **direct** attacks; unravels to dodge), **Arachne's Web** (near-invisible web trap, binds), **Dancing Doll** (puppet threads, anime) |
| **Dominante "Domina" Code** | orange hair in a knot under a blue hat, dark-violet dress, brown belt, cloak | **Magic Bullet** from her wand; **magic broom**; ex-Diamond **magic-tool craftsman**: **You-Be-Gone Cloak** (hides appearance + mana), modified Security Golems |
| **Elvira Aguirre** | short purple hair, light-blue ruffled dress, big light-blue hat with pink flowers + white bow | unnamed **illusion** magic |
| **Samantha Kravitz** | long blonde hair, green eyes, long green sleeveless coat, big brown hat | **Sound Magic** (copies animal cries and voices) |
| **Akimo** | anime-only witch | — |
| **Dorothy Unsworth** (later queen) | petite, lilac hair, wide pointed hat with a flower garland, flower brooch | **Dream Magic**, Glamour World (already in your mod as `DreamWorld`) |

**Allies who come with Asta:** Fanzell Kruger (Wind + sword: Slicing Wind Emperor series; ex-Diamond commander; Dominante's husband), Mariella (Ice; ex-Diamond assassin).

### The Invasion of the Witches' Forest (chapters 83-101, episodes 57-65)
1. Asta's arms are broken and **cursed by Vetto's Demon Beast Magic** at the end of the Seabed Temple fight (direct link to the Seabed pack: Vetto's "imparts curses through contact") — no doctor can fix them. Vanessa goes home to learn how to dispel ancient curses. Noelle & Finral ask Dominante, who says the Witch Queen could.
2. **Sneak-in:** outside the forest Domina hands out **two You-Be-Gone Cloaks** and her **secret passage**; they fly on **brooms**. Security Golems drift past. **A branch rips the men's cloak off** (and Fanzell's shirt) → golems swarm → mad flight into the palace.
3. **Throne room:** the Queen stands over an unconscious Vanessa ("discipline"). Asta charges (Finral portal behind her) → she stops him with a **flock of birds**. Deal: Vanessa stays as her servant in exchange for healing Asta.
4. **Double invasion:** the Queen projects two armies: the **Eye of the Midnight Sun under Fana** (fire spirit **Salamander**) and the **Diamond Kingdom under Mars and Ladros** (Eight Shining Generals). Fana's fireball sets the forest ablaze; a **giant Security Golem** is destroyed by Salamander; witches are captured.
5. Noelle bargains: heal Asta and we defend the forest. **Curse-Breaking Blood Cocoon** heals and **reinforces** Asta's arms (she secretly plans to take him over).
6. **East front:** Asta, Vanessa, Finral, Noelle vs **Fana + Salamander**. Salamander's heat burns threads and stops portals; Fana **breaks her forehead jewel → third eye (Evil Eye)** → Salamander gets **a second magic type (Mineral)**, grows monstrous. Noelle's **Sea Dragon's Roar** turns mid-flight and hits. Finisher: Vanessa slingshots Asta with thread + Finral redirects him with portals → **Bull Thrust**.
7. **West front:** Fanzell alone vs the Diamond army; **witches ambush from below** in the trees; **Domina turns Security Golems into exploding mines**; Mariella organises witch teams. **Ladros absorbs and expels mana** (only beaten by overloading him or by Anti-Magic). **Mars** (Mineral/Crystal Creation: Talos Puppet, Nemean Armor, Harpe; Fire healing **Phoenix Feathers Robe**) turns on Ladros to protect Dominante: Fanzell's teaching reached him.
8. Mars & Asta free Fana (Asta cuts her mana, Mars hugs her → the Evil Eye lets go). Ladros comes back, absorbs Salamander's mana; Asta's **black form** (devil's power) takes him down.
9. **The Queen's betrayal:** she captures the wounded with **Scaffold of Fresh Blood**, takes control of Asta with **Puppet Bloodflow** and orders him to kill Noelle. Vanessa awakens **Red Thread of Fate**: the cat makes every attack miss, makes Asta hit himself (dispelling control), then **touches the Queen and dispels all her spells**.
10. **Ending:** the Queen frees Vanessa, gives them the **Magic Stone** (Nero had found it), explains elves, magic stones and Asta's swords, and tells Vanessa the forest is still her home.

---

## 2. How it maps onto the mod

| Canon | Mod |
|---|---|
| The forest | Dimension `nusmp:witches_forest` — real terrain (overworld-style noise) with a **single custom biome** of giant trees; the walled core (palace + canopy village) is code/structure-built at the origin |
| Neutral land between Clover & Diamond | Entry gate structure **"Witches' Gate"** generated rarely at overworld **dark forest / old growth** edges [MOD]; plus the **secret passage** (a hidden trapdoor root-hole at the same structure) |
| "Men and non-witches forbidden" | **Outsider rule:** players without **Witch's Leave** (status) are **Intruders**: Security Golems hunt them and witches turn hostile after a warning. Ways in: wear a **You-Be-Gone Cloak**, hold a **Queen's Invitation**, or be a **witch** (player whose grimoire magic is one of: Thread, Blood, Curse, Dream, Illusion, Sound, Poison, Plant, Gel, Painting — configurable; this replaces canon's "women only" with something the mod can check) |
| The Queen senses everything | Any **hostile act** (breaking blocks in the core, hitting a witch, taking off the cloak) raises **Queen's Attention 0-100**; 100 = she drags you to the throne room with birds |
| Brooms | **Witch's Broom** item (mountable flying entity) |
| Canopy homes, bridges, branch walkways | Builder pieces in §3; village at Y 110-150 |
| Security Golems | `nusmp:security_golem` (small, cute, floating; sense intruders; call allies; explode when "modified") + `nusmp:giant_security_golem` |
| Curse healing | Queen's service: **Curse-Breaking Blood Cocoon** — removes any curse/negative effect/Tensura "curse" status and gives **Reinforced Limbs** buff… with a catch (§5 quest) |
| Double invasion | World event **"Double Invasion"** — triggered by quest or randomly (once per 7 in-game days when ≥1 player has Witch's Leave) |
| Magic Stone | `nusmp:magic_stone_forest` (second of the 11, pairs with `magic_stone_sea`) |

---

## 3. Dimension layout (`nusmp:witches_forest`)

![layout](witches_forest_layout.png)

**Terrain:** overworld noise (hills, rivers, caves) but every block is biome `nusmp:witches_wood`: **giant trees everywhere** (mega dark-oak / custom 3×3-5×5 trunks 40-70 tall), mossy floor, ferns, mushrooms, glow berries hanging from canopies, fireflies (particles), thick low fog. Sun and moon exist but the canopy keeps the ground dim.

**The Core** (code-built at the origin, ground flattened to **Y 70** inside r 176):

```
                               N (-Z)
                      [Witch Market canopy]
                 Brewery tree        Familiar roost tree
     [Golem Workshop]          ┌──────────────┐          [Curse Archive]
                               │ GREAT TREE   │
  W ═══ Stone Wall ring r160 ══│  PALACE      │══════ Wall ═══ E
  Secret passage (-150,·,-90)  │ (0,·,0)      │          Training glade
                               └──────────────┘
                 Guest tree (rooms)   Healing tree
                     [Broom Tower / landing]
                               │
                     MAIN GATE (0, 70, 168)   ← arrival road from the forest
                               S (+Z)
```

| Zone | Where | Build |
|---|---|---|
| **Arrival clearing** | (0, ~, 260) | Where entrants appear. Signpost; first Security Golem patrol; a **Warning Witch** NPC gives the rules. |
| **Forest Road** | (0, ~, 260) → gate | 5-wide mossy cobble path through giant trees; golem patrol route. |
| **Main Gate** | (0, 70, 168) | Fortified **wooden gate** 13 wide × 15 tall (dark oak + iron + stag-skull crest), towers either side. Opens for Witch's Leave / Invitation; otherwise shut, **birds** come if you hammer on it (canon Vanessa). |
| **Great Stone Wall** | ring r 160, Y 70-92 | 22-high, 4-thick mossy stone-brick wall with crenellations; vines; 8 watch turrets. |
| **Secret Passage** | outside wall at (-150, 70, -90) → inside at (-120, 70, -70) | Hollow log entrance hidden under ferns → 40-block root tunnel under the wall → exits inside a hollow stump. Domina's route. No golem coverage. |
| **Canopy Village** | r 40-150, platforms Y 110-150 | ~24 **giant village trees** (trunk 5×5, height 80, crown r 14). Each carries 1-3 **round treehouses** (r 4-6 domes of dark oak + stained glass, conical witch-hat roofs), shops, balconies. Linked by **rope suspension bridges** (chain + slab + fence) and **branch walkways** (log paths). Broom landing pads (round, with lanterns). |
| Shops | various trees | **Witch Market** (potions, herbs, curse charms), **Broom Maker**, **Domina's Magic Tool Shop** (closed until Domina's quest: she's a fugitive), **Familiar Roost** (owls/cats/ravens), **Brewery**, **Curse Archive** (library of ancient curses), **Healing Tree** (rest + respawn point), **Guest Tree**, **Golem Workshop** (spawns/repairs golems). |
| **Great Tree Palace** | centre (0, 70, 0) | Massive trunk **r 22** at the base, **~150 tall**, crown r 60 at Y 180-230. Palace built **into the side** of the trunk (south face): grand staircase Y 70 → 112, palace doors Y 112, halls inside the hollow trunk. |
| **Throne room** | inside trunk, Y 120-150, 30×40 | Throne on a raised dais (+6), **leafless dead tree behind the throne** (black birds roost there: 20 `nusmp:queen_crow`), **two stag skulls in wreaths with fire between the antlers** below the throne (custom block `stag_skull_brazier`), red carpet, eyespot banners in the Queen's green/red. A **projection orb** (the Queen shows armies outside). |
| Queen's quarters & vault | Y 150-170 | Where the **Magic Stone** is kept (canon: Nero found it). |
| **Training glade** | (120, 70, 0) | Open clearing for spell duels with witches. |
| **Outer forest** | everything outside r 176 | Natural noise terrain, giant trees; **large magical beasts** (canon side story: Security Golems vs forest beasts): `nusmp:forest_stag_beast`, `nusmp:thorn_boar` [MOD]; occasional **witch huts** (lone witches, trades); ruins. |

**Invasion staging grounds:** **East** (220, ~, 0) = Eye of the Midnight Sun camp (Fana + Salamander). **West** (-220, ~, 0) = Diamond Kingdom camp (Mars, Ladros, soldiers).

---

## 4. NPCs

### 4.1 Witch Queen — Ursula Bloodlord (`nusmp:witch_queen`)
- **Home:** throne room. Invulnerable in normal play (`isInvulnerable` unless the *Queen's Trial* fight flag is on). Floats a few cm when she walks; a flock of crows swirls when she teleports (she "appears from a flock").
- **Services** (right-click → screen):
  1. **Curse-Breaking Blood Cocoon** — removes all harmful effects + curses (incl. modded curse effects: check `MobEffectCategory.HARMFUL` + your Tensura curse statuses), heals fully, adds **Reinforced Limbs** (+4 armor toughness, +10% attack damage, 3 days). **Catch** (canon): she keeps a **Blood Mark** on you — for 3 days she can use **Puppet Bloodflow** on you if you anger her (Attention 100). Price: 1 favour (see quests) or 20 Witch Tokens.
  2. **Bottled spells** (canon "can be bottled"): *Bottled Blood Cocoon* (one-use full cure item), *Bottled Puppet Bloodflow* (throw at a mob that you've hit in the last 10 s → control it for 15 s).
  3. **Teach**: Blood Magic users can learn *Scaffold of Fresh Blood*, *Lifeblood Scythe*, *Puppet Bloodflow* after her quests.
- **Fight (Queen's Trial, endgame / or if a player reaches Attention 100 three times):** 1200 HP, armor 12. Bossbar "Ursula Bloodlord — Witch Queen" (RED).
  - **Crow Flock**: blocks the first hit every 6 s (birds burst into feathers); grabs and throws a player 10 blocks.
  - **Lifeblood Scythe**: 3-hit combo, 18 / 18 / 26, wide arc 4.5 blocks, applies Bleeding (Wither I 4 s).
  - **Scaffold of Fresh Blood**: floods a 12-block radius with blood (custom fluid-look block layer), 1.5 s later crucifixes rise: everyone still standing on blood is **bound** 4 s (no move, no attack) and takes 6/s.
  - **Puppet Bloodflow**: on a player she has hit with blood in the last 20 s → controls them 5 s (forced to walk toward and attack their nearest ally; screen tinted, eyes white overlay). Break it by the victim taking damage from themselves (canon: Asta hitting himself) or an ally's **Red Thread of Fate** / Anti-Magic.
  - **Blood Cocoon (self)**: once at 30% → heals 25% unless water magic hit her in the last 5 s ("water weakens blood's hardening").
  - **Mana Release**: at 50% → 8-block shockwave, breaks blocks in the room (restored after), Fear (Slowness IV + Mining Fatigue) 3 s on everyone (canon: Noelle froze).
  - **Counter-play**: **Water Magic** reduces all blood constructs' HP/binding by 50%; **Red Thread of Fate** (Thread users) negates one of her direct attacks per 8 s; **Anti-Magic** cuts crucifixes and puppet links instantly.
  - Defeat = she yields (never dies): "Do as you wish from now on." Rewards: Queen's Grimoire page (Blood), Queen's Hat (cosmetic + Blood spell cost −15%), permanent Witch's Leave, the forest's respect (all witch prices −30%).

### 4.2 Witches (`nusmp:witch_resident`, 12 skin variants + named ones)
- Women in witch hats (wide/pointed, flowers, feathers), long coats/dresses; each has a **role**:

| Role | Behaviour | Magic (uses your `MagicType`) |
|---|---|---|
| Broom courier | flies between canopy pads on a broom entity | WIND |
| Curse-weaver | sells curse charms; if hostile, throws Weakness/Slowness hexes | CURSE |
| Familiar keeper | has a crow/cat/owl familiar following her | — (familiar attacks) |
| Herbalist / brewer | sells potions, healing | PLANT, POISON |
| Illusionist (**Elvira Aguirre** named) | in combat makes 3 decoy copies | ILLUSION |
| Voice witch (**Samantha Kravitz** named) | imitates animal cries to lure mobs; in combat stuns with a shriek | (new SOUND or reuse) |
| Guard witch | patrols bridges, Magic Bullet | Magic Bullet |
| **Akimo** (named, anime) | cheerful shopkeeper at the Witch Market | — |

- **Neutral** to players with Witch's Leave; **warn, then hostile** to Intruders ("Men aren't allowed in the forest!" / "Outsiders are forbidden!").
- During the **Double Invasion** they fight the invaders (canon ambush from the trees: they drop from canopies onto soldiers).
- 60 HP, Magic Bullet 6 dmg, flee to their tree at <20% HP.

### 4.3 Dominante "Domina" Code (`nusmp:dominante`)
- Found **outside** the forest at the **secret passage** (she's a fugitive). Orange hair under a blue hat, violet dress, wand, broom.
- Quest-giver for **"Sneaking In"** (§5). Sells: **You-Be-Gone Cloak** (canon: "I'll lower the price for you" — then gives the first one free), **Witch's Broom**, **Golem Remote** (after the invasion). Inside the forest only after "Double Invasion" (the Queen pardons her).
- Combat: Magic Bullet from wand (8 dmg, 1.5 s), broom dodge.

### 4.4 Vanessa Enoteca (`nusmp:vanessa`) — quest NPC
- Appears **in the throne room, unconscious** at the start of quest 2, then as an ally in the invasion: Arachne's Web traps on bridges, Dancing Doll to pull allies out of danger, at the climax she awakens **Red Thread of Fate** (a red-thread cat entity follows the player for the rest of the event: once per 8 s it makes a direct attack on the player miss).
- After the story she can **teach Thread players** *Red Thread of Fate* (rare, requires the "Power of Fate" quest).

### 4.5 Security Golems
| Entity | Look | Stats | Behaviour |
|---|---|---|---|
| `nusmp:security_golem` | **cute**, small (0.8×0.8), floating round body (wood + moss + one glowing eye), little leaf "ears" | 30 HP, flying, speed 0.35 | Patrols routes. **Senses** players without Witch's Leave within 12 blocks **unless** they wear a You-Be-Gone Cloak (but a cloak is **torn off** if the wearer brushes leaves at sprint speed: 5% per tick inside leaf blocks — canon branch snag). On detect: shrill call → all golems in 48 blocks alert → swarm, 4 dmg ram + Slowness. **Modified mode** (after Domina's tinkering, or a witch with a Golem Remote): explodes on contact with *enemies* (radius 3, 14 dmg, no block damage). |
| `nusmp:giant_security_golem` | 6 blocks tall, rises out of the forest floor (moss/roots/stone) | 220 HP, armor 8 | Spawns when ≥3 golems are alerted near the wall or during invasions. Slam (16 dmg AoE r 4), root grab. |

### 4.6 Queen's crows (`nusmp:queen_crow`)
Black birds, 6 HP, fly in flocks of 15-30 around the palace and the dead throne tree. Used by the Queen as shields / grabbers. Neutral; if a player attacks the Queen they mob them (2 dmg pecks, Blindness 1 s).

### 4.7 Double Invasion forces

**East — Eye of the Midnight Sun**
- **EotMS Mage** ×10-16 (`nusmp:eotms_mage`): white hooded robes, Magic Bullet + random elemental spell, try to **capture witches** (grab → carry away; rescue = kill the mage).
- **Fana** (`nusmp:fana`) — boss, 800 HP, bossbar "Fana — Third Eye" (ORANGE). Pink wavy hair, sea-green eyes, purple faceted mage stone in her forehead framed by a red tattoo, maroon furry high-collar dress + white robe.
  - **Salamander** (`nusmp:salamander`, linked entity, 600 HP): orange-scaled small dragon (4 legs, 2 wings, tail), grows bigger than Fana. **Heat aura r 4**: 2 fire dmg/s, **burns Thread constructs instantly, stops Spatial portals opening within 6 blocks, boils Water spells** (Water projectiles −60% dmg unless the caster is ≥ Senior tier) — canon.
  - **Salamander's Breath**: continuous flame 14 blocks (6/tick-group) OR a big exploding fireball that **ignites the forest** (place fire in a 6-block radius; leaves burn → spreading wildfire the players must put out with water spells/buckets: canon Noelle).
  - **Salamander's Claw**: five fire slashes 12 blocks long, cut through trees (break leaves/logs in the path, restored after the event).
  - **Phoenix Feathers Robe**: Fana heals 20% in flame wings when < 50% (once per 30 s).
  - **Third Eye** at 50%: breaks the forehead jewel → Salamander turns monstrous (darker claws, black eye stripe, +50% size), gains **Mineral** attacks (crystal **Harpe** blades ×6), heat aura r 6.
  - Weak points: **Water Magic** hits on Salamander deal ×2; **Anti-Magic** (any hit) removes Salamander's heat aura for 5 s. **Finisher rule [MOD-canon]**: Salamander takes ×3 from a melee hit by a player who was **launched** (thread slingshot, portal, or knockback ≥ 1.5 speed) in the last 1 s — "Bull Thrust".
  - Defeat: Fana kneels; if **Mars** is alive and present → scripted hug, the Evil Eye closes, she becomes an ally NPC.

**West — Diamond Kingdom**
- **Diamond Soldier** ×16-24 (`nusmp:diamond_soldier`): crystal-trim armour; Magic Bullet volleys; climb trees badly (witches drop on them: +50% dmg from attackers above them).
- **Mars** (`nusmp:mars`) — 700 HP, starts hostile, **switches sides** when (a) a witch NPC or Dominante drops below 30% HP near him, or (b) Ladros attacks a witch → "Fanzell's teaching reached me." Moves: **Talos Puppet** (crystal golem minions ×2), **Nemean Armor** (crystal lion armour, −60% dmg 6 s), **Harpe** (crystal sickle volley), **Phoenix Feathers Robe** (heals self or an ally).
- **Ladros** (`nusmp:ladros`) — boss, 900 HP, bossbar "Ladros — Eight Shining Generals" (WHITE). Blond, black sclera, red irises, three small red mage stones across the forehead + one on the sternum.
  - **Mana Absorption**: **absorbs all magic damage** (heals for it + charges an *Absorbed* meter). When the meter fills → **Expel**: huge mana beam / area blast (30 dmg, r 8).
  - Counter (canon): **Overload** — absorbing more than 400 magic damage within 10 s, or one magic hit ≥ 150, stuns him 4 s and makes him take ×2 for 6 s; **Anti-Magic** damage cannot be absorbed and **a Demon-Slayer-type sword hit breaks one mage stone** (−25% max absorption each).
  - **Reinforcement** melee (14 dmg), **Magic Bullet** sniper shots from treetops, **hostage**: grabs the nearest witch/Fana and holds her as a shield (attacks on him then have 50% to hit the hostage unless they're Anti-Magic).
  - Defeat: "I can't win against you." He survives (canon), drops **Ladros' Mage Stone**.

### 4.8 Others
- **Fanzell** & **Mariella** (optional allies spawned with Domina's quest): Fanzell — Slicing Wind Emperor (wind sword slashes, Whirlwind bind); Mariella — ice blades, freeze.
- **Dorothy Unsworth** — after the player completes everything AND (server option) "Judgment Day has happened" flag → Ursula steps down; **Dorothy becomes Witch Queen**: throne-room NPC changes; she offers **Glamour World** dream duels (reuse `DreamWorld.open`) and Dream Magic lessons.
- **Forest beasts** [MOD]: `forest_stag_beast` (giant stag; its skull = the throne-brazier material), `thorn_boar`. Side quest "Golems vs Beasts" (canon side story, Elvira + Samantha + Vanessa): fix the golems that keep attacking beasts.

---

## 5. Quest line (canon order)

| # | Quest | Giver | Steps | Reward |
|---|---|---|---|---|
| 1 | **A Place That Can Help** | any Black Bulls / Clover NPC or auto when the player has a curse effect for > 10 min | Talk to **Dominante** at the secret passage | You-Be-Gone Cloak ×1 (free: "I was teasing"), Witch's Broom |
| 2 | **Sneaking In** | Dominante | Reach the palace through the forest **without being detected** (or survive the swarm if your cloak is torn). Golem detection fails the stealth bonus but not the quest. | Enter the throne room → cutscene: Vanessa unconscious; birds stop your charge |
| 3 | **The Queen's Bargain** | Witch Queen | Accept: she heals you (Blood Cocoon + Reinforced Limbs) **in exchange for defending the forest**. (She plants a Blood Mark.) | Healing + Blood Mark |
| 4 | **Double Invasion** | Queen (projection orb) | Choose a front: **East** (Fana & Salamander, put out the wildfire, rescue captured witches) or **West** (Diamond army; repurpose golems with Domina; Mars turns; Ladros). Whichever you didn't pick is fought by NPC allies, then **both fronts converge** (canon: Fanzell drags Ladros to the east side). | Fana freed / Mars ally, Ladros' Mage Stone |
| 5 | **The Power of Fate** | auto | Queen uses **Scaffold of Fresh Blood** on everyone, **Puppet Bloodflow** on the player (5 s forced-attack on an ally NPC), then **Vanessa's Red Thread cat** breaks it. Player choice: let Vanessa finish, or fight the Queen (Queen's Trial early, harder). | **Magic Stone (Forest)**, Witch's Leave (permanent), Queen's explanation of elves & the stones (lore book) |
| 6 | **Golems vs Beasts** (side) | Elvira & Samantha | Repair 5 golems at the Golem Workshop with Domina's tools; escort a forest beast herd past the wall | Golem Remote (summon 2 modified Security Golems as allies, 5 min) |
| 7 | **Still Your Home** (Thread players) | Vanessa | Bring the Queen a gift; learn **Red Thread of Fate** | Skill |
| 8 | **The New Queen** (endgame) | after Judgment Day flag | Ursula hands over the throne to **Dorothy** | Dream Magic lessons, Door of Fate ritual (long-range team portal) |

---

## 6. Items, blocks, effects

| ID | Type | Notes |
|---|---|---|
| `nusmp:you_be_gone_cloak` | armor (chest, or Curios back slot) | While worn: invisible to Security Golems & witches' outsider check, **mana hidden** (Tensura magicule sense / detection can't see you). Torn off: 5%/tick while sprinting inside leaves, or on taking > 10 dmg in one hit → drops as `torn_cloak` (repair at Domina). |
| `nusmp:witch_broom` | item → `nusmp:broom` entity | Mount: flight like an elytra-with-thrust; speed 0.9; 2 seats (canon: three on one broom = slow). Crafted: stick ×3, hay ×2, phantom membrane, 1 Witch Token. |
| `nusmp:queen_invitation` | item | Gate opens; golems ignore you for 1 day. |
| `nusmp:witch_token` | currency | from quests/witch jobs |
| `nusmp:bottled_blood_cocoon`, `bottled_puppet_bloodflow` | consumables | see Queen services |
| `nusmp:magic_stone_forest` | item | Magic Stone #2 (same rules as `magic_stone_sea`: +25% spell multiplier, +15% max magicules, Weg risk for humans on overuse) |
| `nusmp:ladros_mage_stone` | item | Equip (Curios): absorb 20% of magic damage taken into magicules; Diamond-mage-stone personality curse: −10% max HP. |
| `nusmp:witch_hat` (6 styles), `queen_hat` | cosmetic helmets | Queen's: Blood spell cost −15% |
| `nusmp:golem_remote` | item | summon modified golems |
| Blocks | | `giant_witch_log/wood/planks` (dark mossy bark), `witch_leaves` (deep green with purple glints, light-filtering), `rope_bridge` (slab+rope model), `branch_walk` (log path block), `stag_skull_brazier` (light 15, fire particles between antlers), `eyespot_banner`, `blood_pool` (temporary, Queen's Scaffold), `crucifix_of_blood` (temporary), `witch_lantern` |
| Effects | | `nusmp:reinforced_limbs` (good), `nusmp:blood_mark` (bad, hidden), `nusmp:puppeted` (bad: forced AI), `nusmp:queens_attention` (display only, HUD bar) |
| Skills | | Blood Magic (`MagicType.BLOOD` exists): Puppet Bloodflow, Curse-Breaking Blood Cocoon, Scaffold of Fresh Blood, Lifeblood Scythe. Thread (`THREAD` exists): Red Thread of Fate, Arachne's Web, Dancing Doll. Fire: Phoenix Feathers Robe. Mineral (new? or reuse `CRYSTAL`): Harpe, Talos Puppet, Nemean Armor. |

---

## 7. Code

Package suggestion: `com.newuniverse.nusmp.witchforest`. Same patterns as the Seabed pack and your `book/DreamWorld.java`.

### 7.1 Data files

`data/nusmp/dimension_type/witches_forest.json`
```json
{
  "ultrawarm": false,
  "natural": true,
  "coordinate_scale": 1.0,
  "has_skylight": true,
  "has_ceiling": false,
  "ambient_light": 0.0,
  "monster_spawn_light_level": { "type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 7 },
  "monster_spawn_block_light_limit": 0,
  "piglin_safe": false,
  "bed_works": true,
  "respawn_anchor_works": false,
  "has_raids": false,
  "logical_height": 384,
  "min_y": -64,
  "height": 384,
  "infiniburn": "#minecraft:infiniburn_overworld",
  "effects": "nusmp:witches_forest"
}
```
(No `fixed_time`: day/night runs, so moon-based events work.)

`data/nusmp/dimension/witches_forest.json` — overworld terrain shape, one biome:
```json
{
  "type": "nusmp:witches_forest",
  "generator": {
    "type": "minecraft:noise",
    "settings": "minecraft:overworld",
    "biome_source": { "type": "minecraft:fixed", "biome": "nusmp:witches_wood" }
  }
}
```

`data/nusmp/worldgen/biome/witches_wood.json`
```json
{
  "has_precipitation": true,
  "temperature": 0.7,
  "downfall": 0.8,
  "effects": {
    "sky_color": 7907327,
    "fog_color": 6056563,
    "water_color": 3832426,
    "water_fog_color": 3032623,
    "grass_color": 4027673,
    "foliage_color": 3104063,
    "grass_color_modifier": "dark_forest",
    "particle": { "options": { "type": "minecraft:spore_blossom_air" }, "probability": 0.006 },
    "mood_sound": { "sound": "minecraft:ambient.cave", "tick_delay": 6000, "block_search_extent": 8, "offset": 2.0 },
    "music": { "sound": "minecraft:music.overworld.old_growth_taiga", "min_delay": 12000, "max_delay": 24000, "replace_current_music": false }
  },
  "spawners": {
    "creature": [ { "type": "minecraft:fox", "weight": 4, "minCount": 2, "maxCount": 3 }, { "type": "minecraft:rabbit", "weight": 4, "minCount": 2, "maxCount": 3 } ],
    "monster": [ { "type": "minecraft:spider", "weight": 60, "minCount": 1, "maxCount": 2 }, { "type": "minecraft:witch", "weight": 5, "minCount": 1, "maxCount": 1 } ],
    "ambient": [ { "type": "minecraft:bat", "weight": 10, "minCount": 8, "maxCount": 8 } ]
  },
  "spawn_costs": {},
  "carvers": { "air": [ "minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon" ] },
  "features": [
    [],
    [ "minecraft:lake_lava_underground" ],
    [ "minecraft:amethyst_geode" ],
    [ "minecraft:monster_room", "minecraft:monster_room_deep" ],
    [], [],
    [ "minecraft:ore_dirt", "minecraft:ore_gravel", "minecraft:ore_coal_upper", "minecraft:ore_coal_lower", "minecraft:ore_iron_middle", "minecraft:ore_iron_upper", "minecraft:ore_gold", "minecraft:ore_redstone", "minecraft:ore_diamond", "minecraft:ore_lapis", "minecraft:ore_copper" ],
    [],
    [ "minecraft:spring_water", "minecraft:spring_lava" ],
    [
      "nusmp:giant_witch_tree",
      "minecraft:dark_forest_vegetation",
      "minecraft:patch_large_fern",
      "minecraft:brown_mushroom_normal",
      "minecraft:red_mushroom_normal",
      "minecraft:patch_grass_forest",
      "minecraft:glow_lichen",
      "minecraft:forest_rock"
    ],
    [ "minecraft:freeze_top_layer" ]
  ]
}
```
`data/nusmp/worldgen/configured_feature/giant_witch_tree.json`
```json
{ "type": "nusmp:giant_witch_tree", "config": {} }
```
`data/nusmp/worldgen/placed_feature/giant_witch_tree.json`
```json
{
  "feature": "nusmp:giant_witch_tree",
  "placement": [
    { "type": "minecraft:count", "count": { "type": "minecraft:weighted_list", "distribution": [ { "weight": 3, "data": 0 }, { "weight": 2, "data": 1 } ] } },
    { "type": "minecraft:in_square" },
    { "type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG" },
    { "type": "minecraft:biome" }
  ]
}
```

Overworld entry structure (optional): `data/nusmp/worldgen/structure/witches_gate.json` (jigsaw, single piece `nusmp:witches_gate/gate`), `structure_set` spacing 64 / separation 24, biomes `#nusmp:has_witches_gate` = `minecraft:dark_forest`, `minecraft:old_growth_spruce_taiga`, `minecraft:old_growth_pine_taiga`. Inside the gate piece: a `nusmp:forest_gate` block (stone arch with vines + a mist pane) — walking into it with a valid pass teleports you to the Arrival Clearing.

### 7.2 Giant tree feature (chunk-safe)

Max footprint must stay within ±16 of the origin column so it never writes beyond the neighbouring chunks (`WorldGenRegion` allows a 3×3 chunk window). Trunk 3-5 wide, 30-48 tall, crown radius ≤ 12.

```java
package com.newuniverse.nusmp.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Witches' Forest giant tree: thick dark trunk, buttress roots, a few branch arms and a flat layered crown. */
public class GiantWitchTreeFeature extends Feature<NoneFeatureConfiguration> {
    public GiantWitchTreeFeature(Codec<NoneFeatureConfiguration> c) { super(c); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level(); RandomSource r = ctx.random(); BlockPos base = ctx.origin();
        if (!l.getBlockState(base.below()).is(net.minecraft.tags.BlockTags.DIRT)) return false;
        if (Math.abs(base.getX()) < 190 && Math.abs(base.getZ()) < 190) return false;   // keep the Core clear (built by code)
        int w = 3 + r.nextInt(3);                       // trunk width 3-5
        int h = 30 + r.nextInt(19);                     // 30-48
        BlockState log = Blocks.DARK_OAK_LOG.defaultBlockState();   // swap for nusmp:giant_witch_log
        BlockState leaves = Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int off = w / 2;
        for (int y = -2; y < h; y++)                    // trunk (2 into the ground)
            for (int dx = 0; dx < w; dx++) for (int dz = 0; dz < w; dz++)
                l.setBlock(p.setWithOffset(base, dx - off, y, dz - off), log, 2);
        for (int i = 0; i < 4; i++) {                   // buttress roots
            int sx = (i % 2 == 0 ? 1 : -1) * (i < 2 ? 1 : 0), sz = (i % 2 == 0 ? 0 : 1) * (i < 2 ? 1 : -1);
            if (sx == 0 && sz == 0) { sx = i == 2 ? -1 : 1; }
            for (int k = 1; k <= 3; k++) for (int y = 0; y <= 3 - k; y++)
                l.setBlock(p.setWithOffset(base, sx * (off + k), y, sz * (off + k)), log, 2);
        }
        int arms = 2 + r.nextInt(3);                    // branch arms → small leaf pads (witch-house spots)
        for (int a = 0; a < arms; a++) {
            double ang = r.nextDouble() * Math.PI * 2; int y0 = h / 2 + r.nextInt(h / 3), len = 5 + r.nextInt(4);
            for (int k = 0; k <= len; k++) l.setBlock(p.setWithOffset(base, (int) Math.round(Math.cos(ang) * (off + k)), y0 + k / 3, (int) Math.round(Math.sin(ang) * (off + k))), log, 2);
            blob(l, p, base.offset((int) Math.round(Math.cos(ang) * (off + len)), y0 + len / 3 + 1, (int) Math.round(Math.sin(ang) * (off + len))), 3, 2, leaves);
        }
        int cr = 8 + r.nextInt(5);                      // crown radius 8-12, three layers
        blob(l, p, base.above(h - 2), cr, 3, leaves);
        blob(l, p, base.above(h + 2), cr - 3, 2, leaves);
        blob(l, p, base.above(h + 5), cr - 6, 2, leaves);
        return true;
    }

    private static void blob(WorldGenLevel l, BlockPos.MutableBlockPos p, BlockPos c, int r, int halfH, BlockState s) {
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = -halfH; y <= halfH; y++) {
            double d = (x * x + z * z) / (double) (r * r) + (y * y) / (double) ((halfH + 0.5) * (halfH + 0.5));
            if (d > 1) continue;
            p.setWithOffset(c, x, y, z);
            if (l.isEmptyBlock(p)) l.setBlock(p, s, 2);
        }
    }
}
```
Register in `NUWorldgen`: `GIANT_WITCH_TREE = FEATURES.register("giant_witch_tree", () -> new GiantWitchTreeFeature(NoneFeatureConfiguration.CODEC));`

### 7.3 Core builder (`witchforest/WitchCoreBuilder.java`)
Same job-queue shape as `SeabedCityBuilder` (one job per server tick, `SavedData` version flag `witch_core_v1`):
1. `flatten(r=176, y=70)`: dirt/grass top at 70, clear everything above up to 260 (in x-slices: 16 jobs).
2. `wall(r=160, y=70..92, thick=4)` with crenellations + 8 turrets, **gate** gap at +Z, **secret tunnel** at (-150 → -120, Y 66-69, -90 → -70).
3. `greatTree(0,0)`: trunk r 22 (cylinder of `giant_witch_log`, hollow inside r 16 from Y 112-170), roots out to r 34, crown r 60 at Y 180-230 (spherical layers), staircase on the south face Y 70→112.
4. `palace()`: rooms carved into the hollow trunk — entrance hall Y 112, **throne room Y 120-150** (dais, dead tree, two `stag_skull_brazier`, eyespot banners), quarters Y 150-170.
5. `villageTrees()`: 24 trees at fixed seeded positions in r 40-150 (trunk 5×5, h 80, crown r 14 at Y 140-160), each with 1-3 treehouses (domes r 4-6 at Y 110-150), landing pads, lanterns.
6. `bridges()`: rope bridges between neighbouring village trees (catenary: y = y0 − 3·sin(πt)), branch walkways to the great tree.
7. `spawnResidents()`: Queen, 40 witches, 20 crows, 30 golems on patrol loops, Akimo/Elvira/Samantha at their trees.

**Easier alternative:** build the palace, one treehouse, a bridge and the gate by hand once in creative, save as `.nbt` (`data/nusmp/structure/witches_forest/*.nbt`, ≤48³ each, the great tree as 3×3×5 pieces) and place them with `StructureTemplate.placeInWorld`.

### 7.4 Forest controller (`witchforest/WitchesForest.java`)
```java
package com.newuniverse.nusmp.witchforest;

public final class WitchesForest {
    public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> DIMENSION =
        net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("nusmp", "witches_forest"));
    public static final net.minecraft.world.phys.Vec3 ARRIVAL = new net.minecraft.world.phys.Vec3(0.5, 0, 260.5); // y = heightmap
    public static final int CORE_R = 160;
    private static final String LEAVE = "nusmp_witch_leave", ATTENTION = "nusmp_queen_attention", RETURN = "nusmp_witch_return";

    /** Canon: only witches may enter. Mod: a witch-type grimoire, a Queen's Invitation, or the permanent Leave from quest 5. */
    public static boolean hasLeave(net.minecraft.server.level.ServerPlayer p) {
        if (p.getPersistentData().getBoolean(LEAVE)) return true;
        if (p.getInventory().contains(new net.minecraft.world.item.ItemStack(WitchItems.QUEEN_INVITATION.get()))) return true;
        return WitchRules.isWitchMagic(p);   // checks the player's grimoire MagicType against a config list
    }

    /** Golems & witches treat you as an intruder unless you have leave or are hidden by a You-Be-Gone Cloak. */
    public static boolean isIntruder(net.minecraft.server.level.ServerPlayer p) {
        return p.level().dimension() == DIMENSION && !hasLeave(p) && !WitchItems.wearingCloak(p);
    }

    public static void addAttention(net.minecraft.server.level.ServerPlayer p, int amount) {
        int a = Math.min(100, p.getPersistentData().getInt(ATTENTION) + amount);
        p.getPersistentData().putInt(ATTENTION, a);
        if (a >= 100) QueenBirds.summonToThrone(p);   // crows carry the player to the throne room; reset to 40
    }
    // enter(): save Return, changeDimension to ARRIVAL at heightmap Y (same as SeabedTemple.descend);
    // leave(): read Return, changeDimension back.
}
```

### 7.5 Cloak tearing (canon branch snag) — `PlayerTickEvent.Post`
```java
if (p.level().dimension() == WitchesForest.DIMENSION && WitchItems.wearingCloak(p) && p.isSprinting()) {
    boolean inLeaves = p.level().getBlockStates(p.getBoundingBox().inflate(0.2)).anyMatch(s -> s.is(net.minecraft.tags.BlockTags.LEAVES));
    if (inLeaves && p.getRandom().nextFloat() < 0.05f) WitchItems.tearCloak(p);   // drops torn_cloak, golems in 48 blocks alert
}
```

### 7.6 Security Golem AI (`SecurityGolemEntity extends FlyingMob` or `PathfinderMob` with `FlyingMoveControl`)
```java
// goals (priority):
// 1 AlertGoal        : every 10 ticks scan 12 blocks for ServerPlayer with WitchesForest.isIntruder(p) && hasLineOfSight;
//                      on hit → playSound(ALERT), setTarget, alert all golems within 48 (GolemNet.alert(level, pos, target))
// 2 RamGoal          : fly at target, 4 dmg + Slowness II 2 s, 20-tick cooldown
// 3 ExplodeGoal      : if modified && target is an invader (EotMS mage / Diamond soldier / boss) → explode r3, 14 dmg, Level.ExplosionInteraction.NONE
// 4 PatrolGoal       : follow a waypoint loop stored in SavedData (set by WitchCoreBuilder)
// 5 Bob around (cute idle: slow sine hover, leaf-ear wiggle anim)
// Giant golem spawns from GolemNet when >=3 golems alerted within 64 blocks of the wall (cooldown 2 min).
```

### 7.7 Witch Queen boss pieces
Shape like `ZagredBossEntity` (phase accessor, `ServerBossEvent`, move cooldown map). Core rules:
```java
// fields: long crowShieldReady, waterWeakUntil; Map<UUID, Long> bloodMarked (player → game time of last blood hit)
@Override public boolean hurt(DamageSource src, float amount) {
    if (!trialActive) return false;                                  // invulnerable outside the trial
    long now = level().getGameTime();
    if (now >= crowShieldReady && !isAntiMagic(src)) {               // flock blocks one hit every 6 s
        crowShieldReady = now + 120; spawnFeatherBurst(); return false;
    }
    if (isWater(src)) waterWeakUntil = now + 100;                    // canon: water weakens blood hardening
    boolean r = super.hurt(src, amount);
    if (getHealth() < getMaxHealth() * 0.5f && !released) manaRelease();
    if (getHealth() < getMaxHealth() * 0.3f && now > cocoonReady && now > waterWeakUntil) { heal(getMaxHealth() * 0.25f); cocoonReady = now + 600; }
    if (getHealth() <= 1f) yield();                                  // never dies: "Do as you wish from now on."
    return r;
}
// Puppet Bloodflow: target = player in bloodMarked within last 400 ticks → add nusmp:puppeted 100 ticks.
// nusmp:puppeted effect tick (server): disable player input via a client packet (lock movement keys),
// then each tick path the player toward its nearest ally and swing; ends early if the victim damages itself
// or is hit by Anti-Magic / a Red Thread cat.
```
`Scaffold of Fresh Blood`: place temporary `blood_pool` layer in r 12 (store originals in a list, restore after 10 s), after 30 ticks spawn `crucifix_of_blood` block-entities under every living non-ally standing on blood → apply `nusmp:bound` (movement speed −100%, `canAttack` false) 80 ticks, 6 dmg/s.

### 7.8 Double Invasion event (`witchforest/DoubleInvasion.java`)
```java
public enum Front { EAST_EOTMS, WEST_DIAMOND }
public enum Stage { WARNING, ARMIES_MARCH, FIRES, FRONT_BOSSES, CONVERGE, BETRAYAL, DONE }
// WARNING     : Queen projection to all in the Core: two armies approaching (show particles at both camps)
// ARMIES_MARCH: spawn 12-16 EotMS mages at (220,~,0) with Fana+Salamander, 16-24 Diamond soldiers at (-220,~,0) with Mars+Ladros;
//               they path to the wall; witches go to "ambush" posts in canopies; giant golems rise at the wall
// FIRES       : Fana's first fireball ignites 3 spots in the East forest; fire spread enabled only inside the event box;
//               track burning-block count on the HUD ("Forest burning: 312 blocks") — witches lose morale above 2000
// FRONT_BOSSES: per front boss logic (§4.7); Mars flips on trigger; Fana freed if Mars present at her defeat
// CONVERGE    : Ladros relocates to the East (canon) → final Ladros fight with everyone
// BETRAYAL    : only on the story run (quest 5) — Scaffold + Puppet Bloodflow + Vanessa's Red Thread cutscene
// DONE        : restore all blocks the event changed (BlockSnapshotLog: record before-state of every block changed by
//               event fire/explosions/claw slashes, restore in batches of 2000/tick), award, reset golems
```
Run only one invasion per dimension; save stage in `SavedData` so a server restart resumes or cleanly cancels it.

### 7.9 Registration & wiring checklist
- `NUWorldgen`: `GIANT_WITCH_TREE`.
- `NUEntities`: `WITCH_QUEEN`, `WITCH_RESIDENT`, `DOMINANTE`, `VANESSA_NPC`, `SECURITY_GOLEM`, `GIANT_SECURITY_GOLEM`, `QUEEN_CROW`, `EOTMS_MAGE`, `FANA`, `SALAMANDER`, `DIAMOND_SOLDIER`, `MARS`, `LADROS`, `BROOM`, `RED_THREAD_CAT`, `FOREST_STAG_BEAST`, `THORN_BOAR` + attributes.
- Blocks/items/effects in §6; client renderers; `RegisterDimensionSpecialEffectsEvent` for `nusmp:witches_forest` (normal overworld sky but fog start 12 / end 80 under the canopy, slight green tint).
- Events: `PlayerTickEvent.Post` (cloak tear, intruder checks, attention decay −1/min), `LivingIncomingDamageEvent` (witch/golem hostility triggers, attention +), `BlockEvent.BreakEvent` in the Core (cancel for non-leave players; attention +5), `ServerTickEvent.Post` (core builder jobs, invasion tick), `PlayerLoggedInEvent` (puppeted/bound cleanup).
- Commands: `/nusmp witchforest go|leave|leave grant <player>|attention <player> <n>|invasion start|stop|rebuild`.
- Advancements: *Under the Cloak* (reach the palace undetected), *Men Aren't Allowed* (get swarmed), *Bull Thrust* (finish Salamander with the launch rule), *Overload* (stun Ladros), *Red Thread of Fate*, *Mother of All Witches* (Queen's Trial).

---

## 8. Dialogue (paraphrased, short)

- **Warning Witch:** "Stop there! Outsiders aren't allowed in the forest." / to intruders after warning: "Golems! Intruder!"
- **Dominante:** "The Queen's mana covers the whole forest — you'll need these cloaks. I'll give you a discount… kidding, it's free." / "I know a secret way in."
- **Witch Queen:** "Disciplining my own is no concern of yours." / "You have no mana at all. What *are* you?" / bargain: "I'll heal those arms. In return, you'll fight for my forest." / "Two armies, sooner than I thought." / betrayal: "Now… use those swords for me." / defeat: "Do as you wish from now on." / to Vanessa: "This forest is still your home. Visit whenever you like."
- **Vanessa:** "Fate's thread is always in your own hands." / "This power is only for the people I'm bound to."
- **Fana:** "I'll burn away everyone who stole from us." / freed: "…Mars?"
- **Mars:** "Your teaching reached me, Fanzell." / "I'm on your side."
- **Ladros:** "Every spell you throw just makes me stronger!" / defeated: "Heh… I can't win against you."
- **Golem:** (cute chirp) → (alarm siren chirp).

---

## 9. Assets to make

| Asset | Notes (see `refs/`) |
|---|---|
| Witch Queen model | tall, pink hair, white wide conical hat with black feather band, light-green layered hoop dress with red eyespots, blue teardrops under eyes, blue lips/nails |
| Witches ×12 + named | witch hats of many styles; Elvira (light-blue dress + flowered hat), Samantha (green long coat + brown hat), Akimo |
| Dominante | orange hair in a knot, blue hat, violet dress, cloak, wand |
| Security Golem | small round floating creature, mossy wood body, one glowing eye, leaf ears; giant version: tall mossy root-stone golem |
| Crows | black birds |
| Fana / Salamander | pink wavy hair, forehead purple jewel + red tattoo, third eye; Salamander orange-scaled mini dragon, monstrous variant with black stripe & dark claws |
| Mars / Ladros | Mars: light-purple spiky hair, 3 turquoise forehead stones + chest stone; Ladros: blond, black sclera, red irises, 3 red forehead stones + sternum stone |
| Blocks | giant witch log (dark, mossy, knotted), witch leaves, rope bridge, stag-skull brazier, eyespot banner, blood pool/crucifix (translucent red) |
| Sounds | crow flock, golem chirp/alarm, broom whoosh, blood squelch, Salamander roar, wildfire crackle |

---

## 10. Build order

1. Dimension JSONs + biome + `GiantWitchTreeFeature` → `/execute in nusmp:witches_forest run tp @s 0 120 300` and look around.
2. Core builder (flatten, wall, gate, secret passage, great tree, palace, throne room).
3. Village trees, treehouses, bridges, walkways, landing pads.
4. Entry (gate structure / command) + Witch's Leave + Intruder rule + You-Be-Gone Cloak + broom.
5. Witches, Dominante, crows, Security Golems (+ giant).
6. Witch Queen services (Blood Cocoon etc.) + quest 1-3.
7. Double Invasion event + Fana/Salamander, Mars, Ladros, soldiers/mages + block-restore log.
8. Betrayal + Red Thread of Fate + Magic Stone (Forest) + quest 5.
9. Queen's Trial boss, side quests, Dorothy succession.

---

## 11. Boss & elite drops (grimoires, weapons, relics) — based on each enemy

Same system as the Seabed pack §13: **per-fighter rolls** for anyone who dealt ≥ 5% of the boss's HP, **pity mask** on "pick one" lists, loot straight into the inventory. Grimoires via `GrimoireItem.createCanon(CanonBook)` tagged `BossDrop:1`. The binding rules (first grimoire or Trophy Grimoire with one guest page) and the `BossLoot.drop` helper code are in `../seabed_temple/SEABED_TEMPLE_MASTER.md` §13.4-13.5. Use the same file.

### 11.1 Ursula Bloodlord — Witch Queen (Blood Magic)
| Drop | Chance | What it does |
|---|---|---|
| **Witch Queen's Grimoire** (three-leaf, crimson/black, Blood Magic) | 10% per fighter, guaranteed first server kill | Blood book (`BOOK_BLOOD`), Queen's look |
| **Lifeblood Scythe** (`MagicWeaponItem.Kind.LIFEBLOOD_SCYTHE`, NETHERITE, +6, −3.0) | pick-1 | Ability **Blood Reap**: 5-block sweeping arc, heals you 25% of damage dealt; costs 2 HP to use |
| **Crimson Crucifix** (relic) | pick-1 | use: impale the targeted foe with a blood crucifix, rooting it 3 s + Wither I (canon crucifix binding), 45 s cd |
| **Puppet Thread Ring** (relic, carried) | pick-1 | once per 2 min, your hit on a foe below 30% HP makes it fight for you 5 s (Puppet Bloodflow; players: forced to attack their nearest ally 2 s) |
| **Queen's Hat** (cosmetic helmet, big witch hat) | 30% | +1 armor, Night Vision in the forest |
| **Witch Queen's Blood Vial** | guaranteed ×1 | consumable: full heal + clears curses; or re-roll your grimoire's magic once at the throne (canon: the Queen controls magic and could heal Asta) |
| **Blood Magic grimoire page** | 50% | +1 mastery page for Blood books |

### 11.2 Double Invasion bosses
| Boss | Drops |
|---|---|
| **Fana** (Third Eye, Fire Spirit Salamander) | **Fana's Grimoire** (FLAME, three-leaf, black w/ purple stone, 12%); pick-1: **Salamander Charm** (relic: summons a small fire salamander familiar for 60 s that breathes fire on your target, 3 min cd) · **Hatred Flame Staff** (`Kind.SALAMANDER_STAFF`, ranged: Salamander's Breath, 10-block fire cone) · **Fana's Mage Stone** (relic, forehead slot/curio: +15% fire damage, Fire Resistance; if you're hit by Water Magic you lose it for 10 s). **Fire-spirit ember** ×2 (crafting) |
| **Ladros** (Eight Shining Generals, Mana Absorption) | **Ladros' Mage Stone** (relic, already §4.7): **Mana Absorption Shield**. Use: for 4 s absorb all magic damage, then **Expel** it as a beam (stored × 1.0, cap 60). Over 150 stored = Overload: you're stunned 2 s instead (canon weakness). Pick-1: **Diamond General's Gauntlets** (`Kind.REINFORCED_GAUNTLETS`, +5: Reinforcement Punch, knockback 8) · **Generals' Sniper Wand** (Magic Bullet sniper shot, 40 blocks, 14 dmg, 6 s cd). **Ladros' Grimoire** (Reinforcement, Diamond cover, 10%) |
| **Mars** (if he switched sides he **doesn't drop**; he gives a gift instead) | Defeated hostile: **Mars' Grimoire** (`CanonBook.MARS` already exists, 10%) + pick-1 **Talos Greatsword** (`Kind.TALOS_GREATSWORD`, NETHERITE +7, −3.2: Mineral Spike line, 12 blocks) · **Diamond Mineral Shield** (offhand: blocks 1 magic hit per 10 s completely). Allied: gift **Mineral Shield** only + Diamond Kingdom reputation |
| **Domina** (Dominante Code; only if you fight her in the Ladros hostage branch, otherwise friendly) | **Domina's Wand** (Magic Bullet ×3 burst) + **Broom of Domina** (rideable flying broom 60 s, 5 min cd) |
| **EotMS Mage / Diamond Soldier** (elites) | 5%: random elemental grimoire page; 10%: **Midnight Sun robe** / **Diamond soldier helm** (cosmetics); witch reputation +2 per kill during the Invasion |
| **Security Golem** (if you anger the forest) | Golem Core (crafting), 3% **Golem Heart** relic (summon a guard golem 60 s) |

### 11.3 New `CanonBook` entries
```java
// Witches' Forest (append)
URSULA("Ursula Bloodlord", "THREE_LEAF", "BLOOD", 0x5A0A14, 0x1A0A0A, 0xC01020, null),          // Witch Queen
FANA("Fana", "THREE_LEAF", "FLAME", 0x2A1A3A, 0xD04A2A, 0x8A40C0, BookMotif.TATTERED),            // EotMS, Third Eye
LADROS("Ladros", "DIAMOND", "REINFORCEMENT", 0xE8E8F0, 0xA01818, 0, null),                       // Eight Shining Generals
DOMINANTE("Dominante Code", "THREE_LEAF", "FLAME", 0x3A2A4A, 0xD8C0E8, 0, null),                // wiki: her magic is unnamed; FLAME is placeholder
```
(`MARS` already exists in `CanonBook`.)

### 11.4 New weapon kinds to add to `MagicWeaponItem.Kind`
`LIFEBLOOD_SCYTHE, SALAMANDER_STAFF, REINFORCED_GAUNTLETS, TALOS_GREATSWORD`. Same constructor pattern as the others; register in `NUItems`; abilities in the `use` switch. Textures: scythe = blood-red crystal blade on a black haft; staff = charred wood with a salamander skull; gauntlets = white-gold Diamond plates with red stones; greatsword = rough diamond/mineral slab.

### 11.5 Hook-up
In each boss's `die(DamageSource)` (server): `BossLoot.drop(this, damageLog, WitchLoot.URSULA)` (etc.). `damageLog` is filled in `actuallyHurt` with the attacking player's UUID. Ladros "survives" in canon: when his HP hits 0 he teleports out with a line instead of dying, **after** `BossLoot.drop` runs.


---

<!-- ===== game_magic/GAME_MAGIC_MASTER.md ===== -->

# Game Magic (遊戯魔法 *Yūgi Mahō*) — Full Layout for the Black Clover Tensura Addon (`nusmp`)

Files in this pack:

| File | What it is |
|---|---|
| `GAME_MAGIC_MASTER.md` | **This file**: everything canon says about Game Magic, every spell and unnamed ability, its rules and limits, what your mod's current `book/GameBook.java` gets right/wrong, and a canon-faithful redesign with code. |
| `GAME_MAGIC_WIKI_REFERENCE.md` | Raw wiki text (Game Magic, Monster Toy, Temple Shuffle, Gifso, Temple Battle Royale, Seabed Temple, chapters 55-74, episodes 38-51, the anime-only Seabed episodes 136-138, Henry/Recombination comparison, Dice Magic for contrast). |
| `refs/` + `index.json` | 21 images (Gifso, his grimoire, Monster Toy, Temple Shuffle, the projection screens, the game). Reference only. |

Related pack: `../seabed_temple/` (the dimension where the game is played, the priests, the Battle Royale event). This file is about **the magic itself** so a player or NPC can use it anywhere.

Source: Black Clover Fandom wiki (CC BY-SA 3.0), fetched 2026-12-09. **Canon really only has one user and two named spells.** Everything else below is either an *unnamed ability shown in the story* (marked **[shown]**) or a **[MOD]** extension built from those rules.

---

## 1. Canon — what Game Magic is

**Definition (wiki):** a magic attribute that lets the user **oversee and manipulate events within a certain area**, as if it were a game.

**Only user:** **Gifso**, High Priest of the **Seabed Temple** (88 years old, 150 cm; three-leaf-clover grimoire "containing various game-based spells"; Senior-Magic-Knight-level mana; mana sense strong enough to **read thoughts**; loves games, jokes, seafood carpaccio). *Note: your `GameBook.java` javadoc says "Gifso of the Spade Kingdom". That's wrong; he lives in the Seabed Temple, an independent undersea Grand Magic Zone east of the Clover Kingdom.*

### 1.1 Core properties (all canon)
| # | Property | Source |
|---|---|---|
| P1 | **Oversee & manipulate events inside a designated game area** ("playground") | Game Magic page, ch 60 |
| P2 | Can be used **without a grimoire**, but full power needs the **spells in the grimoire** | Game Magic page |
| P3 | **Teleport any target to any location inside the game area** | Game Magic page, ch 60 (Temple Shuffle) |
| P4 | **Create obstacles, e.g. large monsters** (Monster Toy) | Game Magic page, ch 61 |
| P5 | **Watch the whole area through many magic projections** (Gifso sits in front of a wall of screens with Yami and treats) | ch 60, image *High Priest monitors Black Bull* |
| P6 | **Requires preparation of the place:** the user must be **familiar with it and have poured great amounts of magic into it** over time (the Seabed Temple is Gifso's board) | ch 140 / ep 90 (Gauche compares Henry moving the Black Bulls' base to Gifso's Game Magic) |
| P7 | **The user writes the rules and can change rules and conditions mid-game** (he changed the rules to "no time limit, defeat the invaders, win a wish") | Temple Shuffle page; ch 63 |
| P8 | **The user cannot end a game early.** Rules bind the caster too | Temple Shuffle page; ch 63 ("impossible to end the game because of the rules of his magic") |
| P9 | **Players cannot leave the playground until the game is over.** Even Finral's Spatial Magic can't take him out | ch 61 |
| P10 | **The caster can exclude someone** who is "too strong" (Yami) and keep them in the spectator room. The rules then stop that spectator from joining (Yami wasn't allowed to go fight Vetto: "against the rules of the game") | ch 60, ch 63 |
| P11 | **The caster interferes to keep it fun** (sends monsters at players; Yami even suggests a scarier fish) | ch 60-61 |
| P12 | **Rules define what counts as defeat:** "falling asleep is the same as being knocked out" | ch 61 |
| P13 | **Score is tracked** (Black Bulls led 8:4) | ch 62 |
| P14 | **Voice relay:** Gifso let Yami speak to every player through the game; Gifso then announced the rule change to everyone | ch 63 |
| P15 | **Reward:** winners get **any wish within the high priest's power** | Seabed Temple page, ch 73 |
| P16 | **Fake limbs** — Gifso made Kiato a **prosthetic leg** after Vetto tore his leg off (Kiato promises to dance on it) | Gifso page ("can even create fake limbs"), ch 74 |
| P17 | **Weakness:** it's a game, not a fortress. Outside power can break in (Vetto smashed into the temple and the playground), and a third party's **Spatial Magic** (Abari's Different Dimension Sphere) trapped the caster himself | ch 62-63 |

### 1.2 Named spells (the only two in canon)

#### Monster Toy (怪魚玩具 *Monsutā Toi*, lit. "monster fish toy") — Offensive, long-range
- **Effect:** the user **manifests a large monstrous fish** to attack a target. **Several can be made at once.**
- **Shown uses:**
  1. Entrance test: a giant fish attacks the Black Bulls as they enter; Luck, Magna and Gauche kill it easily.
  2. In-game interference: a fish **swallows Finral** (he escapes with Spatial Magic) and chases him.
  3. Gifso **rides** a Monster Toy to reach his grandchildren after Vetto's defeat ("riding a monster toy").
  4. Desperate defence: **two** fish sent at Vetto to save Kahono; Vetto destroys them instantly.
- **Look:** big cartoonish deep-sea fish, toothy, toy-like (see `refs/Monster_Toy.jpg`).
- **Limits shown:** strong enough to threaten mid-rank knights, nowhere near a Third-Eye-level foe.

#### Temple Shuffle (海底神殿大変革 *Tenpuru Shaffuru*, lit. "great seabed-temple transformation") — Supplementary
- **Effect:** with an open grimoire the user **raises his arms and summons a number of individuals** (he summoned **nine priests**), then **transports them along with an equal number of others** (the nine Black Bulls: Yami excluded) **to random locations** inside the game area.
- **Rules clause:** while the game runs, the user **can create the rules and alter conditions but cannot end the game early**.
- So Temple Shuffle is the spell that **starts a game**: it gathers the home team, matches them 1-for-1 with the visitors, scatters everyone, and the rules switch on.

### 1.3 Unnamed abilities shown [shown]
| Ability | What happens in canon |
|---|---|
| **Projection Screens** | a room of floating screens showing every fight live; the caster and guests watch |
| **Playground Lock** | nobody inside can leave the game area until it ends (P9) |
| **Spectator Box** | the excluded strong player is held with the caster and can't join (P10) |
| **Rule Decree** | announce/alter rules mid-game (P7); bound by them himself (P8) |
| **Game Voice** | speak to every player through the magic (P14) |
| **Scoreboard** | keeps the count of knock-outs (P13) |
| **Wish** | the prize: anything within the caster's power (P15) |
| **Toy Prosthesis** | build a working fake limb (P16) |
| **Thought Sight** | not Game Magic itself but his family's mana sense: he reads what visitors want (they want the stone) |

### 1.4 How it differs from look-alikes (so the mod doesn't mix them)
| Magic | Difference |
|---|---|
| **Dice Magic** (your `DiceBook`, "Fortune") | luck/rolls. **Game Magic is rules/referee/board**, not dice. Keep D&D dice rolls in Dice Magic |
| **Recombination Magic** (Henry, moves the Black Bulls' base) | Gauche compares it to Game Magic: both control a place you've soaked in your mana for a long time. Henry reshapes rooms; Gifso runs events |
| **Legion Magic: Gehenna Game** (Princia, chess pieces) | summons chess soldiers; it's a "game" name only |
| **Painting: God's Game / Sirène's Game** (Rill) | names only, unrelated |

---

## 2. Your current `book/GameBook.java` vs canon

| Current page | Verdict | Fix |
|---|---|---|
| **Game Board** (16-block board, 2 min, saving-throw blessings/curses every 10 s, +50% spells on it) | ✅ Board = canon P1/P6 idea. ❌ Saving throws / blessings are Dice Magic flavour | Keep the board, but make it **prepared ground**: it gets stronger the longer you own it (P6), and replace the d20 tick with **rules** (§3.2) |
| **Monster Toy** (d20 size roll → painted knight/beast/giant construct) | ⚠️ canon is a **monster fish**, several at once, rideable | Spawn `MonsterToyEntity` fish (1-3 by tier), no dice; add **Ride** mode |
| **Temple Shuffle** (foes randomly moved on the board, allies pulled close) | ⚠️ close. Canon: **summon your team and pair them 1:1 with foes, scatter everyone, start the game + lock** | Make it the game-start spell: summon allies (tamed/party/NPC minions), pair each with a foe, scatter pairs to separate board "rooms", lock the board |
| **Initiative** (d20 vs d20, beaten foes lose a turn) | ❌ Dice Magic | Replace with **Rule Decree** |
| **Dungeon Master's Verdict** (DC 12 saves, 4d6 lightning) | ❌ Dice Magic + D&D | Replace signature with **Playground Lock / Grand Game** (§3.6) |
| **Trap Squares** | ⚠️ not canon, but fits P4 "obstacles" | Keep as **Obstacle Course** (renamed), no dice |
| Javadoc "Gifso of the Spade Kingdom" | ❌ | "Gifso, High Priest of the Seabed Temple" |

---

## 3. Redesign: canon-faithful Game Magic for the mod

Design idea: **you are the Game Master**. You prepare a **board** (your territory), start a **game** on it, write **rules** that bind *everyone including you*, watch through **screens**, throw **Monster Toys** in, and the game pays out when it ends. Strong where prepared, weak elsewhere (canon P6/P17).

### 3.1 Spell list

| Tier | Page id | Name | Canon basis | Cooldown |
|---|---|---|---|---|
| starter | `game_board` | **Playground** (prepare a board) | P1, P6 | 60 s |
| starter | `monster_toy` | **Monster Toy** | named spell | 25 s |
| mid | `temple_shuffle` | **Temple Shuffle** | named spell | 40 s |
| mid | `rule_decree` | **Rule Decree** | P7, P8, P12 | 20 s |
| mid | `projection` | **Projection Screens** | P5, P14 | 30 s |
| mid | `obstacle_course` | **Obstacle Course** (was Trap Squares) | P4 | 30 s |
| signature | `grand_game` | **Grand Game: Battle Royale** | P7-P10, P13, P15 | 120 s |
| passive | — | **Home Ground** (board attunement) | P6 | — |
| utility | `toy_prosthesis` | **Toy Prosthesis** | P16 | 10 min |

### 3.2 Playground (prepare the board)
- Cast where you stand: a **radius-16 board** (r 24 at high EP) of faint golden grid lines (`VfxShape.GAME_BOARD`), lasting **5 min**, then it **fades but stays "attuned"** (P6).
- **Attunement (Home Ground passive):** every board you place at a spot adds **attunement** to that chunk (stored in `SavedData`, +1 per minute you're on it, max 100). Your Game spells inside an attuned area are stronger:  
  `power = 1.0 + 0.5 × attunement/100` (so a long-held home base = +50%, matching your current +50% board bonus but *earned*).  
  An unprepared field (attunement 0) gives ×0.75 (canon: the magic needs a familiar, mana-soaked place).
- **Board facts every other spell reads:** centre, radius, owner, live rules, team lists, score, locked or not.
- **Never** does damage itself.

### 3.3 Monster Toy
- Summons **Monster Toy fish** in front of you: `MonsterToyEntity` (flying "swimming" fish, toy-like, 2.4×1.6, bite + charge).
  - EP tiers: low = 1 fish (60 HP, 6 dmg), mid = 2, high = 3 (canon: "multiple simultaneously").
  - On **your board**: fish get the attunement multiplier and **can swallow** a target (canon Finral): the victim is held inside the fish for up to 3 s (or until they deal 20% of its HP), taking 2 dmg/s. Players with a teleport/spatial skill can blink out early (canon Finral).
- **Mode 2 — Ride:** summon one big fish and mount it (canon: Gifso riding to his grandkids). It swims through air and water, speed ×1.6, lasts 60 s.
- Lifetime 45 s; despawn into toy confetti (bubble + note particles).

### 3.4 Temple Shuffle — start the game
Needs your board.
1. **Summon your team** (canon "summons a number of individuals"): every ally you own/party with within 48 blocks (tamed pets, your summons, party members, allied NPCs) is pulled onto the board. Count = **N**.
2. **Pick N foes** on or near the board (nearest first; bosses excluded unless you out-EP them ×2).
3. **Pair them 1:1** and **scatter each pair to a random spot** on the board, at least 8 blocks from other pairs (canon "transports them along with an equal number of others to random locations").
4. Everyone else on the board stays put.
5. Turns on the **Playground Lock** for the game's duration (§3.5 rule R1).
6. Leftover foes (more foes than allies) get no partner and are fair game for Monster Toys.
- Without allies (N = 0): degrades to your current behaviour, foes scattered randomly. That is still canon-compatible (P3 "teleport any target anywhere inside the area").

### 3.5 Rule Decree (write and change rules)
Opens a radial menu (or cycles with mode key) of **rules**; up to **3 active** at once on your board. Canon: **rules bind the caster too**, and **you can't end a game early**, so each rule has a symmetric cost.

| Rule | Effect on everyone on the board (including you) | Canon link |
|---|---|---|
| **R1 Playground Lock** | nobody can leave the board: walking out is blocked by the edge (push back), teleports out (ender pearl, chorus, Spatial skills, `/tp` by non-ops excluded) are cancelled. Lasts until the game ends; **you can't lift it early** | P9, P8 |
| **R2 Sleep Is Defeat** | anyone who gets Sleep/Blindness+Slowness ≥ 3 s or would die is **knocked out of the game** instead: set to 1 HP, teleported to the spectator box, can't re-enter | P12 |
| **R3 Time Limit** (1-10 min) | when time is up the side with the higher score wins. Cancelling it later (canon "no time limit") is allowed once per game | P7, P63 |
| **R4 No Flying** | creative-style flight, elytra and levitation off for all | [MOD] |
| **R5 Melee Only / Magic Only** | the other damage type is reduced 80% for everyone | [MOD] |
| **R6 Too Strong to Play** | anyone whose EP > 3× the caster's is moved to the **spectator box** and **can't attack** while the game runs (but in exchange can't be attacked either) | P10 (Yami) |
| **R7 New Objective** | change the win condition: "defeat target X" (pick an entity), "survive N seconds", "reach square S" | P7 (Vetto rule change) |
- **Changing a rule mid-game** costs mana and **announces it to all players** (title text + Game Voice).
- **Hard limits** (so it isn't broken): rules can't directly deal damage, can't target outside the board, and can't stop a **boss** from attacking (bosses ignore R4-R6; they *are* locked by R1 only if their EP ≤ yours, like canon: Vetto just smashed in).
- **Anti-Magic** users can cut a hole in the Lock (3 s gap) and ignore R4-R6; Spatial users of higher EP than you can break R1 (canon: Abari trapped *Gifso*).

### 3.6 Projection Screens
- Spawns floating **screen panels** (display entities) around you, one per player in the game (up to 9), each showing that player's name, HP bar and **a live view**:
  - Cheap version: the panel shows a particle "silhouette" + HP/score text.
  - Full version: client-side render-to-texture camera from that entity (like a map/camera mod; optional, see §4.6).
- **Mode 2 — Game Voice:** your next chat line (or a preset line) is broadcast as a title to everyone on the board (canon: Yami's message, Gifso's rule change).
- **Mode 3 — Spectate:** swap your camera to a chosen player for 10 s (`ServerPlayer.setCamera`).

### 3.7 Obstacle Course (was Trap Squares)
Places **6 obstacles** on random board squares; each is one of: **snare square** (your current trap: slow + small damage), **fish hole** (a Monster Toy bursts out when stepped on), **wall** (3×3 temple-stone wall rises for 10 s), **current** (pushes in a direction, canon undersea current), **bubble** (levitation 2 s). Only you see them (client highlight for owner).

### 3.8 Grand Game: Battle Royale (signature)
A full canon-style game in one cast, **needs an attuned board ≥ 40**:
1. Auto-casts **Temple Shuffle**, **Playground Lock**, **Sleep Is Defeat**, a **5-min Time Limit**.
2. Shows a **scoreboard** (sidebar `Objective`): Home vs Visitors, knock-outs (canon 8:4).
3. You go to the **spectator box** (a floating platform above the board) with any R6 players: **you can't be attacked but can't attack** (canon: Gifso watches). You **may** keep casting Monster Toy, Obstacle Course and Rule Decree into the board (canon "I'll interfere to keep it fun").
4. Ends when one side has no players left, time runs out, or the objective is met. **You can't end it early.** If you log out or die (someone broke in), it ends as a **draw**.
5. **Wish:** each winner gets **one wish** within *your* power (scaled to your EP):  
   full heal + cleanse; one item from a loot table chosen by tier; your **blessing** (Strength II + Speed II, 3 min); or **Toy Prosthesis** for free.  
   If **your** team wins, you get the wish instead (canon: a priest who wins gets to go to the surface).

### 3.9 Toy Prosthesis (utility)
Canon P16. Target an ally (or yourself) with a **lost-limb / maimed** status (Tensura has limb-loss / Fragility style states. Hook whatever your mod uses; otherwise: below 30% max HP from a single hit) → for 20 min they get **Toy Limb**: removes movement/attack penalties from that injury, +1 armor, and a cosmetic toy-joint model on the arm/leg. On Kiato in the Seabed pack this is permanent.

### 3.10 Numbers summary
| Spell | Mana (magicules) | Base effect | Scales with |
|---|---|---|---|
| Playground | 400 | r16 board, 5 min | EP → r24; attunement |
| Monster Toy | 250 | 1-3 fish, 60 HP / 6 dmg each | EP, attunement |
| Temple Shuffle | 500 | pairs N allies with N foes | — |
| Rule Decree | 150 per rule (300 to change mid-game) | 1 rule | max 3 rules |
| Projection | 100 | 9 screens, 60 s | — |
| Obstacle Course | 200 | 6 obstacles, 60 s | attunement → 9 |
| Grand Game | 1200 | full game 5 min | attunement ≥ 40 needed |
| Toy Prosthesis | 600 | 20 min Toy Limb | — |

---

## 4. Code (fits your existing `GrimoireBook` framework)

Uses only helpers that already exist in your repo: `BookPage.starter/mid/signature(...).withCooldown`, `GrimoireBook.aim/around/fail`, `b.hurtAs`, `SpellRuntime.zone/later`, `VfxSpawn.send`, `VfxShape.GAME_BOARD/SPATIAL_RIFT`, `EnergyBridge.modifier/scale/effect`. New pieces are marked **NEW**.

### 4.1 Page list (replace in `GameBook`)
```java
/**
 * Game Magic (Gifso, High Priest of the Seabed Temple): oversee and manipulate events inside a prepared area like a game.
 * Prepared ground (attunement) makes it strong; rules bind everyone including the caster; a game cannot be ended early.
 */
private final List<BookPage> pages = List.of(
        BookPage.starter("game_board", "Playground", GameBook::board).withCooldown(1200),
        BookPage.starter("monster_toy", "Monster Toy", GameBook::monsterToy).withCooldown(500),
        BookPage.mid("temple_shuffle", "Temple Shuffle", GameBook::templeShuffle).withCooldown(800),
        BookPage.mid("rule_decree", "Rule Decree", GameBook::ruleDecree).withCooldown(400),
        BookPage.mid("projection", "Projection Screens", GameBook::projection).withCooldown(600),
        BookPage.mid("obstacle_course", "Obstacle Course", GameBook::traps).withCooldown(600),
        BookPage.signature("grand_game", "Grand Game: Battle Royale", GameBook::grandGame).withCooldown(2400));
```
`initiative` and `verdict` move to `DiceBook` (they're dice mechanics) or get deleted.

### 4.2 Game state (NEW `book/game/GameState.java`)
```java
package com.newuniverse.nusmp.book.game;

import net.minecraft.world.phys.Vec3;
import java.util.*;

/** One live game on one caster's board. Server-side only; held in GameRegistry by caster UUID. */
public final class GameState {
    public enum Rule { LOCK, SLEEP_IS_DEFEAT, TIME_LIMIT, NO_FLYING, MELEE_ONLY, MAGIC_ONLY, TOO_STRONG, OBJECTIVE }

    public final UUID gm;
    public final String dim;
    public final Vec3 centre;
    public final double radius;
    public final EnumSet<Rule> rules = EnumSet.noneOf(Rule.class);
    public final Set<UUID> home = new HashSet<>(), visitors = new HashSet<>(), out = new HashSet<>(), spectators = new HashSet<>();
    public int homeScore, visitorScore;
    public long endsAt = Long.MAX_VALUE;   // TIME_LIMIT; MAX = no limit
    public boolean timeLimitCancelled;      // canon: "no time limit" may be decreed once
    public UUID objectiveTarget;            // OBJECTIVE: defeat this entity
    public boolean running;

    public GameState(UUID gm, String dim, Vec3 centre, double radius) { this.gm = gm; this.dim = dim; this.centre = centre; this.radius = radius; }

    public boolean inside(Vec3 p) { return p.distanceToSqr(centre) <= radius * radius; }
    public boolean player(UUID id) { return (home.contains(id) || visitors.contains(id)) && !out.contains(id); }
    public int maxRules() { return 3; }
}
```
`GameRegistry` = `Map<UUID, GameState>` + lookup "which game contains this position" (iterate; there are only a few live games).

### 4.3 Attunement (NEW `book/game/Attunement.java`)
```java
/** Canon: Game Magic needs a place the user knows and has poured magic into. Stored per chunk per caster. */
public final class Attunement extends net.minecraft.world.level.saveddata.SavedData {
    private final Map<Long, Map<UUID, Integer>> byChunk = new HashMap<>();   // chunk key → caster → 0..100

    public int get(UUID caster, net.minecraft.world.level.ChunkPos c) { return byChunk.getOrDefault(c.toLong(), Map.of()).getOrDefault(caster, 0); }
    public void add(UUID caster, net.minecraft.world.level.ChunkPos c, int n) {
        byChunk.computeIfAbsent(c.toLong(), k -> new HashMap<>()).merge(caster, n, (a, b) -> Math.min(100, a + b)); setDirty();
    }
    /** 0 → ×0.75 (unprepared ground), 100 → ×1.5 (home ground). */
    public static float multiplier(int att) { return 0.75f + 0.75f * att / 100f; }
    // save/load: ListTag of {chunk:long, caster:UUID, v:int}; get via level.getDataStorage().computeIfAbsent(new Factory<>(...), "nusmp_game_attunement")
}
```
In `board(...)`'s `SpellRuntime.zone` tick (every 1200 ticks while the caster stands on the board): `Attunement.get(level).add(p.getUUID(), new ChunkPos(p.blockPosition()), 1)`. Replace `boardBonus` with:
```java
static float boardBonus(ServerPlayer p, Vec3 at) {
    int att = Attunement.get(p.serverLevel()).get(p.getUUID(), new net.minecraft.world.level.ChunkPos(net.minecraft.core.BlockPos.containing(at)));
    return Attunement.multiplier(att);
}
```

### 4.4 Temple Shuffle (pairs, scatter, lock)
```java
static boolean templeShuffle(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    Vec3 bc = board(p);
    if (bc == null) { fail(p, "Temple Shuffle needs your Playground (cast it first)."); return false; }
    ServerLevel level = p.serverLevel();
    // 1. the home team: your allies within 48 (party, tamed, summons, allied NPCs)
    List<LivingEntity> home = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48),
            e -> e != p && e.isAlive() && (e.isAlliedTo(p) || (e instanceof net.minecraft.world.entity.OwnableEntity o && p.getUUID().equals(o.getOwnerUUID()))));
    // 2. the same number of foes, nearest to the board first
    List<LivingEntity> foes = new ArrayList<>(GrimoireBook.around(p, bc, BOARD_R + 8));
    foes.removeIf(e -> com.newuniverse.nusmp.balance.BalanceLaw.isBoss(e) && EnergyBridge.modifier(p) < 10);
    foes.sort(Comparator.comparingDouble(e -> e.distanceToSqr(bc)));
    int n = Math.min(home.size(), foes.size());
    GameState g = GameRegistry.startOrGet(p, bc, BOARD_R);
    g.rules.add(GameState.Rule.LOCK);                                   // the game is on: nobody leaves
    List<Vec3> spots = scatterSpots(level, bc, Math.max(n, 1) + foes.size(), 8.0, p.getRandom());
    int s = 0;
    for (int k = 0; k < n; k++) {                                        // 3. pairs, each to its own spot
        Vec3 at = spots.get(s++);
        warp(level, home.get(k), at.add(1.5, 0, 0)); g.home.add(home.get(k).getUUID());
        warp(level, foes.get(k), at.add(-1.5, 0, 0)); g.visitors.add(foes.get(k).getUUID());
    }
    for (int k = n; k < foes.size(); k++) { warp(level, foes.get(k), spots.get(s++)); g.visitors.add(foes.get(k).getUUID()); }   // unpaired
    g.home.add(p.getUUID());
    GameVoice.broadcast(g, level, "Temple Shuffle! " + n + " pairs. No one leaves until the game is over!");
    return true;
}
```
`scatterSpots` = random points on the board at the board's ground level (reuse your heightmap check `Math.abs(top.getY() - bc.y) <= 6`), at least `minGap` apart; `warp` = your existing `SPATIAL_RIFT` VFX + `teleportTo`.

### 4.5 Rules enforcement (NEW `book/game/GameRules.java`, NeoForge event subscriber)
```java
@EventBusSubscriber(modid = NUSMP.MODID)
public final class GameRules {
    // R1 Playground Lock: block walking out + cancel teleports out
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        GameState g = GameRegistry.containing(p); if (g == null || !g.rules.contains(GameState.Rule.LOCK) || !g.player(p.getUUID())) return;
        Vec3 d = p.position().subtract(g.centre);
        double r = Math.sqrt(d.x * d.x + d.z * d.z);
        if (r > g.radius - 0.5) {                                       // push back in at the edge
            Vec3 in = new Vec3(-d.x / r, 0.15, -d.z / r).scale(0.6);
            p.setDeltaMovement(in); p.hurtMarked = true;
            p.displayClientMessage(Component.literal("You can't leave the playground until the game is over!").withStyle(ChatFormatting.GOLD), true);
        }
        if (g.rules.contains(GameState.Rule.NO_FLYING) && !p.isCreative()) { p.stopFallFlying(); p.removeEffect(MobEffects.LEVITATION); }
    }
    @SubscribeEvent public static void teleport(EntityTeleportEvent e) {
        GameState g = GameRegistry.containing(e.getEntity());
        if (g == null || !g.rules.contains(GameState.Rule.LOCK) || !g.player(e.getEntity().getUUID())) return;
        if (!g.inside(new Vec3(e.getTargetX(), e.getTargetY(), e.getTargetZ())) && !GameRegistry.isOurWarp()) e.setCanceled(true);
    }
    // R2 Sleep Is Defeat + knock-outs instead of deaths; score
    @SubscribeEvent public static void damage(LivingDamageEvent.Pre e) {
        LivingEntity v = e.getEntity(); GameState g = GameRegistry.containing(v);
        if (g == null || !g.running || !g.player(v.getUUID())) return;
        if (g.rules.contains(GameState.Rule.MELEE_ONLY) && AntiMagic.isMagic(e.getSource())) e.setNewDamage(e.getNewDamage() * 0.2f);
        if (g.rules.contains(GameState.Rule.MAGIC_ONLY) && !AntiMagic.isMagic(e.getSource())) e.setNewDamage(e.getNewDamage() * 0.2f);
        if (e.getNewDamage() >= v.getHealth()) { e.setNewDamage(v.getHealth() - 1f); GameRegistry.knockOut(g, v); }
    }
    // also in a 20-tick server tick: SLEEP_IS_DEFEAT → knockOut anyone with (Blindness && Slowness>=3) or your "sleep" status for >= 60 ticks;
    // TIME_LIMIT → end at g.endsAt; TOO_STRONG → move EP>3x players to spectators; OBJECTIVE → end when target dead.
}
```
`AntiMagic.isMagic(DamageSource)` already exists in your repo. `GameRegistry.knockOut` = 1 HP, add to `out`, +1 score for the other side, teleport to the spectator platform above the board, Glowing off, can't re-enter (R1 bounces them).

**Ending (P8):** `GameRegistry.end(g)` is called only by: time out, one side empty, objective met, caster gone. There is deliberately **no** "end game" button.

### 4.6 Projection Screens
```java
static boolean projection(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    GameState g = GameRegistry.owned(p);
    if (mode == 1) { GameVoice.prompt(p); return true; }                // next chat line → title for all players in g
    if (mode == 2) { return GameVoice.spectateNext(p, g, 200); }        // p.setCamera(target) for 10 s, then back
    List<LivingEntity> shown = g != null ? GameRegistry.livingPlayers(g, p.serverLevel()) : GrimoireBook.around(p, p.position(), 32);
    for (int k = 0; k < Math.min(9, shown.size()); k++) {
        double a = Math.PI * (0.25 + 0.5 * k / 8.0);                     // arc in front of the caster
        Vec3 at = p.getEyePosition().add(p.getLookAngle().yRot((float) (a - Math.PI / 2)).scale(3)).add(0, 0.6, 0);
        ScreenPanel.spawn(p.serverLevel(), at, p, shown.get(k), 1200);  // NEW: TextDisplay "Name ♥ 34/60" updated every 10 ticks + particle silhouette
    }
    return true;
}
```
`ScreenPanel` (NEW) = a `Display.TextDisplay` with background colour `0xC0102030`, billboard CENTER, updated every 10 ticks from the target's HP, plus a small dust-particle outline of the target drawn at the panel. A real live camera feed would need a client render-target; leave as an optional later upgrade.

### 4.7 Monster Toy (fish + ride)
```java
static boolean monsterToy(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    Vec3 at = GrimoireBook.aim(p, 16);
    float power = boardBonus(p, at) * EnergyBridge.scale(p);
    if (mode == 1) {                                                     // Ride (canon: Gifso rides a Monster Toy)
        MonsterToyEntity fish = MonsterToyEntity.spawn(p, p.position(), power, 1200, true);
        if (fish != null) p.startRiding(fish, true);
        return fish != null;
    }
    int count = EnergyBridge.modifier(p) >= 8 ? 3 : EnergyBridge.modifier(p) >= 4 ? 2 : 1;   // canon: several at once
    for (int k = 0; k < count; k++) {
        Vec3 spot = at.add(p.getRandom().nextGaussian() * 2, 0.5, p.getRandom().nextGaussian() * 2);
        SpellRuntime.later(p.serverLevel(), 10 + 6 * k, () -> MonsterToyEntity.spawn(p, spot, power, 900, false));
    }
    say(p, count == 1 ? "Monster Toy!" : "Monster Toy ×" + count + "!", ChatFormatting.GOLD);
    return true;
}
```
`MonsterToyEntity` (NEW, register in `NUEntities` as `monster_toy`, MONSTER category, 2.4×1.6): `FlyingMoveControl` "swimming through air", goals = owner's target → `MeleeAttackGoal`; `SwallowGoal` (on own board only, 8 s cooldown): if adjacent to target and target HP < 70%, `target.startRiding(this)` as a passenger hidden inside, 2 dmg/s, release after 60 ticks or when it takes 20% of max HP; `canAddPassenger` = 2 (rider + swallowed). Despawn: `remove()` + bubble/note particles. Attributes: 60 HP, 6 attack, 0.35 flying speed, multiplied by `power`.

### 4.8 Grand Game
```java
static boolean grandGame(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    Vec3 bc = board(p);
    if (bc == null) { fail(p, "Grand Game needs your Playground."); return false; }
    int att = Attunement.get(p.serverLevel()).get(p.getUUID(), new ChunkPos(BlockPos.containing(bc)));
    if (att < 40) { fail(p, "This ground isn't yours yet (attunement " + att + "/40). Play here more."); return false; }
    if (!templeShuffle(b, i, p, 0)) return false;
    GameState g = GameRegistry.owned(p);
    g.rules.addAll(EnumSet.of(GameState.Rule.LOCK, GameState.Rule.SLEEP_IS_DEFEAT, GameState.Rule.TIME_LIMIT, GameState.Rule.TOO_STRONG));
    g.endsAt = p.level().getGameTime() + 20 * 60 * 5;
    g.running = true;
    GameRegistry.toSpectatorBox(g, p);                                   // the GM watches: can't be hit, can't hit; can still cast Game pages
    GameScoreboard.show(g, p.serverLevel());                             // sidebar: Home / Visitors / time left
    GameVoice.broadcast(g, p.serverLevel(), "Let the Battle Royale begin! Winners get one wish within my power!");
    return true;
}
```
`GameRegistry.end(g)` → if a side won: open `WishScreen` (or chat buttons) for each winner, apply the chosen reward; restore spectators to the board; remove the sidebar.

### 4.9 Rule Decree
```java
static boolean ruleDecree(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    GameState g = GameRegistry.ownedOrBoard(p);
    if (g == null) { fail(p, "Rules need a Playground."); return false; }
    GameState.Rule r = GameState.Rule.values()[Math.floorMod(mode, GameState.Rule.values().length)];   // mode key cycles rules
    boolean midGame = g.running;
    if (r == GameState.Rule.TIME_LIMIT && g.rules.contains(r)) {         // canon: "no time limit!" (once)
        if (g.timeLimitCancelled) { fail(p, "You already lifted the time limit."); return false; }
        g.rules.remove(r); g.endsAt = Long.MAX_VALUE; g.timeLimitCancelled = true;
    } else if (r == GameState.Rule.LOCK && g.rules.contains(r)) {
        fail(p, "A game can't be ended early, not even by you."); return false;               // canon P8
    } else {
        if (g.rules.size() >= g.maxRules() && !g.rules.contains(r)) { fail(p, "Three rules at most."); return false; }
        if (!g.rules.remove(r)) g.rules.add(r);
    }
    if (midGame) EnergyBridge.effect(p, "magicule_drain", 1, 0);         // changing rules mid-game costs extra (hook your mana API)
    GameVoice.broadcast(g, p.serverLevel(), (midGame ? "RULE CHANGE! " : "Rule: ") + ruleText(r, g.rules.contains(r)));
    return true;
}
```

### 4.10 VFX / sound list (add to `VfxShape`)
`GAME_BOARD` (exists), `MONSTER_TOY_SPAWN` (toy confetti + bubbles from a glowing grimoire page), `TEMPLE_SHUFFLE` (golden card-shuffle swirl, then gold rift on each warp), `RULE_SCROLL` (a big golden scroll unrolls over the board with the rule's icon), `PLAYGROUND_WALL` (shimmering gold edge when someone is pushed back), `SCREEN_PANEL` (blue-framed window). Sounds: game-show jingle on start, whistle on knock-out, buzzer on rule change, bubble pop for Monster Toy.

### 4.11 Tests to add (your Lune-style headless rules or JUnit)
- Shuffle pairs: 3 allies + 5 foes → 3 pairs on distinct spots ≥ 8 apart, 2 unpaired foes, all inside radius.
- Lock: a teleport from inside to outside is cancelled; inside → inside allowed; GM's own warps allowed.
- Decree: removing LOCK while active fails; cancelling TIME_LIMIT works once.
- Attunement: 0 → ×0.75, 100 → ×1.5, clamps at 100.

---

## 5. Gifso as an NPC (quick reference; full version in the Seabed pack)
Doesn't fight with damage spells; plays the game. Invulnerable in his temple; runs a Grand Game with priests vs players; spectator box = his projection hall; interferes with Monster Toys every 45-90 s; can be trapped by a third party's Spatial barrier (canon). After the game: grants a wish, makes a **Toy Prosthesis** for anyone who lost a limb.

---

## 6. Expansion: more spells so Game Magic is a fun, full magic type [MOD]

Canon gives two spells and a set of rules, which isn't enough for a playable class. The spells below extend Gifso's ideas. Every one is **"you are the game master, the area is your board, things happen by rules"**. None use dice (dice stay in `DiceBook`). Each spell is themed on a **real playground/board/arcade game**, so players understand it instantly. Each one also has a clear counter.

### 6.1 The class fantasy and its 3 play styles
| Play style | Fantasy | Core spells |
|---|---|---|
| **Referee** (control) | lock the field, write rules, punish rule-breakers | Playground, Rule Decree, Red Card, Freeze Tag, Musical Chairs |
| **Toymaker** (summoner) | flood the board with toy monsters and obstacles | Monster Toy, Toy Box, Pinball Bumpers, Whack-a-Mole, Boss Stage |
| **Player One** (self-buff skirmisher) | play the game yourself with video-game powers | Extra Life, Save Point, Power-Up Block, Knight's Move, Speedrun |

### 6.2 Game Points (the resource that makes it a "game")
- Your book keeps a **Game Points (GP) score, 0-10**, shown on the action bar as `★★★☆☆…`.
- **Earn GP:** +1 when a foe on your board is hit by a Game spell, +2 when a foe is knocked out or dies on your board, +1 when a rule you set makes someone break it (Red Card / Musical Chairs), +1 every 20 s you stay on your attuned board.
- **Spend GP:** the stronger "finisher" versions of some spells (marked **GP x**) cost GP instead of extra mana. Resets to 0 when you leave your board for 30 s.
- This rewards *playing on your prepared ground*, which is the canon weakness/strength (P6).

### 6.3 Full spell list (unlock order = page order = mastery order)
Tiers use your existing `BookPage` factories: starter (8%, cd 4 s), mid (12%), zone (20%), signature (35%), daily.

| # | Page id | Name | Tier | What it does | Counter |
|---|---|---|---|---|---|
| 1 | `game_board` | **Playground** (canon) | starter | Prepare a board (§3.2). Builds attunement | — |
| 2 | `monster_toy` | **Monster Toy** (canon) | starter | 1-3 toy fish, swallow, ride mode (§3.3) | burst the fish; spatial blink out of the belly |
| 3 | `tag_youre_it` | **Tag, You're It!** | starter | Mark one foe "IT" (glowing gold crown, 8 s). Every ally hit on IT deals +25%, and IT can't see invisible allies. If IT hits *you* while marked, the mark jumps back onto the attacker's nearest ally (it's tag!). **GP 2:** IT also gets Slowness I | hit the caster to pass it back |
| 4 | `temple_shuffle` | **Temple Shuffle** (canon) | mid | Pairs + scatter + lock (§3.4) | none in-game (it's the start) |
| 5 | `rule_decree` | **Rule Decree** (canon) | mid | Write/change up to 3 rules (§3.5) | Anti-Magic cuts the lock; higher-EP spatial breaks it |
| 6 | `red_card` | **Red Card** | mid | Referee whistle. The **last foe who dealt damage on your board** gets a **Yellow Card**: Weakness I + "foul" mark 15 s. A second card within 15 s = **Red Card**: sent off, teleported to the board edge and silenced (can't cast) 4 s. **GP 3:** skip straight to red | stop attacking for 15 s |
| 7 | `freeze_tag` | **Freeze Tag** | mid | Throws a golden "tag" bolt. The first foe hit is **frozen in place** (can't move, can still cast and attack) for 3 s. Any of *their* allies touching them unfreezes them instantly | an ally walks over and taps them |
| 8 | `pinball_bumpers` | **Pinball Bumpers** | mid | 5 glowing round bumpers pop up on the board for 20 s. Touching one (anything, foes or projectiles) **bounces it away hard** (velocity ×1.8 off the bumper normal, 3 dmg). Two flippers at your feet: sneak to flip nearby foes into the air. Combo with Monster Toy fish | stay away from them; flying foes ignore |
| 9 | `knights_move` | **Knight's Move** | mid | You teleport in a chess **L-shape** (2 forward + 1 left/right by look direction; mode = which side). If you land next to a foe they're **"taken"**: 1.5× damage on your next hit within 2 s. Max 3 charges, 6 s recharge each | it's predictable: 8 landing squares |
| 10 | `obstacle_course` | **Obstacle Course** | mid | 6 hidden obstacles (§3.7) | step carefully; reveal with mana-sense skills |
| 11 | `extra_life` | **Extra Life** (1-UP) | mid | A green **1-UP mushroom-like token** floats over you or an ally for 60 s. The next lethal hit is cancelled: 30% HP + 1 s invulnerability + a coin sound. Only 1 active per player, 3 min recharge after it pops | burst damage before it's placed; Anti-Magic pops it |
| 12 | `power_up_block` | **Power-Up Block** | zone | Three **? blocks** hover over the board for 30 s. Anyone (ally or foe!) who jumps into one from below gets a random power-up for 10 s: Star (invulnerable, contact damage), Feather (slow fall + double jump), Mushroom (+50% size and reach), Flower (fireballs on attack), Coin (+2 GP if you, mana refund if ally), **Bomb** (if a foe: explodes on them). You get first pick: it's your game | foes can steal the boxes |
| 13 | `musical_chairs` | **Musical Chairs** | zone | Music plays for 6 s (note particles). Then **N-1 golden chairs** appear (N = number of foes on the board). When the music stops, every foe **not standing on a chair** in 2 s is **"out"**: Slowness IV + Silence 5 s + 1 GP each. Allies don't play | run to a chair |
| 14 | `whack_a_mole` | **Whack-a-Mole** | zone | 9 holes in a 3×3 grid in front of you. For 10 s, Monster Toy fish heads pop out of random holes and bite whoever stands on that hole (5 dmg, short stun). Your melee hits on a hole make a head pop *under the nearest foe* | stay off the grid |
| 15 | `red_light_green_light` | **Red Light, Green Light** | zone | A giant doll face appears over the board for 12 s. It cycles green 2-4 s / red 2 s. **Moving during red** (any foe with horizontal speed > 0.05) = shot by a golden beam (8 dmg + Slowness). Allies are safe | stand still on red |
| 16 | `save_point` | **Save Point** | starter (utility) | Plant a glowing save crystal (one at a time, lasts 5 min on your board). Cast again (mode 1) to **load**: teleport back to it and restore the HP you had when you saved if higher (max +40% max HP), 2 min cooldown on load | break the crystal (20 HP) |
| 17 | `speedrun` | **Speedrun** | mid | A timer starts above you (15 s). Speed II, Haste II, page cooldowns ×0.6 while it runs. Knock out a foe before it ends = "**New Record!**": +3 GP and refund half the mana. Fail = Slowness I 5 s ("Game Over") | survive 15 s |
| 18 | `hot_potato` | **Hot Potato** | mid | A ticking toy bomb sticks to a foe. It explodes after 5 s (20 dmg, r 3). Whoever carries it can **pass it** by touching another entity (punch). You can't catch it back: it bounces off you to the nearest foe | pass it to someone else (even their ally) |
| 19 | `toy_box` | **Toy Box** | zone | Opens a giant toy chest: 6 random toy minions for 25 s: wind-up soldier (melee), toy cannon (turret), spinning top (charges, knockback), jack-in-the-box (pops out at whoever opens a nearby door/approaches, fear 2 s), paper plane (flying scout, reveals invisible), teddy bear (tank, taunt). **GP 5:** 9 toys | AoE spells clear them |
| 20 | `boss_stage` | **Boss Stage** | signature | Turns your best Monster Toy into a **Boss Fish** (bossbar, ×4 HP, ×2 size, 3 attacks: belly flop AoE, bubble barrage, swallow). Lasts 40 s. Needs a Monster Toy alive. **GP 6** to give it a second phase | kill the fish; it's a big target |
| 21 | `grand_game` | **Grand Game: Battle Royale** (canon-based) | signature | Full game (§3.8) | out-EP the GM (Too Strong rule) |
| 22 | `game_over` | **GAME OVER** | signature (finisher) | **Costs all your GP (min 5).** Every foe on your board takes `GP × 6 % of their max HP` (bosses: half) as true damage, as a giant 8-bit "GAME OVER" banner falls. Then the board **resets**: your attunement on this chunk −20 (you spent the playground's stored mana) | leave the board before it's cast; keep the GM's GP low |
| 23 | `toy_prosthesis` | **Toy Prosthesis** (canon) | daily | §3.9 | — |
| 24 | `pause` | **Pause** | daily | Everything on your board **except you** freezes for 2 s (no movement, no projectiles: they hang in the air, mobs' AI stops). You may move but **can't attack** during Pause (rules bind you too). The "pause" menu overlay shows for players. Once per in-game day | Anti-Magic users and bosses aren't paused |

**Recommended starting loadout** (first unlocks): Playground → Monster Toy → Tag, You're It! → Temple Shuffle → Rule Decree → Red Card. Pick the rest from the play-style table.
**Removed from the current book:** Initiative and Dungeon Master's Verdict move to `DiceBook` (dice). If you don't want 24 pages in one book, ship pages 1-12 + 21 + 22 as the core and put the rest behind a **"Gifso's Game Collection"** item that adds pages 13-20 and 24 as extra modes (like your character-spell unlock gate in `GrimoireBook`).

### 6.4 Combos to make it feel good
- **Temple Shuffle → Red Light, Green Light**: foes land scattered and must move to regroup, so they eat red-light beams.
- **Pinball Bumpers + Monster Toy**: the fish bounce foes from bumper to bumper (+1 GP per bounce-hit).
- **Musical Chairs + Power-Up Block**: chairs under the ? blocks; whoever jumps for a power-up loses their chair.
- **Tag + Hot Potato**: whoever is IT gets the potato automatically when it's passed.
- **Save Point + Speedrun**: dive in with Speedrun, load your save if it goes wrong.
- **Boss Stage → GAME OVER**: farm GP with the boss fish, then cash out.

### 6.5 Balance rules (so it isn't oppressive in PvP)
- Every control effect (frozen, out, sent off, paused) has **immunity after it ends** for 2× its duration on that target.
- Bosses: freeze/out/sent-off become **Slowness III 2 s** instead.
- Off your board (attunement 0), all Game spells except Playground, Monster Toy, Save Point, Knight's Move and Extra Life **fail** with "There's no game here." This is the canon weakness.
- GP cap 10; GP decays −1 per 10 s off-board.

### 6.6 Code for three of the new pages (same framework as §4)
```java
// Tag, You're It!  (starter)
static boolean tag(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    LivingEntity t = GrimoireBook.aimedEntity(p, 16);                 // use your existing target helper (aim + nearest along ray)
    if (t == null) { fail(p, "Tag who?"); return false; }
    long until = p.level().getGameTime() + 160;
    t.getPersistentData().putLong("nusmp_game_it", until);
    t.getPersistentData().putUUID("nusmp_game_it_gm", p.getUUID());
    t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, false, false));
    if (GamePoints.spend(p, 2)) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 0));
    VfxSpawn.send(p.serverLevel(), VfxShape.GAME_BOARD, t.position().add(0, t.getBbHeight() + 0.4, 0), t.position(), GOLD, 160, 0.5f);
    say(p, "Tag! " + t.getName().getString() + " is IT!", ChatFormatting.GOLD);
    return true;
}
// in LivingIncomingDamageEvent: if target is IT (time not passed) and attacker is the GM or allied to the GM → amount *= 1.25;
// if the GM is hurt by IT → move the IT mark to the attacker's nearest ally within 8 (or clear it if none).

// Red Card (mid): the referee
static boolean redCard(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    GameState g = GameRegistry.ownedOrBoard(p);
    if (g == null) { fail(p, "There's no game here."); return false; }
    LivingEntity foul = GameRegistry.lastAttackerOnBoard(g, p.serverLevel());   // track in LivingDamageEvent.Post: last foe who dealt damage inside g
    if (foul == null) { fail(p, "No fouls yet."); return false; }
    long now = p.level().getGameTime();
    boolean second = foul.getPersistentData().getLong("nusmp_game_yellow") > now || GamePoints.spend(p, 3);
    if (second) {
        Vec3 edge = g.centre.add(foul.position().subtract(g.centre).normalize().scale(g.radius - 1));
        foul.teleportTo(edge.x, edge.y, edge.z);
        EnergyBridge.effect(foul, "silence", 80, 0);
        foul.getPersistentData().remove("nusmp_game_yellow");
        GameVoice.broadcast(g, p.serverLevel(), "RED CARD! " + foul.getName().getString() + " is sent off!");
    } else {
        foul.getPersistentData().putLong("nusmp_game_yellow", now + 300);
        foul.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 0));
        GameVoice.broadcast(g, p.serverLevel(), "Yellow card for " + foul.getName().getString() + "!");
    }
    GamePoints.add(p, 1);
    return true;
}

// Red Light, Green Light (zone)
static boolean redLight(GrimoireBook b, ManasSkillInstance i, ServerPlayer p, int mode) {
    Vec3 bc = board(p);
    if (bc == null) { fail(p, "There's no game here."); return false; }
    ServerLevel level = p.serverLevel();
    boolean[] red = {false}; int[] next = {40 + p.getRandom().nextInt(40)};
    SpellRuntime.zone(level, 240, 2, age -> {
        if (age >= next[0]) {                                         // flip the light
            red[0] = !red[0];
            next[0] = age + (red[0] ? 40 : 40 + p.getRandom().nextInt(40));
            GameVoice.title(level, bc, BOARD_R, red[0] ? "§cRED LIGHT" : "§aGREEN LIGHT");
        }
        if (!red[0]) return;
        for (LivingEntity t : GrimoireBook.around(p, bc, BOARD_R)) {
            Vec3 v = t.getDeltaMovement();
            if (v.x * v.x + v.z * v.z < 0.0025) continue;            // standing still is safe
            if (t.getPersistentData().getLong("nusmp_game_rl") > level.getGameTime()) continue;
            t.getPersistentData().putLong("nusmp_game_rl", level.getGameTime() + 20);
            b.hurtAs(i, p, t, mode, 8f * boardBonus(p, t.position()) * EnergyBridge.scale(p), TensuraDamageTypes.LIGHT_ELEMENTAL);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            VfxSpawn.send(level, VfxShape.LIGHTNING_SPEAR, bc.add(0, 14, 0), t.position(), 0xFFFF3030, 8, 0.5f);
            GamePoints.add(p, 1);
        }
    });
    return true;
}
```
`GamePoints` (NEW): `get/add/spend(ServerPlayer, n)` on `p.getPersistentData()` key `nusmp_game_gp` (clamp 0-10), decay in a `PlayerTickEvent` when off-board; action-bar render `★` × GP.

### 6.7 VFX for the new spells
Gold crown (Tag), whistle + yellow/red card sprite above head (Red Card), ice-blue frame (Freeze Tag), neon round bumpers + flippers (Pinball), chess-knight ghost trail in an L (Knight's Move), green 1-UP token (Extra Life), floating "?" cubes (Power-Up Block), golden chairs + note particles (Musical Chairs), 3×3 hole grid (Whack-a-Mole), giant doll face red/green (Red Light), crystal + "SAVED" text (Save Point), stopwatch above head (Speedrun), ticking toy bomb (Hot Potato), toy chest lid opening (Toy Box), 8-bit "GAME OVER" banner falling (GAME OVER), grey-out screen overlay (Pause).


---

<!-- ===== black_bulls_base/BLACK_BULLS_BASE_MASTER.md ===== -->

# Black Bulls Base — Master Design & Build File (Black Clover Tensura Addon, mod id `nusmp`)

| File | What it is |
|---|---|
| `BLACK_BULLS_BASE_MASTER.md` | **This file**: canon summary, dimension layout, rooms, Henry's reshuffle mechanic, members as NPCs, how you get in, the opt-in **Hideout Raid** world event (Rades, Sally, Valtos, No.0), **The Raging Black Bull** you can crew, boss drops, code. |
| `BLACK_BULLS_BASE_WIKI_REFERENCE.md` | Raw wiki text: Black Bull squad, Henry, Recombination Magic + spells, ch 4-6 / 138-142, ep 3-5 / 89-90, every member, Rades / Sally / Valtos / No.0, Soul Corpse & Gel Magic. |
| `black_bulls_base_layout.png` | Site plan + floor section. |
| `refs/` + `index.json` | 117 reference images (the house, its rooms, the bull forms, Henry, the raiders). Reference only, don't ship. |

Source: Black Clover Fandom wiki (CC BY-SA 3.0), fetched 2026-12-09. **[MOD]** marks anything that's a gameplay extension, not canon.

---

## 1. Canon summary

### 1.1 The house
- The squad's **headquarters houses every member**. It's a **large, tall, asymmetric house**, multi-storey, mostly **stone and brick**, **lots of windows and chimneys**, and a **single wooden gate** as the front entrance.
- It stands in **a forest in the Common Region**. Later it moves to a forest in the Neutral Zone by the Spade border.
- **Known rooms** (ch 5, ep 7):
  - **Dining hall** + **kitchen**
  - **Public bath**
  - **Underground cage full of beasts** (Yami's)
  - **Women's quarters, heavily protected with traps**
  - **Seniors get bigger rooms than newer members**
  - Asta's room, a toilet, and a training spot outside where Noelle practised at dawn
  - A portrait of the *Newtonian Apple* (Hungry Joker easter egg) hangs in the dining hall
- **The layout keeps changing**: the members think the base is haunted by a **"ghost"** who moves rooms around. It's **Henry Legolant**, a member nobody has met.

### 1.2 Henry Legolant & Recombination Magic
- **Henry:** former noble with an illness that makes him **siphon magic from anyone near him**. Yami found him near death in a secluded house and recruited him. He hides in his room and **watches over everyone in secret**, considering them friends. 190 cm, very thin, grey skin, bandages; he puts on his squad robe for the big fight.
- **Recombination Magic:** rearrange the layout of a **magic house** at will. It can reshape the outside into **humanoid and beast forms** that move and fight, and **detach sections** to launch long-range attacks or escape. Gauche compares it to Gifso's Game Magic: total control of a place you've soaked in mana for years.
- **He powers the house with the mana he quietly siphons from all the members.** Without them nearby he can't move it well, and if he's too close to them he drains them.

### 1.3 Named Recombination spells
| Spell | Canon effect |
|---|---|
| **The Raging Black Bull** | rearranges the house into a **giant bull** he controls. **Combat Style**: stands on two legs, fights with fists or **mana cannons** that also **launch and amplify other people's spells and launch people**. **Charging Style**: runs on four legs. **Flying**: whole house as a large Mini Bull with thrusters (needs far more mana). |
| **Mana Corkscrew** | while piloting the bull, a **spinning punch** with its arm |
| **Mana Rocket Punch** | launches the bull's **fist** at a target; the hand is **recalled** afterwards |
| **The Mini Bull** | part of the house becomes a **small flying bull** that thrusts mana from the rear; limited seats. Grey can **transmute its skin into mirrors** |

### 1.4 The Hideout Raid (ch 139-142, ep 89-90)
1. Yami and most members are away. Only **Gauche, Grey and Gordon** are home.
2. The **Eye of the Midnight Sun** attack: **Rades Spirito** (Soul Corpse Magic), **Sally** (Gel Magic, inventor) and **Valtos** (Spatial Magic). They want the **magic stone** kept in **Asta's room**.
3. Rades has Valtos summon **No.0 – Michael Caesal**: a stitched corpse made of **two former Magic Knight captains**, wearing a **smiling mask**, using **Wind and Spike Magic at the same time** with overwhelming power. Rades' corpses start **smashing the base**.
4. **An alarm rings**, and a stranger shuffles out of the base: **Henry**. He dodges an attack **by moving the base**, then **blocks a spell with the moving base**.
5. **Inside**, Valtos finds the stone in Asta's room, but **a wall slides in front of him** (Henry).
6. Henry turns the base into **The Raging Black Bull**: a **Mana Corkscrew** to No.0, then a **Mana Rocket Punch** that smashes it into the ground.
7. Sally uses an **artifact to boost her mana** and makes a **Huge Sticky Salamander** (several storeys tall). Punches don't hurt it. A second artifact makes the gel cover the base and push it over.
8. **Combo:** Gauche **mirrors Grey into many Greys**. The Greys **transmute the gel into plants** and **Gordon's poison** destroys them.
9. Rades sends No.0 again, and **the base destroys No.0**. The Bulls cheer.
10. Valtos returns **with the magic stone**, and the three retreat despite Rades refusing. The base is badly damaged.
- **Soul Corpse Magic:** infuses mana into corpses to reanimate and control them, **no grimoire needed**. Corpses keep moving despite missing limbs. They're stopped by **negating the magic** (Anti-Magic), destroying the whole body, or enough damage. Rades can run **hundreds** of zombies.
- **Gel Magic:** permeable but very thick gel that **smothers, traps, and absorbs attacks**. Sally builds **Dark Magic Tools** that boost magic "hundreds of times".
- **Valtos:** Spatial portals, Magic Bullet surprise shots through portals, can hold **five giant portals** at once.

### 1.5 Members (for NPCs)
| Member | Magic (`MagicType`) | `CanonBook` | Base habit / room |
|---|---|---|---|
| **Yami Sukehiro** (captain, 183 cm) | Dark (`DARK`) | `YAMI` | lounges in the lobby armchair / roof, smokes; "surpass your limits" |
| **Nacht Faust** (vice-captain) | Shadow (`SHADOW`) | `NACHT` | appears from shadows; rarely in base |
| **Finral Roulacase** | Spatial (`SPATIAL`) | `FINRAL` | the squad's transport: opens gates in and out |
| **Vanessa Enoteca** | Thread (`THREAD`) | `VANESSA` | drinking at the bar counter in the dining hall |
| **Magna Swing** | Fire (`FLAME`) | `MAGNA` | gives the tour (ch 5); fire-ball broom |
| **Luck Voltia** | Lightning (`LIGHTNING`) | `LUCK` | wants to fight anyone strong; training yard |
| **Gauche Adlai** | Mirror (`MIRROR`) | `GAUCHE` | room = shrine to his sister Marie; nosebleeds |
| **Gordon Agrippa** | Poison (`POISON`) | `GORDON` | mutters too quietly to hear; wants friends |
| **Grey** | Transmutation (`TRANSMUTATION`) | `GREY` | shy; disguised as a big man |
| **Charmy Pappitson** | Cotton + Food (`COTTON`) | `CHARMY` | kitchen, always eating; cotton sheep cooks |
| **Noelle Silva** | Water (`WATER`) | `NOELLE` | trains at dawn in the yard (Water ball rampage, ch 5) |
| **Zora Ideale** | Ash (`ASH`) | `ZORA` | traps; rarely there |
| **Secre Swallowtail** | Sealing (`SEALING`) | `SECRE` | as **Nero the bird** perched in the house |
| **Asta** | Anti-Magic (`ANTI_MAGIC`) | `ASTA` | trains outside with swords; his room holds the magic stone |
| **Henry Legolant** | Recombination (`RECOMBINATION`) | `HENRY` | hidden "ghost" room |

All `CanonBook` entries **already exist** in `grimoire/CanonBook.java`. The `BLACK_BULL` robe (`NUItems.BLACK_BULL`) also exists.

---

## 2. How it maps onto the mod

| Canon | Mod |
|---|---|
| The house in a forest | Dimension `nusmp:black_bulls_base`: a **forest island** (r 200) with the house at the centre |
| Bigger inside than outside, rooms move | Interior rooms built in a **separate region** linked by doors (`Doorway` blocks), **reshuffled every dawn** by Henry (§4) |
| Only door is the wooden gate; Finral is transport | You get in through the **Black Bulls Gate** (Finral's spatial gate). See §3 |
| Members live there | **15 resident NPCs** with daily routines, dialogue, quests, training duels |
| "Surpass your limits" initiation | **Initiation Ceremony** quest: join the squad, get a room and the robe |
| Hideout Raid | Opt-in **world event** (§6), like the Seabed Temple's |
| The Raging Black Bull | A **crewable mech** in the raid: players pilot the fists or **man the cannons that amplify their own spells** (canon) |

---

## 3. Getting in (works like canon)

### 3.1 First time: find the house
- In the **overworld**, the structure `nusmp:black_bulls_signpost` generates in **forest / dark-forest** biomes (spacing 40 chunks). It's a crooked signpost, *"Black Bulls this way →"*, a bench with a burn mark, and a **Finral gate stone**: a block with a swirling green spatial ring, like his portal.
- Right-click the gate stone **with a grimoire** → *"Finral: Ugh, another visitor? Fine, step through."* → transfer to the dimension at **ARRIVAL** (§5.1, the end of the forest road). It saves your Return point.
- Without a grimoire: *"No grimoire, no Magic Knight business."* (canon: the squads are Magic Knights).

### 3.2 After you join the squad
- Joining (the Initiation, §7.2) gives you a **Squad Gate Key** (`nusmp:black_bull_key`, the squad's bull-horn emblem). Use it anywhere to **open a Finral gate** to the base (5 s channel, 10 min cooldown, cancelled if you take damage).
- **Spatial Magic** users who've visited once can open their own gate there for free (canon: spatial mages travel to places they know).
- Leaving: walk out through the **wooden front gate** and down the road to the **Return Gate** at ARRIVAL, or use the key again.

### 3.3 Squad membership
- Stored on the player (`nusmp_squad = "black_bull"`) and in a `SavedData` roster (`BlackBullRoster`) with join date (seniority) and room id.
- **Seniority** (canon: seniors get bigger rooms): rank by join order. The first 5 members get **large rooms** (9×7), the rest **small** (5×5). Every 30 in-game days of membership upgrades your room once.

---

## 4. Henry's reshuffle (the signature mechanic)

- The interior is a set of **room modules** (`.nbt` structures) placed into **slots** on each floor. Each floor has **6 slots** in a 3×2 grid (each slot 16×8×16 blocks).
- **Every dawn** (and when a raid begins), Henry **reshuffles which module sits in which slot** on floors G-4. The floor order stays put; only the rooms move.
  - Fixed: the **Gate Hall** (G slot 0, always behind the front gate), the **stairwell core**, the **basement Beast Cage**.
  - Your **personal room keeps its contents** because it's stored as its own module with your items. Only its position changes.
- **Doors** in each slot are `nusmp:recombination_door` blocks. They lead into whatever module is in the neighbouring slot, so the map changes, not the walls you're standing in.
- **The ghost**: until a player has **met Henry** (§7.3), the reshuffle shows as *"The house creaks... the hallway is different again."* Small spooky things happen: doors swap while you're out of sight, a chair moves, a cold draft.
- **No griefing:** a reshuffle never happens while a player stands inside the moving module (it waits up to 2 min, then skips that slot today).
- **[MOD] player-requested reshuffle:** squad members with Recombination Magic, or anyone who befriended Henry, can ask him *"Move my room next to the kitchen"* (choose a slot) once per day.

---

## 5. Layout (`nusmp:black_bulls_base`)

Void dimension (like `DreamWorld`), fixed time **not** locked (day/night matter for the reshuffle), overworld sky. Centre **(0, 64, 0)**. See `black_bulls_base_layout.png`.

### 5.1 Outside (the island)
| Place | Position | Notes |
|---|---|---|
| **Forest island** | r 200, oak/dark-oak/birch, grass Y 64 | edges fall away into fog; an invisible wall at r 210 sends you back to ARRIVAL |
| **ARRIVAL / Return Gate** | (0, 64, 180) | Finral's gate ring; leave from here |
| **Forest road** | (0, ·, 180) → (0, ·, 30) | dirt path, lanterns, a bull-horn signpost |
| **Training yard** | (−40..40, 64, 40..90) | dummies, a water trough, a cratered spot (Noelle's rampage), sword rack (Asta) |
| **The House** exterior | (−24..24, 64..118, −24..24) | stone + brick, asymmetric stacked towers, many windows/chimneys, one **wooden gate** on the south face (0, 64, 24) |
| **Raid field** | (60..110, 64, −30..10) | open clearing where the event's raiders land |
| **Rest stop / pond** | (−110..−60, 64, −80..−40) | fishing, Charmy picnic spot |
| **Ruined bandit camp** | (−150..−110, 64, 60..100) | low-tier mob camp: Magna's "go clean it up" errand |

### 5.2 Inside (interior region at X 1000+, linked by the front gate)
Bigger inside than outside: the front gate teleports you into the interior **Gate Hall** at (1000, 64, 0). Stepping back out of the Gate Hall returns you to the real front gate. Interior floors:

| Floor | Y | Fixed rooms | Shuffled modules |
|---|---|---|---|
| **Basement** | 52-60 | **Beast Cage** (iron cage, 3-5 caged beasts: Yami's pets, *don't feed them your hand*), **Henry's root room** (hidden until met) | — |
| **G** | 64-71 | **Gate Hall/Lobby** (Yami's armchair, notice board, the squad's bull emblem) | **Dining Hall** (long table, *Newtonian Apple* portrait, bar counter = Vanessa), **Kitchen** (Charmy; cooking station), **Trophy room**, **Storage** |
| **1** | 72-79 | stairwell | **Men's quarters** (member rooms), **Asta's room** (the **magic stone** pedestal used in the raid), **Toilet**, **Armory** |
| **2** | 80-87 | stairwell | **Public Bath** (gives Regeneration I 60 s after bathing 10 s), **Laundry**, **Gauche's room** (Marie posters/shrine), **Infirmary** |
| **3** | 88-95 | stairwell | **Women's quarters** behind the **Trap Hall** (§5.3) |
| **4** | 96-103 | stairwell | **Library** (grimoire study: +XP for mastery), **Secre's perch**, **Attic storage** |
| **Roof** | 104-118 | chimneys, the **alarm bell**, Yami's smoking spot | — |

### 5.3 Women's quarters Trap Hall (canon "heavily protected with traps")
- A 24-block hallway. **Any player not flagged female-quarters-allowed** triggers traps: Vanessa's **thread snare** (root 3 s), Noelle's **water bucket drop** (Slowness + soaked), Charmy's **cotton pit** (fall into soft cotton, teleported back to the start), Grey's **mirror maze** loop (warps you back 10 blocks).
- **Access is set by a per-player toggle**, not gender: the women NPCs grant it after their friendship quests (§7.4) or the player can claim a women's-quarters room when joining. It's just a fun puzzle-hallway, never damaging.

---

## 6. World Event: "Hideout Raid" (opt-in)

### 6.1 Trigger
- Any of:
  - a squad member **stores a Magic Stone fragment** (from the Seabed pack) or a **rare relic** in the **Asta's room pedestal** (it becomes the raid's target), then **3 in-game days** pass;
  - a random chance of **5% per in-game night** while ≥ 2 squad members are online;
  - an op runs `/nusmp blackbulls raid start`.
- Cooldown: 7 in-game days.

### 6.2 The invitation
- Server-wide: **🐂 The Black Bulls' hideout is under attack by the Eye of the Midnight Sun!** **[DEFEND]** **[DECLINE]** **[WHERE?]**, a 4-min join window, a bossbar for players who haven't answered. Clickable `RUN_COMMAND` buttons, same as the Seabed event code.
- **DEFEND** opens a Finral gate straight to the **Raid field** (non-members too: *"We need every hand!"*). Squad members get **+1 loot roll**.
- **Canon touch:** the event **pulls most Black Bulls NPCs away**, so only **Gauche, Grey and Gordon** stay to fight next to players (canon: "only three members in the base").

### 6.3 Flow (N = number of defenders)
| Phase | What happens |
|---|---|
| **0 Arrival** | Valtos' **five giant portals** open over the raid field. Rades, Sally, Valtos step out. **Corpse horde**: `10 + 4N` zombie soldiers (Soul Corpse) march on the house and **damage it** (the house has a "Base Integrity" bar 100%) |
| **1 No.0** | Valtos summons **No.0 – Michael Caesal** (boss). Rades' corpses keep coming. Meanwhile **Valtos sneaks inside** through a portal toward Asta's room (a hidden objective: players inside can chase him through the reshuffling rooms) |
| **2 The Ghost Emerges** | when Base Integrity < 60% or No.0 hits 50% HP, **the alarm bell rings**. **Henry** walks out the front gate slowly (dialogue at half speed, canon), **moves the base to block** No.0's next big attack. Inside, walls slide in front of Valtos (he's slowed and blocked: canon) |
| **3 The Raging Black Bull** | the house **transforms** (cinematic: modules fly out and reassemble; see §8.5). It's now a **crewable mech** (§6.4). Henry uses **Mana Corkscrew** + **Mana Rocket Punch** on No.0 |
| **4 Huge Sticky Salamander** | Sally drinks her artifact, raises a **several-storey gel salamander** (boss). Punches do nothing. It **gels the bull** (the mech is pinned: cannons disabled). **Win condition = canon combo**: Grey must transmute the gel to plants (a Grey NPC channel, 6 s, **protect her**; if Gauche's Mirror is up, 4 mirrored Greys = 1.5 s), then **poison** (Gordon or any Poison/fire damage) destroys the plant form. Players with **Transmutation, Plant-burning Fire, Poison or Anti-Magic** can do it themselves |
| **5 Finish** | No.0 returns for a final assault; the bull's finishing punch (or players) destroy it |
| **6 Retreat** | Valtos portals in. If he **got the stone** (players never stopped him inside), it's stolen: no stone reward, and the next raid is "Retake" flavoured. If he was **stopped** (3 hits on him inside, or the room-walls held him 90 s), he leaves empty-handed: bonus loot. The three retreat (canon) |
| **Fail** | Base Integrity 0% → the house is "reduced to a single small room" (canon) for 1 in-game day: squad rooms locked until Henry rebuilds it. Raiders leave |

### 6.4 Crewing The Raging Black Bull (the fun part)
The house becomes the vehicle entity `RagingBlackBullEntity` (multi-part, 30 blocks tall, standing like a boxer). **Seats:**
| Seat | Who | Controls |
|---|---|---|
| **Pilot (Henry)** | NPC Henry always; a player with Recombination Magic can take the wheel | walk, **Mana Corkscrew** (LMB, 3 s cd: spinning punch, 40 dmg, knockback 10), **Mana Rocket Punch** (RMB: fist flies 40 blocks, 60 dmg, returns after 4 s) |
| **Left / Right Cannon** (2 seats) | any player | aim with your look. **Fire your own magic through the cannon: next grimoire page you cast while seated is launched from the cannon ×1.8 power** (canon: Magna/Luck/Gordon spells launched and amplified). Without a page: plain mana blast 12 dmg |
| **Launcher** (1 seat) | any player | **launch yourself** to an aimed spot (canon: the bull launches people), landing with Slow Falling 3 s |
| **Top Deck** | anyone | ride on the head: +2 armor, a mana-field that adds +20% damage while standing on the bull |
| **Mana feed** | passive | Henry runs on **siphoned mana**: every crewmember loses **2% magicules/s** (canon!). If the crew's total mana runs dry the bull **collapses** back into the house (Base Integrity −10%). **Squad members eating Charmy food** restore it (canon: they eat Charmy's food to power the base) |

---

## 7. NPCs, quests, routines

### 7.1 Resident NPC base class
`BlackBullNpc extends PathfinderMob` with a `variant` (member enum), **day schedule** (wake 6:00 → breakfast dining hall → duty spot → dinner → room 22:00), **friendship** per player (0-100, `SavedData`), dialogue lines, and a **sparring mode**: right-click with sneak → *"Spar?"* → a 1v1 duel at the training yard, knock-out (1 HP) rules. Winning gives friendship and a little mastery for your book. They use **their real magic** from your existing books: spawn them with the matching `BOOK_*` skill and let them cast pages 0-2 (reuse whatever AI your Riven/Zagred bosses use to cast).

### 7.2 Quest line
1. **"No Grimoire, No Entry"** (signpost): reach the base.
2. **Initiation Ceremony** (canon ch 4): Yami tests you: *"Surpass your limits, right here, right now."*
   - A survival test: hold out 60 s against Magna + Luck together, **or** deal one hit to Yami while he toys with you (he never fights seriously: Resistance V).
   - Reward: the **Black Bull robe** (existing `NUItems.BLACK_BULL`), the **Squad Gate Key**, a room, squad membership. Yami's line: *"Welcome to the Black Bulls."*
3. **The Tour** (Magna): follow Magna through the reshuffled house to find the Dining Hall, Bath, Beast Cage and your room. Being hit by a "stray" water ball from Noelle is part of it (canon gag).
4. **Dawn Training** (Noelle): at 5:00-7:00 in the yard her water ball goes wild and **traps her inside a water sphere**. Break it (Anti-Magic, or 80 damage) within 30 s. Reward: friendship, and Noelle trains with you afterward (canon ch 5).
5. **The Ghost of the Hideout**: notice 3 reshuffles, follow the cold drafts to the basement, find **Henry's root room**. Henry: *"You can... see me?"* Becoming his friend (bring him 3 Charmy meals; he's always hungry for company) unlocks the player-requested reshuffle (§4) and makes him appear at meals.
6. **Hideout Raid** (event, §6).
7. **Rebuild** (after a raid): bring building materials to Henry. Every 64 bricks/stone/planks restores 10% Base Integrity and gives a seniority bonus.

### 7.3 Member side jobs (short, repeatable daily)
| NPC | Job | Reward |
|---|---|---|
| Charmy | bring food ingredients; she cooks with cotton sheep | **Charmy's Meal** (Saturation + Regeneration II 30 s; restores 15% magicules; powers the bull) |
| Vanessa | find her a rare drink | Red Thread charm (once: negates one lethal hit, 1 day cd) |
| Gauche | find **Marie** a gift (flowers) | Mirror shard (a spell you cast next is doubled at 50% power) |
| Gordon | **just talk to him 5 times** (canon: he wants friends) | his friendship → Poison resist; he whispers useful hints |
| Grey | find her a mirror to practise disguises | Disguise token (look like another mob 60 s) |
| Luck | beat him in a spar | Lightning boots (Speed I while in combat) |
| Magna | clear the bandit camp | Magna's Fire-ball broom (ride, 2 min) |
| Finral | pick up a date for him (fail every time) | free gate home 3× |
| Secre (Nero) | feed the bird | Nero feather (Slow Falling 30 s) |
| Asta | 100 push-ups (sneak 100 times in the yard) | Anti-Magic training: +1% Anti-Magic resistance permanently (cap 10%) |
| Yami | do nothing for 5 min near him (he's on the toilet; canon gag) | Yami's Ki training: see attacks coming (Glowing on hostiles within 16 for 60 s) |

### 7.4 Raiders (bosses)
| Boss | HP | Magic | Kit |
|---|---|---|---|
| **No.0 – Michael Caesal** (`nusmp:no_zero`) | 1100 | Wind + Spike (two corpses) | thin stitched man, **smiling mask**. **Wind Blade storm** (3 slashes, 14 each), **Spike field** (ground spikes in a cone, 18, root 1 s), **Twin Attribute Burst** (wind-blown spikes, 360°, 22). **Undying**: at 0 HP it stands back up once at 30% unless the last hit was Anti-Magic or **a Raging Black Bull punch**. Takes ×2 from Anti-Magic (canon: negate the magic) |
| **Rades Spirito** (`nusmp:rades`) | 500 | Soul Corpse | stays back, **raises corpses** (2 per 8 s, cap 20), **Magic Bullet**, buffs No.0 (+20% dmg while within 20 blocks). Fleeing coward: teleports away from melee |
| **Sally** (`nusmp:sally`) | 600 | Gel | **Gel Shot** (Slowness III 3 s), **Sticky Salamander** (small gel salamander summon), **Artifact Boost** (once: +50% dmg 20 s), then **Huge Sticky Salamander** (separate boss, 1500 HP, absorbs 70% of all damage except fire/poison after Grey's transmutation; physical punches deal 0). Laughs and wants to "examine" Henry |
| **Valtos** (`nusmp:valtos`) | 450 | Spatial | **Portal Bullets** (Magic Bullet from portals behind you), **Five Portals** (summons corpses through them), **Portal Escape** (teleports away at <30% HP). Inside the house: the stone thief objective |

---

## 8. Code

Package `com.newuniverse.nusmp.blackbulls`. Follows the repo's existing patterns: `book/DreamWorld.java` for the void dimension + Return record, `NUEntities` for registration, `ZagredBossEntity` for bossbars and phases, and the Seabed pack's `SeabedEvent` for the opt-in invite (`button(...)`, `joinBar`).

### 8.1 Data files
`data/nusmp/dimension/black_bulls_base.json`
```json
{ "type": "nusmp:black_bulls_base",
  "generator": { "type": "minecraft:flat",
    "settings": { "biome": "nusmp:black_bulls_forest", "layers": [], "lakes": false, "features": false } } }
```
`data/nusmp/dimension_type/black_bulls_base.json`
```json
{ "ultrawarm": false, "natural": true, "piglin_safe": false, "respawn_anchor_works": false, "bed_works": true,
  "has_raids": false, "has_skylight": true, "has_ceiling": false, "coordinate_scale": 1, "ambient_light": 0.0,
  "logical_height": 256, "height": 256, "min_y": 0, "infiniburn": "#minecraft:infiniburn_overworld",
  "effects": "minecraft:overworld", "monster_spawn_light_level": 0, "monster_spawn_block_light_limit": 0 }
```
(`bed_works: true`: members sleep in their rooms. Natural time so dawn reshuffles happen.)
`data/nusmp/worldgen/biome/black_bulls_forest.json`: copy vanilla `forest`, no hostile spawns (`spawners.monster: []`).
Island + trees + road are built in code once (`BlackBullsBuilder`, chunk-by-chunk like `SeabedCityBuilder`), not by worldgen.
Overworld signpost: `worldgen/structure/black_bulls_signpost.json` (jigsaw, 1 piece), `structure_set` spacing 40 / separation 12, biomes `#minecraft:is_forest` + `minecraft:dark_forest`.

### 8.2 Controller (`blackbulls/BlackBullsBase.java`)
```java
public final class BlackBullsBase {
    public static final ResourceKey<Level> DIM = ResourceKey.create(Registries.DIMENSION, NUSMP.id("black_bulls_base"));
    static final BlockPos ARRIVAL = new BlockPos(0, 64, 180), GATE_OUT = new BlockPos(0, 64, 26), GATE_IN = new BlockPos(1000, 64, 2);

    public static boolean in(Entity e) { return e.level().dimension() == DIM; }

    /** Finral gate stone / squad key / spatial user: same as DreamWorld.enter (save Return, then transition). */
    public static void enter(ServerPlayer p, boolean toRaidField) {
        ServerLevel base = p.server.getLevel(DIM);
        if (base == null) return;
        BlackBullsBuilder.ensureBuilt(base);                           // island, house shell, interior modules (idempotent, SavedData flag)
        BaseReturn.save(p);                                            // copy DreamWorld's private Return record + its save/restore code into a small shared helper
        Vec3 to = toRaidField ? new Vec3(85, 65, -10) : Vec3.atBottomCenterOf(ARRIVAL);
        p.changeDimension(new DimensionTransition(base, to, Vec3.ZERO, 180f, 0f, DimensionTransition.DO_NOTHING));
        if (!BlackBullRoster.get(base).isMember(p)) p.sendSystemMessage(Component.literal("Finral: Ugh, another visitor? Fine. Head up the road.").withStyle(ChatFormatting.GREEN));
    }

    /** Front gate ↔ interior (bigger on the inside). Called from a step-on block / door. */
    public static void throughFrontGate(ServerPlayer p, boolean inward) {
        BlockPos t = inward ? GATE_IN : GATE_OUT;
        p.teleportTo(t.getX() + 0.5, t.getY(), t.getZ() + 0.5);
        p.level().playSound(null, t, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1f, 0.8f);
    }
}
```

### 8.3 Henry's reshuffle (`blackbulls/Recombination.java`)
```java
/** Room modules sit in slots; each dawn Henry permutes them. A module is an .nbt template + its own saved contents. */
public final class Recombination extends SavedData {
    public static final int FLOORS = 5, SLOTS = 6, SLOT_W = 16, SLOT_H = 8;
    final String[][] layout = new String[FLOORS][SLOTS];   // module id per slot, e.g. "dining", "kitchen", "room:<uuid>"
    long lastDay = -1;

    static BlockPos slotOrigin(int floor, int slot) {      // interior region X 1000+, floors from Y 64 up (basement fixed separately)
        return new BlockPos(1000 + (slot % 3) * (SLOT_W + 1) - SLOT_W, 64 + floor * SLOT_H, (slot / 3) * (SLOT_W + 1) - SLOT_W);
    }

    /** Server tick in the dimension: at dawn, reshuffle (skipping any slot with a player inside). */
    public void tick(ServerLevel level) {
        long day = level.getDayTime() / 24000L;
        if (day == lastDay || level.getDayTime() % 24000L > 200) return;
        lastDay = day; setDirty();
        for (int f = 0; f < FLOORS; f++) shuffleFloor(level, f);
        for (ServerPlayer p : level.players()) p.displayClientMessage(Component.literal(
                HenryState.met(p) ? "Henry rearranged the house again." : "The house creaks... the hallway is different again.").withStyle(ChatFormatting.GRAY), false);
    }

    void shuffleFloor(ServerLevel level, int f) {
        List<Integer> free = new ArrayList<>();
        for (int s = 0; s < SLOTS; s++) if (!(f == 0 && s == 0) && !occupied(level, f, s)) free.add(s);   // Gate Hall (G slot 0) is fixed
        List<String> mods = new ArrayList<>(); for (int s : free) mods.add(layout[f][s]);
        for (int s : free) saveModule(level, f, s, layout[f][s]);          // store current contents (player rooms keep items)
        Collections.shuffle(mods, new Random(level.getSeed() ^ lastDay ^ f));
        for (int k = 0; k < free.size(); k++) { layout[f][free.get(k)] = mods.get(k); placeModule(level, f, free.get(k), mods.get(k)); }
    }

    boolean occupied(ServerLevel level, int f, int s) {
        BlockPos o = slotOrigin(f, s);
        return !level.getEntitiesOfClass(Player.class, new AABB(o, o.offset(SLOT_W, SLOT_H, SLOT_W))).isEmpty();
    }
    // saveModule: StructureTemplate.fillFromWorld(level, origin, size, true /*entities*/, Blocks.STRUCTURE_VOID) → templateManager.save under nusmp:bbmod/<id>
    // placeModule: clear slot, template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.random, 2)
    // Doors are recombination_door blocks at slot edges: walk-through → teleport to the matching edge of the neighbouring slot.
}
```
Player rooms: on joining, copy `bbmod/room_small` (or `room_large` by seniority) to `bbmod/room_<uuid>` and add it to a free men's or women's floor slot. If a floor is full, add a 7th slot to floor 1 (the house grows, canon).

### 8.4 Raid event (`blackbulls/HideoutRaid.java`)
Copy the shape of `SeabedEvent` (Seabed pack §12.5): `Phase {IDLE, JOIN, ARRIVAL, NO_ZERO, GHOST, BULL, SALAMANDER, FINISH, RETREAT}`, `joined/declined` sets, `joinBar`, `button(label, cmd, colour)`. Extras:
```java
static float integrity = 1f;                       // Base Integrity; corpses hitting the house shell reduce it
static boolean stoneStolen;
static int valtosHitsInside;

static void onCorpseHitsHouse(float dmg) { integrity = Math.max(0, integrity - dmg / 4000f); if (integrity < 0.6f && phase == Phase.NO_ZERO) ghostEmerges(); }

static void ghostEmerges() {
    phase = Phase.GHOST;
    level.playSound(null, new BlockPos(0, 110, 0), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4f, 0.8f);   // the alarm
    HenryNpc henry = HenryNpc.spawnAt(level, BlackBullsBase.GATE_OUT);
    henry.speakSlowly("I'm... Henry... Legolant...");                       // canon: he introduces himself very slowly
    Recombination.get(level).sealRoom(level, "asta_room");                  // walls slide in front of Valtos (canon)
    SpellRuntime.later(level, 200, HideoutRaid::transform);
}

static void transform() {
    phase = Phase.BULL;
    RagingBlackBullEntity bull = RagingBlackBullEntity.assemble(level, new BlockPos(0, 64, 0));   // hides the house shell blocks, spawns the mech
    bull.setPilot(henry);
    broadcast("Henry: I won't forgive anyone who hurts my precious friends!");
}
```

### 8.5 The Raging Black Bull entity
- `RagingBlackBullEntity extends PathfinderMob` (or `Entity` + custom movement), with `PartEntity` sub-parts (head, torso, two arms, two legs: the vanilla EnderDragon pattern, NeoForge `PartEntity`). About 30 blocks tall, `noPhysics=false`, step height 4.
- **Look:** a GeckoLib model built from **house textures**: brick and stone torso, window-grid chest, chimney horns, roof-tile shoulders, the wooden gate as the mouth. Seats are `Entity` passengers placed on parts (`positionRider`).
- **Assemble cinematic (60 ticks):** hide the house shell (store the blocks, replace with air or barrier). Spawn ~40 `BlockDisplay` chunks from the house that fly to their bull-body positions (lerp), then remove them and spawn the entity. **Disassemble** = reverse, restore the stored blocks.
- **Gel pinned:** `pinnedTicks` field. While > 0 the bull can't move and cannons are disabled; cleared when the Huge Sticky Salamander dies or is transmuted.
- **Cannon seats:** in `GrimoireBook` cast path, if the caster `isPassenger()` of a bull **cannon seat**, multiply the cast's power ×1.8 and set the spell origin to the cannon muzzle. A small `CannonContext` thread-local the cast code can check, or `EnergyBridge.scale` reading a temporary attribute modifier.
- **Mana feed:** every 20 ticks each passenger loses 2% max magicules (your Tensura mana API). If all crew are below 5%, `disassemble()`.

### 8.6 Registration checklist
- `NUEntities`: `black_bull_npc` (variant), `henry`, `no_zero`, `rades`, `sally`, `huge_sticky_salamander`, `valtos`, `bb_corpse` (zombie soldier), `raging_black_bull` (+ parts), and attributes in `attributes(...)`.
- `NUItems`: `black_bull_key`, `charmy_meal`, drops (§9). Blocks: `finral_gate_stone`, `recombination_door`, `bb_front_gate`, `base_pedestal` (Asta's room).
- Client: renderers + GeckoLib models; `RegisterDimensionSpecialEffectsEvent` not needed (overworld effects).
- Events: `ServerTickEvent.Post` → `Recombination.tick`, `HideoutRaid.tick`; `PlayerChangedDimensionEvent` → roster greeting; commands `/nusmp blackbulls raid start|stop|join|decline|where`, `/nusmp blackbulls reshuffle` (op).
- Fix in the existing mod: `WikiSpells.manaCorkscrew`'s description ("a drill of compressed mana") doesn't match canon (**a spinning punch from the bull's arm while piloting it**). Either rename the starter page (e.g. "Recombination: Wall Ram") or make it a spinning rock-and-brick fist. Also add **Mana Rocket Punch** and **The Mini Bull** pages to `WikiBooks.recombination()` (canon spells missing from the book).

---

## 9. Boss drops

Same `BossLoot` system as the Seabed pack §13.5: per-fighter rolls (≥ 5% damage), pity mask, items straight into the inventory, `BossDrop:1` grimoires with the trophy rule from §13.4.

| Boss | Grimoire | Pick-one (pity) | Other |
|---|---|---|---|
| **No.0 – Michael Caesal** | — (a corpse has no grimoire) | **Caesal's Smiling Mask** (helmet: +3 armor; your Wind and Spike-type attacks hit twice at 40%) · **Twin-Captain Spike Spear** (`Kind.CAESAL_SPEAR`, NETHERITE +6, ability **Spike Gale**: 12-block cone of wind-driven spikes, 18 dmg) · **Stitched Heart** (relic: once per day, revive at 30% HP when you'd die, with a Soul Corpse "stitch" look) | 2× Captain's Mana Core (crafting) |
| **Rades Spirito** | **Rades' Grimoire** (new `CanonBook.RADES`, three-leaf; Soul Corpse isn't a `MagicType` → add `SOUL_CORPSE` or map to `BONE`), 10% | **Corpse Puppeteer's Thread** (relic: raise 3 zombie allies for 60 s from fresh mob corpses near you, 5 min cd) · **Rades' Coat** (chest: +4 armor; undead won't target you) | Third-Eye-pupil token (crafting) |
| **Sally** | **Sally's Grimoire** (`CanonBook.SALLY`, GEL), 10% | **Sally's Mana Booster** (Dark Magic Tool: drink → +40% spell damage 20 s, then −20% for 40 s) · **Gel Cannon** (`Kind.GEL_CANNON`, ranged: gel glob, Slowness III + absorbs 1 projectile hitting you for 10 s) | **Research Notes** (lore + 1 random tool recipe) |
| **Huge Sticky Salamander** | — | — | 6× Giant Gel (crafting: gel blocks that bounce like slime + slow) |
| **Valtos** | **Valtos' Grimoire** (`CanonBook.VALTOS`, SPATIAL), 10% | **Portal Ring** (relic: place 2 linked portals ≤ 40 blocks apart for 30 s, 3 min cd) · **Valtos' Mask** (helmet: Magic Bullets you fire come from a portal behind the target) | if you stopped him inside: the **magic stone fragment** stays yours + 1 extra roll |
| **Event win (all defenders)** | — | — | **Henry's Brick** (carried: when you'd take lethal damage in the base dimension, a wall pops up and blocks it, 1 per day) · `bb_merit` tokens (Squad shop: Charmy meals, robe dyes, room furniture) |

```java
// CanonBook additions (append)
RADES("Rades Spirito", "THREE_LEAF", "BONE", 0x3A2A3A, 0xB0A0C0, 0, BookMotif.TATTERED),     // Soul Corpse → BONE until SOUL_CORPSE exists
SALLY("Sally", "THREE_LEAF", "GEL", 0x6AC8A0, 0xF0E8F8, 0, null),
VALTOS("Valtos", "THREE_LEAF", "SPATIAL", 0x2A2A3A, 0x8A8AC0, 0, null),
```
New weapon kinds: `CAESAL_SPEAR, GEL_CANNON`.

---

## 10. Dialogue (paraphrased)
- **Yami** (initiation): "Surpass your limits, right here, right now." / (any day) "Don't bother me, I'm on the toilet."
- **Magna** (tour): "Listen up, newbie! I'm your senior, so you call me senpai!"
- **Henry** (first meeting, slowly): "I... watch over everyone... from here." / (raid) "I won't forgive anyone who hurts my precious friends."
- **Gordon**: *(mumbles something inaudible)*. The text shows as `. . .`, and after 5 talks it becomes "Thank you... for being my friend."
- **Gauche**: "Don't talk to me unless it's about Marie."
- **Rades**: "I'll crush you and this ugly house!"  **Sally**: "Ooh, I want to examine that magic... and that body!"  **Valtos**: "We're leaving. I won't let you risk the mission for your grudge."

## 11. Assets
House exterior (stone/brick, asymmetric towers, chimneys); 20 room modules (`.nbt`); 15 member skins (Black Bull robes); Henry (tall, grey, bandaged); No.0 (stitched, smiling mask); Rades, Sally, Valtos; Sticky + Huge Sticky Salamander; bb_corpse; the Raging Black Bull model (Combat Style) + Charging Style anim; Mini Bull; Finral gate stone + gate ring particles; alarm bell sound; the squad's bull-horn emblem for the key.

## 12. Build order
1. Dimension + island + house shell + ARRIVAL/Return + Finral gate stone and signpost structure.
2. Interior region + Gate Hall link + 10 room modules + `Recombination` reshuffle.
3. Roster, Initiation quest, personal rooms.
4. Member NPCs (schedules, sparring), Henry + ghost quest.
5. Raid event: corpses, No.0, Rades, Sally, Valtos, integrity.
6. Raging Black Bull mech (assemble cinematic, seats, cannons, mana feed), Huge Sticky Salamander combo.
7. Drops, side jobs, polish.


---

<!-- ===== elf_reincarnation_arc/ELF_REINCARNATION_MASTER.md ===== -->

# Elf Reincarnation — Master Design & Build File (Black Clover Tensura Addon, `nusmp`)

> **Arc number note:** the link you gave (wiki "Arc 4") is the *Eye of the Midnight Sun Encounter Arc* (ch 38-56). It has **no** elves reincarnating, no floating castle, no Shadow Palace. Everything you described is **Arc 8, the Elf Reincarnation Arc** (ch 150-228, ep 96-157), triggered at the end of Arc 7 (ch 147-149). This pack covers Arc 8 (plus the Arc 4 page as background).

| File | What it is |
|---|---|
| `ELF_REINCARNATION_MASTER.md` | **This file**: canon summary, the two dimensions (Royal Capital + floating dungeon, and the Shadow Palace), the opt-in server event, every boss and its kit, the **Black Clover elf layer for Tensura elves**, the **Elf Soul** chance for humans, drops, code. |
| `_digest.md` | The research digest: timeline, structures, every boss + named spells, elf lore, with chapter refs. **Read it with this file.** |
| `ELF_REINCARNATION_WIKI_REFERENCE.md` | 162 cleaned wiki pages (Arc 8 first). |
| `elf_reincarnation_layout.png` | Royal Capital/floating dungeon side view + Shadow Palace sephirot room map. |
| `refs/` + `index.json` | 268 reference images (incl. `Layout_of_Shadow_Palace`, `Eleventh_chamber`). Reference only. |

Source: Black Clover Fandom wiki, CC BY-SA 3.0, fetched 2026-12-09. **[MOD]** = gameplay extension.

**Already in your mod and reused here:** `ZagredBossEntity` (+ `docs/zagred_boss_gdd.md`), `MagicType.KOTODAMA`, Licht's Demon-Dweller / Demon-Destroyer swords (`NUItems.LICHT_DWELLER/LICHT_DESTROYER`), Asta's `DEMON_DESTROYER` (Causality Break), `CanonSpells` Sword Magic (Licht), `CanonBook` entries for the hosts (WILLIAM, YUNO, LETOILE, RILL, DOROTHY, CHARLOTTE, KAISER, GAUCHE, LUCK, …), all the hosts' magic books (Light, Spatial, Compass, Painting, Dream, Briar, Mirror, Eye, Lightning, Beast, Fire…), `multiverse/RaceBuffs` + `Race.ELF` (the Tensura elf family hook).

---

## 1. The 10 canon facts not to get wrong
1. **Two structures:** the Eye of the Midnight Sun's **floating dungeon** (a mana-lifted rock from the **Gravito Rock Zone**) hovers over the Royal Capital; the **Shadow Palace** is a separate black castle the **ten Apostles of Sephirah** summon from its top.
2. Shadow Palace = **ten spherical rooms in a sephirot (Tree of Life)**, corridors with **floating blocks**; an **11th room (Da'at) with a stone pedestal** appears when the last stone enters; **only exit on the top floor** (guarded by Licht).
3. **Patolli is not Licht.** Patolli wears Licht's look in **William Vangeance's** body, uses **Light Magic**. Real Licht = **Sword Magic**, artificial body made by Sally.
4. Asta's **Demon-Slayer** sword does **not** undo reincarnation; only the **Demon-Destroyer** (Causality Break) does.
5. Possessed hosts get **red face tattoos + pointed ears**; the elf **uses the host's own magic**, often better than the host.
6. Final boss **Zagred** (Kotodama). **Can't block Dark Magic**; **his heart** must be destroyed.
7. Reincarnation cost: the human Eye of the Midnight Sun members were **sacrificed**.
8. **Yuno** kept control with an elf inside; **Asta** (no mana) is never a host.
9. **Rhya, Vetto, Fana** survive the ending (reincarnated twice → soulless bodies stay).
10. **Despair → dark elf**: dark skin, black sclera, huge power, **no finesse** (fall for simple tricks).

---

## 2. How it maps onto the mod

| Canon | Mod |
|---|---|
| Magic stones gathered on the Tree-of-Life monument | Server progression: the **5 Magic Stones** (Seabed Temple stone, Witch Queen's, Fuegoleon's, Sosshi, Yuno's pendant) each come from content; placing all 5 on the **Sephirot Monument** (or an op command / scheduled) **triggers the event** |
| Light spreads, people become elves | Every online player with a **dormant Elf Soul** (§9) is **awakened**; **Elf NPCs** (possessed Magic Knights) spawn |
| Floating dungeon over the Royal Capital | Dimension `nusmp:royal_capital`: the capital + **Clover Castle** on the ground, the **floating dungeon** at Y 180-240 |
| Battle of Clover Castle (3 estates) | Event phase: 3 estate fights (Kira / Silva / Vermillion), players split |
| Shadow Palace | Dimension `nusmp:shadow_palace`: 10 sphere rooms + Da'at, climb to the top |
| Zagred | Your existing **Zagred boss**, with an arc finale layer (heart phase, underworld ooze) |
| Licht guards the exit | Optional **Licht** boss-or-ally (Secre unseals him → he joins the finale: Conquering Eon with everyone's mana) |
| Elves / Elf souls | **Black Clover layer on Tensura elves** (§8) + **Elf Soul** for humans (§9) |

---

## 3. Dimension A: `nusmp:royal_capital` (capital, castle, floating dungeon)

Void-ish overworld-style dimension with a built city on an island (r 320), centre (0, 64, 0). See `elf_reincarnation_layout.png`.

### 3.1 Ground: the Royal Capital & Clover Castle
| Place | Position | Notes (canon) |
|---|---|---|
| **Capital streets** | ring r 120-300, Y 64 | noble district, market, Magic Knight HQ plaza; elf raid waves land here |
| **Castle wall + gate** | r 110, gate at (0, 70, 110) | castle on **raised ground** behind a **towered wall**; **one gate with stairs down to the city**, Royal Castle Knights guard it |
| **Kira Estate** (ahead) | (0, 74, 40) | **king's bedroom in the highest tower**, **throne room** upper floor of the main building (Ratri's fight) |
| **Silva Estate** (right/east) | (60, 74, 60) | **Silva tower** (Kivn's fight; Noelle floods the room) |
| **Vermillion Estate** (left/west) | (−60, 74, 60) | Vermillion hall (Baval/elf fight) |
| **Sephirot Monument** | (0, 64, −150) plaza | 10-slot stone tree (5 stone slots active in the mod) — the event trigger |
| **Demon's Skull** | (−250, 64, −250) | giant skeleton (the demon Licht became); **Lemiel's statue** on it — side quest §5.4 |
| **Arrival / Return** | (0, 64, 300) | city gate; event joiners land here |

### 3.2 Sky: the floating dungeon ("Heavenly Tower")
- A huge **upside-down rock** (≈120×80×120) floating at **Y 180-240** above the castle, wrapped in drifting smaller rocks (Gravito Rock Zone look), mana mist.
- **Inside:** tunnels, stairs, chambers; **several entrances** on the sides (easy to infiltrate, canon). **Central chamber:** a giant **mana sphere** with **Licht's artificial body** floating inside (event visual; later Licht awakens).
- **Top deck:** the 10 Apostle pedestals; during the event this is where the **Shadow Palace gate** (a black hole-portal) opens — it **shrinks over time** (canon: gate closes) → players must get in before it closes (5 min).
- **Getting up:** floating rock "stairs" (moving platforms), flying spells/brooms, Spatial magic, Henry's Mini Bull (Black Bulls pack), or the **Gravito Lift**: mana updrafts from three points in the capital (Levitation zones), which the event opens.
- **Falling off:** Slow Falling is applied automatically below Y 150 in this dimension (canon: Asta/Yuno/Mimosa fell through the bottom into water — there's a **lake** under the dungeon).

---

## 4. Dimension B: `nusmp:shadow_palace`

"A magical space between the living world and the underworld." Black stone, purple-black sky, slow fog, no day/night.

### 4.1 Layout: sephirot (Tree of Life)
Ten **spherical rooms** (inner radius 18) connected by **corridors** (3 wide); vertical corridors use **floating blocks** (`nusmp:palace_float_block`, gently bobbing platform blocks) to climb. Coordinates (x, y) on the z = 0 plane; spheres centred on these:

| # | Sephirah | Pos (x, y) | Guardian elf (host → magic) |
|---|---|---|---|
| 10 | Malkuth (entrance) | (0, 40) | **Lufulu** (Luck → Lightning) |
| 9 | Yesod | (0, 90) | **Lira** (Rill → Painting) |
| 8 | Hod | (−60, 120) | **Charla** (Charlotte → Briar) |
| 7 | Netzach | (60, 120) | **Kivn** (Letoile → Compass) |
| 6 | Tiphereth | (0, 150) | **Fana** (Fire, Phoenix Feathers Robe) |
| 5 | Gevurah | (−60, 190) | **Vetto** (Beast / Demon Beast) |
| 4 | Chesed | (60, 190) | **Elf in Kaiser** (Storm) |
| 3 | Binah | (−60, 240) | **Ratri** (Langris → Spatial) |
| 2 | Chokmah | (60, 240) | **Rhya** (Imitation) |
| 1 | Keter (top, exit) | (0, 280) | **Licht** guards the only exit (§6.9) |
| 11 | **Da'at** (appears) | (0, 215) | **stone pedestal** → **Patolli → Zagred** |

Corridors follow the classic 22 paths (10-9, 9-8, 9-7, 8-7, 9-6, 8-6, 7-6, 8-5, 7-4, 6-5, 6-4, 5-4, 5-3, 4-2, 6-3, 6-2, 3-2, 3-1, 2-1, 6-1, 10-8, 10-7). Players can choose their path up (canon: groups split into different rooms) — **you don't need to clear every room**, only reach Da'at (which opens when ≥ 5 rooms are cleared) and then Keter.
- **Entry tunnel** (from the gate) leads to Malkuth; "**strange fluctuating mana**" = random 1-s Nausea + mana flicker.
- **Underworld ooze** (finale): from Da'at, a black **ooze fluid** (`nusmp:underworld_ooze`, custom fluid) pours **downward** through corridors into lower rooms: drains magicules and HP while touched (canon: devours magic and life force). Players must stay high / on floating blocks.
- **Collapse:** after Zagred dies, the palace collapses in 90 s (falling blocks); **Valtos** (now friendly) opens portals out (canon).

### 4.2 Building it
Code-built (like your `DreamWorld` arenas): `ShadowPalaceBuilder.buildRoom(level, center, r)` = hollow sphere of `blackstone`/`polished_blackstone` with a flat floor at center.y − r/2, glowing purple runes, a sephirah sigil on the floor; corridors = tube of radius 2; vertical ones get floating blocks every 4 blocks. Da'at is built only when its stage starts (canon: "forms when the stone arrives").

---

## 5. The server event: "Elf Reincarnation" (opt-in)

### 5.1 Trigger
- All **5 Magic Stones** placed in the **Sephirot Monument** (players bring them from other content: Seabed Temple, Witches' Forest, etc.) → 1 in-game day later the event fires. Or `/nusmp elves start` (op). Or config: every N real days.
- Canon touch: the **Eye of the Midnight Sun "sacrifice"** — if the Black Bulls pack is installed, Rades/Sally/Valtos NPCs are marked and "die" (vanish in light) at the trigger.

### 5.2 The invitation (opt-in)
Broadcast to everyone, all dimensions (same `button(...)` code as the Seabed / Black Bulls events):
> ✦ **The magic stones blaze! The Eye of the Midnight Sun's base rises over the Royal Capital... and souls 500 years old are waking up.**
> **[DEFEND THE KINGDOM]** **[DECLINE]** **[WHERE?]** — 5 min to answer
- **DEFEND** → Finral-style gate to the capital Arrival. Join status tracked like before; bossbar countdown to the castle phase.
- **Players with a dormant Elf Soul** (§9) get an **extra line**: *"A voice inside you stirs: 'Let me out.'"* and two more buttons: **[RESIST]** (stay human-side, Yuno route: keep your soul, gain the Bonded perk if you finish) **[ANSWER THE CALL]** (only if server config `elfSideEnabled=true`: you awaken and fight **on the elf side** for this event — PvP; off by default).
- **DECLINE**: nothing happens to you; dormant Elf Souls of decliners **still awaken** at the trigger (canon: everyone glows), but with no event obligations — you just get the Awakened state (§9.3).

### 5.3 Flow
| Phase | Time | What happens |
|---|---|---|
| **0 The Glow** | trigger | Light sweeps the server (white flash particles on every player). Elf Souls awaken (§9.3). In `royal_capital`, the floating dungeon **rises** (cinematic: rock drifts in over the castle) |
| **1 Elves Descend** | 6 min | waves of **elf-possessed Magic Knights** (`nusmp:elf_host`, §6.1) drop from the dungeon onto the streets. Defend the civilians (count saved). Mini-boss mid-phase: **Lufulu** in the market (if not saved for the palace) |
| **2 Battle of Clover Castle** | 8 min | three objectives at once; players pick one (sidebar shows all three): **Kira throne room — Ratri** (protect King Augustus NPC), **Silva tower — Kivn**, **Vermillion hall — "Baval"** (Dice Magic elf, actually Zagred's vessel). All three must fall |
| **3 The Gate** | 5 min | the **Shadow Palace gate** opens on the dungeon's top deck and **shrinks** (radius 6 → 0 over 5 min). Gate guards: **Drowa + Eclat** (mirror/eye duo boss) and **Reve's Glamour World** trap (§6.7). Anyone through the gate goes to `shadow_palace`; anyone left outside fights the leftover elves and does the **Lemiel side quest** (§5.4) |
| **4 Shadow Palace** | until done | sephirot rooms (§4.1); clear ≥ 5 → **Da'at** forms; a player carrying the **Last Stone** (given to the "Yuno" — the first player who joined with RESIST, or a random defender) must reach Da'at. **Rhya + "Ronne"** ambush there |
| **5 The Devil Reborn** | — | "Ronne" steals the stone (Kotodama imitating Switching), places it → **Zagred's body forms** (black matter). Patolli turns **dark elf** (boss §6.3). Zagred retreats to Keter |
| **6 Finale at Keter** | — | **Zagred** (your existing boss + arc layer §6.10) with **Licht** half-awake at the exit. If the outside team finished the **Lemiel quest**, **Lemiel + Secre** fly in and unseal Licht → Licht becomes an **ally** and casts **Conquering Eon** with every player's mana (§6.9) |
| **7 Spirit Light Tree** | after Zagred | Licht + William NPC cast **Spirit Light Tree**: a giant tree over the capital; **every elf-host NPC is freed**; awakened players choose **Release** or **Bond** (§9.4). Rhya, Vetto, Fana stay (canon) and leave via portal. Collapse + Valtos portals out |
| **Fail** | 45 min total or all defenders down | the elves hold the capital; Elf Souls stay awakened (unstable) for 3 days; event can be retried |

### 5.4 Side quest outside: Lemiel's Statue
While the palace team fights: at the **Demon's Skull**, the bird **Nero** (Secre) leads players to pull the **5 stones out of the monument** (each guarded by 2 elf hosts) and put them into **Lemiel's statue**. Lemiel revives, Nero becomes **Secre**; both open a path into the palace (a second gate) and arrive at Keter → Licht ally route. If nobody does it, Licht stays a **boss** (§6.9).

---

## 6. Bosses & enemies

General elf rules (canon): pointed ears + red face tattoos on hosts; **use the host's magic** (spawn them with that `BOOK_*` and let them cast its pages, +25% power: "uses it better"); **no finesse** — every elf boss has a `Composure` meter: feints/tricks (players breaking line of sight, decoys, mirror doubles, illusions) drain it; at 0 the elf goes **wild** (dark-elf mini-state: +40% dmg, −50% accuracy, ignores tactics, takes ×1.5 damage) — canon "they fall for simple tricks". **Demon-Destroyer** (Asta's `DEMON_DESTROYER` or Licht's `LICHT_DESTROYER`) hits on a host below 25% HP **dispel** the elf instantly (canon Causality Break). Waking the host also works: talking (sneak+use) to a host below 15% with a friend-of-host item (e.g. Luck's lightning boots for Lufulu) = "the host wakes" → dispelled.

### 6.1 `nusmp:elf_host` (common enemy)
Random possessed Magic Knight: robe of a random squad, pointed ears, tattoo, random host magic from your books (Fire, Wind, Water, Earth, Lightning, Light…), 80 HP, Magic Bullet + 2 pages. Dispel instead of kill → a confused human NPC who runs home (+1 saved).

### 6.2 Lufulu (Luck → Lightning) — 500 HP
*Thunder God's Boots* (super speed, Speed III permanently), *Thunder Fiend* (blitz of 6 dashes, 8 each), *Thunder Arrow* (sniper bolt). Battle-intuition: dodges 30% of projectiles. **Counter (canon):** pin him (roots, Thread, Fire prison like Magna/Vanessa); a "plea" (sneak-use on him while he's rooted) wakes Luck.

### 6.3 Patolli (William → Light; dark elf → Demon Light) — 1400 HP
Phase 1 "Licht" (white): *Light Sword of Judgment*, *Heaven-Splitting Flash*, *Arrows of Judgment* (homing blades), *Bright Judgment Whip*, *Light Shaft of Divine Punishment* (charged unavoidable column — **reflected by mirrors/Mercury**: any Mirror/Mercury/Steel shield in the column bounces it back ×1.5), *Healing Ray of Light* (heals 15%, 30 s cd). Phase 2 **Dark Elf** (after Zagred takes his grimoire): black sclera, **Demon Light** versions (+50% dmg, purple-black), loses Healing Ray, Composure starts at 0 (wild). **Defeat (canon):** Mercury/Mirror reflection + Demon-Destroyer stab → "enter his mind" (5-s cutscene) → Patolli freed, not killed; William NPC wakes.

### 6.4 Ratri (Langris → Spatial) — 700 HP
**Ultimate shield:** an automatic space barrier destroys incoming attacks (blocks the first hit of every 3 s window). *Archangel Shootdown*: spheres that **erase** what they touch (huge damage, destroys blocks) — **only Spatial magic or Anti-Magic can stop them**. **Counter (canon):** **Slash adapts** (each consecutive hit from the same player within 2 s is +20% and the 4th ignores the shield — Jack); a **blunt Dark strike** stuns; when wild he "forgets his magic" (no shield) → a **plain punch** finishes (Finral).

### 6.5 Kivn (Letoile → Compass) — 650 HP
*Willful Compass*: redirects ranged attacks (projectiles bend away). **Close-range spells overcome it.** *Useless North*: homing needle that always finds the real player among clones/decoys. *Another Atlas*: giant compass overhead, **scrambles mana and dissolves other spells** in r 20 for 8 s (your Compass book already has an "Another Atlas" — reuse). **Counter:** fight close; flood the room (water fills = canon Noelle) slows her.

### 6.6 Lira (Rill → Painting) — 600 HP
Paints creatures (use your `PaintedConstructEntity`): *Four-Headed Lindworm* (4 elemental breaths), *Phantom Dragon Vouivre's Shout* (flying blaster), *Souterrain Giant's Strong Arm* (giant fist). **Counter (canon):** **Food magic / eating** — Charmy's wolf ate the paintings: any **Food/Cotton** hit or a thrown **Charmy's Meal** (Black Bulls pack) on a painting destroys it instantly.

### 6.7 Gate guards: Drowa (Gauche → Mirror) + Eclat (Marie → Eye) — 600 + 400 HP
*Reflect Refrain* (light bounces between mirrors and cuts what's between — **useless vs Gel**), *Large Reflect Ray*, *Mirrors Shift* (teleport to any of his mirrors), giant mirror ball. **Reflect Iris** (together): mirrors show Eclat's eyes — **anyone looking at a mirror** (crosshair on it) is **paralyzed + magic-blocked 3 s**. **Counter:** look away (it's a gaze mechanic: render warning), break mirrors, kill Eclat first; Henry's base crash (Black Bulls pack) if present.
**Reve's Glamour World** (Dorothy → Dream): a mist pulls players into a **dream sub-area** (separate small dimension or a far-off region): **falling asleep = death** — a **Drowsiness bar** fills; standing still fills it fast. Reve creates anything (random mob waves, falling furniture). **Escape (canon):** "think of an exit" → **doors appear** where you look while sneaking 3 s. Defeat: give Reve the **Dorothy doll** (crafted from a pillow + wool) → she dreams up the real Dorothy, who fights her; then normal damage.

### 6.8 Room guardians (sephirot)
- **Charla** (Charlotte → Briar, 650 HP): *Scarlet-Braided Beautiful Battle Spear*, healing; **dense mana blocks others casting in r 6** (melee/Anti-Magic only near her). Canon: Yami cuts the spear.
- **Fana** (Fire, 700 HP): **Phoenix Feathers Robe** (heals 2%/s + refuels while burning; douse with Water for 6 s to stop), fire storms; Noelle's magic fails on her (Water does ×0.5) — **Slash/melee** cuts through (Jack). **Survives** (teleports out at 10%).
- **Vetto** (Beast/Demon Beast, 900 HP): same kit as the Seabed pack's Vetto (Bear Claw, Cheetah Charge, Rhino Armor, **Chimera's Roar**, **Demon Porcupine's Stingers**, **Hydra's Regrowth** — stopped by "severing mana currents": an Anti-Magic hit or a Mana-Zone user's hit within 3 s). Canon fight: **Mereoleona took his hits to steal his mana** → **[MOD]** if a player tanks 3 hits while channeling anything, Vetto's regrowth stops for 20 s. **Survives.**
- **Elf in Kaiser** (Storm, 700 HP): storm clouds, lightning, wind push.
- **Rhya** (Imitation, 800 HP, 2 eyes + **third eye**): **copies the last spell any player cast at him** and fires it back (store last 3). Third eye opens <50%: copies 2 at once. Zagred blasts a hole through him in phase 5 (canon), he survives.

### 6.9 Licht (Sword Magic, true elf leader) — 2000 HP / ally
White hair braid, gold eyes, artificial body (vertical line under each eye, 4 dots diamond on forehead), Demon-Slayer/Dweller/Destroyer swords. As **boss** (no Lemiel route): *Origin Flash* (giant slash), *Origin Flash Barrage*, **Demon-Dweller absorbs spells and fires them back** (any spell hitting him while sword raised is returned), **weak to physical attacks** (×1.5 from melee, canon per Zagred). Defeat → he wakes properly → joins anyway.
As **ally** (Lemiel route): fights Zagred; at Zagred's last phase casts **Demon-Dweller Sword: Conquering Eon** — **every player in the room can "lend mana"** (hold use on Licht 3 s, lose 30% magicules): damage = 2% of Zagred's max HP per lender % … → disintegrates everything **except the heart** (canon). Also *Protecting Light* (with Lemiel: Speed II + Resistance I to all players).

### 6.10 Zagred — arc finale layer on your existing boss
Keep `ZagredBossEntity` + its GDD (Word Soul attacks, phases, Multilayer Barrier, loot). Add for this event only (`arcMode` flag):
- **Underworld ooze** pours from Da'at (§4.1) while he's alive.
- **Five-leaf grimoire summons** underworld creatures (you already have `GrimoireDaemonEntity` tiers).
- **Trident** attack: a thrown trident that **dismantles anything it touches** (deletes blocks in a line, big damage); **Anti-Magic cuts it** (any Anti-Magic hit on the trident destroys it).
- **Dark Magic pierces his Kotodama shields** (canon: can't block Dark Magic) → Dark damage ignores his barrier layers.
- **Heart phase:** at 0 HP the body falls apart but the **Heart** (separate small entity, 400 HP, mouths on it, regenerates the body in 30 s) remains — destroy it. **Asta-style finisher:** an Anti-Magic hit ≥ 50 on the heart = instant kill. A **"cut in half from below"** Dark slash (Yami) deals ×2 to the body.

### 6.11 Elf Quintet (optional mini-boss in the dungeon)
Rhya + Lira + Rossa + two elves cast **Elemental Quintet**: a giant light sword wrapped in four magic streams — telegraphed 4 s, one-shot zone; interrupt by killing any 2 casters.

---

## 7. Drops (BossLoot system: per-fighter rolls, pity mask, `BossDrop` grimoires — see Seabed pack §13.4-13.5)

| Boss | Grimoire | Pick-one (pity) | Other |
|---|---|---|---|
| **Zagred** | your existing GDD loot (five-leaf grimoire flag, Last Word, Shroud of Margins, Circlet) | + **Underworld Trident** (`Kind.ZAGRED_TRIDENT`: thrown; deletes up to 6 non-bedrock blocks in a line, 3 min cd) | **Devil's Heart Shard** ×1 (crafting / Forbidden Magic) |
| **Patolli** | **Patolli's Grimoire** (new `CanonBook.PATOLLI`, FOUR_LEAF, LIGHT, white/gold) 10% | **Judgment Light Orb** (relic: Arrows of Judgment 8 homing blades) · **Kippah of the Eye** (helmet: +Light dmg 15%, see invisible) | **Elf Soul Crystal** |
| **Licht** (boss route) | — (his grimoire is Asta's) | **Licht's Demon-Dweller** (exists: `LICHT_DWELLER`) · **Licht's Demon-Destroyer** (exists) · **Elf Leader's Braid Ribbon** (carried: Conquering Eon-lite: your next slash +5% per ally within 8) | |
| **Rhya** | `CanonBook.RHYA` (IMITATION → map to `COPY`) 10% | **Third Eye of Treachery** (relic: copy the last spell cast at you and cast it back once, 2 min cd) | |
| **Ratri** | `RATRI` (SPATIAL) | **Archangel Sphere** (relic: one erasing sphere, destroys blocks r 2) · **Ultimate Shield Charm** (blocks 1 hit per 20 s) | |
| **Kivn** | `KIVN` (COMPASS) | **Willful Compass** (offhand: projectiles at you bend away 30%) | |
| **Lira** | `LIRA` (PAINTING) | **Lindworm Brush** (summon a 4-headed painted lindworm 30 s) | |
| **Drowa / Eclat** | `DROWA` (MIRROR) / `ECLAT` (EYE) | **Reflect Iris Mirror** (relic: paralyze foes who look at it, 3 s) · **Mirror-Shift Locket** | |
| **Reve** | `REVE` (DREAM) | **Glamour Pillow** (place: a dream bubble r 6 where foes slow + get Drowsy) | |
| **Fana / Vetto** | (survive — drop only on 'defeat' at 10%) | **Phoenix Feathers Cloak** (chest: regen while on fire) · **Chimera's Mane** (Chimera's Roar) | |
| **Lufulu / Charla / Kaiser-elf** | host books are canon (no elf grimoire) | **Thunder Fiend Greaves** · **Scarlet Battle Spear** (`Kind.BRIAR_SPEAR`) · **Storm Cloak** | |
| **Event win (all)** | — | — | **Elf Soul Crystal** ×1, **Spirit Light Seed** (plant: a small glowing tree; standing near it removes negative effects), title **"Defender of the Clover"** |

```java
// CanonBook additions (append). Elves use the host's magic in canon; these are the elves' "own" books for drops.
PATOLLI("Patolli", "FOUR_LEAF", "LIGHT", 0xF0ECE0, 0xD8B050, 0xC02020, null),
RHYA("Rhya", "THREE_LEAF", "COPY", 0x1A1A1A, 0xF0F0F0, 0xC02020, null),          // Imitation Magic → COPY
RATRI("Ratri", "THREE_LEAF", "SPATIAL", 0x2A3A6A, 0xE0E0F0, 0, null),
KIVN("Kivn", "THREE_LEAF", "COMPASS", 0x3A6A4A, 0xF0E8D0, 0, null),
LIRA("Lira", "THREE_LEAF", "PAINTING", 0xF0F0F0, 0x9AD0C0, 0, null),
DROWA("Drowa", "THREE_LEAF", "MIRROR", 0x5A50B0, 0xF0F0FF, 0, null),
ECLAT("Eclat", "THREE_LEAF", "EYE", 0xE0C0E0, 0x6A4A8A, 0, null),
REVE("Reve", "THREE_LEAF", "DREAM", 0xE88AA0, 0xF8E8F0, 0, null),
```

---

## 8. Black Clover layer for **Tensura elves** ("Elf Heritage")

Your mod already reads the player's Tensura race family (`RaceBuffs.tensuraFamily` → `Race.ELF` when the race id contains "elf") and adds +8% speed, +2 HP. Add on top (all in `multiverse/ElfHeritage.java`, called from the same 2-s tick):

| Trait | Canon basis | Effect |
|---|---|---|
| **Immense Mana** | elves cast big spells with little effort | grimoire page **cost −15%**, max magicules +10% (via your mana API / `EnergyBridge`) |
| **Mana Sense** | elves sense mana | hostile casters within 24 blocks **glow** briefly when they cast; see invisible mages as faint outlines |
| **Stone Affinity** | only elves can fully use magic stones | Magic Stone items/relics (Vetto's Third Eye, stone fragments, Elf Soul Crystal) **never inflict Weg** (§8.1) on elves and are +25% stronger |
| **Pointed Ears** (cosmetic) | elf look | render layer: ear model on the player head (toggle in settings) |
| **Third Eye (Forbidden)** | elves' Forbidden Magic can make a third eye | at grimoire mastery ≥ 80% (`masteryFrac`): unlock **Third Eye** (sneak + book key, once per day): 30 s of +25% magic damage, see through walls 16 blocks, then Weakness I 60 s |
| **No Finesse** (drawback) | elves lack combat skill | **−10% melee damage** and **Composure**: taking 5 feint-type hits (attacks from behind / from invisible foes) in 10 s → "Flustered" (−20% accuracy: projectiles spread) 5 s |
| **Despair → Dark Elf** | despair turns elves dark | when below 20% HP **and** an ally died within 30 s nearby, OR via Forbidden Magic: **Dark Elf form** 20 s: skin/sclera shader, +40% damage, magic turns "Demon" (purple-black VFX), **can't use healing or support pages**, Composure 0; afterwards Nausea + Weakness II 30 s. Usable deliberately once per day (sneak + double jump) |
| **Elf Ancestry bond** | elves' souls tie to the Tree | elves near a **Spirit Light Seed** tree or World Tree magic get Regeneration I |

### 8.1 Weg (curse for non-elves using magic stones)
Humans (and others) who use Magic Stone relics get the **Weg** debuff stack (+1 per use, −1 max HP per stack, decays 1 per in-game day; at 5 stacks: Wither I while using magic). Elves and **Bonded** humans (§9.4) are immune. (Ties Vetto's Third Eye relic in the Seabed pack to canon.)

### 8.2 Code sketch
```java
public final class ElfHeritage {
    static final ResourceLocation COST = NUSMP.id("elf_heritage_cost");
    public static boolean isElf(Player p) { return MultiverseProfile.race(p) == Race.ELF; }

    /** Hook: GrimoireBook's cost calculation (where costPercent/costFloor are applied). */
    public static double costMult(Player p) { return isElf(p) || ElfSoul.state(p) == ElfSoul.State.BONDED ? 0.85 : 1.0; }

    /** From RaceBuffs.onPlayerTick (every 2 s). */
    public static void tick(ServerPlayer p) {
        if (!isElf(p)) return;
        Composure.decay(p);
        if (DarkElf.active(p) && DarkElf.ending(p)) DarkElf.end(p);
    }

    /** LivingIncomingDamageEvent: No Finesse melee penalty + Composure feints. */
    public static void onHurt(LivingIncomingDamageEvent e) {
        if (e.getSource().getEntity() instanceof Player atk && isElf(atk) && !AntiMagic.isMagic(e.getSource()) && !DarkElf.active(atk))
            e.setAmount(e.getAmount() * 0.9f);
        if (e.getEntity() instanceof ServerPlayer v && isElf(v) && e.getSource().getEntity() instanceof LivingEntity a
                && (a.isInvisible() || behind(v, a))) Composure.feint(v);                 // 5 in 10 s → Flustered
    }
}
```

---

## 9. **Elf Soul** — the human chance of a second soul

### 9.1 Who gets one
- Every player whose Tensura race family is **HUMAN** rolls once, on first grimoire acceptance (`GrimoireAcceptance`): **8% chance** (config `elfSoulChance`) to carry a **dormant Elf Soul**. Higher for some magic attributes (canon: host body must match the soul): **Light, Mirror, Spatial, Painting, Compass, Dream, Briar, Lightning, Wind, World Tree → 15%**.
- The soul gets a **name** (random elf name list: Lumiel-style syllables, or a canon name if it fits your magic, e.g. Light → "a soul like Patolli's", Wind → like Yuno's) and an **affinity** = your magic.
- **Asta rule:** players with **Anti-Magic** (no mana) **never** get one. Devils (mod race) don't either.
- You **don't know** you have it. Hints: at night near magic stones, a whisper in the action bar (*"...this body is familiar..."*), your grimoire glows faintly when the Sephirot Monument has stones in it. A **Soul-Reading** NPC (Witches' Forest: the Witch Queen, or Gifso's thought-reading) can tell you.

### 9.2 States
`ElfSoul.State`: `NONE`, `DORMANT`, `AWAKENED`, `BONDED`, `RELEASED`. Stored in player persistent data (copy on `PlayerEvent.Clone`) + synced for the render layer.

### 9.3 Awakened (after the trigger, or early via Forbidden Magic / a magic-stone ritual)
- **Look:** pointed ears + **red face tattoo** (render layer; tattoo pattern seeded from the soul name), hair tint lighter.
- **Power:** +25% magic damage with your attribute (canon: "the elf uses the host's magic better"), magicule max +20%, Mana Sense (as §8).
- **The other soul pushes:** an **Elf Sway** meter (0-100) on the HUD:
  - rises when you use magic in combat (+1 per page), when you kill, near other awakened elves/elf hosts (+1/10 s);
  - falls when you sleep in a bed (−30), eat with friends (Charmy meals, −10), stand near your **Bond item** (§9.4), or say no: **Resist** (sneak 5 s, −15, 60 s cd);
  - **at 100: Possession Episode** — 15 s where the elf takes over **but you keep control of movement** (no griefing your own friends): your attacks auto-target the nearest creature (allies included only if `elfPvpPossession=true`, default false → only hostiles/neutral mobs), +50% damage, you speak elf lines in chat (*"Humans... you took everything from us."*), then Sway resets to 50 and you get Nausea 10 s.
- **Removing it early:** a Demon-Destroyer hit (Asta's or Licht's sword, from another player) when you consent (a confirm prompt) → **Released** (§9.4). The Demon-Slayer does **nothing** (canon fact 4).

### 9.4 Endings (choose at the Spirit Light Tree, or any time later at a Spirit Light Seed tree with a Demon-Destroyer holder present)
| Ending | Canon basis | Result |
|---|---|---|
| **Bonded** ("Yuno route") | Yuno kept control with an elf inside | permanent: **ears optional, no tattoo**, Elf Heritage traits (§8) **except No Finesse**, magic cost −15%, Weg immunity, Sway meter gone. Requires finishing the event on the RESIST side **or** keeping Sway < 50 for 7 in-game days while Awakened |
| **Released** | elves leave the hosts (Spirit Light Tree) | the soul departs in light: you get an **Elf Soul Crystal** (relic: once per day, 30 s of the Awakened buffs with no Sway) and the **"Second Soul"** title; tattoo stays faint (canon: may remain) as a cosmetic option |
| **Twice-Reincarnated** (rare, 1% / only if you **died while Awakened twice**) | Rhya/Vetto/Fana kept their bodies | **[MOD] secret:** you **become** the elf — your race family is reported as `ELF` by this mod (Tensura race unchanged; mod treats you as elf for §8), with a Third Eye unlocked |

### 9.5 Code sketch (`multiverse/ElfSoul.java`)
```java
public final class ElfSoul {
    public enum State { NONE, DORMANT, AWAKENED, BONDED, RELEASED }
    static final String K = "nusmp_elf_soul";            // {State, Name, Affinity, Sway, Pattern}

    /** Called once from GrimoireAcceptance after a human accepts a grimoire. */
    public static void roll(ServerPlayer p, MagicType magic) {
        CompoundTag t = p.getPersistentData().getCompound(K);
        if (!t.isEmpty() || RaceBuffs.tensuraFamily(p) != Race.HUMAN || magic == MagicType.ANTI_MAGIC) return;
        double chance = NUConfig.ELF_SOUL_CHANCE.get() * (AFFINE.contains(magic) ? 15.0 / 8.0 : 1.0);
        t.putString("State", (p.getRandom().nextDouble() < chance ? State.DORMANT : State.NONE).name());
        t.putString("Name", ElfNames.random(p.getRandom()));
        t.putString("Affinity", magic.name());
        t.putInt("Pattern", p.getRandom().nextInt(8));    // tattoo variant
        p.getPersistentData().put(K, t);
    }

    static final Set<MagicType> AFFINE = EnumSet.of(MagicType.LIGHT, MagicType.MIRROR, MagicType.SPATIAL, MagicType.PAINTING, MagicType.COMPASS,
            MagicType.DREAM, MagicType.BRIAR, MagicType.LIGHTNING, MagicType.WIND, MagicType.WORLD_TREE);

    public static State state(Player p) {
        String s = p.getPersistentData().getCompound(K).getString("State");
        return s.isEmpty() ? State.NONE : State.valueOf(s);
    }

    /** The event's Glow: every DORMANT soul online wakes. */
    public static void awakenAll(MinecraftServer s) {
        for (ServerPlayer p : s.getPlayerList().getPlayers()) if (state(p) == State.DORMANT) awaken(p);
    }

    static void awaken(ServerPlayer p) {
        set(p, State.AWAKENED); setSway(p, 30);
        VfxSpawn.send(p.serverLevel(), VfxShape.GAME_BOARD /* replace with an ELF_GLOW shape */, p.position(), p.position(), 0xFFFFF4C0, 60, 1.5f);
        p.sendSystemMessage(Component.literal("Your body glows... another soul opens its eyes inside you: "
                + p.getPersistentData().getCompound(K).getString("Name")).withStyle(ChatFormatting.GOLD));
        ElfSoulSync.send(p);                               // client: ears + tattoo layer
    }

    /** +Sway per page cast in combat (hook in GrimoireBook after a successful cast). */
    public static void onCast(ServerPlayer p) { if (state(p) == State.AWAKENED && p.getLastHurtByMobTimestamp() > p.tickCount - 200) addSway(p, 1); }

    static void addSway(ServerPlayer p, int n) {
        int s = Math.min(100, sway(p) + n); setSway(p, s);
        if (s >= 100) Possession.start(p, 300);            // 15 s episode, see §9.3
    }
    // sway/setSway/set: CompoundTag helpers; Possession: tick-driven auto-targeting (hostile/neutral only unless config), chat lines, end → sway 50
}
```
Also: `MultiverseProfile.race(p)` — add `if (ElfSoul.state(p) == TWICE) return Race.ELF;` for the secret ending; `PlayerEvent.Clone` → copy `nusmp_elf_soul`; client `RenderLayer` for ears/tattoo on `PlayerRenderer` (`EntityRenderersEvent.AddLayers`).

---

## 10. Code: event + dimensions (sketch)

Package `com.newuniverse.nusmp.elves`.
```java
public final class ElfReincarnationEvent {
    public enum Phase { IDLE, INVITE, GLOW, DESCEND, CASTLE, GATE, PALACE, REBORN, FINALE, TREE, FAIL }
    static Phase phase = Phase.IDLE;
    static final Set<UUID> joined = new HashSet<>(), resisting = new HashSet<>(), elfSide = new HashSet<>();
    static UUID stoneBearer;          // the "Yuno": carries the Last Stone into the palace
    static int civiliansSaved, roomsCleared;
    static boolean lemielDone;

    public static void start(MinecraftServer s) {
        phase = Phase.INVITE;
        Component msg = Component.literal("✦ The magic stones blaze! The Eye of the Midnight Sun's base rises over the Royal Capital... ").withStyle(ChatFormatting.GOLD)
            .append(button("[DEFEND THE KINGDOM]", "/nusmp elves join", ChatFormatting.GREEN)).append(" ")
            .append(button("[DECLINE]", "/nusmp elves decline", ChatFormatting.RED)).append(" ")
            .append(button("[WHERE?]", "/nusmp elves where", ChatFormatting.YELLOW));
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            p.sendSystemMessage(msg);
            if (ElfSoul.state(p) == ElfSoul.State.DORMANT) p.sendSystemMessage(Component.literal("A voice inside you stirs: \"Let me out.\" ")
                .withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(button("[RESIST]", "/nusmp elves resist", ChatFormatting.AQUA))
                .append(NUConfig.ELF_SIDE_ENABLED.get() ? Component.literal(" ").append(button("[ANSWER THE CALL]", "/nusmp elves answer", ChatFormatting.DARK_RED)) : Component.empty()));
        }
        SpellRuntime.later(s.overworld(), 20 * 60 * 5, () -> glow(s));
    }

    static void glow(MinecraftServer s) {
        phase = Phase.GLOW;
        ElfSoul.awakenAll(s);
        ServerLevel cap = s.getLevel(RoyalCapital.DIM);
        FloatingDungeon.rise(cap);                                   // cinematic: BlockDisplay rocks drift in, then the real structure is placed
        stoneBearer = resisting.stream().findFirst().orElse(joined.stream().findAny().orElse(null));
        phase = Phase.DESCEND;
    }
    // tick: DESCEND → spawn elf_host waves from the dungeon underside (18 + 6/defender), count saved civilians;
    // CASTLE → spawn Ratri (Kira throne), Kivn (Silva tower), Baval (Vermillion), sidebar; all dead → GATE;
    // GATE → ShadowPalaceGate entity on the top deck, radius 6→0 over 6000 ticks; walking in → ShadowPalace.enter(p);
    // PALACE → roomsCleared ≥ 5 → ShadowPalaceBuilder.buildDaat(); stoneBearer enters Da'at → REBORN (Rhya + Ronne, Patolli dark elf);
    // FINALE → Zagred.spawnArc(level, KETER, lemielDone) ; lemielDone → Licht ally + Secre/Lemiel NPCs;
    // TREE → SpiritLightTree.cast(cap): free all elf_host, ElfSoul ending prompts, rewards (BossLoot) ; FAIL at 45 min.
}
```
Dimensions (`data/nusmp/dimension/royal_capital.json`, `shadow_palace.json`) follow the same flat/void JSON as the other packs; `shadow_palace` dimension_type: `fixed_time: 18000`, `has_skylight: false`, `ambient_light: 0.15`, `effects: nusmp:shadow_palace` (purple-black sky in a `DimensionSpecialEffects`, like `DreamSkyClient`).

Registration: entities `elf_host`, `lufulu`, `patolli`, `ratri`, `kivn`, `lira`, `drowa`, `eclat`, `reve`, `charla`, `fana_elf`, `vetto_elf`, `kaiser_elf`, `rhya`, `licht`, `zagred_heart`, `lemiel`, `secre_npc`, `nero`, `valtos_friendly`; blocks `sephirot_monument`, `palace_float_block`, `underworld_ooze` (fluid), `spirit_light_seed`; items: drops (§7), `dorothy_doll`, `elf_soul_crystal`; commands `/nusmp elves start|stop|join|decline|where|resist|answer`, `/nusmp elfsoul get|set <player> <state>` (op).
Config: `elfSoulChance` (0.08), `elfSideEnabled` (false), `elfPvpPossession` (false), `elfEventIntervalDays` (0 = off).

## 11. Build order
1. Elf Heritage (§8) + Elf Soul roll/dormant/hints (§9.1-9.2) — small, ships value immediately.
2. `royal_capital` dimension + castle + monument; Elf Soul awaken + render layer + Sway.
3. Event phases 0-2 (invite, glow, descend, castle bosses).
4. Floating dungeon + gate; `shadow_palace` + sephirot rooms + guardians.
5. Patolli (two phases), Zagred arc layer + heart, Licht boss/ally, Lemiel quest.
6. Spirit Light Tree ending, Bond/Release, drops, polish.


---

## Elf Reincarnation: research digest

# Elf Reincarnation event: canon digest (Black Clover Fandom wiki)

Source: blackclover.fandom.com wikitext via the MediaWiki API, pulled 2026-12-09. Facts only. "ch" = manga chapter, "ep" = anime episode, as the wiki cites them.
Full cleaned pages: `ELF_REINCARNATION_WIKI_REFERENCE.md` (same folder). Images: `refs/` with `refs/index.json`.

## 0. READ FIRST: the arc number is wrong

- On the wiki, **"Arc 4" is the "Eye of the Midnight Sun Encounter Arc"** (ch 38-56, ep 28-39). It covers Nairn child kidnapping (Neige, Baro, Sally), the first Licht appearance (Yami vs Licht), Valtos, the Third Eye (Rhya, Vetto, Fana) and the hunt for the traitor captain Gueldre. It has **no elf reincarnation, no floating castle and no Shadow Palace**. At that point "Licht" is only a light-magic terrorist; he is revealed much later to be the elf Patolli.
- Everything the designer asked for is in **Arc 8, the "Elf Reincarnation Arc"** (エルフ転生編, ch 150-228, ep 96-157). The trigger comes at the end of Arc 7, the Royal Knights Arc (ch 147-149, ep 94-95).
- This digest covers Arc 8, plus the Arc 7 trigger and the Arc 4 seeds. The Arc 4 page is kept in the reference file because it is the first Licht/Third Eye encounter.

Arc 4 seeds worth reusing: "Licht" (really Patolli in William Vangeance's body) uses Light Magic and a four-leaf grimoire, and he heals himself with recovery magic. Yami says Dark Magic is Light's natural enemy. Gauche's Mirror Magic reflects Licht's charged light spell, so mirrors are Light's other natural enemy (ch 46-49). Rhya the Treachery (Imitation Magic), Vetto the Despair (Beast Magic) and Fana the Hatred (Fire/Spirit Magic) are the "Third Eye", described as the opposite of the clover symbol. They seal a light-swelling Licht in crystal and teleport out (ch 50-53).

## 1. Timeline, step by step

1. **500 years ago: Massacre of the Elf Tribe.** The elf leader Licht (four-leaf grimoire, Sword Magic) marries the human princess Tetia, sister of Prince Lemiel Silvamillion Clover, and she is pregnant with twins. The devil Zagred possesses a minister and turns the royals against the union. On the wedding day the royals steal Lemiel's magic-siphon tool, which absorbs the elves' magic and feeds it to the royals. A barrier traps the elves, and Zagred rains imitation Light Magic spears so that Lemiel gets the blame. Licht's grimoire is corrupted into a **five-leaf** grimoire by his despair. To stop Zagred possessing him, he uses the magic stones to turn himself into a giant **demon** and asks Lemiel to kill him. Lemiel kills the demon, and its skeleton becomes the "Demon's Skull" near Hage. Secre Swallowtail seals Zagred in an Eternal Prison with the stones, but before the seal closes Zagred casts **Noad Nephesh**, which suspends every elf soul, and his own, to reincarnate in the far future. Secre then seals the wounded Lemiel into a statue. Tetia and one twin survive, and their descendants found Elysia. (Massacre of the Elf Tribe; ch 148, 197-200)
2. **Patolli awakens first.** The young elf Patolli wakes in **William Vangeance's** body. William later becomes captain of Golden Dawn. Patolli finds he looks like Licht, gets a four-leaf grimoire with **Light Magic** at a Grimoire Tower, and founds the Eye of the Midnight Sun, posing as "Licht". (ch 148, ep 95)
3. **He revives the Third Eye with the spell Evil Eye.** Rhya goes into a human body that resembles his own, Vetto into a persecuted beast-magic human, and Fana into a human girl also named Fana. Patolli needs more mana and sacrifices, so he hunts the magic stones. (ch 149)
4. **Magic stones are gathered** into the stone "Tree of Life monument" (sephirot). Five known stones: Sosshi Village, Fuegoleon, Seabed Temple, Ursula's, and Yuno's pendant. Patolli takes the last ones from Julius Novachrono, whom he kills. (ch 146-147)
5. **Trigger (ch 147-149, ep 94-95).** In the base, Patolli sets the final stone and the monument glows. He reveals that his human followers Valtos, Rades and Sally were marked as sacrifices for the forbidden magic, and every Eye of the Midnight Sun member dies. The light spreads across the kingdom. People everywhere glow, Royal Knights included, and their bodies are taken by elf souls. Licht's artificial body, suspended in a mana sphere inside the base, awakens but is unresponsive.
6. **Early fights at the base (ch 150-157).** Asta, Zora and Mereoleona face Lira (in Rill) and Rhya. Mereoleona stays behind against five elves (ch 151-153). Asta and Yuno face two elves, then Licht (ch 154-157). Licht takes the Demon-Dweller Sword, beats them, and then **sends his grimoire and swords back to Asta**, saying the grimoire is no longer his. Ado steers the floating dungeon toward the Clover Kingdom.
7. **Elves rampage across the kingdom (ch 158-172):**
   - Hage: Asta and Yuno vs a poison-plant elf. Licht's third sword, the **Demon-Destroyer Sword**, first appears and dispels the reincarnation (ch 158-160).
   - Magna, Vanessa and Asta vs Lufulu in Luck (ch 160-163).
   - The Black Bulls' mobile base vs three elves at Hecairo (ch 165-166).
   - Royal Capital: Yami vs two elves (in Owen and Marx), then Yami vs Charla in Charlotte (ch 168-170).
   - Crimson Lion base: the Crimson Lions, then Fuegoleon, vs the elf in vice-captain Randall (ch 170-172).
8. **Battle of Clover Castle (ch 173-181, ep 107-110).** The floating base arrives over the Royal Capital and its castle. Ratri, Kivn and "Baval" each lead elves into one of the three royal estates: Kira, Silva and Vermillion. The Magic Knights win room by room.
9. **Shadow Palace opens (ch 182, ep 110).** The ten Apostles of Sephirah gather on top of the floating base, called the "Heavenly Tower" in this chapter, and summon the Shadow Palace, a dark castle that appears over Clover Castle. "Baval", really Zagred, explains that once the final stone sits on the Palace pedestal, the elves fully reincarnate and the human souls go to the underworld. Fana and Vetto wake in new artificial bodies made from Sally's research.
10. **Gate guards (ch 183-190).** Reve (in Dorothy) traps Black Bulls in the dream world Glamour World. Drowa (in Gauche) and Eclat (in Marie) fight Asta, Grey, Gordon and Henry. The gate starts shrinking. Fuegoleon, Mereoleona, Mimosa, Nozel, Noelle and Asta fly in before it closes.
11. **Inside the Shadow Palace (ch 191-212, ep 113-120).** Mimosa maps the palace: one elf per spherical room, and the boss at the top. The duels: Lira vs Asta and Mimosa, then Charmy; Fana vs Noelle and Jack; Vetto vs Mereoleona; the elf in Kaiser vs Fuegoleon. Yuno, carrying the last stone, reaches the second-top room and fights Rhya, Patolli and Ronne.
12. **The devil reborn (ch ~196-199).** "Ronne" is Zagred, who has moved from Baval's body into Ronne's. He uses Kotodama Magic to imitate Ronne's Switching Magic, steals Yuno's stone and blasts a hole through Rhya. He sets the stone on the pedestal, and black matter forms into his own body. He reveals the truth of the massacre, takes Patolli's grimoire (now **five-leaf** from despair), and turns Patolli into a **dark elf**.
13. **Patolli redeemed.** Nozel's Mercury Magic beats dark-elf Patolli. Asta stabs him with the Demon-Destroyer Sword and enters his mind, and Patolli breaks out of the dark-elf form.
14. **Top floor.** Licht, half-awake, guards the exit, joined by Yami and Charla. Zagred opens an underworld portal, and a magic-devouring ooze floods the lower floors. Outside, Nero leads Finral to pull the stones from the monument and place them in Lemiel's statue on the Demon's Skull. Lemiel revives and Nero turns back into **Secre Swallowtail**. They fly in, and Secre unseals Licht's soul.
15. **Zagred falls (ch 201-211, ep 116-119).** Licht absorbs every elf's magic and slashes Zagred apart, but Zagred's heart survives and regenerates him. Asta, in Black Form with an upgraded sword, and Yuno, with Spirit of Zephyr, cut into him. Yami cuts him in half from below. Asta's final slash cuts him in two, and the devil in Asta's grimoire (Liebe) watches him disintegrate.
16. **Ending (ch ~212-215).** Valtos, now on the humans' side, teleports the groups out of the collapsing palace. Patolli lets Asta dispel him, and William wakes. Licht and William cast Demon-Dweller Sword: Spirit Light Tree, linking every elf soul to a giant tree, and Asta sends Anti Magic through it. **All elves leave their hosts except Rhya, Vetto and Fana**, whose doubly-reincarnated souls keep their soulless bodies. Lemiel crumbles to dust. Rades Spirito resurrects Patolli in Licht's artificial body. The Devil Trial follows, then the Heart Kingdom chapters (still Arc 8).

## 2. The floating castle and dungeon(s)

There are **two** structures. Do not merge them.

### A. The floating dungeon (Eye of the Midnight Sun base, "Heavenly Tower")
- It starts in the **Gravito Rock Zone**, a misty forest west of the Clover Kingdom. Dense mana keeps big rocks afloat, and the largest rock holds a dungeon used as the hideout.
- Inside: a network of tunnels, stairs and chambers, with **several entrances** to the outside, so it is easy to infiltrate.
- **Central chamber:** Licht's artificial body, made by Sally, floats in a giant mana sphere.
- The Royal Knights raid it in ch 133-138 and 146-157 (event: Attacking the Eye of the Midnight Sun Base).
- After the reincarnation, the elf **Ado** (Spatial Magic, in Cob Portaport) gathers the elves and **steers the dungeon** over Hage to Clover Castle. It **hovers over the Royal Capital**, and elves "descend from the base" onto the city.
- Licht's magical blast drops Asta, Yuno and Mimosa through the bottom of the dungeon into water below.
- The Apostles summon the Shadow Palace from its top. The Shadow Palace is reached through a gate, a "hole", "on the other side of the enemies' base". The gate shrinks over time.

### B. The Shadow Palace (影の王宮)
- A "magical space between the living world and the underworld", a gateway to the underworld. It looks like a **large black castle**. Canonically it "exists within Clover Castle"; ancient elves let humans guard it, and **only the ten Apostles of Sephirah can open it**.
- **Layout: a giant sephirot (Tree of Life).** Ten spherical rooms are joined by corridors. Walls and floors are stone blocks, and **vertical corridors have floating blocks** for climbing.
- The **top room holds the only exit**, which Licht guards. One elf waits in each room, and the "boss" is at the top.
- When Yuno's stone enters the palace, an **eleventh room** forms: Da'at, at the point where the ten meet. It holds a **large pedestal** for the final stone. Placing the stone completes the reincarnation, or, as Zagred actually used it, summons his body from the underworld.
- Hazards: strange fluctuating mana in the entry tunnel; Zagred's underworld ooze, which devours magic and life force and pours downward through the rooms; collapse after Zagred dies.
- How people got in: they flew through the gate before it closed. Nero let Yuno in using Yuno's necklace. Lemiel opened the portal with Light Magic and Secre's Sealing Magic.

### Clover Castle (the target under the floating base)
Clover Castle stands on raised ground in the Royal Capital, behind a towered wall. The only entrance is a gate with stairs down to the city, guarded by the Royal Castle Knights. From the gate, the Kira Estate is ahead, the Silva Estate to the right and the Vermillion Estate to the left. The king's bedroom is in the highest tower of the Kira Estate, and the throne room is on an upper floor of the main building.

## 3. Bosses

Ears turn pointed on every possessed host. Hosts also gain red face tattoos.

**Licht (true elf leader).** Sword Magic; four-leaf grimoire that became five-leaf, later Asta's. White skin, gold eyes, white hair in a single braid. His artificial body has a vertical line under each eye and four dots in a diamond on the forehead. Weapons: the Demon-Slayer, Demon-Dweller and Demon-Destroyer swords. Spells:
- *Origin Flash*: a giant slash, strong enough to stop a tornado.
- *Origin Flash Barrage*: multiple giant slashes.
- *Demon-Dweller Sword: Conquering Eon*: absorbs allies' magic and releases it as one slash. It disintegrated Zagred except his heart.
- *Protecting Light* (with Lemiel): a protective aura that also boosts allies' speed.
- *Spirit Light Tree* (with William): a giant shining tree that links allies.
- The Demon-Dweller Sword absorbs spells and fires them back, which he did to Yuno's Spirit Storm and Yami's slash.
- Weakness (per Zagred): the sword is poor against physical attacks, and Kotodama Magic can bind it.
- He fights Asta and Yuno in ch 156-157 and Zagred in ch 201-211.

**Patolli (fake "Licht", leader of the Eye of the Midnight Sun).** Host: William Vangeance. Light Magic, with Demon Light Magic as a dark elf; four-leaf grimoire, corrupted to five-leaf. Looks like Licht: white hair, gold eyes, red crescent tattoos with three buds beside the eyes, two red dots instead of eyebrows. Braided extensions, a kippah with an eye-cross over his forehead, white hooded robe, black shawl. His right forearm is withered and bandaged from Julius's attack. As a dark elf his skin darkens and his sclera turn black. Spells:
- *Light Sword of Judgment*: thrown light shards.
- *Heaven-Splitting Flash*: beams from orbs of light.
- *Arrows of Judgment*: a sphere that flattens into countless homing light blades.
- *Bright Judgment Whip*: an erratic light whip that can level a cave.
- *Light Shaft of Divine Punishment*: a charged, unavoidable column of light. **Mirrors and mercury reflect it.**
- *Healing Ray of Light*.
- *Storm of Light Imperial Swords of Conviction* (with Drowa): light swords bounced between mirrors.
- *Evil Eye*: the reincarnation spell.
Beaten by Nozel, because Mercury Magic reflects Light, and by Asta's Demon-Destroyer Sword plus a talk inside his mind.

**Zagred (final boss, the "Word Devil").** High-ranking devil; Kotodama Magic; Patolli's five-leaf grimoire. Tall and lithe, with black bat wings, black horns, claws and an arrow-tipped tail. Pale skin under a black coating, black pointed teeth, red irises with pink slit pupils. He can open **extra mouths all over his body, even on his heart**. Without a body he is a dark cloud with eyes and a mouth. Possession chain: a minister 500 years ago, then Baval (David Swallow), then Ronne, then his own body. Kotodama Magic:
- He speaks the effect into being, no grimoire needed: lightning spear, raining swords, shields, crushing force, binding, iron spears, vacuum wall, fire, withering plants, self-healing, and reattaching limbs.
- He imitates other magic: Light, Dice, Switching.
- With the five-leaf grimoire he summons underworld creatures and an ooze that eat magic and life force, and a **trident** that dismantles anything it touches.
Weaknesses: **Kotodama cannot block Dark Magic**, cannot directly command a living being to die, and its strength scales with mana spent. Anti Magic cuts the trident. The **heart** must be destroyed. Yami cut him in half and Asta finished him (ch 211).

**Rhya "the Disloyal/Treachery" (Apostle).** In a human body that resembles his own, later a second artificial-style body. Imitation Magic: he copies others' spells, including Light, Spatial, Dark, Wind and Seal. Messy black hair with white patches, a red tattoo on his left cheek, and a **third eye on his forehead** hidden under his hair. After his second reincarnation his hair turns white with black patches and his eyes gold. He kept up the lie that Lemiel betrayed the elves. Zagred blasts a hole through his gut, and Mimosa saves him. He survives the arc.

**Ratri (Patolli's cousin).** Host: Langris Vaude. Spatial Magic; three-leaf grimoire. An **automatic "ultimate shield"** of space destroys incoming attacks. *Archangel Shootdown* fires spheres that erase whatever they touch; only Spatial Magic or Anti Magic counters them. He attacks King Augustus in the Kira throne room. Jack's Slash Magic "adapts" and cuts faster with each cut, and Yami lands a Blunt Strike. Ratri goes **berserk and forgets his magic**, and Finral warps him close and punches him out (ch 179-181).

**Kivn.** Host: Letoile Becquerel; concentric-circle tattoo on the forehead. Compass Magic:
- *Willful Compass*: redirects attacks along the compass needle. Close-range spells overcome it.
- *Useless North*: a homing needle that finds the real target among clones.
- *Another Atlas*: a giant compass above the area that scrambles mana and dissolves other spells.
She attacks the Silva tower. Noelle floods the room, and Nozel shields the siblings. Noelle then makes Valkyrie armor and pierces Kivn's shield at close range (ch 175-178).

**Lira (Apostle).** Host: Rill Boismortier. Natively Scribble Magic, but he uses Rill's Painting Magic, which is stronger. Short boy with shaggy white hair; tattoos on Rill's cheeks. Painted creatures:
- *Four-Headed Lindworm*: four heads with elemental breath.
- *Phantom Dragon Vouivre's Shout*: a flying vouivre that fires blasts.
- *Souterrain Giant's Strong Arm*: a dense giant fist.
Beaten by Charmy, whose Food Magic wolf **eats his paintings** (ch 193-195, 207).

**Drowa (Apostle) and Eclat.** Hosts: Gauche Adlai and his sister Marie Adlai.
- Drowa, Mirror Magic: *Reflect Refrain* (mirrors bounce light to destroy whatever is between them; useless vs Gel Magic), *Large Reflect Ray*, *Mirrors Shift* (teleport to a mirror), and a giant mirror ball that scatters light.
- Eclat, Eye Magic. Together they cast *Reflect Iris*: mirrors show Eclat's eyes, and anyone who looks is **paralyzed and magic-blocked**.
- Henry crashes his base into them and absorbs their mana (ch 186-189).

**Fana (Apostle).** Host: the human Fana, then an artificial body aged 15. Fire Magic. *Phoenix Feathers Robe* heals and refuels stamina while its flame burns. She lost the Salamander spirit. Pink hair in two ponytails, turquoise eyes, flower crown, three dots on the forehead where her third eye was. Noelle's magic fails on her. Jack cuts through her magic. Licht later draws her mana for his attack on Zagred (ch 191-210). She survives.

**Vetto (Apostle).** Human host, then an artificial body aged 15. Beast Magic and Demon Beast Magic:
- *Bear Claw*, *Cheetah Charge*, *Rhinoceros Armor*.
- *Chimera's Roar*: a blast from a horned-lion head.
- *Demon Porcupine's Stingers*.
- *Hydra's Regrowth*: regrows limbs. It is stopped by severing the user's mana currents.
In demon form his hair turns white and a third eye opens. Look: very tall, long blond hair and beard, sharp teeth, a red tattoo across the nose. He fights Mereoleona one-on-one, and she takes his hits to steal his mana and beats him. He survives.

**Lufulu.** Host: Luck Voltia. Lightning Magic: *Thunder God's Boots*, *Thunder Fiend* (a blitz), and *Thunder Arrow* fired solo. A battle-intuition speedster. Magna and Vanessa pin him, and Asta's plea wakes Luck from inside (ch 160-163).

**Charla.** Host: Charlotte Roselei. Briar Magic: *Scarlet-Braided Beautiful Battle Spear*, plus Healing. The dense mana around her blocks others from casting. Yami cuts her spear and reaches her (ch 168-170). She later helps Yami against Zagred.

**Reve (Apostle).** Host: Dorothy Unsworth. Dream Magic, *Glamour World*: a mist pulls people and buildings into a dream world, and anyone who falls asleep there dies. Reve can create anything she imagines. Sally works out that thinking of an exit makes doors appear. The Black Bulls make a Dorothy doll, so Reve dreams up the real Dorothy, who fights her. Then Magna and Luck finish Reve (ch 183-189).

**Other elves.** Ado: Spatial Magic, host Cob Portaport, steers the base. Rossa: Sandstone Magic, host Ruben Chagar; *Variable Hardness Prison* suffocates the target in hardened sand. The elf in Puli Angel: Wing Magic; *Angel Wing* can "gift" wings to allies. The elf in Fragil Tormenta: Snow Magic; snow that puts victims to sleep, and an ice wall. Rhya, Lira, Rossa and these two cast *Elemental Quintet*: a giant light sword wrapped in four magic streams. Baval: host David Swallow, Dice Magic, later Zagred's vessel. Ronne: Apostle, Zagred's next vessel. Other hosts include Klaus, Hamon, Owen, Marx, Kaiser, Randall, Protobe, Risacca and Xerx.

The full spell table with all descriptions is in the reference file under each spell's heading.

## 4. Elf race lore

- **Look:** humanoid, **pointed ears, white hair**. Licht and Patolli have gold eyes. Elves were worshipped as gods for their magic. They lived in the Forsaken Realm.
- **Power:** immense magic power; they cast stronger spells with little effort. They are **the only people who can fully use magic stones**; humans who use the stones risk the curse **Weg**. They have Forbidden Magic that needs huge mana, including creating a **third eye**. Weakness: **most lack combat skill** and can be outsmarted by weaker humans. The Mereoleona and Ratri fights show this.
- **Apostles of Sephirah:** ten elves tied to the spots on the Tree of Life. Only they can open the Shadow Palace, and they are stronger than other elves and Magic Knight captains. Only four are alive after the arc.
- **Dark elves:** despair turns skin dark and sclera black, and the magic becomes sinister and wild. The elf loses self-control and finesse, gaining power but falling for simple tricks. Elves revived by Reincarnation Magic are **more prone** to this, because the spell needs negative mana. Lufulu, Ratri, Patolli and the Hage elf all "go wild" as their fights turn.
- **Reincarnation Magic** (forbidden; users Patolli and Zagred):
  - It puts a dead soul into a living body and needs huge mana **and a sacrifice**. The Eye of the Midnight Sun members were the sacrifice (ch 149).
  - *Evil Eye* needs **a host body similar to the soul's original**. The host soul is **forced to sleep, and waking it can break the spell**, as with Luck.
  - When the eye opens, the body's magic power rises sharply and turns sinister, and the mind becomes clouded and wicked. Revived souls carry "wicked hearts" that magnify hatred and despair.
  - The host gets **red face tattoos**, which change as the hold solidifies and may stay after removal. The ears become pointed.
  - The elf speaks as itself, keeps the host's magic attribute and often uses it **better** than the host: Lira with Painting, Ratri with Spatial, and the elves in Owen and Marx.
  - Because of the host-body match, hosts often share or resemble the elf's magic. For example, Gauche's mirrors suit Drowa, and Fana's Fire Magic suits the elf Fana.
  - A soul reincarnated **twice** keeps a soulless body when the spell is dispelled: Rhya, Vetto, Fana.
- **The hosts' souls** sleep. Some hosts sense the elf: William saw Patolli's memories and fell into "complete slumber" after Patolli killed Julius. Charlotte remembers her possession afterward.
- **Who resisted:** **Yuno**. An elf is inside him, but "Yuno was still able to remain in control of his body" (ch 154-156, 182). **Asta** is never a host; he has no mana. Asta's Demon-Slayer Sword does **not** dispel reincarnation (ch 151). Only Licht's **Demon-Destroyer Sword**, through its *Causality Break* ability, can dispel it (ch 160). The mass dispel at the end needs the Spirit Light Tree.
- **Zagred's role:** he caused the massacre, the five-leaf grimoire, the stone-powered suspension of souls (Noad Nephesh) and the deceptions that kept the elves hating humans. He wanted a body. The Patolli/Licht revenge plan was his tool from the start. "Licht" never ordered the revenge.
- **Mana Zone relevance:** Mana Zone lets a mage take over the surrounding mana: bigger spells, attacks from any angle, sharper sensing, standing in mid-air. Yuno uses it with Spirit Storm against Licht and the Apostles. Mereoleona uses it with Calidus Brachium Barrage, an all-direction fire barrage. Lemiel uses it with Lamp of Avior Gloria. The **Grand Magic Zone / Gravito Rock Zone** is where the floating base gets its lift. Kivn's Another Atlas is the elf-side counter: it scrambles area mana.

## 5. Saved files

- `ELF_REINCARNATION_WIKI_REFERENCE.md`: about 790 KB, 162 cleaned wiki pages. Order: the Arc 8 page first, then the Arc 4 page, story arcs, events, fights, elf lore, bosses, locations, magic and spells. Inline chapter refs are stripped here; the raw `.wiki` files keep them.
- `refs/`: 268 JPGs plus `index.json`. It covers the Arc 4 and Arc 8 pages, the Elf Tribe, Shadow Palace (including `Layout_of_Shadow_Palace` and `Eleventh_chamber`), Clover Castle, the Royal Capital, both battle events, and the bosses Licht, Patolli, Zagred, Rhya, Ratri, Fana, Drowa, Lira, Vetto, Kivn, Lufulu, Charla, Reve and Eclat.
- The raw wikitext of all fetched pages, with chapter citations, is in the session scratchpad: `C:/Users/Marcu/AppData/Local/Temp/claude/97bcab1ece288419/1c6dd29e-0026-4904-b8d5-cb564ef64612/scratchpad/wk/arc4/`. The scratchpad is temporary.
