# 11 Build order

Eight slices. Each one can be released alone, sits behind its setting, and leaves the old way working. **Slice 1 and 2 are the smallest useful ones and need no tower.** Before each: tell the owner in plain words what comes (rule 12), check new or replacement (rule 5). Suggested builder: Sonnet, medium (rule 22).

The plan is decided (12). **The owner has not said "build it" yet: ask before you start.**

| # | Slice | Still needs from the owner |
|---|---|---|
| 1 | Social class effects | only the go to build |
| 2 | Choice screen with the wizard who is there today | yes to pictures 01, 02 and 08 |
| 3 | The tower and the hint | yes to pictures 05 and 10 to 13 |
| 4 | The Mystic, the first task, weekly tasks, Luck and the coin | yes to picture 03 and the Mystic's look (preview) |
| 5 | The coliseum and the exam, with squad gifts | yes to pictures 04, 06, 07, 14, 15, previews of Sekke and Salim |
| 6 | Leaves open Beast Wills and Djinn | only the go to build |
| 7 | The devil's leaf | yes to picture 09 |
| 8 | Extras: kingdom perks, anti-birds, comforts for stars, Ceremony Day | only the go to build. First one: show the kingdom perks |

## 1. Social class effects (REPLACES the numbers in Heritage, setting `class.rework`)
- **Server:** new pure `multiverse/ClassRules`; `mana/Heritage` asks it (`socialMods`, `socialCost`, `socialPower`, `starMult`); the class setting goes into the signature string, so a change is applied; check `accepted`; `TensuraBridge.addBaseEp` for players; Hub price in `ShopService`.
- **Client:** the trait text in the status screen; the shop shows the server's price.
- **Data:** `tower/class_rules.json`.
- **Done when:** `ClassRulesTest` and self-test `class.rules` are green, `class.rework=false` gives today's numbers.

## 2. Choice screen (NEW, setting `tower.choice.enabled`)
- **Server:** `Questionnaire.resultFromChoice(...)` builds the same `Result`; `WizardSystem.talk` opens the choice; packets `tower_choice_open`, `tower_choice`; Fate gift in the player's record; the same end as today (`arrive`, `Heritage`, `RebirthWizardHooks`).
- **Client:** `GrimoireChoiceScreen`, `MagicPickScreen` with real books and seven tabs (06). The old question screen stays.
- **Data:** `tower/magic_tabs.json`.
- **Done when:** all three paths end with a grimoire, also after the Sigil of Rebirth and with the Second Book.
- After slice 2 the "too long" complaint is already answered. **Release it and ask the players before you go on.**

## 3. The tower (NEW, setting `tower.mode`)
- **First of all, half a day of looking:** load the 21 pieces of `blueprints/nbt/` in a test world, walk through, measure frames, show the owner. Only then go on. Then a builder adds the small things by hand (list in 02).
- **Server:** own `Structure` with 21 pieces at fixed offsets (no jigsaw, 02 says why), jump stones, structure files and tag, guard after `GatewayGuard`, `PathCommand.tower`, `PathGuide` lines, `/multiverse tower ...`, the tower puts its people back, fallback to small towers.
- **Client:** flying books, light beam.
- **Data:** `.nbt` pieces, structure set, biome tag, FTB page `arc02_exam` (one task changed).
- **Done when:** new world, old world and `LIBRARY` mode all reach the choice. `TowerPlacementTest` is green. The owner has walked through it.

## 4. The Mystic (NEW)
- **Server:** `tower/TowerQuests` (events in, marks out), pure `TowerQuestRules`, record in `MultiverseProfile`, thief entity, lost page item.
- **Client:** `MysticScreen`, NPC skins and armour.
- **Luck:** three tasks, the coin, the side quest with Moss.
- **Data:** `tower/quests.json`, dialogue.

## 5. The exam (NEW, setting `exam.enabled`)
- **Server:** `exam/ExamSession`, `ExamDirector`, pure `ExamRules`, four coliseum copies built with a budget, `exam.minEp`, `SquadGifts`, line, `ExamRivalEntity` (on top of the Avatar caster), broom, seed, empty road.
- **Client:** test card, small test display, `ExamResultScreen`, rings, marks and wall.
- **Data:** 21 coliseum pieces, `tower/exam_rules.json`, `tower/squad_gifts.json`, advancements.
- The biggest slice. Split it: **5a** one rival that casts real pages in a ring and stops at 1 health (this is the risky part, show it to the owner first), **5b** the other rivals, hands and result, **5c** the four small tests, **5d** the empty road, **5e** the coliseum in the Overworld and the squad gifts. Until 5e the exam can run in the copy alone. Release the exam only when all five tests are in. The owner wants every test played.

## 6. What the leaves open (changes in Beast Will and Djinn code, small)
- One multiplier in `BeastWillDrops`, one filter before `HouseholdRules.pickSleeping`, one `BeastWillApi.offer`, class redraw, three side quests.
- **No current way is removed.** The old tests of both systems must stay green without a change.

## 7. The devil's leaf (NEW, setting `tower.devilLeaf`)
- **Server:** `devil_bond` per devil, one task a week, `Mastery.used` with 600 seconds, three small gifts (`CorruptionRules.step`, `Mastery.ended`, `durationSeconds`).
- **Client:** fifth leaf and the violet task. Nothing without a contract.
- **Done when:** `DevilLeafTest` is green and all old devil tests too, without a change.

## 8. Extras
One by one. **First: show the kingdom perks** (decided). They work already and nobody sees them.

## Files other sessions touch
Party skills, Mode Ladder and the Fran race also change `Heritage`-like gain numbers, `PathGuide` and `smoke.yml`. Pull first, only append, and look at the diff.
