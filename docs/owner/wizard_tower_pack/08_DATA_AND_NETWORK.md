# 08 Data, rules, packets, settings, cost

## Files that ship (data pack, server reads them)
`data/anime_multiverse/tower/quests.json`, `tower/exam_rules.json`, `tower/class_rules.json`, `tower/magic_tabs.json`, `tower/squad_gifts.json`, `arc/dialogue/<id>.json`, `worldgen/structure(_set)/wizard_tower.json` and `exam_coliseum.json`. Bad file: log one line, use the built-in values. Never crash.

## What is saved
**Per player**, in `MultiverseProfile.section(p, "tower")` (survives death, keyed by the player):
`step`, `faith`, `hope`, `love`, `luck`, `devil_bond` (per devil, at most 4), `coin_week`, `swap_week`, `week`, three `tasks` and one devil task (id, count, way), `opened` (list, at most 16 ids), `class_redraw_used`, `fate_big`, `boost_until`, `exam` (passed, reason, squad, best score, next try, last rival), `empty_road` (not rolled, no, offered, taken). About 400 to 800 bytes. Old weeks are overwritten.
**Per server:** nothing new, except four arena place names in `ArcArenaSave`. The exam itself lives in memory. A restart ends it without a penalty.

## The server decides
| Question | The server checks |
|---|---|
| Is the player in the tower? | position inside the structure box, not what the client says |
| May they choose? | accepted = no, no grimoire, within 8 blocks of the wizard, task done, no open sheet |
| Is this magic allowed? | the id is in the list the server itself built for this player |
| Is there a fifth leaf? | `DevilContract.hasContract()`. No contract: nothing about it is sent |
| Heads or tails? | the server rolls, once a week, only on a task that is done |
| Is the player strong enough for the exam? | EP against `exam.minEp`, casts counted by the server |
| Did they do the task? | server events only (kill, hand-in, cast) |
| Exam points | counted on the server: ring by position on two ticks, no teleport; mark by server ray against the server's curve; wall by server damage; seed steps by the server's clock and the magicules really paid; duel by server health |
| Own flight or broom | the server looks if the player can fly |
| Take the empty road? | it was offered to this player in this exam, one answer |
| Which squad? | the squad raised a hand in this very exam |

## Packets
All `registrar("1").optional()`, like `WizardNet`. Every client packet: sender must be alive, in reach, at most 5 per second, else dropped without an answer.

| Id | Way | Holds | Limits |
|---|---|---|---|
| `tower_choice_open` | to player | list of magics, texts | max 128 ids, under 8 KB, once per open |
| `tower_choice` | to server | mode 0, 1, 2; magic id | mode in range, id at most 64 letters and in the list |
| `mystic_open` | to player | 4 leaves (5 with a contract), 3 tasks (4 with a contract), opened list | under 2 KB |
| `mystic_action` | to server | action 0 to 5 (take, hand in, choose affinity, side quest, coin, swap), task index 0 to 3, way 0 to 2, affinity 0 to 7 | all ranges checked |
| `exam_state` | to players in this exam | test, time, points, place in line | at most 2 per second, under 100 bytes |
| `exam_action` | to server | join, leave, ready, own flight or broom, seed key down or up, empty road yes or no | only in the right test |
| `exam_result` | to player | 5 scores, 9 hands (bits), stars | once |
| `exam_squad` | to server | squad 0 to 8 | must have a raised hand, once |

The seed test: the client sends key down and key up. The server moves the needle itself.

## Settings (server)
| Setting | Default | What it does |
|---|---|---|
| `tower.mode` | TOWER | TOWER, LIBRARY (today), BOTH |
| `tower.firstTask` | true | false = go straight to the choice |
| `tower.weekHours` | 168 | length of a week |
| `tower.tasksPerWeek` | 3 | 1 to 5 |
| `tower.choice.enabled` | true | false = only the 30 questions, as today |
| `tower.fate.gift` | true | the 70 / 25 / 5 gift |
| `class.rework` | true | false = today's class numbers |
| `class.strengthPercent` | 100 | 0 to 200 |
| `tower.coin` | true | the Mystic's coin |
| `tower.devilLeaf` | true | false = no fifth leaf for anybody |
| `tower.devilGiftPercent` | 100 | strength of the three devil gifts, 0 to 200 |
| `exam.enabled` | true | false = no exam, no "Applicant" label |
| `exam.minEp` | 25000 | 0 = no EP rule |
| `exam.squadGifts` | true | the nine gifts |
| `exam.squadGiftPercent` | 100 | 0 to 200 |
| `exam.buildBlocksPerTick` | 2000 | how fast a copy of the coliseum is built, 200 to 8000 |
| `exam.maxAtOnce` | 4 | 1 to 4 |
| `exam.retryMinutes` | 20 | wait after a failed exam |
| `exam.rivalPower` | 1.0 | EP of the rival against yours, 0.3 to 2 |
| `exam.emptyRoadPercent` | 3 | chance, 0 = off |
| `tower.unbreakable` | true | like `gatewayUnbreakable` |

Client: `tower.lightBeam` (true), `tower.arrivalScene` (true), `exam.crowd` (true). File names go through `ConfigFileNamesTest`. The plan's setting `wizard.choiceScreen` is the same thing as `tower.choice.enabled`: make only one of them.

## Worst-case cost (counted on paper, not measured)
| Part | Worst case |
|---|---|
| Tower people | 5 with no AI + 1 thief per player on that task, at most 8 thieves near the tower |
| Flying books, lamps | client only, 60 books, under 1,500 quads, off beyond 64 blocks |
| Book icons in the screens | each drawn once into a small picture, 32 kept. 1 to 3 live books, about 300 quads |
| Crowd in the coliseum | client only, 200 flat figures, 400 quads, off beyond 64 blocks |
| Making the tower, once | 281,230 blocks in 58 chunks, each chunk builds its own slice, about 4,850 blocks |
| Making the coliseum, once | 328,274 blocks in 88 chunks. A copy for the exam: 2,000 blocks per tick for 164 ticks |
| Looking at them | big plain walls, no block entities. **Not measured. Measure frames in a test world before slice 3 is done** |
| Finding the tower | 1 search per second for the whole server, 60 s per player |
| Task progress | only on events. Night watch and beast watch: one check per second per player who has that task |
| Class effects | same as today, one check per 40 ticks, rewritten only on change |
| Exams | 4 x 33 = 132 entities, 4 directors, one step every 2 ticks. At most 32 rivals think, each casts at most one page a second |
| Network | exam: 32 players x 2 packets x 100 bytes = under 7 KB per second for the whole server |
| Squad gifts, devil gifts | only on events (kill, mission done, awakening ends). Nothing per tick |
| Disk | tower 58 chunks, coliseum 88 chunks, once. Exam: 4 copies, 352 chunks, built once. I guess 5 to 10 MB together. It does not grow |

Clean up on logout, death, dimension change: thief, broom, rival, seed pot, mana seed in the bag, open sheet, place in line. Add the new tick places to `PerfProbe` and check `PerfSourceScanTest`.
