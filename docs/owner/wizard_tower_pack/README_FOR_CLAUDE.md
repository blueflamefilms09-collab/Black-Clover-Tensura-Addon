# Wizard Tower and Entrance Exam: design pack

Made 2026-12-23 from the owner's prompt `docs/owner/prompts/wizard_tower_and_entrance_exam_prompt.md`.
**Version 3** (same day, after the owner's voice call): all exam tests are played, random rivals with real grimoires, the empty road, a giant tower and a giant coliseum with block plans, menus with the mod's real books, Luck and a devil's leaf at the Mystic, 25,000 EP for the exam, nine squad gifts. Class and Fate are still version 1.
Checked against repo commit `d9a236353` (7.22.0) and the built jar 7.21.0. **Design only. No code, nothing played.**

## The idea in five lines
1. At 20,000 EP a letter comes. You look for **one Wizard Tower**, 139 blocks high, in the Overworld. A soft hint tells the way.
2. At the top sits the **Mystic of the Multiversal Realms**. They give you **one small task**, three to pick from.
3. The Tower Wizard asks how your grimoire shall find you: **full trial, chosen path, or Fate**.
4. At 25,000 EP you take the **Magic Knights Entrance Exam** in a giant coliseum. Captains raise a hand, you pick a squad, the squad gives you a gift.
5. The Mystic has **three new tasks every week**. How you do them opens things for Beast Wills, Djinn, side quests and stars. Who has a devil gets a fifth leaf and one more task.

## Read in this order
`12_OPEN_QUESTIONS.md` (the owner's answers, and what is still open), `11_BUILD_ORDER.md`, then the file for your slice.

| File | What it is |
|---|---|
| 01_JOURNEY.md | the road from 0 EP to a squad, step by step |
| 02_TOWER.md | where the tower stands, how it is found, what is inside, model list |
| 03_QUESTS.md + quests.json | the tasks, and what their results open |
| 04_EXAM.md + data/exam_rules.json, data/squad_gifts.json | the exam, coliseum, captains, rivals, squad gifts |
| 05_CLASS_AND_FATE.md + data/class_rules.json | social class effects, rolls, Fate gift, other system ideas |
| 06_UI.md + 06_UI_MOCKUPS/, data/magic_tabs.json | fifteen pictures, the script that drew them, the magic tabs |
| blueprints/ | block plans of tower and coliseum: the scripts, and 42 `.nbt` pieces in `blueprints/nbt/` (zip and pack folder only, not in the repo) |
| 07_NPCS.md + data/dialogue/ | the people, looks, weapons, skills, first dialogue lines |
| 08_DATA_AND_NETWORK.md | saved data, packets, settings, worst-case cost |
| 09_ADMIN_AND_TESTS.md | admin commands, game rules, tests |
| 10_ADVANCEMENTS.md | advancements with quotes |
| 11_BUILD_ORDER.md | small slices, smallest useful one first |
| 12_OPEN_QUESTIONS.md | the owner's answers. All 26 are decided |
| **13_TOWER_NPCS.md** | **next job:** remake the tower's NPCs with the avatar character builder and real grimoires |

## Things the older plan got wrong (read this, it saves you a day)
Found by reading the code. The plan is `docs/owner/grimoire_choice_plan.md`.
1. **Social class is not "flavour only".** `mana/Heritage.java` already gives each class effects. So the new table is a **replacement**, behind a setting.
2. **Five leaves cannot be rolled with default settings.** `LeafRoll` gives 78 / 19 / 3, but the default `canonLeaves` turns a five into a four. Real odds: about 78 % three, 22 % four.
3. **Small Grimoire Towers already stand in the Overworld** (`GrimoireTowerFeature`), and the Tower Wizard already appears there. The new tower is one bigger place, not the first one.
4. **Kingdom perks already exist** (`Heritage`). They only need to be shown better.
5. **Everybody is a Junior Magic Knight from the first minute** (`KnightRank` default). The exam needs a small label for that, see 04.
6. **A Djinn can only have one holder on the whole server** (`DjinnLedger`). The Mystic can never promise one.
7. **A class re-roll already exists in a hard form:** the Sigil of Rebirth throws the whole grimoire away and asks again.
8. **The FTB quest page `arc02_exam` has a task "enter the grimoire_library dimension"** and a later quest depends on it. If the library stops being the normal way, that task must change or new players get stuck there.
9. **Some EP never passes the gain attributes.** Ascendant boss EP uses `TensuraBridge.addBaseEp` directly. "Extra EP from every source" needs that place too.
10. CLAUDE.md rule 26 names `textures/gui/system/forge/`. That folder is not in the repo. The Forge art is in `docs/owner/art/forge_originals/` and the cut sprites are in `textures/gui/system/hud/`.

## Rules that bind you
All of `CLAUDE.md`. The ones that bite here: 2 and 17 (never remove, ask), 5 (new or replacement), 9 (server decides), 11 (bounded cost), 12 (say the plan first), 14/15 (Blender / Blockbench), 18 and 25 (NPC skins through the guide, preview first), 21 and 23 (admin way to test), 22 (no Opus and no costly runs without a yes), 24 (advancements), 26 (hand-made UI, picture first).

## What is NOT in this pack
- No Java, no models, no skins, no sounds. Only plans, drafts and mock-ups.
- **The `.nbt` pieces are a first plan.** Full blocks and slabs only, nobody has loaded them into a game.
- No final balance. The owner said yes to the numbers as a start, nobody has played them.
- No FTB `.snbt` files. `quests.json` is a draft for our own tower data, not an FTB file.
- No German or other language. English only.

## Where the anime facts come from
Read in full from the **English Fandom wiki** (blackclover.fandom.com): Magic Knights Entrance Exam, Grimoire Acceptance Ceremony, Magic Knights Entrance Arc, Magic Knights, Drouot, Clover Kingdom, Grimoire, Anti-bird. Only the look of: Sekke Bronzazza, Salim Hapshass, Rill Boismortier, Kaiser Granvorka.
Cross-checked with the **Japanese Wikipedia** article on the series (Grimoire Tower master, exam, anti-birds, Salim Hapshass, ranks).
Seen only as a web search summary, so weaker: "commoners are the majority", "Golden Dawn is mostly nobles".
Two Fandom pictures were looked at for the shape of the buildings: "Hage Grimoire Tower" and "Magic Knights entrance exam venue". They are not in this pack.
Tower sizes elsewhere: fan build "Black Clover Grimoire Tower" by BHRyuu (https://www.mc-mod.net/schematics/black-clover-grimoire-tower/), mod Block Clover (https://www.modpackindex.com/mod/55980/block-clover-black-clover), both pages read. Black Clover Republic: search summary only, the CurseForge page refused to load.
**Could not be fetched:** a wiki page "Grimoire Tower" (it does not exist), pages for the four social classes (also no pages). The Japanese Fandom wiki was not needed and not opened.
Anything not from there is marked **invented for the mod**.

## How to redraw or rebuild (all free, all on your computer)
- **Screens:** put `06_UI_MOCKUPS/make_tower_mockups.py` into `tools/ui_newlook/`. It also wants `check_exam_hands.py`, `magic_tabs.json`, a folder `books/` (in this pack), a folder `skins/` (copy the captains from `textures/entity/playermodel/bc_*.png`, without `bc_`) and a folder `build3d/` (the building pictures, from the next line).
- **Buildings:** copy `nbt.py`, `template.py` and `mega_lib.py` from `tools/labyrinth/` next to `blueprints/make_buildings.py`. `stats` prints the sizes, `nbt <folder>` writes the pieces, `draw <client jar> <folder>` draws the pictures (3 to 6 minutes each). It reads the block textures from your own Minecraft 1.21.1 client jar. They are not in this pack.
- **Books:** `blueprints/make_book_pictures.py` draws the mod's real books through `tools/grimoire_preview/preview.py`. That tool is out of date: it does not compile until `GrimoireDesignGenerator`, `FusionDesign` and `MagicType` are added to its file list.
- **Checks:** `data/check_exam_hands.py` (who raises a hand) and `data/check_mystic_weeks.py` (how many weeks a leaf takes).
