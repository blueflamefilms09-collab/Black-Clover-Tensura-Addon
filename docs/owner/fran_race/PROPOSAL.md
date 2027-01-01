# Black Cat race (inspired by Fran): proposal

Proposal only. Nothing is built, nothing was run in a game. Branch `claude/fran-race`, made from `origin/claude/new-session-hn036o` (7.9.0, the newest branch with the Saiyan race and `docs/research/shishou/SHISHOU_RESEARCH.md`).

Preview picture: `black_cat_look_preview.png` (made by `preview_black_cat_look.py`). **It is a script render of plain cubes, not Blockbench or Blender**: neither app is installed on this PC. The real ears and tail get made in Blockbench after your yes.

## 1. What is really in the mod (the source wins)

- The Saiyan is **one** real Tensura race, `anime_multiverse:saiyan` (`SaiyanTensuraRace` = Tensura's `DefaultRace`, stats fixed in code, `SaiyanRaces` registers it). Its 4 stages (Saiyan, Primal, Divine, Autonomous Martial God) are **the mod's own saved number**, not 4 Tensura races.
- A Human reaches it through **Tensura's own evolution screen**: a mixin adds the Saiyan to the Human's next evolutions (`SaiyanBlood`). The needs are EP plus two counted deeds (worthy kills, near-death survivals), each with a server setting.
- `SaiyanRaceLink` keeps the Saiyan flag and the Tensura race in step, behind the server setting `phase.race.tensuraRace`. It also adds the race to Tensura's starting-race menu when the server starts.
- `SaiyanRaceSelfTests`: race is registered, has the right numbers, survives save and load, is in the menu, and the flag and race follow each other on a stand-in player.
- The look is drawn on the client from one pure table (`SaiyanLook`), with a quad cap (190), full detail up to 32 blocks, nothing past 64.
- Catch 1: `Race.ofTensuraRace` only puts a race in the **BEASTFOLK** family if its id contains `beast`, `harpy` or `bird`. So "black_celestial_tiger" would get **no family**. The new ids must contain `beast` (that is my plan below).
- Catch 2: there is **no "Reincarnated as a Sword / Shinso" advancement tab**. The Shinso advancements sit in `advancement/skills/`. You need to say where the new ones go.
- Catch 3: the sword already has **Black Lightning**: a ranged bolt (25 blocks, splashes up to 6 targets). The race's lightning must not be a ranged bolt.
- Reuse: the mod already draws cube ears and tails from Bedrock `geo.json` files (`client/gacha/GachaBodyParts`, wolf ears and tails of the followers). The cat parts can be drawn the same way on the player.

## 1b. How Tensura and its add-ons make races (read from the jars, study only, nothing copied)

Read from the jars in the "Hell-Mode Season 3" CurseForge pack: `tensura-neoforge-2.0.1.4`, `trnightmare-1.0.6.1`, and the mixin lists of `tensura_kumodesu` and `dxdtensura`.

- **Base Tensura**: every race is a class (`BeastfolkRace` extends `DefaultRace`). It says its stats (a ManasCore config file), its intrinsic skills, and its evolutions: `getNextEvolutions`, `getDefaultEvolution`, `getAwakeningEvolution` (Tensura's own Awakening), `getHarvestFestivalEvolution`, and `getEvolutionRequirements` (EP, Boss kills, Awaken, items, named, ...). Tensura's evolution screen reads these.
- **Tensura's beast line**: Beastfolk -> Beast Lord (needs 100,000 EP) -> Spirit Beast (by Awakening) -> Divine Beast. Beastfolk stats: aura 1500-2500, magicule 300-600, intrinsic Beast Transformation and Self-Regeneration. The tag `tensura:beastfolk` lists the four beast races.
- **Race menu**: the mod's Saiyan adds its id to Tensura's starting-race list (config). Kumo Desu and DxD do it with mixins on the reincarnation screen instead. The Saiyan way is simpler and already works in this mod, so I keep it.
- **TR Nightmares ears and tails ("race cosmetics")**: parts are **data files (JSON)**, one per body part and family (for example `beastfolk/ears.json`, `beastfolk/tail.json`). Each part is a small tree of cubes on the head or body bone, with a pivot, a rotation and a **sway animation** ("ear" and "tail" physics). The player **picks options**: style (Wolf, Cat, Lion, ...), fur colour, inner ear, tip colour. A client render layer draws them; a packet syncs each player's choices. Races are matched by id or tag (for example `#tensura:beastfolk`).
- **Licence**: TR Nightmares says All Rights Reserved on its pages. So we build **our own** system the same way (data files, sway, player-picked colours), with our own code and our own models. We do not copy its files and do not depend on it.
- **Overlap**: if a server also runs TR Nightmares and our races are in the `tensura:beastfolk` tag, its beast ears would show **on top of ours**. Plan: when TR Nightmares is installed, our parts hide by default (a client setting swaps it).

## 2. Canon (what is known, and where from)

| Fact | Source | Anime or novel |
|---|---|---|
| Fran is a Black Cat beastkin, job Magic Warrior, unique Mana Convergence, fire and healing magic through the sword | repo dossier (novel ch 60, 83; official site; ja wiki) | anime |
| Black Cat equipment set (stats up, instant-death immunity) | repo dossier (ja wiki; novel ch 61) | anime |
| Blue Cat tribe is the enemy of the Black Cats; they pushed Black Cats to the lowest status | ja.wikipedia (read today) | anime (S1 ep 8 title, from a summary only) |
| Black Cats have not evolved for centuries; breaking that is Fran's goal | ja.wikipedia (read today); repo dossier | anime |
| Why: a curse from the gods after a Black Cat beast king helped an evil god | fan/blog sites only (search summaries); the two accounts do not agree | **novel only, unverified** |
| Exact evolution condition (level and the deed) | **not found**: fandom pages refused (402), the web novel did not answer today | **novel only** |
| Awakening, jet-black lightning, gold eyes, striped tail held up, Black Celestial Tiger | repo dossier (novel ch 203) | **novel only** |
| Swift Thunder (blue-white, Black Tiger Lumina) and its higher version learned at the evolution | repo dossier (novel ch 167-168, 203) | **novel only** |
| Black Lightning Summon, Black Lightning Shift, Black Lightning God Claw | repo dossier (novel ch 203, 214, 352) | **novel only** |

Could not fetch: the English fandom (`/wiki/Fran`, `/wiki/Black_Cat_Tribe`: HTTP 402), the web novel chapter (connection refused). No episode was watched. I wrote all names and text below myself; nothing is copied from the series.

## 3. Proposed race line

Three real Tensura races (ids all contain `beast`, so they join **BEASTFOLK** and get its +10% speed and jump buff from `RaceBuffs`):

| Step | Name (suggestion) | Id | Canon? |
|---|---|---|---|
| 1 | Black Cat Beastkin | `black_cat_beastkin` | anime |
| 2 | Black Tiger Beastkin | `black_tiger_beastkin` | **our own middle step** (the novel goes straight to step 3 for Fran) |
| 3 | Black Celestial Tiger Beastkin | `black_celestial_tiger_beastkin` | **novel only** |

Other name ideas for you to pick from: Nightcat / Nightstalker Tiger / Heavenly Nightstalker; Shadecat / Thunder Shade / Celestial Shade.

**Choice A (my pick): three real Tensura races**, so each step shows in Tensura's own evolution screen with its own stats, like Tensura's races. **Choice B: the Saiyan way**, one race plus the mod's own saved step number. B is closer to what is already proven in the mod; A feels more like Tensura.

It mirrors Tensura's own beast line, so it feels native:

| Our step | Tensura's matching step | Stats (aura / magicule), first idea | How Tensura moves you up |
|---|---|---|---|
| 1 Black Cat | Beastfolk (1500-2500 / 300-600) | 1400-2300 / 250-550: a bit faster, a bit weaker | (start race) |
| 2 Black Tiger | Beast Lord | Beast Lord level | normal evolution (EP + the curse deed) |
| 3 Black Celestial Tiger | Spirit Beast | Spirit Beast level | **Tensura's own Awakening** (fits the canon "awakening" moment) |

All numbers go in a config file, like Tensura's. Step 1 keeps Tensura's Beastfolk intrinsic skills (Beast Transformation, Self-Regeneration) and adds ours. All three races go in the `tensura:beastfolk` tag, so Tensura and other add-ons treat them as beastfolk.

### Traits (2-4 per step)

| Step | Traits |
|---|---|
| 1 Black Cat | **Cat's Feet**: half fall damage, quiet footsteps (no sculk sound). **Night Eyes**: night vision in the dark (refreshed every 2 s, only when dark). **Hunter's Nose**: sneak for 2 s to make hostile mobs within 12 blocks glow for you for 5 s (20 s wait). **Ki Body**: aura regen +10%. Weakness, **the old curse**: cannot evolve until the deed below. |
| 2 Black Tiger | All of step 1, plus **Storm Hide**: lightning damage -50%. **Pounce**: sprint-jump goes further and the first hit after landing does +20%. **Static Claws**: 1 in 5 hits adds a small black spark (1 target, no chain). |
| 3 Black Celestial Tiger | All of step 2, plus **Lightning Immunity**, **Death's Edge**: once per 10 minutes a killing blow leaves you at 1 HP (our take on the instant-death immunity, which in canon is gear, not the race), and the race skill (section 4). Gold eyes. |

### What each step needs (Tensura evolution screen)

- Step 1 -> 2 (**breaking the curse**, our version): EP (Beast Lord's 100,000 as the start point), plus **defeat a "wicked" foe alone** (a boss or a mob in a list: demons, undead, daemons; no other player hurt it), plus N worthy kills. Tensura already has a Boss-kill requirement type to build on. All numbers are server settings.
- Step 2 -> 3: through **Tensura's Awakening** (as Beastfolk -> Spirit Beast), plus survive at the edge of death N times.

### The look, built the TR Nightmares way

- Ears and tail as **our own data files** (cube trees on the head and body bones, made in Blockbench), drawn by one client layer.
- **Sway**: ears twitch, the tail sways while walking, and the tail stands up during the Awakening.
- **Player picks** (small screen, preview first): fur colour (black by default, plus a few dark shades), tip colour, inner ear, eyes (own skin / gold).
- Each step changes the parts: bigger ears and a thicker striped tail at step 2, tail held high and gold eyes at step 3.

## 4. Black lightning as a race skill

Proposed: **one Unique skill, given at step 3**: **Black Thunder Awakening** (my own name). I suggest Unique, not a plain race trait, because it is the big story moment. You decide.

- Toggle state, up to 30 s: speed up, attack up, lightning added to hits (jumps to at most 1 more target within 3 blocks), black arcs with violet edges around the body, tail held up, gold eyes. Costs aura each second and some HP; at the end a small heal. 2 minute wait.
- Inside it: **Blackbolt Step**: a lightning dash of up to 8 blocks in the look direction, hits what it passes (max 4 targets). 3 s wait.
- Inside it: **Thunder Fang**: a close-range claw finisher, big hit on one target, stops regeneration for 5 s.
- What it never does: a ranged bolt, a splash bolt, sword magic. Those are the sword's Black Lightning and must stay the sword's.
- Also novel-only: please say yes or no to building it as if it were anime canon.

## 4b. Sword-first bonus (new in the updated prompt)

A Black Cat player who also holds the Shinso sword gets extra "bond" buffs, like Fran and the Teacher.

**What the mod already does:** there is only **one** Shinso sword per world (`ShishouData`, saved in `nusmp_shishou.dat`), with **one wielder at a time**. When someone else claims him, the old wielder loses the sword's skill. So the sword already has an owner the server knows by UUID.

**Your question: what does "before anyone else" mean?**
- (a) Any Black Cat player who is the sword's wielder right now. Because there is one sword, this is already "only one player at a time".
- (b) Only the first player on the server who ever got the sword while being a Black Cat. They keep the bond for good; nobody else can get it, even if they win the sword later.
- (c) Getting the sword early in the game (for example before a set EP, level or day).

### Proposed bond buffs (no numbers yet; you set them)

Each one has its own server setting (on or off). The server decides; state is per player UUID. The bond only works while the player is a Black Cat step **and** the sword's current wielder. If the sword is lost, stolen, given away, or the race changes, every buff ends at once and cleanly.

| Bond buff (my names) | Lore it comes from | What it does | Canon |
|---|---|---|---|
| **Twin Cast** | Fran and the Teacher each cast once: two attacks from one moment | When the sword casts one of its spells, the player's next race attack within a short time gets a bonus (or the sword's spell wait is shorter) | anime |
| **Shared Skills** | Skill Share: the Teacher lends his skills to his wielder | Some of the sword's passive skills also count for the player's race traits (for example more aura regen or sword skill level) while held | anime |
| **Sword Armour** | The Teacher wraps Fran as armour (Form Transformation, S2) | A short armour/shield state from the sword, stronger for a Black Cat wielder; it can't be stacked with the Awakening | anime (S2) |
| **Black Thunder Blade** | Black lightning coiling along the Teacher's blade | During the Awakening, sword hits carry the black arcs (close range only, never the sword's ranged Black Lightning bolt) | **novel only** |
| **Faster Bond Growth** | The two grow stronger together | The race's deed counters (curse break, edge-of-death) count a bit faster while the bond is active | our own |

## 5. How a player gets the race

- **Tensura race menu** at reincarnation (server setting, on by default).
- **Evolution from Tensura's own Beastman line** into Black Cat (like the Saiyan from Human). Optional, server setting.
- Admin command (below).
- No new item (an item needs a 3D model, engravings and more; can come later).
- **With a grimoire: allowed** by default; server setting to forbid it.
- Master switch: server setting `blackcat.enabled` (off = the races stay registered so saves load, but nobody can pick or evolve into them).

## 6. Admin, tests, advancements, colours

- `/blackcat race <player> <step|off>`, `/blackcat deed <player> <wicked|kills|edge> <n>`, `/blackcat evolve <player>` (skip the waits), `/blackcat awaken <player>` (start the state, refill the wait). Game rule `animeMultiverseBlackCatFastEvolve` (needs / 10).
- `/skilltest` covers the new Unique by registering it (rule 21). Self-tests like `SaiyanRaceSelfTests` (prefix `blackcat.*`) added to the smoke list.
- Advancements (my own lines, said by a mentor-like voice), through `tools/quests/spec_adv.py` only: pick the race; first night hunt; break the curse (step 2); reach step 3; first Awakening; win a fight inside the Awakening. **Where should they go?** There is no sword tab yet; the Shinso ones are in the Skills tab.
- Skill name colours: black text with a violet edge for the Unique, grey-violet for the traits.

## 7. Worst-case cost (rule 11)

- Look: ears + tail = 17-19 cubes, about 110 quads per player, only within 32 blocks, nothing past 64. Awakening arcs: at most 8 bolt quads more.
- Server: one race check every 2 s per player (`RaceBuffs` already does this). Night Eyes only when dark. Awakening: one state per player, keyed by UUID, cleared on logout, death and dimension change.
- Packets: start and end of the state, and one per dash or claw hit, to nearby players only. At most about 2 per second per player.

## 8. Your answers needed

1. Names (section 3).
2. Choice A (3 real races) or B (Saiyan way).
3. Is a novel-only middle step and step 3 OK?
4. Black lightning: Unique at step 3, or race traits spread over steps?
5. The look (picture): ear size, tail length, the gold eyes only from step 2? And should players pick colours (TR Nightmares way), or one fixed black look?
6. Where the advancements go.
7. Grimoire allowed: yes or no.
8. Sword-first bonus: does "before anyone else" mean (a), (b) or (c) (section 4b)?
9. Which bond buffs to keep, and their numbers.

## Owner's answers (2026-12-24, spoken)
1. Names: yes. 2. Choice A (three real Tensura races): yes. 3. Novel-only middle step and step 3: yes.
4. Not understood: explained in plain words, answer pending (recommendation: one Unique skill at step 3).
5. Research how TR Nightmares does its ears and tails first (section 1b already has what the jars show: data files, cube trees, sway, player-picked style and colours; we build our own, never copy: All Rights Reserved).
6. Advancements: Skills tab: yes.
7. Grimoire: "maybe". Working default: allowed, with a server setting to forbid it.
8. Not understood: explained, answer pending (recommendation: (a), whoever holds the sword right now).
9. Bond buffs: yes ("?"): keep Twin Cast, Shared Skills, Sword Armour; Black Thunder Blade and Faster Bond Growth waiting for a clearer yes. Numbers come after a first try.
- Answer 4 (owner, 2026-12-24): a MIX of A and B: small lightning traits on steps 1-2 (Storm Hide, Static Claws, as in section 3) AND the one Unique skill (Black Thunder Awakening) at step 3. This is what section 3 and 4 already describe. Answer 8 still pending (recommendation (a)).
- Owner (2026-12-24): "do what you think is best for the rest" -> answer 8 = (a) (whoever holds the sword right now, buffs end when it changes hands); answer 7 = grimoire allowed with a server setting to forbid. ALL 9 QUESTIONS NOW ANSWERED. Next: a lane to build it (needs the owner's yes to open, rule 22); TR Nightmares ears/tail research comes first inside that lane.

## Owner's newer answers (2026-12-24, typed later the same day). THESE WIN over everything above
- 2: three real Tensura races (same as before).
- 3: novel-only steps are fine, and filler steps or abilities of our own are fine too, as long as they make sense for the race. Mark them as our own in the docs.
- 4 (CHANGED): the black lightning is an **intrinsic skill of the race itself**, not a separate Unique skill. The race gives it and it leaves with the race. MAIN's reading: weak at step 1, stronger at step 2, the full Black Thunder Awakening at step 3. Still close range only.
- 5 (CHANGED): **one set colour that players cannot change.** No colour-pick screen. Ear size, tail length and the gold eyes are not decided: show them in the preview picture.
- 6 (CHANGED): advancements go under a **Reincarnated as a Sword** tab (one tab for the series, not one per feature), not the Skills tab.
- 7: left to us: grimoires allowed, with a server setting to forbid them.
- 1, 8 (a) and 9 stay as answered above.

### Last answers (owner, typed 2026-12-24). Nothing is open any more
- 1 and 5: names, ear size, tail and gold eyes exactly as this file says: ears and tail grow at step 2 (thicker, striped tail), gold eyes and the tail held high at step 3.
- 8: the sword is a one-of-one weapon, so a Black Cat player gets the whole bond the minute they get the sword. It lasts while they are its wielder.
- 9 (CHANGED): **all five** bond buffs: Twin Cast, Shared Skills, Sword Armour, Black Thunder Blade and Faster Bond Growth. The owner also said to buff them if needed, so choose strong numbers, put each one in the server config, and list them in the hand-over.
