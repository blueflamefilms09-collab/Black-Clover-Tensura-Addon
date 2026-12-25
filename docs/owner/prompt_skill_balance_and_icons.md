# Prompt for the other Claude session: skill power pass and icon pass

Copy everything below the line into the other session. (Written by the main session, 6.58.0. Credit note: Sonnet 5.5 at medium effort is enough; no Opus.)

---

You are working on the NeoForge 1.21.1 mod "Multiverse of Anime" (repo `blueflamefilms09-collab/black-clover-tensura-addon`, package `com.newuniverse.nusmp`). Read `CLAUDE.md` first and obey all 26 rules (keep the old, add the new; server-safe; no lag; admin way to test everything; bump the version; release commit carries `[smoke] [strict]`; jar cap 450 MB). Work on your own lane branch, not main. Tell the owner the plan in plain words before building.

## Job A: skills that are not as OP as they should be

For each skill below, read its code and its lang text (`anime_multiverse.skill.<id>` and `.description`), compare it with the canon power of the character or series it comes from (English wiki first, Japanese wiki as fallback; name the source), and propose a buff or rework. List the proposal per skill (what it does today, what it should do, numbers, cooldown, cost, worst-case server cost). Anything that changes damage or balance numbers: ask the owner before shipping. Keep the old behaviour behind a server setting.

1. `summoner` (Summoner) and its Ultimate `lord_of_summons` (Summoner of Beginnings; Allen's title). The Ultimate must clearly outclass the Unique: more and stronger summons, a real "beginning" theme, modes that fit the lore.
2. `nen` (Hunter x Hunter): the Nen system in `skill/NenSkill*` and its pages. Canon: the six types, Ten / Zetsu / Ren / Hatsu, vows and limitations, Gyo, En.
3. All Saiyan skills: `saiyan/` (`GokuAbilities`, `SaiyanAbilities`, ...), `db_goku` and `db_goku_unique`, `saiyan_prodigy` and the Dragon Ball skills (`skill/Db*`). Canon: Super Saiyan stages, Ultra Instinct, Kaio-ken, Ki control. Keep the rank/wish/ball systems untouched.
4. Anything else you find that is clearly weaker than its canon (check `docs/owner/todo_and_removals.md` and the skill registry `skill/NUSkills.java`); add to the list and ask.

## Job B: better icons for those skills

Skill icons are 16x16-style Minecraft pixel art under `src/main/resources/assets/anime_multiverse/textures/skill/` (examples: `summoner.png`, `lord_of_summons.png`, `nen.png`, `saiyan_prodigy.png`, `db_goku.png`, `db_goku_unique.png`). There is a `skill-icon` skill and `tools/skills/` for the generators; old icons are kept (`tools/skills/icons_classic`). Redraw each listed skill's icon so it reads clearly at small size and matches its tier (Unique vs Ultimate frames), show the owner before/after in groups of six, wait for a yes, and keep the old PNG as a fallback behind a client setting.

## Rules for the hand-over

New vs replacement list; admin commands or game rules added (`/skilltest` already covers every registered skill); advancements for any new content in `tools/quests/spec_adv.py`; self-tests; honest caveats (what was not seen in a game). Release only after CI is green (build and smoke), then give the pre-release link.
