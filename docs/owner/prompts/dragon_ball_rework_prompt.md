# Prompt: redo everything Dragon Ball in the mod (copy everything below the line into the other Claude session)

It holds the whole job: the Saiyan race, the forms, both Goku fights, all effects, the skills, the Dragon Balls and Shenron, the items and the armour. It replaces the smaller Saiyan prompt.

---

You are working on the NeoForge 1.21.1 mod **Multiverse of Anime** (package `com.newuniverse.nusmp`, an addon for Tensura Reincarnated). Repo: `blueflamefilms09-collab/Black-Clover-Tensura-Addon`, start from branch `claude/new-session-hn036o`. Read `CLAUDE.md` first (28 owner rules) and `docs/owner/handoff/LANE_RULES.md`. Work on your own branch, never on main. Talk to me in short, simple English.

## What I want
**Everything Dragon Ball in my mod redone, fully fleshed out and finished:** the Saiyan race, every form, every technique, the effects of both Goku fights, the character skills, the Dragon Balls and Shenron, the items and the armour. First do full research on Dragon Ball as a whole, then redo the mod from it.

**Time matters.** A server reset with this update comes on Monday or next week, and I want as much as possible done this weekend. So: work in slices that can each be released alone, the most visible first, and never leave something half switched on. Research only what the next slice needs, then build it, then research further. Do not spend the whole weekend on a document.

**How we work:** show me the short plan and the pictures of each slice, I answer, you build it. Bugs and effects of things that already exist you may fix right away. The race tree, new looks, new numbers and removals wait for my yes.

## 1. What is in the mod now (checked in the code on 2026-12-25; the code always wins, so check again)

About 21,000 lines of Java and 8 MB of files. **Nearly every Dragon Ball document in the repo says "not seen in a game"**, and there is no screenshot scene for Goku, Saiyans or Shenron. So your first step is to look at it in the real client.

| Area | Where | What it is |
|---|---|---|
| Saiyan race and forms | `saiyan/`, `client/saiyan`, `client/aura/*` | See 1a |
| **Goku boss, two modes** | `arc/goku/` (25 files) | One entity, `goku_boss`, with two rule sets on top of each other: **CC Goku** (setting `ccGoku`, on: 14 forms, 16 extra attacks, EP grows with the player, `docs/owner/goku_pack/CC_GOKU_BOSS.md`) and **Goku Omega** (setting `goku_boss.omega.enabled`, on: levels up, trains, drains EP, seals skills, adapts, `docs/goku_omega.md`) |
| Goku's attacks | `GokuMoves`, `GokuArts`, `CcGokuMoves`, `CcGokuMoveTable` | 8 old and 16 new |
| Goku's effects | `GokuFx`, `SaiyanKiFx`, `skill/DbAnimeFx`, `vfx/client/layer/KiLayer`, `KiBlastFx` | `GokuFx` is mostly plain coloured dust; the `KI_*` shapes are older quality |
| Goku's looks and voice | looks `gs_goku_cc_<form>` (14), hair `pmx_goku_cc_*`, `sounds/voice/goku` (52 lines, plus the 52 older ones in `classic`) | I approved the CC looks. The older `gs_goku_*` looks are NOT the mod's look; never show them to me. |
| 15 character skills | `skill/DbSkills`, `DbSkill`, `DbPassives`, `skill/rules/DbRules`, `docs/dragonball_skills.md` | Goku, Vegeta, Gohan, Piccolo, Krillin, Android 18, Android 17, Goten, Trunks, Tien, Yamcha, Chiaotzu, Roshi, Future Trunks, Bulma. Each is a Unique skill that evolves into an Ultimate. Only the first five were checked against the wiki. |
| The older "Ki" skill | search for `KiSkill` | A separate, older Ultimate |
| Dragon Balls | `dragonballs/` (46 files), `docs/dragon_balls.md`, `dragon_balls_overpowered.md`, `dragon_ball_words.md`, `dragon_balls_voice.md` | Earth and Super sets, radar, spoken ritual, Shenron, wishes (race, rank, skill, item, weapon, power, coins, revive, Saiyan), stone lock and scatter. Shenron's model came from a script. |
| Items and relics | Ruyi Power Pole, Dragon Radar, Seven Dragon Balls of Shenron, Capsule Corp Capsule Case, Capsule Case Charm, Half Senzu Bean Charm | Relic waves 102 to 105 and `DbItems` |
| Saiyan alloy armour | `saiyan/armor`, `docs/saiyan_armor.md` | Scouter, battle armour, waist guard, greaves |
| Advancements | the `dragonball/` folder (10) | All about the Goku boss and lessons. Nothing for the race, the forms or Shenron's wishes. |
| Older plans | `docs/dragon_ball/rework_plan.md`, `phase_report.md` | What was decided before |

### 1a. The Saiyan race

**Why there is no tree in the Tensura menu.** `saiyan/SaiyanRaces.java` registers only ONE Tensura race, `anime_multiverse:saiyan`. `SaiyanTensuraRace.java` never overrides `getNextEvolutions`, `getDefaultEvolution` or `getPreviousEvolutions`, so Tensura's evolution screen has nothing to show. The four later stages (Saiyan, Primal Saiyan, Divine Saiyan, Autonomous Martial God in `SaiyanRaceRules.java`) are a hidden number saved by the mod. Tensura does not know them, and the player only sees them through `/saiyan stage` and a chat line.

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


**What else uses the Saiyan code, so nothing breaks:** the Goku boss (`GokuBoss`, `GokuMoves`, `GokuLadder`, and `client/playermodel/GsHairLayer`), `dragonballs/DbSaiyanBridge`, `skill/DbSkill`, the Black Cat race (`BlackCatDeeds` uses `SaiyanBloodRules`), `multiverse/RaceBuffs`, `labyrinth/mega/cores/BossCoreEvents`. About 70 files outside the package mention Saiyans.

**First thing I get from you:** screenshots of today's Goku (several forms, several attacks), a Saiyan player in several forms, Shenron and the skills, with a short, honest list: works, broken, ugly, confusing.

## 2. Research: all of Dragon Ball
English Dragon Ball wiki first (the normal pages may be blocked; its `api.php` worked before), Japanese wiki if a page is blocked or thin. Give the source of every fact, mark it manga / anime / movie / game / GT / Heroes / fan-made, and list what you could not open. Look for new material too, do not rely on memory.

1. **Saiyans:** origin, classes, tail, full moon, Zenkai, S-Cells, armour and scouters. Every variant: low-class, elite and royal, half-Saiyan, Universe 6, Legendary, the ancient God legend, the evil line, Saiyans without tails.
2. **Every form:** Great Ape and Golden Great Ape, Kaio-ken, False Super Saiyan, Super Saiyan and its grades, Full Power, 2, 3, 4 and its newer versions, Legendary, Berserk, God, Blue, Blue Evolved, Blue Kaio-ken, Rosé, Ultra Instinct Sign and Perfected, Ultra Ego, Potential Unleashed, Beast. For each: hair, eyes, aura, lightning, body, powers, weakness, who has it, what triggered it.
3. **Techniques** of every character in the mod and of the main ones that are missing: how each looks step by step (stance, charge, release, hit, after-effect), its colour and sound, and what it does.
4. **Other races and villains** that would fit later (Namekian, Majin, Frost Demon, Androids, Gods and Angels): one short page of ideas. Do not build them in this job.
5. **Dragon Balls:** Earth, Namek and Super sets, the dragons, their summoning words, rules and limits of wishes, what happens afterwards.
6. **Goku as a fighter** in the main story and as CC Goku in *Super Dragon Ball Heroes*: how he behaves, what he says, when he changes form.
7. **What makes good Dragon Ball mods and games feel good.** Ideas only. Never copy code, models, textures, sounds or text. TR Nightmares is All Rights Reserved: study only.

## 3. The Saiyan race
It should have a **similar setup to the Black Cat (Fran) race**: its own racial intrinsic skills, extra skills, and new skills gained with each evolution. It does not have to match that race in power: a Saiyan is supposed to be an **overpowered** race, and it is earned.

**Nobody may ever pick Saiyan at the start.** A player is a Human first. Then there are three ways in:
1. **Evolve from Human** in the Tensura menu by meeting the special requirement (keep the idea of today's deeds).
2. **An item.** There is none yet: propose one that fits the story, where it is found, and make it rare.
3. **A Dragon Ball wish.** The Saiyan wish exists. The race wish can also give any race.

Plan all three for Humans only, with a clear message in the game when another race tries; whether the item and the wish may also work for other races is one of your questions to me. Keep one single piece of code that turns a player into a Saiyan, used by all three.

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


## 4. Both Goku fights
- **Redo all his effects.** Every form change, the aura of each form, and all 24 attacks (Kamehameha in all its versions, Spirit Bomb, Dragon Fist, Solar Flare, Instant Transmission, Kaio-ken, Hakai, God Bind, landmines, Ultra Instinct dodges). They must look like the anime in Minecraft style: clear stance, charge, release, impact, after-effect.
- **Clear and fair to read:** the player sees what is coming and has a way to beat it. He stays the strongest boss of the mod.
- **CC Goku and Goku Omega must feel like two different fights.** Today both rule sets run at once on the same boss. Show me what each one really adds in play and propose how a player meets one or the other.
- **Finish what was left open** in `docs/owner/handoff/goku.md`, such as the health bar marks that still follow the old form list.
- His looks and voice lines stay unless something is broken. No paid voice or image tools.
- Never change his EP, health or damage without asking me.

## 5. Skills
- Every one of the 15 characters gets moves checked against the wiki, a proper effect for each move, its own icon and a clear description. **Upgrade the evolved Ultimate version of each as well**, with visible new power, not only bigger numbers.
- The race gets its own Ultimates per branch, not only Goku (for example Vegeta, Broly, Gohan).
- Look for double work between the race techniques, the character skills, the "Ki" skill and the old Prodigy modes. One technique should be one piece of code and one effect, used everywhere.
- A skill with a menu or many modes gets its own designed screen, at least as good as the New Order one. Show me a picture first.

## 6. Dragon Balls and Shenron
- A better Shenron and Super Shenron (Blender or Blockbench, Minecraft-blocky, long and moving), a real summoning scene (dark sky, light from the balls, the dragon rising) and a farewell with the balls flying apart.
- A designed wish menu instead of clicking chat lines. Typing and speaking the wish keep working.
- Clear steps in the game: how to find balls, what the radar shows, what each wish gives.
- Check the wishes in the real game, one by one, on a server with two players.

## 7. Items and armour
Better models, icons and effects for the Ruyi Power Pole, the capsules, the senzu bean, the radar and the Saiyan armour, in the same Minecraft style. Read the skill `weapon-look` first. Weapons keep their engravings and Better Combat files. Before and after pictures for each.

## 8. Effects standard
Build like the newest effects in the mod: `BlackThunderLayer` of the Black Cat race and the New Order swords. Real shapes and meshes with movement, light and timing, not clouds of plain particles. Each has a start, a middle and an end. Every effect has a fixed limit, is only sent to players nearby and is simpler far away. Reuse the `KI_*` names; new names are only added at the end of the list. Do not touch the Time Magic effects.

## 9. Old parts: reuse or remove
One table of **every** old Dragon Ball part: REUSE, REWORK or REMOVE, and why. Old things may go when the new version replaces them, but show me the list and wait for my yes before deleting anything.
- My own server is being reset, but other people play this mod too: old worlds must still load, and players who are Saiyans stay Saiyans. Say what each old stage and form turns into. Keep all race, skill, form and item ids.
- List the size of files that are no longer needed.

## 10. Hard rules
- The server decides everything. It must work on a public server with many players, with a fixed limit on effects, packets and searches. State the worst-case cost.
- Mixins: never `@Redirect` (it crashed the game together with TR Nightmares). Use `@ModifyExpressionValue` or `@WrapOperation`. Test with TR Nightmares installed (`[with-nightmares]`).
- Every skill works with `/skilltest`. Admin commands to set the race step, fill or clear a requirement, evolve now, clear waits, give a form, cast any Goku attack, and start the Shenron scene.
- Advancements for the race steps, branches, first transformations, Ultimates, wishes and Goku, in the Dragon Ball tab, written like lines from the series but in our own words. Never run `tools/quests/gen_advancements.py` in full.
- A wiki page in the guide for the race, the forms, the Dragon Balls and Goku.
- The mod file is about 483 MB of a hard 500 MB. Plan for at most 5 MB more in total, and reuse first. Do not shrink existing textures, effects or sounds.
- Every slice: screenshot scenes in the real client, look at every picture, tell me what is not good yet and what pictures cannot show.
- No damage or balance number changes without my yes. No paid tools, no uploads, no extra agents or chats, no pull request, no release without my yes.

## 11. Order of work (each slice can be released alone)
1. **Look:** the screenshot scenes, the honest list, bugs fixed.
2. **Goku's effects:** auras, form changes, then the attacks, biggest first.
3. **Saiyan race:** out of the starting menu, one way in, the real tree in the Tensura menu, requirements, race skills. (Needs my yes on the tree.)
4. **Forms:** looks, transformation scenes, simple controls.
5. **Shenron:** model, scene, wish menu.
6. **Character skills and their Ultimates,** five characters at a time.
7. **Items, armour, advancements, wiki page.**

If the weekend is too short, stop after a finished slice and tell me what is left.

## 12. Questions I expect from you, together with the first pictures
- Do I want the **Great Ape** forms this time? (I said no before.)
- May a player change branch later?
- How does a player meet CC Goku, and how Goku Omega?
- Should the item and the Dragon Ball wish work only on Humans, or on any race? (My first rule was Human first; then I added these two ways.) Today the race wish can turn anyone into any race.
- Plus anything the research leaves open. Give your recommendation with each question.
