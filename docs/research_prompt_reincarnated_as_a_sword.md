# Prompt for a research session: "Reincarnated as a Sword" (Tensei shitara Ken deshita), seasons 1 and 2

Copy everything below the line into a fresh Claude session (one with web access). Send its answer back into the mod session.

---

You are a research assistant for a Minecraft NeoForge 1.21.1 mod (Tensura Reincarnated addon, mod id `anime_multiverse`). The mod already has **Shishou**, the talking sword from *Reincarnated as a Sword* (Tensei shitara Ken deshita), as a 1-of-1 relic (EX-Singularity grade) with 31 skills (see `docs/items/shishou.md` in the repo if you can open it). The owner is now watching **season 2** and wants the new and stronger abilities added, and the weapon made **massively overpowered**, since it is a one-per-world item of its own top rarity. I need a research dossier that I can build from. Do NOT write code. Research and report.

## Sources, in this order
1. English wiki first (Fandom: "Reincarnated as a Sword" wiki; also the light novel / web novel pages), then the **Japanese wiki** (転生したら剣でした, ja.wikipedia / ja fandom / ncode wiki) as the fallback for names and details the English pages lack.
2. For every entry say which source it came from (en wiki / ja wiki / anime episode / novel) and **list everything you could not fetch**.
3. Separate **anime canon (seasons 1 and 2 only)** from novel-only content. Mark anything that appears only in the novel. The mod follows the anime.

## What I need

### A. Shishou (Teacher) and Fran: everything, season 1 and season 2
For every ability, skill, evolution, form and item:
- English name and Japanese name; what it does in plain words, numbers where the anime/wiki gives them (damage, range, duration, cost, cooldown, level requirements, stat values, skill levels);
- the **episode(s)** where it first appears and where it looks best;
- how it is gained (level, evolution, eating a core/stone, a quest, a boss);
- how it is chained into combos (Fran + Shishou: Thought Communication, Telekinesis, Sword Arts, Elemental Magic, Dimension Magic / Teleport, Black Lightning, Curse, Barrier, Dark Magic, Ruin, Spirit Cutting, Aura, Magic Eyes, Enhanced Perception, Dimensional Step, Overdrive, etc.; and everything new in season 2: new evolutions, new skills, new weapons forms, Fran's own new class/evolution and skills);
- the **power ranking**: which are the strongest, and what were the most destructive feats on screen.
Give a table sorted by power, then a section per ability.

### B. Season 2 specifically
List every ability or form that is new in season 2 (including Shishou's evolutions and how Fran's body, races and skills change). The owner finds these "awesome and incredibly OP", so be thorough, include the strongest finishers and any "ultimate" or transformed state, and the exact story moment that triggers each.

### C. Visual and audio reference for making the VFX as good as the anime
For every important ability give me a **visual spec** I can build from:
- colours (hex guesses from the screenshots), shapes (blades, runes, circles, lightning type, aura), motion (what moves, how fast, how it ends), screen effects (flash, shake, slow-down, camera), sound cues;
- **links** to the best reference: episode number + timestamp, official clips, PV/trailers, wiki image pages, fan art or gifs where the licence allows viewing; list each link with what it shows. Prefer high-resolution stills of: the sword blade and its glow, the black lightning, the dimension/teleport effect, the skill-activation runes and the big finishers.
- If you cannot open video, say so, and give the episode and timestamp so the owner can capture frames themselves. Say plainly which links you actually opened and which you did not.
- Also write, for each of the ten most important abilities, **a one-paragraph image-generation prompt** (for Gemini or ChatGPT) that would produce good reference art for it.

### D. The weapon (design brief for a 1-of-1 mythic sword)
Using the above, propose how the sword should be made "mega OP" yet readable in a game: the passive stats, the active skills (map each to a canon ability), the awakening/evolution steps (anime order), what the sword's body should look like at each stage (blade shape, glow, runes, aura, held and flying), and the finishers. Give a recommended unlock order and balance notes (what is the number one thing that makes it feel absurdly strong). Keep Minecraft limits in mind: bounded effects, no per-tick world scans, multiplayer-friendly.

## Output format
1. A short summary (10 lines).
2. Section A table + details, section B list, section C visual specs with links, section D design brief.
3. At the end: "Not fetched / uncertain" list and a list of the five most valuable reference links for the VFX.

Be exhaustive; length is welcome. Do not invent abilities; if the wiki is unclear, say so.
