# The Floating Castle arc: Zagred and the Shadow Palace (master layout)

A build pack for the mod session. It covers the Black Clover anime's Elf Reincarnation finale:
- the **floating dungeon** over the Royal Capital (the "floating castle");
- the **Shadow Palace** the elves summon from its top;
- **Zagred, the Word Soul (Kotodama) devil**, behind all of it.

Canon source: the Black Clover Fandom wiki (CC BY-SA), saved in the December 9 elf pack and extracted into `CANON_LOOKS_AND_MAGIC.md`. Zagred debuts in manga chapter 196 / anime episode 115.

**Read this first: most of the arc is already in the mod.** This pack is written **on top of** what is built, so nothing gets made twice.

| Already in the mod (5.48 to 5.49) | This pack adds |
|---|---|
| The Elf Reincarnation event (`/multiverse elves start`): invitation, Glow, Descent waves, Estates, Palace climb, Finale, Spirit Light Tree | **The floating dungeon** stage between Estates and Palace (§2), with its shrinking gate |
| The `shadow_palace` dimension: 10 sephirot rooms, 22 lift tubes, Da'at opens after 5 rooms | **Canon guardians per room** (§3) and the **underworld flood** |
| Fana, Vetto, Rhya, Patolli bosses (Midnight Sun set) | Arc tables for them, and the **Dark Elf Patolli** phase |
| Zagred raid boss (`arc/zagred/*`): 14 Words with counters, ward, heart, verdicts, Overwrite | **Arc mode** (§4): the anime's fight in order (possession, Da'at, Keter with Licht, Lemiel, Conquering Eon, heart and mouths) |
| Zagred's loot (Last Word, Shroud of Margins, Circlet) | **Loot for every boss**: 10 to 33 rows each (§7, `drops/`), plus the **Basic and Genesis grimoires** (`ZAGRED_GRIMOIRES.md`) |
| (not built) Licht, Lemiel, the new elf bosses, Zagred's heart and flood layer | All specified here |

---

## 1. The arc in the anime's order (what the game follows)

1. **The floating dungeon arrives.**
   - The Eye of the Midnight Sun's dungeon is a rock lifted from the **Gravito Rock Zone**.
   - Ado (in Cob) gathers the elves, and the possessed Siren Tium steers it to the **Royal Capital**.
   - Inside, Licht's artificial body floats in a giant mana sphere.
2. **The Battle of Clover Castle.** The elves hit the three royal estates:
   - **Ratri** (Spatial, in Langris) in the Kira throne room;
   - **Kivn** (Compass, in Letoile) in the Silva tower;
   - at the Vermillion estate, **Zagred inside David Swallow's body** (he took it from the elf Baval) toys with three Royal Knights using David's **Dice Magic**.
3. **The Apostles open the gate.**
   - The ten **Apostles of Sephirah** stand on top of the floating dungeon and summon the **Shadow Palace**.
   - **Reve** (Dream, in Dorothy) pulls the Black Bulls' base into her **Glamour World**.
   - **Drowa** (Mirror, in Gauche) and **Eclat** (Eye, in Marie) stay to kill the humans, and **Lufulu** (Lightning, in Luck) fights at the base.
   - The gate **shrinks**. The Magic Knights dive in before it closes.
4. **Inside the Shadow Palace**, the knights split up:
   - **Lira** (Painting, in Rill) fights Asta, Mimosa and Charmy;
   - **Fana** fights Noelle and Jack;
   - **Vetto** fights Mereoleona;
   - an **elf in Kaiser** fights Fuegoleon;
   - **Charla** follows Baval, finds him unconscious, and turns ally.
5. **The eleventh room (Da'at).**
   - Patolli, Rhya and **"Ronne"** wait for the last magic stone. Ronne is **Zagred again**: he jumped from David to Ronne.
   - "Ronne" steals the stone from Yuno with Switching Magic and **blasts a hole through Rhya**.
   - He sets the stone and **summons his own body from the underworld**.
6. **Zagred versus Patolli, Asta and Yuno.**
   - He **sends Patolli's spells back**, pins the boys with a **vacuum wall**, **impales Patolli on iron spears**, rains **swords** and **drops a wall** on them.
   - He tells Patolli the truth: Licht never wanted revenge.
   - The boys **crack his arm**, and he **speaks it healed**.
   - Patolli's despair turns his grimoire into a **five-leaf clover**. Zagred takes it, frees Patolli as a **Dark Elf**, and flies to the top.
7. **Dark Elf Patolli.** Asta and Yuno hold him off and **Nozel's Mercury** reflects his light. **Asta's sword reaches his heart**, and Patolli comes back to himself.
8. **Keter, the top room.**
   - Half-awake **Licht** guards the **only exit**.
   - Zagred: a **lightning spear** (Licht absorbs it and returns it), a **shield**, **swords**, a **crushing** word, a **binding** on Licht's sword, then a thrown **physical spear**.
   - **Charla** turns the spear aside. **Yami** cuts the binding, then cuts off Zagred's **arm and wing**, and Zagred **reattaches** them.
   - Licht returns Yami's Dark spell and **cuts off the tail**.
   - Zagred opens the grimoire: an **underworld creature and flood** that **eat magic and life force** swallow Yami and Charla, and the flood pours down to **every lower floor**.
9. **Lemiel and Secre arrive.**
   - Secre unseals Licht's soul. Licht and Lemiel are **too fast for his words**.
   - Zagred conjures the **trident** (it dismantles anything it touches) and **severs Lemiel's arm**.
   - **Asta blocks the trident** with Anti-Magic, and Zagred answers with a **storm of swords**. Secre **reattaches** Lemiel's arm.
10. **Conquering Eon.** Licht draws the **power of all the elves** into one blow, and **Zagred's body is obliterated**. **The heart survives** and rebuilds the body.
11. **The heart and the mouths.**
    - Asta's Anti-Magic **cuts through the trident**. Zagred opens **mouths all over his body**, and **portals pour out monsters**, then **giant monsters**.
    - Yuno makes a sword from **leftover mana**. Asta's Black Divider pierces Zagred's chest, but **he moved his heart to the other side**.
    - Asta hides in the **shadows of the cut monsters** and strikes from behind: a **pincer** with Yuno.
    - Asta's Black Form runs out, and Zagred grabs both boys.
    - Yami's **Dark Cloaked Dimension Slash: Equinox** **cuts him in half**. His mouths **vomit** as he tries to speak.
    - He makes a few iron spears, and Yuno breaks them while Secre heals Asta.
    - **A giant Black Divider destroys the heart.**
12. **After.** Asta's devil (Liebe) calls Zagred "elder" as he fades. **His magic keeps flooding the palace**. Everyone escapes (Valtos opens portals), and the elves' souls are released at the Spirit Light Tree.

---

## 2. The floating dungeon (the "floating castle")

- **What it is:** a mana-lifted rock island **above the event stage**. It is code-built like the Shadow Palace, so **no new dimension** is needed. The old pack's separate `royal_capital` dimension stays optional.
- **Size:** about 80 × 45 × 80 blocks, at the stage's y + 90. Smaller rocks drift around it in a slow ring, as display entities or blocks moved every 2 s only.
- **Shape:**
  - The underside is an upside-down cone of rock, stalactites and hanging crystal.
  - The top is a flat ritual deck with **ten Apostle pedestals** in a sephirot shape.
- **Inside**, four rooms joined by tunnels:
  1. **Entry caves**, with three side entrances (canon: easy to sneak into);
  2. **Ado's Door Hall**: Ado's portals move players between rooms, and he is the mini-boss;
  3. **The Central Chamber**: **Licht's body floats in a giant mana sphere** (visual only until the finale);
  4. **The Steering Room**: the possessed Siren's controls, where a lever "turns" the island (flavour).
- **Getting up:**
  - mana updrafts from three points on the stage (Levitation for 8 s);
  - floating rock steps (moving blocks);
  - or any flight the players have.
  - Under the island, falling players get Slow Falling (canon: there's a lake below).
- **Top deck: the gate.**
  - When Reve, Drowa, Eclat and Lufulu are down (or after 8 minutes), the **Shadow Palace gate** opens. It's a black portal ring 9 blocks wide.
  - It **shrinks** from 9 to 1 block over **5 minutes** (canon). Players who enter go to the palace's Malkuth room.
  - Anyone left outside fights the leftover elf waves and can rejoin at the Finale through a second gate that Valtos opens.
- **Event order v2:** Glow → Descent → **Estates (Ratri, Kivn, Baval-Zagred)** → **Floating Dungeon (Ado; then Reve, Drowa + Eclat and Lufulu on the deck)** → **Gate** → Palace climb → Finale → Spirit Light Tree.
- **Cost:**
  - The island is built once at the invitation, like the palace (about 60k blocks at 3000 per tick, roughly 20 ticks).
  - The drifting ring is at most 24 display entities.
  - The island is removed at event end.

---

## 3. Who is where (every boss and mini-boss)

HP values use the December 9 pack's scale and the boss framework's power curve. They are starting points, so tune them in play.

| Where | Boss | Host → magic | Tier | HP | Signature mechanic (canon) | In the mod? |
|---|---|---|---|---|---|---|
| Kira estate, throne room | **Ratri** | Langris → Spatial | boss | 700 | Spatial cuts (deletes space in a line), portal blinks, automatic spatial defence | new |
| Silva tower | **Kivn** | Letoile → Compass | boss | 650 | Compass needles that **turn spells back toward their caster**; Noelle floods the room | new |
| Vermillion estate | **Baval (Zagred inside)** | David → Dice | elite | 500 | Rolls dice: every roll picks a random effect. Zagred "plays" with the knights, then **flees through the gate at 50%** (foreshadowing) | new |
| Dungeon, Door Hall | **Ado** | Cob → doors | elite | 400 | Opens doors under players and swaps them between rooms; break the door frames | new |
| Dungeon deck (Glamour World) | **Reve** | Dorothy → Dream | boss | 650 | Pulls players into a dream arena (vines, baku, bladed fish). Only "luck" style dodges escape (canon: Vanessa's thread) | new |
| Dungeon deck, gate | **Drowa + Eclat** | Gauche → Mirror, Marie → Eye | boss + elite | 600 + 400 | Mirror copies and returns. Eclat's eye sees through stealth, so kill Eclat first | new |
| Dungeon deck, base | **Lufulu** | Luck → Lightning | boss | 500 | Lightning blinks. His **skin darkens** at 30% and he gets faster but reckless | new |
| Palace, Yesod | **Lira** | Rill → Painting | boss | 600 | Paintings come alive. He **panics at his own destruction** (a window when he hesitates) | new |
| Palace, Tiphereth | **Fana** | Fire + Salamander | boss | arc table | Third eye, giant Salamander, floating minerals | exists |
| Palace, Gevurah | **Vetto** | Beast (Demon Beast) | boss | arc table | Third eye, healing beast spell, crushing grapple | exists |
| Palace, Chesed | **Elf in Kaiser** | Kaiser → his magic | boss | 600 | Canon detail is thin: build him from his host's magic | new |
| Palace, Hod | **Charla** | Charlotte → Briar | ally → mini-boss | 600 | Optional fight, then she joins (canon: she turned ally) | new |
| Palace, any room | **Elemental Quintet** | five elves | elite | 5 × 150 | Giant light sword with four streams, telegraphed 4 s. Kill any 2 casters to stop it | new |
| Palace, Da'at | **Rhya** | Imitation | boss | arc table | Copies the last spell used on him. Zagred **mortally wounds him** at the start of §4: heal him for a bonus | exists |
| Palace, Da'at | **Patolli → Dark Elf Patolli** | Light → Demon Light | apex | 1400 + dark phase | Light swords and judgment rays. **Dark Elf**: huge power, no finesse, falls for feints. Reflective shields return his light (Nozel). An **Anti-Magic hit at 15% or less frees him** (he becomes an ally) | Patolli exists, dark phase new |
| Palace, Keter | **Licht** | Sword Magic | apex | 2000 | **Ally by default.** Optional boss: Demon-Dweller absorbs and returns spells, weak to physical hits (×1.5 melee) | new |
| Palace, Da'at → Keter | **Zagred** | Kotodama | apex, final | framework | §4 | exists, arc mode new |
| Summons | **Underworld giants** | none | elite | 300 each | Eat magic and life. Only Anti-Magic, Dark, Demon Light and **"remnant mana"** attacks hurt them (§4.6) | new |

**Common enemy:** the **possessed knight**, which the mod already has as the elf guard (80 HP). Look: the host's own Magic Knight robe, **red face tattoos and pointed ears**, the host's own magic used better than the host could.

---

## 4. Zagred: arc mode (the anime's fight, act by act)

Arc mode runs **only inside the event**. `/multiverse boss zagred` keeps today's standalone raid boss untouched. Each act reuses the boss's existing Words (`ZagredTable` ids in `code font`) and adds what the anime shows. The act order is `ZagredArcRules.next` (checked).

### 4.0 How strong is he? (the "how overpowered" answer)

**In canon:**
- The Apostles of Sephirah are "more powerful than Magic Knight Captains", and Zagred has "more mana than even the most powerful elves".
- **Before** his grimoire, Yami, Charla and a half-awake Licht judged themselves **"on equal footing"** with him.
- **After** the five-leaf grimoire, nobody beat him alone. It took:
  - Licht's Conquering Eon, using **all the elves' power**;
  - Asta's Anti-Magic;
  - Yami's Dark slash;
  - a pincer from two sides;
  - and a final Anti-Magic blow to the heart.

**In the game:**
- He is **the strongest boss of the Black Clover arcs before the Spade Kingdom**.
- The arc fight is built for **4 to 8 geared players plus the scripted NPC allies**. Solo is not meant to be possible.
- Expect **15-20 minutes**.

**His Kotodama is close to all-powerful, so the fight lives on its four canon limits.** These are the counters the players must learn:
1. **He must speak.** Every Word has a visible tell (the mod's on-screen Word) and can be **cut** (`ZagredComposure`).
2. **Strength decides whether his words beat a spell** (`ZagredArcRules.answer`):
   - he **returns** a light spell to its caster;
   - he **cancels** a strong one;
   - he must **dodge** a huge one.
3. **Kotodama can't touch Dark Magic or Anti-Magic.** Those go through his ward and his words.
4. **He can't make a living being simply die.** So **no instant kill, ever**. Every lethal attack is a shape you can leave.
5. **Weak point: speed.** Two fast attackers from two sides beat his reaction (Licht and Lemiel), and that's the **pincer** (§4.6).

### 4.1 Act 0: Possession (Da'at, about 1 min)

- **"Ronne"** (elf robe, hair over his eyes, cheek tattoos) waits with Patolli and Rhya at the pedestal.
- He uses **Switching Magic** on players: he swaps places with whoever carries the most damage buff, so players can't stack on him.
- Scripted: he steals the last stone, then **blasts Rhya** (the Rhya NPC goes down at 10% health). Healing Rhya to full during the fight gives the **"Disloyal no more"** bonus: +1 roll on Rhya's table.
- He sets the stone. A **black mass** rises from the pedestal and his **true body** forms (the boss spawns), on the mod's existing Gates reveal.

### 4.2 Act I: Da'at, "Nothing works on me" (power steps 1-2)

- **Hostage:** Patolli is **pinned on iron spears** beside the pedestal (an NPC who can't be hurt). A **grimoire timer** (90 s) shows Patolli's grimoire turning black, leaf by leaf.
- **Words used:**
  - **Return** (`reverse`, made stronger: projectiles follow `answer()`);
  - **Vacuum Wall** (`halt`, drawn as a pressing wall);
  - **Iron Spears** (new Word: spears rise under marked players, so move);
  - **Storm of Swords** (`swords`);
  - **Crushing Wall** (`fall`, a wall drops on a 6×6 area, so leave the shadow).
- **Goal:** **crack his arm** by dealing 15% of his health before the timer runs out.
  - **If you do:** he **speaks it healed** (gets the damage back), but every player gets **"Wounded the Devil"**: +10% damage to him for the rest of the fight. It's the canon "you hurt me" moment.
  - **If you don't:** nothing extra.
- **At 90 s:** the grimoire becomes a five-leaf clover. He takes it, frees **Dark Elf Patolli** and **flies up through the ceiling**. The Keter tube opens for the players after Act II.

### 4.3 Act II: Dark Elf Patolli (mini-boss, Da'at)

- **Look:** Patolli in William's body, dark skin, black sclera, white hair, a black aura. He speaks in short broken lines.
- **Moves:**
  - **Demon Light Sword of Judgment** (a rain of black-gold swords);
  - **Demon Light Whip**;
  - **Demon Light Shaft of Divine Punishment** (a big charged beam with a 3 s tell; reflect it with any shield block as Nozel did, or dodge).
- **Dark elf rule:**
  - +60% damage;
  - he takes feints: after a player hits him, he chases that player for 4 s, so the others free-hit;
  - he can't read Words or traps.
- **The end:** at 15% health or less, **an Anti-Magic hit purifies him**. Any Anti-Magic counts: demon swords, Asta-style magic, the anti-magic grimoire.
  - **Purified:** Patolli joins as an ally (Light Healing, and in §4.6 his **Demon Light hurts the underworld giants**).
  - **Killed without Anti-Magic:** he drops his table, but there's no ally and no "redemption" bonus.

### 4.4 Act III: Keter, the top room (power steps 3-4)

- **Licht** (NPC ally, half-awake: slow, glowing cracks on his artificial body) stands in front of the **only exit door**.
- **Zagred's Words:**
  - **Lightning Spear**: Licht absorbs it and fires it back, so the party should **stand behind Licht's sword arc** to be safe.
  - **Shield**.
  - **Swords**.
  - **Crush** (`fall`).
  - **Bind** (`seal`, on Licht's sword): Licht can't absorb until a player cuts the binding glyph. Any Dark or Anti-Magic hit does it, or 3 melee hits.
  - **Hurled Spear**: a physical spear aimed at **bound Licht**. A player with a shield or knockback who **turns it aside** (block in its path) earns the **"Charla's diversion"** bonus. Otherwise Licht takes 40% and staggers.
- **Severed limbs** (canon: Yami cut off his arm, wing, then tail):
  - Dark damage, or any burst over 8% of his health in one hit, **cuts a limb**: arm first, then wing, then tail.
  - **Arm cut:** the next Word is 1 s slower.
  - **Wing cut:** he can't fly for 15 s.
  - **Tail cut:** permanent. No more tail sweep, and he drops `arrow_tail_whip` with double chance.
  - He **speaks the arm and wing back** after 10 s. The tail stays gone.
- **Underworld Flood** (the grimoire's first page, at the end of Act III):
  - A black, eyed **creature-flood** pours from the floor of Keter **down into every lower room**.
  - It rises `floodHeight` (2 blocks every 5 s, capped below Keter's floor, `ZagredArcRules`).
  - Touching it drains 5% magicules and 2% health per second and **dissolves magic projectiles**.
  - **Pressure:** players still in lower rooms must climb, and anyone swallowed is "eaten". They're kept alive at 1 HP inside a dark bubble, like Yami and Charla, and an ally's heal frees them.
  - **Cost:** the flood is a single level number. No block changes, just a fluid-looking display and an effect on whoever is below the line.

### 4.5 Act IV: Lemiel and Secre (if the Lemiel side quest is done; otherwise skip to 4.6)

- **Lemiel** (blond, blue eyes, white and gold coat, blue fur-trimmed cape) and **Secre** (Nero's true form) **crash into Keter**. Secre unseals Licht, who is **fully awake** from now on: fast, with full absorb and return.
- **Zagred: Otherworld Trident** (`trident`). It **dismantles** what it touches: blocks in its line in unclaimed land, barriers and summons.
  - Its first throw always aims at the fastest ally (scripted: **Lemiel's arm is severed**).
  - On players it causes **Severed**: −50% attack damage for 20 s, until **Secre's reattach** (an NPC heal every 30 s) or a Heal-Word Tonic.
  - **Anti-Magic cuts the trident** (canon) and breaks it for 20 s.
- **Speed weakness:** while Licht and Lemiel attack from two sides, his Words are **20% slower** (his words can't keep up).

### 4.6 Act V: Conquering Eon, then the heart and the mouths (the Gates: the existing second health bar)

**Conquering Eon** (scripted climax):
- Licht raises his sword and gathers power.
- Players **hold use on Licht for 3 s to lend 30% of their magicules** (the "power of all the elves").
- The blow's strength is `eonFraction(lenders, lent)`: 12% per lender, plus half of all lent shares.
- If it reaches his remaining body health, **the body is obliterated** and his portal to the underworld breaks.
- **The heart survives** (`eonDestroysBody`). He rebuilds his body in **20 s**. During those 20 s the heart is a small floating target that **only Anti-Magic can damage**. Damage done to it carries into the second bar.

**The heart act** (the mod's existing `ZagredHeart` window: "he speaks, you strike"), plus three canon layers:
1. **Mouths and portals** (`call_pages`, made stronger):
   - He opens **mouths all over his body**, and each one tears a **portal** that pours **underworld monsters**, then up to **2 underworld giants**.
   - They **eat magic and life force**: magic projectiles do nothing to them.
   - They are hurt only by melee, Anti-Magic, Dark Magic, **Demon Light** (purified Patolli) and **remnant mana**: every monster a player kills leaves a 6 s "remnant" pickup that makes the player's next spell able to hurt them (Yuno's sword of leftover mana).
   - **Cost cap:** at most 12 small monsters and 2 giants alive.
2. **Heart shift:**
   - Before a heavy blow lands (one hit of 10% or more of the second bar), the glow in his chest **jumps to the other side** (0.5 s tell) and that blow does half.
   - **The answer is the pincer:** two heavy hits from directions **120° or more apart within 1 s** (`ZagredArcRules.pincer`) land on the heart wherever it is.
   - Canon: Asta hid in the monster pieces' shadows and struck from behind while Yuno came from the front.
   - Every successful pincer opens the heart for 3 s.
3. **Equinox, the Dark cut:**
   - Once per fight, a **Dark Magic hit while the heart is open** (or a pincer finished with Dark damage) **cuts him in half**.
   - For 6 s **his mouths vomit**: he can't speak (no Words) and the heart is fully open.
   - His only action is **2-4 iron spears** that allies can break.
   - **The finishing blow:** an **Anti-Magic hit on the open heart** while he is cut in half **kills him**.
   - Without Anti-Magic, the party must bring the second bar to 0 the normal way (no instant win, just slower).

### 4.7 After: Collapse (90 s)

- Zagred fades. If a player carries the mod's Anti-Magic devil, a whisper line says "Farewell, elder."
- **His flood keeps rising** (canon), up to Keter's floor this time.
- **Valtos** opens 3 portals out (the NPC ally from Spade/Midnight content, or a plain portal if he isn't built). Players who fail to leave in 90 s are carried out at 1 HP.
- Loot is rolled per fighter at the portals (§7). Then comes the **Spirit Light Tree** (already built).

### 4.8 Lines (original, in his voice: cold, amused, playful)

Add these to `ZagredLines` under an `arc` key. Original lines only; nothing is quoted from the series.
- On his body forming: "Five hundred years of borrowed mouths. Finally, my own."
- On the Return word: "Your spell? I've corrected its address."
- On a cut word: "Rude. I was mid-sentence."
- On the arm crack: "Oh? You've earned a footnote."
- On the five-leaf grimoire: "A grimoire of despair. The best paper there is."
- On Conquering Eon: "...A rough draft. I'll rewrite myself."
- On the heart shift: "Wrong page."
- On being cut in half (gagging): "Hgh, I'll... hgh..."

---

## 5. Allies (NPCs: at most 3 at once, for server cost)

| Ally | When | What it does |
|---|---|---|
| **Rhya** (wounded) | Act 0-I | Lies at the pedestal. Heal him for a bonus roll. Says what Zagred's Words are as hints |
| **Patolli** (purified) | Act II → end | Light heals (2 HP every 3 s to the lowest ally) and Demon Light against the giants |
| **Licht** | Act III → end | Absorbs and returns Zagred's lightning spear and projectile Words aimed at whoever is behind his sword. **Conquering Eon** |
| **Lemiel + Secre** | Act IV → end (side quest) | Lemiel: fast light swords, and with Licht, **Protecting Light** (Speed II and Resistance I to all players for 20 s, once). Secre: **reattaches severed limbs** (clears Severed) every 30 s, and **unseals Licht** |
| **Yami / Charla** | optional, only if the Black Bulls pack's NPCs exist | Yami cuts bindings. Charla turns the spear aside. Players fill these roles otherwise (bonuses above) |

---

## 6. Character designs (for the models)

Full canon text is in `CANON_LOOKS_AND_MAGIC.md`. Image prompts are in `IMAGE_PROMPTS.md`. Reference images are in `refs/`.

| Character | Key look |
|---|---|
| **Zagred** | **211 cm**, lithe. **Black bat wings, black horns**, clawed hands, a long **arrow-tipped tail**. Pale skin **mostly covered by a black coating** with black lines and wrinkles. **Black pointed teeth**, **red irises with pink slit pupils**. **Extra mouths open anywhere**, including on the **heart**. Without a body: a **dark gas cloud with eyes and a mouth**. |
| **Zagred (possessing Ronne)** | Elf: shaggy pale hair over the eyes, light robe, dark belt, cheek tattoos, pointed ears |
| **Zagred (in David)** | David Swallow's Royal Knight look with **two red forehead tattoos** and pointed ears, holding dice |
| **Patolli** | Licht's look: tall, white braided hair extensions, gold eyes, **red crescent tattoos with three buds beside the eyes**, two red dots instead of eyebrows, a kippah-like cap with a cross and an eye over the forehead, looped earrings, layered dark and light robes |
| **Dark Elf Patolli** | the same with **dark skin, black sclera** and a black-gold aura |
| **Licht** | tall, slender, white skin, gentle face, gold eyes, **one white braid**. Artificial body: a **vertical line under each eye**, **four dots in a diamond** on the forehead |
| **Lemiel** | blond, light blue eyes, white double-breasted gold-trimmed jacket with a dark high collar, white trousers, **blue cape with white fur**, bronze cross clasp |
| **Rhya** | tall. Second rebirth: **white hair with black patches, gold eyes**, pointed ears, a red tattoo from the jaw up over the eye, a **third eye** |
| **Vetto** | very tall and muscular, blond hair and beard, sharp teeth, a red tattoo across the nose. **Demonic:** white hair, pointed ears, a **third eye** |
| **Possessed hosts** (Lira/Rill, Kivn/Letoile, Lufulu/Luck, Ratri/Langris, Drowa/Gauche, Eclat/Marie, Reve/Dorothy, Charla/Charlotte, Ado/Cob, Baval/David) | the **host's own body and clothes**, plus **red face tattoos** (each host's pattern is in the canon file) and **pointed ears**. Lufulu's **skin darkens** with hatred |
| **Underworld monsters** | black, ink-like bodies with many eyes and mouths, dripping. Giants are 8-12 blocks tall |
| **Shadow Palace** | a **black castle**. Inside: **ten spherical rooms** in the Tree of Life, stone blocks, **floating blocks** in the vertical halls, and an **eleventh room** (Da'at) with a large pedestal |
| **Floating dungeon** | an **upside-down rock mountain** wrapped in drifting rocks, with a mana mist and a flat ritual deck on top |

---

## 7. Drops (every boss: 10 to 33 rows)

- **Shared rules:** `drops/DROP_SPEC.md`: grades, table shape, item rules.
- **Per boss:** a readable `.md` and a `.json` data file in the mod's signature format.
- **Indexes:**
  - `drops/_INDEX_capital.md` (Ratri, Kivn, Baval, Ado, Reve, Drowa, Eclat, Lufulu, Charla);
  - `drops/_INDEX_palace.md` (Lira, Fana, Vetto, the Kaiser elf, Rhya, Elemental Quintet, underworld giant, Patolli, Licht).
- **Zagred:** `drops/zagred.md` and `.json`, 33 rows, with the **Basic grimoire (2%)** and the **Genesis Five-Leaf Grimoire (once per world)**. See `ZAGRED_GRIMOIRES.md`.
- **Required code change:**
  - `bossdrops2/SignatureTable.MAX_EXTRAS` is 6 today. Raise it to **32**, keeping every other bound.
  - Zagred's table also uses two small optional fields: `signature_item` (the guaranteed trophy item) and `first_kill` (an item given only on a player's first kill). Add them to the reader, or move those two rows into `extras` at 100%.

---

## 8. Code in this pack

| File | What |
|---|---|
| `code/ZagredArcRules.java` + test | pure: Kotodama vs spell power (return, cancel, dodge, cannot touch), the heart pincer, Conquering Eon, flood height, act order. **Compiled and checked here** |
| `code/ZagredGrimoires.java` | pure: Basic (6 Words, ×1) vs Genesis (18 Words, ×5 → ×10, range and cooldown). **Compiled and checked here** |

---

## 9. Build order (one release each, behind settings: `realms.elfDungeon`, `zagred.arcMode`, `realms.arcDrops`)

1. Drops: raise `MAX_EXTRAS` and add the JSON files and new item ids. This works with today's bosses straight away.
2. The Genesis and Basic grimoires (KotodamaWords scaling hook plus the ledger `one_of_one`).
3. Zagred arc mode, Act V (Conquering Eon, the heart and the mouths). Conquering Eon needs Licht, so build the Licht NPC first.
4. The Dark Elf Patolli phase and Licht (ally, then the optional boss).
5. Zagred arc mode, Acts 0-IV, and the flood.
6. The floating dungeon stage, the gate and the capital bosses (Ratri, Kivn, Baval, Ado, Reve, Drowa + Eclat, Lufulu).
7. The palace bosses (Lira, the Kaiser elf, Charla, Elemental Quintet, underworld giants).
8. The Lemiel and Secre side quest (optional).

**Worst-case cost:**
- one event at a time, 16 players at most;
- 3 bosses and 3 NPC allies at once;
- 12 small and 2 giant underworld monsters;
- the flood is one number per tick;
- the island is built once and removed at the end.
