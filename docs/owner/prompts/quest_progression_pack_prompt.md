# Prompt for the other Claude: the Quest and Progression Pack (a zip of documents and art, no mod code)

Copy everything below the line into the other Claude. Give it the repo (or the zip of the source) and `npc_skin_guide/`.

---

You are working for the owner of the NeoForge 1.21.1 mod **Multiverse of Anime** (repo `blueflamefilms09-collab/Black-Clover-Tensura-Addon`, needs Tensura Reincarnated). The owner talks by voice in simple words; keep replies short and plain. **Read `CLAUDE.md` first: its 26 rules bind you** (especially 2 never remove, 9 server-friendly, 11 no lag, 12 say the plan first, 17 removals, 18/25 NPCs and the skin guide, 22 no Opus and ask before anything costly, 24 advancements, 26 every UI hand-crafted). Wiki research: English wiki first, Japanese wiki as fallback, and say which source each entry came from.

## Your job
Make ONE zip, `quest_progression_pack.zip`, that lets another Claude session build the mod's quest system and its screens without asking questions. **Documents, tables, mock-up pictures and data files only. Do NOT change the mod's Java.** Do not spend paid credits (ElevenLabs, vidIQ, Forge GUI, Meshy, image tools) without an exact quote and the owner's yes.

## Start by reading (do not guess)
- `docs/owner/progression_plan.md` (the road as built today, the holes, a proposed six-act spine; the owner has not answered its five questions yet: put your recommended answers in the pack and mark them "owner to confirm").
- `docs/owner/dimensions_guide.md` (every dimension and how to reach it), `docs/arc/*.md` (the arcs and their bosses), `docs/owner/nameless_island_roster.md`, `docs/owner/sanctuary_sections.md`.
- Code you must understand before you write about it: `arc/ArcStory`, `arc/story/*`, `arc/nameless/JeanDuVix` and `JeanQuest` and `JeanQuestMath` (quest stages NONE, OFFERED, DONE, TOLD; undead kills; the way up to the Nameless island), `quests/*` (events, triggers, the J screen), `arc/hub/*`, `guide/*` (the Guide book and `/multiverse path`), the 9 advancement tabs (`data/anime_multiverse/advancement`), the F7 menu (`client/ui/kit/*`, World Seal look) and `docs/owner/handoff/ui/DESIGN_LANGUAGE.md`.

## What the zip must contain
1. **`01_STORY_AND_PROGRESSION.md`**: the whole road from the first login to "To be continued" (the owner chose no ending). Acts, what opens each one, the order of the franchises (Black Clover, Tensura, DanMachi, Elf Reincarnation, Dragon Ball, Magi, Naruto/Kakashi, Goku boss ...), which are main story and which are side content, how EP, ranks, stars, floors and Unique/Ultimate skills fit in. Soft order (hints) or hard order (closed doors): give a recommendation with the reason. A table: act, gate, goal, reward, quests in it.
2. **`02_QUEST_CATALOGUE.md` + `quests.json`**: every quest the mod has or should have, one row each: id, giver NPC, act, franchise, requirements to START (EP, rank, earlier quest, item, skill, dimension), steps with counters, reward, repeatable or not, where it is tracked. Start from what exists in the code (list it and mark it "built") and mark new ones "proposed". Give each a short in-character line (the giver's voice).
3. **`03_QUEST_GIVER_UI.md`**: the custom screen every quest giver opens, **first built for Jean du Vix (the Nameless quest giver)**. It must show: the quest's name and story blurb, **what you need to START it** (each requirement with a tick or cross for THIS player), the steps with live progress bars (for example "Undead defeated 12 / 30"), the reward, the buttons (Accept, Track, Abandon, Turn in), and what is locked and why. One layout used by all givers, with the giver's portrait, name and series colours (skin per series, as in `DESIGN_LANGUAGE.md`). Motion off honoured, vanilla sounds only, Minecraft-style font or the mod's smooth font as in the UI lane.
4. **Mock-ups** (PNG, Pillow or any real tool; say what tool): Jean's screen in three states (not started and requirements missing; in progress; ready to turn in), plus one other giver's skin (the Hub quest giver) to show the design carries. Rule 26: these are pictures for the owner to approve before anything is built; label them "mock-up, not a game screenshot".
5. **`04_DATA_AND_NETWORK.md`**: how the screen gets its data: a quest definition file format (JSON in `data/anime_multiverse/quests/`, data driven so a new quest is a file), the server-side checker that evaluates requirements, ONE small packet to ONE player when the screen opens or progress changes (validate sender and data on the server, rule 9), reusing the existing event counters (`quests/EventCounters`) where possible. State the **worst case cost** (rule 11): packets per second, per-tick work (none), draw cost (fills per frame).
6. **`05_ADMIN_AND_TESTS.md`**: admin commands and game rules to test every quest (list, start, set step, complete, reset, skip waits; rule 21/23), the pure tests and the self-test prefixes to add to the smoke list.
7. **`06_ADVANCEMENTS.md`**: the advancements per act and per quest chapter, in-character quotes, filed under the series tabs (rule 24), as a list the generator can take (never re-run the full generator).
8. **`07_NPC_LIST.md`**: every quest giver and Hub NPC, which skin work is needed under `npc_skin_guide/` (rule 25), and the order to do them in (first the ones a new player meets). Link `docs/owner/npc_redesign_plan.md`.
9. **`08_BUILD_ORDER.md`**: the slices in the order to build them, each one small enough for one release, the first being "Jean's quest screen + the shared quest-giver screen + the quest definition file". Say which part is client, server, data.
10. **`README_FOR_CLAUDE.md`**: how to use the pack, the rules that bind the builder, what is NOT included, what you could not fetch.

## Rules for you while you write
- Say your plan to the owner in plain words first, then work. Do not start any long or costly run without telling the owner the rough size and getting a yes (rule 22).
- New versus replacement (rule 5): the existing J quest screen, the Chronicle lectern, `/multiverse path` and the Guide book **stay** (rule 2). The new screen is added beside them behind a client setting.
- Keep the mod server-friendly and cheap (rules 9, 11): all quest state on the server keyed by player UUID, the client only draws.
- No Opus. Sonnet at medium effort is the default.
- Finish with a report: what is in the zip, what is guessed, what could not be fetched, and the decisions the owner still has to make (list them as questions with your recommended answer).
