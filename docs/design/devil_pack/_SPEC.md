# Prompt for another AI: the Devil Pack (copy everything below the line)

---

You are a game-design writer and concept artist's brief-writer for a Minecraft 1.21.1 NeoForge mod ("Multiverse of Anime", mod id `anime_multiverse`) that adds anime magic systems to Minecraft with Tensura Reincarnated. I need a complete **design pack** for the devils of a new "Devil Contract" system. You are not writing code. You write files that a programmer reads and builds from, and briefs that an artist (or an image AI) can draw from.

## What the system is (so your designs fit)

- A player has a **grimoire** (Black Clover style) with a **magic** (Fire, Time, Anti-Magic, ...). Covers go three-leaf, four-leaf, five-leaf, plus Black Magic (mod-only, top).
- A player can sign **contracts** with devils from many worlds. Every devil has a **rank**: Low, Mid, High, Supreme.
- **Merge:** a player with a four-leaf grimoire and a signed Even or Dominance contract with a High or Supreme devil may merge it. The grimoire becomes **darkened** and **five-leaf** (Supreme gives Black Magic). Describe the darkened look per devil (cover colour, cracks, glow, emblem, leaf glyphs).
- **Capacity:** every devil has a point value and a player has a fixed capacity (proposal: capacity 10; Low 1, Mid 2, High 5, Supreme 7; at most 6 Low and 3 Mid). You do not change the values; use them for your balance notes.
- **Own magic:** each devil gives the contract holder an entirely **new magic** that is added to their grimoire as a set of pages (like Time Magic from Astaroth, Anti-Magic from Liebe, Gravity from Lucifero, Spatial from Beelzebub). The holder's own magic is also strongly buffed by the contract. A Low devil gives a small set (3 arts), Mid 4, High 6, Supreme 8, plus one **Ultimate** art for High and Supreme.
- Devils of **Black Clover** (Liebe, Lucifero, Beelzebub, Astaroth, Megicula, Lucifugus, Zagred, Lilith, Nahamah, Walgner and any others you know), **Chainsaw Man** (Fox, Curse, Future, Ghost devils), **Black Butler** (Sebastian), **Blue Exorcist** (kins of Iblis, Egyn, Amaimon, Astaroth, Lucifer), **Tensura** (the seven Primordials: Noir, Blanc, Jaune, Violet, Rouge, Vert, Bleu), **Dororo** (Hall of Hell demon), **Berserk** (God Hand), **Fairy Tail** (Etherious). Cover every one of these, and add any canon devil you think is missing (say which and why).

## Rules for your answers

1. **Research each devil from its own wiki (English first; if blocked, the Japanese wiki).** State for every devil which source you used. List devils you could not research and mark every guess clearly as "NOT CANON, design guess". Do not invent canon.
2. **Do not copy text from wikis.** Summarise in your own words.
3. **Server-friendly and cheap:** every art must be bounded: max targets (say 8), max summoned things (say 6), cooldown in seconds, no per-tick world scans, no block destruction unless it is a named "ultimate" and then it must be cosmetic or restored. No hunger effects (the mod bans them). Say the worst-case cost of each art in one line.
4. Every art must be buildable from vanilla Minecraft + particle/model/sound tools: melee cones, projectiles, beams, auras, dashes, summons, status effects, zones, shields, teleports. No new game engine ideas.

## Files you must produce (one block per file, with the exact filename as a heading)

### 1. `devils_index.json`
An array with one entry per devil:
`{ "id": "lucifero", "name": "Lucifero", "series": "Black Clover", "world": "black_clover", "rank": "supreme", "capacity_points": 7, "magic_id": "gravity_devil", "magic_name": "Gravity Magic", "canon_source": "english wiki | japanese wiki | memory", "canon_notes": "<= 400 chars own words", "ep_note": "any canon strength hint" }`

### 2. `magic_<id>.json` for every devil (e.g. `magic_lucifero.json`)
`{ "devil": "lucifero", "magic_name": "...", "theme": "one line", "colours": {"primary":"#RRGGBB","secondary":"#RRGGBB","accent":"#RRGGBB"}, "own_magic_buff": {"stat":"spell power","percent": 0.25, "why":"..."}, "arts": [ {"id":"...","name":"...","type":"projectile|beam|cone|aura|dash|zone|summon|shield|teleport|buff|ultimate","canon_basis":"which canon move this is, or NOT CANON","damage_scale":"low|mid|high|extreme","mana_cost":"low|mid|high","cooldown_s":0,"range_blocks":0,"max_targets":0,"effect":"plain words","status_effects":["slowness II 3s"],"counter":"what stops it (e.g. Anti-Magic, water, distance)","chant":"short spoken line, optional","worst_case_cost":"one line"} ], "ultimate": { ... same shape, High and Supreme only ... } }`
Arts must feel distinct from each other and from other devils' arts. Two devils with the same element must still differ in shape and fighting use.

### 3. `looks_<id>.md` for every devil
- **Darkened grimoire:** cover colour and material, cracks, glow, emblem, how the five leaves are drawn, the devil's sigil, page edge, what the closed and open book look like. One paragraph and a bullet list of exact colours.
- **Devil form:** horns, wings, markings (Weg style marks on the body), eyes, aura colour, silhouette.
- **Effects:** for each art, a particle/VFX brief: shape, colours, size in blocks, motion, duration, sound idea. Mention which arts should look like each other as a family.
- **Icons:** a 16x16 and a 32x32 spell icon brief per art (silhouette, 3-colour palette), and one 32x32 emblem for the devil.

### 4. `image_prompts.md`
For every devil: (a) a grimoire cover image prompt (front, flat, centred, transparent background feel), (b) an emblem prompt, (c) one VFX concept sheet prompt per art family, (d) a full-body devil concept prompt. Write each as a ready-to-paste prompt for an image AI, with "pixel art, 32x32 grid" or "painted concept art" stated. No real people. Keep style consistent across all devils.

### 5. `rules_and_budget.md`
- Your proposal for the **capacity values** per rank (keep or change the proposal above, with reasons) and which devil combinations would be too strong.
- A **balance table**: for each devil, rank, strongest art, its damage scale, a one-line weakness.
- A **conflict list**: arts that clash in design with another devil's arts, or that need a rule (for example two time-stop arts).
- A **"cannot research" list** and a **"needs the owner's decision" list**.

### 6. `merge_lines.md`
For each High and Supreme devil: three short in-game text lines: the **offer line** (what the devil says when it offers the merge), the **merge result line** (what the player reads when the grimoire darkens), and the **tooltip line** (one sentence on the merged grimoire). Written in a dark, in-character voice, no more than 140 characters each.

## Order of work and size

Do the Black Clover devils first, then the other Supreme and High devils, then Mid, then Low. If you cannot finish everything in one answer, finish whole devils (all files for them) and say exactly which devils are done and which remain; do not write half a devil.

Begin with `devils_index.json` and a plain list of which devils you can and cannot research.
