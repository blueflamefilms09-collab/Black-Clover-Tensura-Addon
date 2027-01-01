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
