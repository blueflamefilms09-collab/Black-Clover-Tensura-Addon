# Prompt: remake the Saiyan race from the ground up (copy everything below the line into the other Claude session)

---

You are working on the NeoForge 1.21.1 mod **Multiverse of Anime** (package `com.newuniverse.nusmp`, an addon for Tensura Reincarnated). Repo: `blueflamefilms09-collab/Black-Clover-Tensura-Addon`, branch to start from: `claude/new-session-hn036o`. Read `CLAUDE.md` first (28 owner rules). Work on your own branch, never on main. Talk to me in short, simple English.

## What I want
The Saiyan race in my mod is bad and I want it **reset and remade**. It should have a **similar setup to the Black Cat (Fran) race**, the newest race in the mod: its own racial intrinsic skills, extra skills, and new skills gained with each evolution. It does not have to match that race in power or feel: a Saiyan is supposed to be an **overpowered** race, and it is earned.

**Nobody may ever pick Saiyan at the start.** The only way to get it is to be a Human first and then evolve from Human by meeting its special requirement. The one part I like is what a Human has to do to become a Saiyan. After that there is **no evolution tree in the Tensura menu at all**, and that has to be fully fixed. Its abilities, their effects, icons and looks must be raised to the newest quality in the mod, including the **evolved Ultimate versions**. Old Saiyan parts are either reused or removed.

**Order of work:** (1) check the mod, (2) research the anime, (3) write a design with pictures and questions, (4) wait for my answers, (5) build in small slices. Do not build before I say yes to the design.

## 1. What is in the mod now (checked in the code on 2026-12-25; the code always wins, so check again)

**Why there is no tree.** `saiyan/SaiyanRaces.java` registers only ONE Tensura race, `anime_multiverse:saiyan`. `SaiyanTensuraRace.java` never overrides `getNextEvolutions`, `getDefaultEvolution` or `getPreviousEvolutions`, so Tensura's evolution screen has nothing to show. The four later stages (Saiyan, Primal Saiyan, Divine Saiyan, Autonomous Martial God in `SaiyanRaceRules.java`) are a hidden number saved by the mod. Tensura does not know them, and the player only sees them through `/saiyan stage` and a chat line.

**How it should be done, already working in this mod.** `blackcat/BlackCatRaces.java`, `BlackCatRace.java` and `BlackCatDeeds.java`: six real Tensura races, each with its own stats, `getNextEvolutions`, `getDefaultEvolution`, `getPreviousEvolutions`, `getEvolutionRequirements` and race skills per rank. Tensura's `EvolutionScreen` reads `getNextEvolutions` and shows each requirement with its progress. A race may return **several** next evolutions, so branches are possible. Check whether that screen shows only the next step; if it does, plan one extra page that shows the whole Saiyan tree.

**The parts today:**

| Part | Where | State |
|---|---|---|
| Human to Saiyan: 20,000 EP, 25 worthy kills, 3 near-death survivals | `SaiyanBlood`, `SaiyanBloodRules`, `mixin/HumanRaceEvolutionMixin` | The part I like. Keep the idea. The Black Cat race also uses `SaiyanBloodRules`. |
| Saiyan in the starting-race menu | `SaiyanRaceLink.listInMenu`, setting `RACE_MENU` in `SaiyanPhaseConfig`, checked by `SaiyanRaceSelfTests` | **Must go.** The mod writes the Saiyan into Tensura's own `startingRaces` config when the server starts, so a new player can pick it. Stop doing that AND take the entry out of configs that already have it. Also check random race, race reset and reincarnation scrolls or items. Admin commands may still give it. |
| Four hidden stages | `SaiyanRace`, `SaiyanRaceRules` | Replace with real races |
| Saiyan flag kept in step with the race | `SaiyanRaceLink`, `SaiyanStore`, `SaiyanState` | Two sources of truth, a likely cause of bugs. Aim for one. |
| 16 forms: Kaio-ken, False Super Saiyan, Super Saiyan, Full Power, 2, 3, 4, Full Power 4, 4 Limit Breaker, God, Blue, Perfected Blue, Blue Kaio-ken, Ultra Instinct Sign, Perfected, True | `SaiyanForms`, `SaiyanFormEngine` | Good data table, reusable |
| Ten of those forms need the Son Goku Ultimate | `SaiyanForms` (`goku = true`), `SaiyanUltimates` | Only Goku exists, so every Saiyan becomes Goku. The code was made so Vegeta, Broly and Gohan can be added. |
| One skill with 18 modes, "Saiyan Prodigy" | `skill/SaiyanProdigySkill`, `SaiyanProdigyModes`, `SaiyanProdigyHub` | Hard to use: too much in one skill |
| About 23 extra keys | `client/saiyan/SaiyanClient` | Too many |
| Battle Power, Zenkai, four kinds of training, daily limits, Ki, stamina | `SaiyanRules`, `SaiyanTraining`, `SaiyanManager` | Many extra systems next to Tensura's own EP, magicules, aura and mastery. Simplify. |
| Super Saiyan God ritual: helpers sneak in a ring | `SaiyanRitual` | Cannot be done alone. Needs a way for one player. |
| Hair in moving wedges, tail, aura, armour | `SaiyanSpikes`, `HairFlow`, `SaiyanLook`, `client/aura/*`, `saiyan/armor` | The hair look in `npc_skin_guide/04_SAIYAN_HAIR.md` was approved. Reuse and improve. |
| Ki effects | `SaiyanKiFx`, `vfx/client/layer/KiLayer`, `KiBlastFx`, `KiVfx` | Older quality |
| Advancements | the `dragonball/` folder | They are about the Goku boss. The race itself has none. |

**What else depends on the Saiyan code, so nothing breaks:** the Goku boss (`arc/goku/GokuBoss`, `GokuMoves`, `GokuLadder` use `SaiyanForms`, `SaiyanStore`, `SaiyanState`; `client/playermodel/GsHairLayer` uses the hair), the Dragon Balls (`dragonballs/DbSaiyanBridge`), the old Dragon Ball skills (`skill/DbSkill`, `DbSkills`), the Black Cat race, `multiverse/RaceBuffs`, `labyrinth/mega/cores/BossCoreEvents`. About 70 files outside the package mention Saiyans. The Goku boss, the Dragon Balls and Shenron stay as they are.

**Docs to read:** `docs/saiyan.md`, `saiyan_evolutions.md`, `saiyan_prodigy.md`, `saiyan_tech3.md`, `saiyan_hair.md`, `saiyan_armor.md`, `docs/owner/fran_race/PROPOSAL.md` and `LANE_NOTES.md` (the setup to look at), `docs/owner/goku_pack/CC_GOKU_BOSS.md`.

First give me a short, honest list: what works, what is broken, what is only confusing.

## 2. Research (English Dragon Ball wiki first, Japanese wiki if it is blocked or thin)
Give the source of every fact, mark it anime / manga / movie / game / GT / fan-made, and list what you could not open. Look for newer material as well, not only what you remember.

1. **The people:** where Saiyans come from, their classes, tail, full moon, appetite, love of battle, Zenkai (getting stronger after nearly dying), S-Cells, how they age, their armour and scouters.
2. **Every variant of Saiyan:** low-class, elite and royal, half-Saiyan, Universe 6 Saiyans, the Legendary Super Saiyan (Broly, Kale), the ancient Super Saiyan God legend, the evil line (Goku Black), Saiyans without tails. What makes each one different in a fight?
3. **Every form and how it is reached in the story:** Great Ape and Golden Great Ape, Kaio-ken, False Super Saiyan, Super Saiyan and its grades, Full Power, 2, 3, 4 and its newer versions, Legendary, Berserk, God, Blue, Blue Evolved, Blue Kaio-ken, Rosé, Ultra Instinct Sign and Perfected, Ultra Ego, Potential Unleashed, Beast. For each: look (hair, eyes, aura, lightning, body), powers, weakness, who has it, what triggered it.
4. **Techniques** per character: Goku, Vegeta, Gohan, Broly, Trunks, Goten and Gotenks, Bardock, Raditz, Nappa, Caulifla, Kale, Cabba, Goku Black.
5. **How good Dragon Ball mods and games make Saiyans fun.** Ideas only. Never copy code, models, textures or text from other mods. TR Nightmares is All Rights Reserved: study only.

## 3. The design to propose

**A real tree in the Tensura menu.** The race is your blood and is permanent. A form is something you switch on for a while. Keep those two apart. A first idea, for you to improve after the research:

- Human -> **Saiyan** -> **Elite Saiyan** -> **Super Saiyan bloodline**, then a choice of branch:
  - **Primal** (tail, ape power, Super Saiyan 4)
  - **Legendary** (Broly: grows stronger the longer it fights, hard to control)
  - **Divine** (God, Blue), which later splits into **Ultra Instinct** (dodging, calm) and **Ultra Ego** (stronger the more it is hurt)
  - **Half-Saiyan** (hidden potential, Beast), perhaps a second way to evolve from Human, never a starting race
- Each branch ends in its own last rank. For each step give: name, id, stats beside Tensura's own races at the same level, what it looks like, 2 to 4 traits, one or two race skills, which forms it opens, and the requirements.

**Skills by blood.** For every race step list three kinds, the way the Black Cat race does it: **intrinsic skills** (belong to the race and come with it), **extra skills** (learned along the way), and **skills gained by evolving** (new at that step or branch). Tensura gives them through `getIntrinsicSkills` and its learnable lists. Say what happens to each skill when the player evolves on or changes race.

**Overpowered, but earned.** A Saiyan should feel clearly stronger than normal races. Pay for that with the entry requirement from Human and with hard later steps, not with hidden limits. Show the strength next to Tensura's own top races and the Black Cat race, so I can judge the numbers.

**Requirements to evolve.** Every step asks for something from the story, not only EP, and shows its progress in the Tensura menu. Examples: win a fight you nearly lost, beat a foe stronger than you, lose a friend or tamed companion in battle (rage), master a form, become a True Hero or True Demon Lord for the last ranks. Everything must be possible for one player alone. Nothing may be farmed by standing still or by killing weak monsters.

**Simple to play.** At most a few keys. Forms on one wheel or one skill with clear steps. Use Tensura's EP, magicules, aura and mastery where they do the same job as Battle Power, Ki, stamina and training. Tell me which of our extra systems you would drop and why. The game itself must explain the race: skill descriptions, a wiki page, short first-time hints.

**Ultimates.** Not only Goku: a fitting Ultimate for each branch (for example Vegeta, Broly, Gohan), and every normal skill gets a properly upgraded evolved version, with its own effects and icon.

**Looks.** Hair, eyes, tail, aura and lightning for each form, an evolution scene for each step and a transformation scene for each form. Effects built like the newest ones in the mod (`BlackThunderLayer`, the New Order swords), Minecraft-blocky, not plain particles. Models in Blender or Blockbench; say honestly if a script made them. New icons in the mod's style.

**Balance.** Put today's numbers beside your proposal in one table. Do not change damage numbers until I say yes.

## 4. Old parts: reuse or remove
Make one table of **every** old Saiyan part: REUSE, REWORK or REMOVE, and why. I am fine with old Saiyan things being removed when the new version replaces them, but show me that list and wait for my yes before you delete anything. Rules for it:

- Players who are Saiyans now must stay Saiyans. Say which new step each old stage and each unlocked form turns into. Old race, skill, form and item ids must still load in old worlds.
- The Goku boss, the Dragon Balls, Shenron and the Saiyan alloy armour are not removed.
- If something only the old race used is no longer needed (old hair meshes, old effects), list its size.

## 5. Hard rules
- The server decides everything; it must work on a public server with many players, with a fixed limit on effects, packets and searches. State the worst-case cost.
- Mixins: never `@Redirect` (it crashed the game together with TR Nightmares). Use `@ModifyExpressionValue` or `@WrapOperation`. It must work with TR Nightmares installed.
- Every new skill works with `/skilltest`. Add admin commands to set the race step, fill or clear a requirement, evolve now, and clear waits.
- Advancements for every race step, branch, first transformation and Ultimate, in the Dragon Ball tab, written like lines from the series but in our own words. Never run `tools/quests/gen_advancements.py` in full.
- The mod file is about 483 MB of a hard 500 MB. Give a size budget and reuse first. Do not shrink existing textures, effects or sounds.
- Do not touch the Time Magic effects.
- Test in the real client with a screenshot scene for every step, form and skill, look at every picture, and tell me what does not look good yet.
- No paid tools, no uploads, no extra agents or chats, no pull request, no release without my yes.

## 6. What I get from you first
1. The honest list of what is broken now.
2. The research with its sources.
3. The tree as a picture, and a table with every step, its requirements, skills and forms.
4. The REUSE / REWORK / REMOVE table.
5. A preview picture of at least one race step and one form in the new look.
6. The build order in slices.
7. Your questions for me. Two I already know: do you want the **Great Ape** forms this time (I said no to them before), and may a player change branch later?
