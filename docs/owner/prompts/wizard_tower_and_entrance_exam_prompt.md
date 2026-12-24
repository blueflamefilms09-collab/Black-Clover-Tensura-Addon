# Prompt for the other Claude: the Wizard Tower, the grimoire path, the Magic Knight entrance exam (research + one design file, no mod code)

Copy everything below the line into the other Claude. Give it the repo (or a zip of the source) and the plan files named below.

---

You are working for the owner of the NeoForge 1.21.1 mod **Multiverse of Anime** (repo `blueflamefilms09-collab/Black-Clover-Tensura-Addon`, needs Tensura Reincarnated). The owner talks by voice in plain words; keep your replies short and simple. **Read `CLAUDE.md` first: its 26 rules bind you** (especially 2 never remove, 5 new vs replacement, 9 server-friendly, 11 no lag, 12 say the plan first, 17 removals, 18/25 NPCs and the skin guide, 22 no Opus and ask before anything costly, 23 admin commands, 24 advancements, 26 every UI hand-crafted). Spend no paid credits (image, voice, video, 3D tools) without an exact quote and the owner's yes.

## Your job
Research and design, then write ONE zip, `wizard_tower_pack.zip`, of documents, tables, mock-up pictures and data drafts, so that another Claude session can build it later without asking questions. **Do NOT change the mod's Java.**

## What the owner wants (their words, tidied)
1. **Getting your grimoire becomes a journey.** After a player has the required EP (today 20,000, setting `multiverse.minEp`), they must **locate a Wizard Tower**, like in the anime, and pass a number of quests there, instead of the current shortcut (Grimoire Summons item, then a library dimension with the Tower Wizard asking 30 questions). The owner wants the real tower from the anime in place of the **library dimension** we have now. The old way is **replaced** (rule 5), but nothing is deleted (rule 2): the old library, the Summons item and the 30-question sheet stay registered and work again if a server setting turns the old way back on (default: the new tower). Say in the pack how old saves and players who already hold a grimoire are handled.
2. **The grimoire choice** (plan already written and answered in `docs/owner/grimoire_choice_plan.md`; read it fully): three paths, the full trial, the chosen path and Fate. **Decided by the owner:** on the chosen path the player **picks the MAGIC only**; **social class and the other stats are ROLLED**; leaves are ROLLED; Fate gives a luck-based reward (70 % small / 25 % medium / 5 % big permanent +5 % EP gain once per player). Social class (Royalty, Noble, Commoner, Peasant) must get **real effects across the whole mod** (for example Commoner: extra EP and mastery from every source); the table in the plan is only a proposal. Fit all of this into the tower journey (where each path happens, what the player sees).
3. **The head of the tower: "the Mystic of the Multiversal Realms"** (the owner's name for the headmaster; they said "we're gonna call it" this). This NPC gives the player **tasks**, and how the player does them **influences** what they get from the mod: which **Beast Wills** and **Djinn** they can acquire and how, which quests open, their **rank** and more. Design this properly: the task list, how results map to rewards, how Beast Wills (`docs/beastwill.md`, `beastwill/` code) and Djinn (the relic / djinn docs and `relics/` code) are earned today and how the Mystic's tasks would steer that **without removing any current way of getting them** (rule 2).
4. **The Magic Knight entrance exam, like the anime.** Design the real exam as a set piece: the stages, the examiners and rivals, the tests of magic, what it means to pass or fail, how the result sets the player's squad or rank and starting stars. Use the arc material already in the mod (`docs/arc/early.md`, the "Magic Knights Entrance" arc and its boss Revchi Salik, the Magic Knight rank and stars code) and say what is reused and what is new.
5. **Anything else the mod needs for this to fit.** The owner also said: "make certain aspects of the Black Clover system function across my whole mod." Candidates I (MAIN) suggested: element **affinity** between the grimoire's magic and Beast Wills / Djinn; **leaves** as a mod-wide rank; **kingdom** perks; Magic Knight **stars** unlocking slots. Evaluate them, add your own, and recommend which to build first and why.

## Research rules (CLAUDE.md rule 10)
English wiki first (Black Clover on fandom and others), the Japanese wiki as fallback (ja fandom, ja.wikipedia). For every canon fact say **which source it came from**, and list what you could **not** fetch. Mark anything you invent as "invented for the mod". Do not copy long text from the wikis; summarise.

## What the zip must contain
- `01_JOURNEY.md`: the whole road from "reach the EP" to "holding a grimoire and belonging to a squad", step by step, with a table: step, where, who, requirement, reward, how it can fail, soft hint the player sees (reuse `/multiverse path`, rule: soft hints before locks).
- `02_TOWER.md`: the Wizard Tower as a place: how it is found (clues, a hint command or item, no free exact coordinates), where it stands (a structure in the Overworld near the Gateway? its own small dimension? **recommend one and justify it**, weighing server storage: the owner's server fills its disk because dungeon dimensions grow, so **no per-player dimensions, no unbounded chunk growth**), what is inside, the NPCs. A **Blockbench/Blender build plan** (rule 14/15, Minecraft-blocky) and a list of models and textures with sizes (jar cap 500 MB, now about 483 MB: reuse before adding).
- `03_QUESTS.md` + `quests.json`: the quests to pass, one row each (id, giver, requirements, steps with counters, reward), plus the Mystic's task system.
- `04_EXAM.md`: the entrance exam.
- `05_CLASS_AND_FATE.md`: social class effects, the stats that are rolled, the Fate reward table, every number as a **proposal with the reason** (the owner approves numbers; rule: ask before changing balance).
- `06_UI_MOCKUPS/` (PNG, say what tool made them) + `06_UI.md`: the choice screen, the Mystic's task screen, the exam result screen, each hand-crafted for the series (rule 26) and built from the existing UI kit (`client/ui/kit/*`, `docs/owner/handoff/ui/DESIGN_LANGUAGE.md`, the Forge art in `textures/gui/system/forge/`). Label them "mock-up, not a game screenshot".
- `07_NPCS.md`: every new NPC (the Mystic, examiners, rivals, tower staff): design brief per the skin guide (`npc_skin_guide/`, rule 25), unique armour, weapon and skills, **preview before wiring** (rule 18).
- `08_DATA_AND_NETWORK.md`: data files, the server rules, the packets (each validates its data and its sender), settings, **worst-case cost** (rule 11: per-tick work none, packets per player, entities).
- `09_ADMIN_AND_TESTS.md`: admin commands and game rules to skip every wait and force every outcome (rules 21, 23), pure tests, self-test prefixes for the smoke list (`tier` stays last).
- `10_ADVANCEMENTS.md`: advancements per stage, in-character quotes, filed under the Black Clover tab (rule 24; never re-run the full generator).
- `11_BUILD_ORDER.md`: slices, each small enough for one release, the first being the smallest useful one (suggest: social class effects + the chosen path with the existing wizard, **before** the tower), what is client, server, data.
- `12_OPEN_QUESTIONS.md`: every decision the owner still has to make, each with your recommendation.
- `README_FOR_CLAUDE.md`: how to use the pack, the rules that bind the builder, what is NOT included, what you could not fetch.

## Things I (MAIN) think you should also cover
- **Existing players and old worlds:** players who already own a grimoire are never forced through the tower; the Summons item and old library keep working behind the setting.
- **Multiplayer and servers:** everything per player UUID, nothing shared between players that can be griefed (a quest tower that one player can lock for others), cap on concurrent exam instances, nothing unbounded on disk.
- **Reuse over new:** the Tower Wizard entity, `LeafRoll`, `Questionnaire`, `Heritage`, the Chronicle, FTB-style quest screens already exist.
- **The Gateway hint:** the tower must be findable by a new player (last time "find the Gateway" had no hint); copy the soft-hint approach of `/multiverse path gateway`.
- **Balance honesty:** every number marked as a proposal, every claim "not played".

## Finish with a report
What is in the zip, what is guessed, what could not be fetched, and the decisions the owner still has to make as questions with your recommended answer.
