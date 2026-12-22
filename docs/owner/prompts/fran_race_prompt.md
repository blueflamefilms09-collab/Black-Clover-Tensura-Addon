# Prompt: a playable "Fran" race (copy everything below the line into the other Claude session)

---

You are working on the NeoForge 1.21.1 mod **Multiverse of Anime** (package `com.newuniverse.nusmp`, needs Tensura Reincarnated). Repo: `blueflamefilms09-collab/Black-Clover-Tensura-Addon`. Read `CLAUDE.md` first (26 owner rules) and `docs/owner/handoff/LANE_RULES.md` if you work on a lane branch. Talk to me in simple words.

## What I want
A new **playable Tensura race inspired by Fran from "Reincarnated as a Sword"** (a black cat beastkin girl; her sentient sword is the Teacher/Shishou already in the mod). Working name: **Black Cat Beastkin** (the line could be Black Cat -> Awakened Black Cat -> Black Celestial Tiger). Suggest better names; I decide.

## Copy the pattern that already exists
The mod already has one custom Tensura race: the Saiyan. Read `saiyan/SaiyanRaces.java`, `SaiyanTensuraRace.java`, `SaiyanRaceSelfTests.java`, `SaiyanLook.java`, `SaiyanEvents.java` first and build the same way (registration, evolution line, stat/trait set, look, self-tests). The mod's race families are in `multiverse/Race.java` (`BEASTFOLK` is the family to join) and race buffs in `RaceBuffs.java`. The source always wins over my notes: check what is really there first and tell me in a few lines.

## Canon (research first, English wiki first, Japanese wiki as fallback; say which source each fact came from and list what you could not fetch)
Already collected in `docs/research/shishou/SHISHOU_RESEARCH.md` (section on Fran): Magic Warrior job, Mana Convergence, fire and healing magic through the Teacher, black lightning, Awakening -> **Black Celestial Tiger**, Flash-Bloom Swift Thunder, Black Lightning God Claw, Black Cat equipment set (instant-death immunity). Several of these are **novel-only**; mark every novel-only item and ask me before building one as if it were anime canon. Do not copy text or art from the series; write your own names and descriptions for anything beyond plain facts.

## What to build (propose first, I answer, then build)
1. The race line with Tensura-style evolution steps, stat growth, 2-4 traits per step (keep them fitting: speed, night sense, lightning affinity, ki), and what each step needs.
2. A look: cat ears and tail on the player model (follow `npc_skin_guide/` and the Saiyan look code; Minecraft-blocky, high quality, made in Blockbench or Blender per rules 14/15; say which tool was really used, scripts are a reported fallback).
3. Black lightning as a **skill of the race** (not a re-skin of the Shinso sword): decide with me whether it is a Unique at the final step. It must never duplicate the sword's skills.
4. How a player becomes this race (reincarnation choice, quest or item) and whether it is allowed with a grimoire; keep it behind a server setting so it can be switched off.
5. Admin: a command to set the race and age the evolution (rule 23), `/skilltest` coverage for any new skill (rule 21), advancements under the "Reincarnated as a Sword / Shinso" tab through the generator (rule 24; never re-run `tools/quests/gen_advancements.py` in full), and skill-name colours.

## Sword-first bonus (owner's words, from a voice message; ask me to confirm the exact rule before building)
If a player who picks this race also gets the **Shinso sword** before anyone else can, they get **additional buffs**. "Before anyone else" is unclear, so ask me which one I mean: (a) any player of this race who owns the sword; (b) only the first player on the server who ever gets the sword while being this race; (c) getting it early in the game. Design the bond from the lore (Fran and the Teacher: shared double casting, Skill Share, the Teacher wrapping her as armour) and keep every buff behind a server setting. The state is per player UUID and decided on the server; if the sword is lost or given away the buff ends cleanly. Propose the buffs as a table and wait for my numbers (do not change balance without asking me).

## Hard rules
- New work only; never delete or rename anything old; old behaviour stays behind a setting.
- Server decides everything; no client classes in common code; per-player state by UUID (rule 9).
- No lag on a public server: state the worst-case cost (entities, packets per second, quads per frame) (rule 11).
- Do not touch the Time Magic VFX. No weapon or armour without Tensura engravings and a Better Combat file (rules 6, 13).
- Build with CI only (`gradlew build` needs JDK 21); commit with explicit paths; no uploads or paid tools without my yes.
- Before building any model, NPC or screen, show me a preview and wait for my answer.
- When you finish a step, tell me: what is NEW, what is REPLACED (should be nothing), what was KEPT, what was not played in a game.
