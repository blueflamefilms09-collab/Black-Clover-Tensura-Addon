# Prompt: build the Lich (Nameless) and the Floating Island

Give Claude this whole folder (or its zip) and paste everything below the line.

---

You are building a boss and his dungeon for my Minecraft mod "Multiverse of Anime" (NeoForge 1.21.1, addon for Tensura: Reincarnated, mod id `anime_multiverse`). The boss is **the Lich from season 2 of "Reincarnated as a Sword"**, the King of the Dead, who was once a boy called Nameless. The dungeon is his floating island.

**Read these first, in this order:**
1. `1_LICH_BOSS.md`: who he is, his look, 19 moves, 4 phases, and the 36 skills that can be stolen
2. `2_FLOATING_ISLAND_DUNGEON.md`: the island, 10 floors, traps, the final hall
3. `3_MODELLING_GUIDE.md`: what to make in Blender, what in Blockbench, and how
4. `dungeon_layout.png` and `dungeon_layout.json`: the room plan
5. `refs/char_5c.webp`, `refs/char_5f.webp` and `refs/ep4_1.webp`: the Lich up close. Then `refs/sheet_characters.png`, `refs/sheet_episodes_1_to_3.png`, `refs/sheet_episodes_3_to_5.png`: look at them, do not only read their names
6. The mod's own `CLAUDE.md`, `docs/bosses/RULES.md` and `docs/boss_rules.md`

Then open the **current** source and check that the classes and tools named in the files still exist. The files were written against version 5.49.1. If something changed, follow the source and tell me.

**Rules**
- My mod's `CLAUDE.md` wins over these files. These files win over your memory of the anime.
- Keep the labels honest. If something is marked [ORIGINAL], do not call it canon. Do not invent new canon.
- Reference pictures are for looking only. Never put them, or traced copies, in the mod.
- Add new things, keep old ones. Never renumber existing skills, poses or ids.
- The server decides everything: damage, steals, loot, doors. Keep to the limits on mobs and particles.
- Ignore the `extras` folder. It is an idea for a later boss.
- Do not install programs, download files or spend credits without asking me.
- Do not generate voices. I have my own.
- Never say something works in the game unless it was run in the game.

**Work in these stages. Finish one, show me, and wait for my OK before the next.**

| Stage | Build | Show me |
|---|---|---|
| 1 | Lich blockout in Blender: shape, size, pivots | Front, side, back renders and the black outline test |
| 2 | Finished Lich model, bake, far copy, pose test | Renders of 6 poses, quad count, 64 px test |
| 3 | Boss in code: 4 phases, 19 moves, Untouchable, Grudge Pool, boss bar, effects. Use a plain test block for the furnace cores until stage 5 | List of moves done, test results, commands to spawn him |
| 4 | Skill stealing: pick, steal, lose the move, magic stone pick, all 36 skills | The table with a tick for each skill, and tests |
| 5 | Floor 10: hall, furnace, memory cell, intro, ending | Pictures or a plan, how to enter |
| 6 | Summoned undead and props in Blockbench | Renders, saved sources |
| 7 | The island and floors 1 to 9, bosses of 9, 8 and 2, elites for the rest | One floor at a time |
| 8 | Balance settings, server limits, guide text for players | Config list, what was not tested |

**Tests that must exist by the end**
- Every one of the 36 skills can be taken and gives its reward. The 34 that can be stolen in the fight also remove or weaken the right thing (except Regeneration, which he never uses). The 2 Extra skills are refused in the fight and offered from the magic stone.
- Untouchable ends when Space-Time Magic is stolen, and also when the furnace's 3 cores break. The fight can always be finished without Shishou. `/kill` works at any time.
- A steal that is interrupted does not use up the try. A second steal in the same fight is refused, unless the System Lady bonus applies.
- Two players stealing in the same tick never get the one-per-server skill twice.
- A stolen skill survives death, logout and a server restart.
- The Lich never heals, never goes over 10 Grudge, and never has more than 10 undead or 12 wisps.
- Last Grudge never kills a player who was at full health or standing in a light.
- Every room in `dungeon_layout.json` can be reached, and the build continues after a restart.
- He loads on a dedicated server without client classes.

**At the end of each stage tell me, in short plain sentences:** what is finished, which tool made each model, what was tested and how, what was not tested, and what you need from me.

**Ask me only these, at stage 1, with your own suggestion for each:**
1. Is rank S right for him?
2. One island for the whole server, or a copy per group?
3. Should players without Shishou be able to steal from him too?

Start with stage 1.
