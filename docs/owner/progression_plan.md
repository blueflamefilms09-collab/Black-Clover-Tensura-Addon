# Progression plan: the whole road, beginning to end (status 2026-12-23)

**How this was made.** Read from the code, the docs and the Guide book, **not played**. Where the code did not tell me, it says "unknown". Nothing here changes the mod; it is the plan to agree on first. The owner's decision: **no ending, "To be continued"** (the Guide's last page says so).

## 1. The road as the mod has it today

| Step | What the player does | Where it is built | Tells the player? |
|---|---|---|---|
| 0 Start | first login: gets the Multiverse Guide book; F7 opens the menu (Status, Skills, Wiki, Codex) | `guide/GuideBook`, `compat/StarterWiki`, F7 hub | yes (book p.1-2) |
| 1 Power | EP (Tensura energy) gates almost everything; hunt, use skills, evolve | Tensura + `balance/*` | book p.2 only |
| 2 Grimoire | Tower Wizard questionnaire or Grimoire altar picks the magic; needs a soul of 20,000 EP | `wizard/*`, `book/*` | book p.4 |
| 3 Gateway | find the Overworld Gateway arch (one per world; `/multiverse labyrinth locate` is admin) and step in | `labyrinth/gate/*` | book p.3 says "find" but gives no way to find it |
| 4 Hub (Floor 0) | the Sanctuary Hub: safe land, Chronicle lectern, merchant, ~NPCs who explain things (Genos among them) | `elite/hub/*`, `arc/hub/*` | book p.3 |
| 5 Dungeon | Mega-Dungeon sectors and floors; Labyrinth Guardian per sector; Decennial bosses on floor 10 x level; vaults hold relics behind two seals | `labyrinth/mega/*` | book p.6 |
| 6 Story arcs | hold the Chronicle Sigil at the Chronicle, pick an arc boss, fight it in the Arc Arena; arcs follow the anime in order; kills tick quests (J) | `arc/*` (about 50 arc data files, 45 arc docs) | book p.7 |
| 7 Side worlds | Witches' Forest, Sea Temple (Gate Sigils / tears), Zogratis Arena (Hourglass), Grimoire Library, Linked Worlds, Elf Reincarnation / Shadow Palace | `docs/owner/dimensions_guide.md` | partly (p.6) |
| 8 Power growth | skills -> mastery -> Unique -> Ultimate; Gacha followers; relics; devils; Summoner (Hell Mode ladder planned) | skills / relics / summoner packages | partly |
| 9 End | none: "To be continued" | | book p.9 |

Helpers that exist: `/multiverse path` (lists the road and names the next step), 9 advancement tabs, Genos NPC (5.38.0, default look) whose lines walk a new player through, Guide book (9 pages).

## 2. Where players get lost (their words, CurseForge)

"played 24 hours and still no idea how to progress in Tensura or Multiverse of Anime". The holes I can see in the table above:
1. **Step 3:** nothing in the game says how to FIND the Gateway (only an admin command does).
2. **Steps 1 to 3 are not ordered:** the book lists them but nothing says "do this first, then this" and nothing checks it.
3. **Step 6 to 7:** the arcs, the side worlds and the dungeon floors all open at "higher EP" with no single list of what is next.
4. **No in-game "your next step" line** (only the typed `/multiverse path`).
5. **31 skills have no advancement**, and the 17 new landmark ones (7.11.x) are not tied to an act.
6. **The Hub is crowded** and its NPCs look unlike each other (see `docs/owner/npc_redesign_plan.md`).

## 3. Proposed spine: six acts (a proposal; change anything)

| Act | Title | Gate to enter | Main goal | Reward / what opens |
|---|---|---|---|---|
| 1 | Arrival | first login | read the Guide, press F7, reach the first EP milestone | first grimoire (Act 2 key) |
| 2 | The Grimoire | EP 20,000 | take a grimoire, cast, first mastery | the Gateway compass (NEW idea: an item that points to the nearest Gateway) |
| 3 | The Sanctuary | step through the Gateway | meet the Hub people, take the first quest, first Chronicle fight | quest board, merchant |
| 4 | The Arcs | first arc cleared | arcs 1 to 13 in anime order (Black Clover Saga 1 first, then the others the roster has) | stars / Magic Knight rank, relic vault keys |
| 5 | The Depths | rank + EP | Mega-Dungeon sectors, Decennial bosses, side worlds | relics, Unique skills |
| 6 | The Beyond | Ultimates | Ultimate skills, Hell Mode ladder, God-tier avatars | "To be continued" gate (announces the next update) |

**How each act is told to the player (proposal, smallest first):**
1. Put the act and its next step on the F7 **Status** tab as one line ("Act 2: take a grimoire. Visit the Tower Wizard") using the same data `/multiverse path` already reads (no new server system).
2. Make the Guide book's page 8 point at that line, and add the Gateway compass.
3. One advancement per act start (in the Black Clover / series tabs, in-character quotes).
4. A short "act title" toast when a new act begins (client only).

## 4. What I need from the owner

1. Are six acts right, or does the story go in another order (for example arcs before the dungeon)?
2. Should the order be **soft** (a hint line, anything allowed) or **hard** (doors that stay shut until the act before is done)? I recommend soft.
3. Is the Gateway compass wanted? (new item, needs the weapon/item rules: model, icon, recipe.)
4. Which franchises are in the main story and which are side content (Black Clover, Tensura, DanMachi, Elf Reincarnation, Dragon Ball, Magi, Naruto/Kakashi, Goku boss ...)?
5. May the plan be built in this order: 1) Status "next step" line + Guide page 8, 2) Gateway compass, 3) act advancements, 4) act toasts?

Cost of the whole plan: small client UI plus data. No new packets, no per-tick server work.
