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
