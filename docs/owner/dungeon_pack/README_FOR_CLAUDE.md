# README for Claude - Dungeon Rework Pack (complete: parts 1 and 2)

A design pack for rebuilding the mega dungeon of Multiverse of Anime. **Documents, tables, pictures and data only; no mod code was changed.** Every damage, health, EP and drop number is a **proposal** until the owner says yes. Read `CLAUDE.md` (26 rules) before building anything.

## How to use it
1. Read `01_PLAN.md` (the whole idea, two pages).
2. Build in the order of `11_BUILD_ORDER.md`, one slice per release, each with its "old way back" setting.
3. For each slice, read the file it points to. The JSON files are the same data in machine form; the generator keeps the boss and room JSON in step with the Markdown.
4. Edit bosses and rooms in `_tools/bosses_data.py` and `_tools/rooms_data.py`, then run `python -I _tools/gen_pack.py`. It rewrites `04_BOSSES_part2.md`, `bosses.json`, `06_ESCAPE_ROOMS_part2.md` and `escape_rooms.json`, and fails if a boss breaks the rules (fewer than 6 moves, a tell under 8 ticks, a shared move set, no answer to runners or flyers) or if there are fewer than 24 rooms.
5. The floor-plan pictures come from `python -I _tools/draw_plans.py` (needs Pillow).

## Files
| File | What |
|---|---|
| `01_PLAN.md` | The plan in plain words |
| `02_FLOORS_AND_DIFFICULTY.md`, `floors.json` | The curve (never easier, proven by a test), 7 floor bands, guaranteed squads, earned stairs, one road vs two, the EP gate |
| `03_LAYOUT.md`, `plans/*.png` | Walls, corridors and doors; sizes; 12 floor-plan pictures |
| `04_BOSSES_part1.md`, `04_BOSSES_part2.md`, `bosses.json` | 43 boss sheets: 20 floor, 12 mini, 6 hidden, 5 Overstay; then how the other 180 floors follow |
| `05_MONSTERS.md` | Rosters per band, squad templates, elites from floor 1, traps |
| `06_ESCAPE_ROOMS_part1.md`, `06_ESCAPE_ROOMS_part2.md`, `escape_rooms.json` | 24 escape rooms over 19 reward families, plus the shared safety rules |
| `07_HIDDEN_WORLDS.md` | The double-dungeon rooms: rules, finding them, safety, limits |
| `08_REWARDS_AND_RELICS.md`, `relic_changes.json` | What drops where, Djinn, EP, the relic nerf list |
| `09_RULES_AND_SAFETY.md` | No flying (every source found), no teleporting in rooms, the EP gate, lock-in, every "what if a player..." |
| `10_ADMIN_TESTS_ADVANCEMENTS.md` | Admin commands, game rules, tests, advancements |
| `11_BUILD_ORDER.md` | 18 slices, most useful first |
| `refs/README_REFS.md` | Study links (no pictures downloaded) |
| `_tools/` | The generators (pure Python, no dependencies except Pillow for pictures) |

## Facts from the code (the prompt got some wrong)
1. **Threat Match is not built.** Only the balance log is built (7.23.0, local commit `20a3664a1`, not pushed, never compiled). `docs/labyrinth/threat_match.md` does not exist.
2. `dungeon_bosses_audit.md`, `dungeon_bosses_rework.md` and `dungeon_bosses_rework2.md` do not exist on any branch I could see.
3. **The "Djinn core" is the existing Djinn Seal.**
4. **The Juggernaut has VFX and an item already** (`JuggernautBossLayer`, `juggernaut_heart`). Reuse them.
5. **"Blood-Red Commander" (Igris) has no entity left** (`ExistingBosses.java`).
6. **The Decennial roster has six Black Clover devils** on the Abyssal road. They stay (rule 17); no new Black Clover bosses are added.
7. **`FlightGuard` already exists** (Lucifero's arena). Reuse it for the dungeon-wide no-flight rule.
8. **The DanMachi arc already has Asterius, Amphisbaena and Udaeus bosses** (`arc/danmachi`), so they are not new dungeon bosses here. Group 2 may reuse their entities with new move sets.
9. **Fairy Tail in the mod is mostly skills** (`ft_*` spells) plus a few relics (`fairy_glitter_gauntlets`...). There is no "Fairy Tail weapon" item family. The Fairy Tail rooms give Fairy Tail items (cosmetics, Celestial Keys, Requip Ring), which need designing. **Owner to decide** whether Fairy Tail weapons should become a real item family.
10. **Wave 37 has Overlord relics** (Shalltear, Cocytus, Albedo, Ainz). They fit as those bosses' drops; check what each one is first.

## Open questions for the owner (with my advice)
| # | Question | My advice |
|---|---|---|
| 1 | Admins in creative may fly? | Yes, creative and spectator only |
| 2 | One dungeon or two roads? | Two roads, more different (Holy = heroes, Abyssal = monsters) |
| 3 | Mastered teleport skills work in escape rooms? | Yes, but leaving forfeits the reward; never in hidden worlds |
| 4 | Puzzle doors 25/25/50? | Keep, with no skip gate before a boss floor and at most 1 per 10 floors |
| 5 | Djinn core = Djinn Seal? | Yes (checked) |
| 6 | 50,000 EP to enter? | Only from floor 11; grandfather players already deeper; build it last |
| 7 | Household vessel: new item or a Legend vessel relic? | A Legend vessel relic |
| 8 | Summoner may "raise" Igris for a day? | Ask the Summoner lane |
| 9 | Overstay timer 15 min (down to 10 deep)? | Yes; tune with the balance log |
| 10 | Remove the EP lift from all relics? | Yes, behind `relicRebalance2` |
| 11 | Change the Djinn Maso +25 % EP? | No (rule 17); owner's call |
| 12 | Fairy Tail weapons as a real item family? | Yes, a small set of 6 (Erza's swords, Gray's Ice-Make Excalibur...), made in Blockbench |
| 13 | Hidden worlds share the pocket tombs' cap? | No: a separate cap of 4 (8 busy cells at most) |

## Could not open or confirm
- The exact Double Dungeon commandments (sources disagree; the Japanese search found nothing). The Statue's rules are my own.
- A canon Magi "Djinn trial" procedure. The Djinn rooms are my design.
- Most wiki pages were linked, not opened (searches gave excerpts only). Every boss sheet marks its links as "not opened". Check them before drawing.
- Canon details used from memory (marked as memory, to check): Illfang drawing a hidden curved blade in his last phase; Laxus's Fairy Law; Lucy's Urano Metria; Zeref's Ankhseram curse; Ainz's spell names.
- The real list of Fairy Tail items, hero weapons and sin weapons (part 2 found the packages but did not read every registry).
- No study pictures were downloaded (that needs a yes per file); `refs/` has links only.
- Nothing here was run in a game.

## Cost of the whole pack
About 12 web searches, about 25 repo reads, two small Python generators. No helper agents, no paid tools.
