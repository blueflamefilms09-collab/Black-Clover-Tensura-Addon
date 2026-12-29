# Creator of Avatars and God of Avatars: one mind, many real bodies

For the Claude that builds Multiverse of Anime. The skill comes from the webtoon **My Avatars' Path to Greatness** (Korean novel 내 분신이 거물이 되어간다). The owner wrote a research spec for it: **`OWNER_SPEC.md` in this folder. It is the main source. Where this guide and the spec differ, the spec wins.** This guide turns it into our mod: ids, numbers, Tensura parts, icons, screen. Facts about the mod come from the 5.49.1 source in `repo-live`. The newest jar is 7.5.2, so check the current source first.

## Prompt to start with

> Read `OWNER_SPEC.md` (the owner's research and build contract), then `AVATARS_PATH.md` (how it fits our mod). Build the Unique skill **Creator of Avatars** in the vertical slices of the spec's section 7, one at a time, each compiled and tested with the project's own Gradle. Only then build the Ultimate **God of Avatars**. Delete nothing, keep every id, add no dependency, and put everything behind the setting `avatarsPath`. The server decides everything; no client class goes in common code. Use Tensura's own clone body (`CloneEntity`) through its public hook `ICloning`, as described under "Built on Body Double". Do not touch the old Avatar companion system (`avatar/*`, Genesis Core): it is a different thing. Copy no code, names, texts or pictures from other mods or from the webtoon. Do not make the story's people (Hans, Heinz...) as presets. Put `code/.../AvatarRules.java` into the mod as it is, with its test. The owner has already said yes to the icons and the screen as pictured.

## What the owner asked for

- The real power of the webtoon, researched in depth (done: `OWNER_SPEC.md`), and **as strong as it is in the story**.
- Built on Tensura's Body Double if the mod allows it. **It allows it** (see below).
- Every icon moves. Style like Iron's Spells and base Tensura.
- Names, chosen by the owner: **Creator of Avatars** (Unique, id `creator_of_avatars`) and **God of Avatars** (Ultimate, id `god_of_avatars`). In the story the power is just called "Avatar"; it has no Ultimate, so God of Avatars is ours.
- Not in the random Unique pool: it is **sold by the owner's NPC in the dungeon dimension**, like the other skills sold there. Find how that shop adds a skill and do it the same way.
- The God of Avatars must be **well above Mephisto** (owner).

## The power in one paragraph (from the spec)

One mind runs many real bodies. Each avatar is a **person of its own**: it is born once, keeps its wounds, gear and growth, can change race, and can surpass the original. **Dismiss** stores it whole; **Deploy** brings the same one back. **Focus** moves your control to it while the others keep working. Feelings and pain are filtered (**Mind Hub**). A destroyed avatar is **gone for good**: its place opens again after **7 real days**, for a fresh one. The original's body is never safe while you are away. New abilities come in a fixed order, bought with **Karma** points earned by the avatars' deeds. No EP, magicule, health or items flow between bodies through the link.

## Tensura's Body Double (read in tensura-neoforge 2.0.1.5, not played)

| | Body Double (Extra skill) |
|---|---|
| Getting it | 100,000 EP, or the magic Doppelganger mastered, or the Ifrit boss killed |
| Creation | A clone where you look (5 blocks). It costs a tenth of your base max magicule, and the clone gets that magicule. It copies your effects and gear (fake copies). Wait 3 s, or 1 s when mastered. Sneak-use on your own clone removes it. |
| Control | You swap into a clone. Health, magicule, inventory and gear change place. Your real body stays as a still clone. |
| Limits | Real body more than 50 blocks away: you lose a tenth of your max health. Clones carry Fragility and Energy Blockade. |
| Death | Die in a clone: you go back to your body. Your real body dies: you die. A clone dies: its magicule comes back to you. |
| The hook | `CloneEntity` calls `ICloning.onCloneTick(clone, owner)` every tick on the skill that made it, and removes the clone if the owner lost that skill. These are public: `BodyDoubleSkill.summonClone(...)`, and on `CloneEntity`: `copyInventory`, `copyEquipments`, `copyEffects`, `setStatic`, `setChunkLoader`, `setLife`. |

## Built on Body Double

Our skill **implements `ICloning`**. Each avatar's body is a Tensura `CloneEntity`. What the spec needs that Body Double lacks, we add our own way:

- **A record outlives the body.** The spec's tables (Owner, Slot, Individual, Manifestation, Projection, Transfer) live in our world data (`AvatarRoster`, built like the mod's `DoublesRoster`). The `CloneEntity` is only the **manifestation**: it exists while the avatar is deployed and carries the individual's UUID. Dismiss saves the body's state into the record and removes the entity. Deploy makes a new `CloneEntity` from the record. One individual never has two bodies.
- **Own gear and inventory.** Body Double copies yours as fakes. Ours keeps the avatar's **own real items**: it starts with plain clothes, and what it picks up is its own. Never copy the owner's inventory; never put back an old snapshot over live items.
- **No 50-block leash, no Fragility, no Energy Blockade.** Our `onCloneTick` runs our rules instead.
- **Focus without swapping.** Body Double's Control swaps your health and inventory. Focus does not. Your player stays your real body, and you steer the avatar through the server. See "Focus" below.
- If a part cannot be done through the public methods (test it first), use our own entity and reuse the Real Double pieces of the mod (`MirrorDoubleEntity`, `DoublesRoster`, `DoublesOverlay`).

## Creator of Avatars (Unique)

### Getting it

Bought from the owner's NPC in the dungeon dimension. The buyer needs Body Double mastered and 300,000 max EP (`canGetUnique`); the shop checks this. Admin and creative can give it for tests. **Not** in the random Unique pool.

### The ladder (spec section 2)

You start with one avatar, Deploy, Dismiss, Focus and shared awareness. The rest is bought with **Karma**, in this order (`AvatarRules.Unlock`). Prices are the story's own; the server can change them (setting `avatarLadder`).

| Karma | Step | Places |
|---|---|---|
| start | Avatar: make, deploy, dismiss, focus | 1 |
| 300,000 | **Carry**: what the avatar wears and holds goes with it when dismissed | |
| 400,000 | **Mind Hub** | |
| 500,000 | 2nd avatar, each new avatar gets one random trait | +1 |
| 600,000 | 3rd avatar, stronger mind | +1 |
| 700,000 | **Persona**, 4th avatar | +1 |
| 800,000 | **Customize**, 5th avatar | +1 |
| 900,000 | **Projection** (no new place: the story says so) | |
| 1,000,000 | **Avatar Cloud**, 6th avatar | +1 |
| 1,100,000 | **Trait choice** (one of three offers), 7th avatar | +1 |
| 50 % / 100 % mastery | natural growth: +1 each | up to **9** |

**Karma** is our own counter, not EP (`AvatarRules.Deed`). The avatars earn it: a creature slain (2,000, counted by kind), a biome entered (3,000), a dimension entered (25,000), a stage reached (50,000), a boss (100,000). **The first time gives full points; each repeat of the same thing gives less** (owner's choice): a half, then a third, a quarter... never zero (`deedPoints`). The server counts per avatar and per thing. You can earn at most 150,000 an hour. Nothing comes from killing players, tamed creatures or your own avatars. Dismissing, dying and moving items give nothing either.

### Operations (each its own mode, icon, tooltip and key)

| Mode | What it does | Price | Wait |
|---|---|---|---|
| **Make Avatar** | Fills an empty place. You see a preview first (race, medium, starting trait), confirm once, and the medium item is used up at that moment. Cancel costs nothing and does not reroll. Gets a fresh UUID and the next birth number. | 10 % of max magicule, at least 5,000; it becomes the avatar's own magicule | 10 s |
| **Deploy** | A stored avatar appears beside you (safe spot within 3 blocks), the same one, with its wounds and gear. | 2 %, at least 500 | 10 s |
| **Dismiss** | Stores the avatar whole, wherever it is, even if it is tied up. Before Carry, only its starting clothes go with it, and other items drop. A killed avatar can no longer be dismissed. | none | 3 s |
| **Focus** | Your control goes to the chosen avatar: camera, movement and actions. The other avatars and your real body stay where they are. | none | none (1 s guard against spam) |
| **Return** | Control comes back to your real body. Also a separate emergency key that always works, even mid-teleport. | none | none |
| **Projection** | (from 900k) You take on one avatar's form, senses, gear look and powers on your **real** body. The avatar stays where it is and keeps working. 10 min, more with mastery (up to 20 min), once a day. Projected gear vanishes at the end and cannot be dropped or traded. Your damage stays. Costs are paid from a small pool. | none | 24 h, rolling |
| **Avatar Cloud** | (from 1M) 9 shared item slots, which any body can use from anywhere. Each move is one server step: an item is never doubled or lost. No shulker boxes, live mobs, bound items or projected gear. | none | none |
| **Orders** | For an avatar you are not focused on: hold, follow, guard, retreat, train, work. Dangerous jobs only when you switch them on. | none | none |

**Focus, in detail** (spec section 5):

1. The server moves the avatar's `CloneEntity` from your inputs. Your camera follows it (server sets it, as for spectating). Never a second player login, and never a camera-only trick.
2. Every action of the avatar is checked at **its** place: reach, line of sight, claims, PvP, loaded chunk. No breaking blocks through a far camera.
3. **Your real body stays in the world and can be hurt in full.** A danger warning shows when it is hit, even if Mind Hub mutes pain. Focus never makes it safe.
4. Your real body dies: you die, as in Body Double. Your avatars stay in the roster.
5. Logging out or a server stop ends Focus first. Avatars that are not loaded **wait**: no offline growth, no free healing, and never a second body after a reload. An unloaded chunk is not a death.

### Death: three different cases (spec section 1)

| Event | What happens |
|---|---|
| **Dismissed** | Stored whole. No timer. Deploy brings the same one back. |
| **Killed, but the body can live on** | 30 s of "pending death" (`PENDING_DEATH_SECONDS`). A race's own revival runs first. A valid **vessel change** brings back the **same** avatar in its new race (the story's first avatar comes back as undead). Make this a data hook (ritual, item or race rule), never an automatic undead for everyone. |
| **Destroyed** | Gone for good. Its gear drops once, by the server's rules. Its place opens again after **7 real days** (`lossSeconds`), as a clock time saved in the data, so sleeping and `/time` do not skip it. A new avatar starts from zero; using the old name brings back nothing. Your other avatars are not touched. |

### Always on

| Passive | What it does |
|---|---|
| **Shared awareness** | You know what every avatar sees and learns; the roster shows it. Skills you have that are allowed to be shared (resistances, senses, see `avatarSharedSkills`) count for each avatar. An avatar's own traits stay its own. |
| **Mind Hub** | (400k) Filters what comes over the link: pain, fear and mind effects of an avatar do not reach you. The avatar's body is still hurt. |
| **Persona** | (700k) Give one avatar a lasting character (calm, proud, fierce...). It shapes its orders (a fierce one keeps fighting, a calm one retreats) and its short chat lines. Text only, can be switched off. |
| **Growth** | Each avatar grows by its own deeds, with its own EP (see "Medium and growth"). |

### Races and growth (Customize, spec section 2)

**An avatar can be any Tensura race. Both skills can make every race;** the Creator just has harder requirements (owner's rule). There are 15 race families in Tensura 2.0.1.5 (read from the jar). Each has its own evolution line, often with branches: about 69 races in all.

- **Start:** a new avatar is the **first race of its family** (`Family.baseRace`). An evolved race can only be the start if Tensura itself lets a player start as it (reincarnation, items). Read that list from Tensura; the default is the first race of each family (tag `anime_multiverse:avatar_start_races`).
- **Requirement:** each race family has its own **medium** item tag, `anime_multiverse:avatar_medium/<family>`, so the owner can add Tensura items. Rarer families also need more of your own EP. The Creator pays more (`makeNeedsEp`, `mediumCount`). A wrong item is refused with the reason, and nothing is used up.
- **Before Customize** (800k) you can only make Humans. After it, every family whose requirement you meet.
- **Evolving:** the avatar evolves along **Tensura's own evolution lines and requirements** (`TensuraRace.getEvolutionRequirements`), read live and never written here. Branches work as for a player. The God evolves at Tensura's normal requirements. The Creator needs **1.5 times** the progress, and **2 times** for the last (divine) step (`evolveFactor`). Every stage is open to both.
- **Stage** = evolutions done + 1 (`stage`). Body: 50, 70, 90, 110, 130 % of your health and attack. Its powers are its race's own Tensura skills and stats.
- **Check first:** whether Tensura's `CloneEntity` can carry a race (ManasCore race storage on a living entity). If not, keep the race id in our record and give the body that race's stats and race skills ourselves.

| Family | First race | Some later races (from the jar; branches exist) | Tier | Creator needs | God needs | Medium (default) |
|---|---|---|---|---|---|---|
| Human | Human | Enlightened Human, Human Saint, Divine Human | 1 | - | - | none |
| Goblin | Goblin | Hobgoblin, Enlightened Hobgoblin, Hobgoblin Saint | 1 | 1 medium | 1 medium | rotten flesh |
| Orc | Orc | High Orc, Orc Lord, Spirit Boar, Orc Disaster, Divine Boar | 1 | 1 | 1 | porkchop |
| Beastfolk | Beastfolk | Beast Lord, Spirit Beast, Divine Beast | 1 | 1 | 1 | rabbit hide or leather |
| Lizardman | Lizardman | Dragonewt, True Dragonewt, Divine Dragon | 1 | 1 | 1 | turtle scute |
| Merfolk | Merfolk | Enlightened Merfolk, Merfolk Saint, Divine Fish | 1 | 1 | 1 | prismarine shard |
| Harpy | Harpy | Harpy Queen, Spirit Bird, Divine Bird | 1 | 1 | 1 | feather |
| Slime | Slime | Metal Slime, Demon Slime, God Slime | 1 | 1 | 1 | slimeball |
| Elf | Elf | Enlightened Elf, Elf Saint, Divine Elf | 2 | 2 media, 1M EP | 1 | a sapling |
| Dwarf | Dwarf | Enlightened Dwarf, Dwarf Saint, Divine Dwarf | 2 | 2, 1M EP | 1 | any pickaxe |
| Ogre | Ogre | Kijin, Enlightened Ogre, Mystic / Wicked / Spirit / Death Oni, Divine Oni, Divine Fighter | 2 | 2, 1M EP | 1 | bone block |
| Giant | Giant | Ancient Giant, Divine Giant | 2 | 2, 1M EP | 1 | iron block |
| Wight | Wight | Wight King, Spirit Skeleton, Divine Skeleton | 2 | 2, 1M EP | 1 | skeleton skull |
| Vampire | Ghoul | Vampire, Vampire Overcomer, Vampire Lord, Divine Vampire | 2 | 2, 1M EP | 1 | fermented spider eye |
| Daemon | Lesser Daemon | Greater Daemon, Arch Daemon, Daemon Lord, Devil Lord | 3 | 4, 5M EP | 1, 1M EP | nether star |

Trait choice (1.1M): three offers, you take one; cancelling or logging out does not reroll them.

**Never shared with avatars** (spec section 5): Avatar itself (no avatar makes avatars), admin powers, soul-bound artifacts, one-holder powers such as the mod's Beast Wills (an avatar never counts as a holder), titles, grimoires and racial skills without their own grant, and any skill not on the allowed list.

## God of Avatars (Ultimate, class GOD)

Not in the story (the story stops at the comic's episode 95). This is **our own** evolution, as strong as the owner asked. Getting it: Creator of Avatars mastered, the whole ladder bought, 2 million max magicule, and one avatar that has evolved twice (stage 3, `canEvolve`). The avatars come along.

| | Creator | God |
|---|---|---|
| Places | 1 to 9 | 12 |
| Damage of its avatars | normal | x1.75 (`GOD_POWER`) |
| Boss limit (all avatars, a second) | 1 % | 4 % |
| Awake at once (fully running) | 3 | 6 |
| Races | all 15 families, harder | all 15 families, Tensura's normal requirements |
| A lost avatar's place opens after | 7 days | 2 days |
| Projection | 10 to 20 min, once a day | 20 to 30 min, twice a day |
| Avatar Cloud | 9 slots | 27 slots |
| Deploy | wait 10 s | wait 3 s, also to any dimension |

More powers (ours, not the story's):

| Power | What it does | Price | Wait |
|---|---|---|---|
| **Convergence** | All deployed avatars gather at one chosen avatar. This is from the later novel, so it is behind the setting `avatarNovel`. | 3 %, 4,000 | 2 min |
| **Legion** | All living avatars appear around you for 20 s and fight beside you, then go back. | 15 %, 20,000 | 5 min |
| **Barrage** | Every avatar within 32 blocks uses its signature power on your target at once. | 6 %, 8,000 | 40 s |
| **Body Swap** | You and any avatar trade places at once: any distance, any dimension. | 3 %, 5,000 | 30 s |
| **Double Projection** | Project two avatars at the same time: both forms' powers on your body. | as Projection | as Projection |
| **Power Lending** | One avatar uses another avatar's race power for 3 minutes (a Dwarf breathing a Dragonewt's fire). | 4 %, 5,000 | 60 s |
| **Mind Fortress** (always on) | No mind control, charm, fear or soul attack gets through to you or any avatar. An avatar under such an attack is cut from the link for 30 s instead of turning on you. | | |
| **All-Seeing Network** (always on) | The screen gets a map with every avatar's place, what it sees, and danger near it, live. | | |
| **Two Faces** | One avatar as the Hero, one as the Demon King, as in the story's staged war. Within 16 blocks for 60 s: the Hero draws all attacks and takes 30 % less; the Demon King hits 30 % harder. | 8 %, 10,000 | 2 min |

From the spec's novel list: Convergence (off by default, `avatarNovel`). The novel's Soul Firewall is the God's **Mind Fortress** above, always on.

**Left out on purpose** (the spec says the story does not support them): coming back to life through a surviving avatar, avatars keeping anything after they are destroyed, cloning other players, and avatars making avatars.

## Power

Avatars hit with the mod's own formula, `BalanceLaw.damage(avatar, target, raw, mastery, class)`, with **the avatar as the caster**, so its own EP counts. Class: `null` for the Unique, `UltimateClass.GOD` for the God. Raw numbers: `raw(meleeRaw(stage), ult)` and `raw(signatureRaw(family, stage), ult)`; `raw` adds the God bonus. Do not write a second formula.

**Limits, all on the server:**
- **Legion limit** (`legionFit`): all avatars of one owner together deal at most 1 % of a boss's max health a second (God 4 %), and at most 20 % of a player's.
- Against players avatars hit for half. The server's limit for one hit (40 %) stays above all.
- Avatars never hurt their owner, the owner's team, or each other. When two of your own avatars spar, there are no kill rewards or Karma.

**A simulated fight** of 5 minutes against one boss (`code/AvatarFight.java`), counting only the avatars:

| Skill | Owner EP | Mastery | Boss health | Awake | Damage a second | Best hit |
|---|---|---|---|---|---|---|
| Creator | 300,000 | 0 % | 2,000 | 3 | 18 | 20 |
| Creator | 1 million | 100 % | 5,000 | 3 | 36 | 50 |
| God | 2 million | 0 % | 5,000 | 6 | 177 | 200 |
| God | 10 million | 100 % | 20,000 | 6 | 415 | 800 |
| God | 100 million | 100 % | 200,000 | 6 | 730 | 1,322 |

Other packs, for comparison: Silver Tongue (Unique) does 6 to 11 a second, Mephisto (GOD) 129 to 220. **The God of Avatars does 2 to 3 times Mephisto**, as the owner asked. It needs six grown avatars, and they can be lost for days. One number to change it: `avatarPower` (default 1.0).

## The screen: the Mind Web

`images/screen_creator.png` and `images/screen_god.png`, made by `tools/make_screen.py`. **Show the owner and wait for a yes.** It must not look like the mod's other screens (the owner said so), so it has no card list:

- **Left, the web.** Your real body is a crystal in the middle ("YOU"). Every place is a crystal on a ring around it, tied to you by a **soul thread**. The thread shows the state: bright with moving light = the one you are focused on, solid = out in the world, dashed = stored, broken red = lost (with the days left), faint dotted with "+" = free place. Name and state under each crystal. The God has 12 places on the ring.
- **Bottom, the ladder** as a thread of nine knots, lit up to the step you bought, with your Karma and the next price.
- **Right, a glass panel** with cut corners for the chosen avatar. Tabs: Avatar, Orders, Cloud. Name in a book-like font, birth number, race, the next race in its line, EP, persona, task, health and magicule bars. Its own traits as filled chips, traits shared from you as outlined chips. Buttons: Focus, Dismiss (Deploy when stored), Project, Return.
- Background: night ink with a few stars and a faint hex grid that fades out from the web. The frame has cut corners with a gem on each. Unique in night blue and silver, God in black violet and gold.
- Top: the skill name, your Tensura name (`IExistence.getName()`, or the Minecraft name).
- 384 x 232 game pixels. On a small window, scale the whole screen down. The server sends one packet to that player only, when something changes. Buttons send only an action and an avatar id.

## Icons

All move: 64 x 64, 12 frames, 3 ticks each. They are made by `tools/paint_icons.py`, with our own painting engine `tools/art.py`. Pictures: `images/icons.gif` and `images/icons_still.png`.

- Each sits on a six-sided soul crystal with a bevelled rim, light from inside, and a faint web of threads with a moving pulse (one mind). Night blue with silver (Creator); black violet with gold and a crown with three gems on the top tip (God). Nothing spills over the rim. Your body is drawn solid; avatars are glowing copies that hide what stands behind them.
- The two skill icons go in `assets/anime_multiverse/textures/skill/`: `creator_of_avatars.png` and `god_of_avatars.png`, plus `anim/..._anim.png`. All others go in `skill/avatars_path/`: make_avatar, deploy, dismiss, focus, projection, avatar_cloud (each also as `*_god`), convergence, mind_hub, persona, shared_traits, karma, vessel, trait_choice; for the God: legion, barrage, two_faces, body_swap, double_projection, power_lending, mind_fortress, all_seeing; and the 15 races `race_*` (human, elf, dwarf, goblin, orc, ogre, giant, beastfolk, harpy, merfolk, slime, wight, vampire, daemon, lizardman).

## Settings

| Setting | Default |
|---|---|
| `avatarsPath` | true |
| `avatarLadder` | the story's prices (list of 9 numbers) |
| `avatarMaxSlots` | 0 = as in the rules |
| `avatarAwake` | 3 (God 6): avatars fully running; the others wait, shown on the screen |
| `avatarLossDays` | 7 (God 2) |
| `avatarProjectSeconds` | 600 |
| `avatarCloudSlots` | 9 |
| `avatarSharedSkills` | a list of Tensura skill ids that avatars may share |
| `avatarPower` | 1.0 (0 to 5) |
| `avatarNovel` | false (Convergence) |
| `avatarFastTest` | false: the spec's fast test numbers (2 places, 60 s loss, 30 s projection) |

## Steps

Use the spec's section 7 in its order, one slice at a time, with the project's Gradle:

1. Records and bodies: make, name, deploy, dismiss, save, restart.
2. Focus and Return, Orders, the awake limit.
3. Shared skills, Mind Hub, Persona; avatars cannot make avatars.
4. Karma, the ladder, Customize with races and their requirements, race evolution through Tensura, trait choice.
5. Death: pending, vessel, destroyed and 7 days.
6. Avatar Cloud.
7. Projection.
8. Claims, teams, PvP, two owners at once, unloaded bodies. Then the screen and the icons with the owner's yes. Then the God.

## What was checked

- `AvatarRules`: 25,347 checks pass. Ladder steps come in order and never take a place away. Projection adds no place. The full Unique has 9 places, the God 12. Karma never passes the hour cap, and a repeat always gives less but never zero. A lost avatar keeps nothing. A higher stage is always stronger. The legion limit holds for bosses and players.
- **Not checked:** nothing was run in Minecraft, and nothing is coded in the mod. Body Double was read from the jar's bytecode (in a scratch folder, nothing shipped), not played. The damage comes from a simple simulation with the mod's formula.

## Owner's answers

- Names: Creator of Avatars and God of Avatars.
- Sold by the NPC in the dungeon dimension, not in the random pool.
- The God is well above Mephisto.
- Karma: keep the deed points; repeats give less, not nothing.
- Looks: the owner said **yes** to the icons and the Mind Web screens (21 Dec). Build them as pictured.
