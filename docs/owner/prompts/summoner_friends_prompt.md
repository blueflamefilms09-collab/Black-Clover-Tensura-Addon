# Prompt: the Summoner skills and every friend (follower), and how each one is built

(copy everything below the line into the other Claude session)

---

You are working on the NeoForge 1.21.1 mod **Multiverse of Anime** (package `com.newuniverse.nusmp`, needs Tensura Reincarnated). Repo: `blueflamefilms09-collab/Black-Clover-Tensura-Addon`. Read `CLAUDE.md` first (26 owner rules). Talk to me in simple words. The source always wins over any pack or note: check what is really built first.

## Read, in this order
`docs/owner/summoner_pack/00_START_HERE.md` (its own prompt), then `1_HOW_ALLENS_SKILL_WORKS.md`, `2_ALL_SUMMONS.md` (+ `data/summons.json`), `3_POWER_NUMBERS.md`, `4_CUSTOM_PASSIVES_AND_NPCS.md`, `5_MODEL_REWORK.md`, `9_HELL_MODE_AND_MAGIC.md`, `docs/owner/creature_reference.md`, `docs/owner/summoner_pack/creature_designer/ALL_MODELS.md`, and the code in `skill/Summoner*`, `skill/SummonerEcho.java`. Look at the pictures in `images/`.

## Where things stand (from my release notes; verify in the source)
Done: cards need no crystal; Insect and Beast creatures are summoned directly; grimoire pages unlock by mastery (Fuse, Army, Power open from the start, God only at Ultimate); 91 follower moves for the 48 creatures; card portraits; the "crazed to death" deaths are cancelled.
Known broken or missing: the Make button stays grey even with plenty of magicules (cause not found, a red reason line now shows); **creatures have no sounds**; many followers still use the old box models; the passives and the 9 new followers from file 4 and the Blank Card / rival Miren are not all in; party skills (Krena, Dogora, Cecile ...) from file 6 not built; nothing was played in a game.

## Your job: write the build plan for ALL of it, then build it in slices
Make one table with a row for **every skill and every friend** (the Summoner, Summoner of Beginnings/God steps, each follower in the mod and each planned one). Columns: name, rank, what it does in the story, what it does in my mod (special move, awakened move, blessing, passives), the model (exists / needs redo, and how: Blockbench for Minecraft-native entity models, Blender only for baked meshes, per rules 14/15), the sounds it needs (idle, hurt, death, attack, summon), the skill icon, the card art, the advancement, the admin test, and the status (built / partly / not started). Put the table in `docs/owner/summoner_pack/BUILD_TABLE.md`. Mark every guess; do not invent canon.

Then build in vertical slices, one at a time, each green in CI before the next: 1) fix the grey Make button for real (find the cause, add a test); 2) sounds for all 48 existing creatures (reuse and pitch-shift vanilla and Tensura sounds first, say what is new and what is reused, mind the 500 MB jar cap); 3) the models that are still boxes (show me pictures first, wait for my yes); 4) passives and new followers from file 4; 5) Hell Mode and fusions from file 9; 6) party skills one at a time, Krena first.

## Hard rules
- Add the new, keep the old; old models and numbers stay behind a setting; keep every id.
- Server decides everything, per-player state by UUID, no client classes in common code (rule 9); no lag on a public server: cap followers per player and globally, budget the AI and the particles, state the worst case per slice (rule 11). Do not change damage or balance numbers without asking me.
- Every follower and skill gets an admin way to test it (rules 21, 23) and an advancement under the Black Clover tab through the generator (rule 24; never re-run `tools/quests/gen_advancements.py` in full).
- NPC-like followers and anything player-shaped follow `npc_skin_guide/` and need my preview first (rules 18, 25).
- No new dependencies; no uploads or paid tools without my yes; CI is the only build; commit with explicit paths.
- For each slice tell me: NEW, REPLACED, KEPT, worst-case cost, and what was not played in a game.
