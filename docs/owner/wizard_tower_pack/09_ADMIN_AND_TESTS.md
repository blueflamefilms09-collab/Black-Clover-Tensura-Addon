# 09 Admin commands and tests

All commands need permission 2, except the four player ones at the end.

| Command | What it does |
|---|---|
| `/multiverse tower where` | exact place of the great tower |
| `/multiverse tower place` | builds the tower here. Asks for a second "yes" within 30 s. Shows the box first |
| `/multiverse tower step <player> <find,task,choice,done>` | jumps to a step, no EP, no walk |
| `/multiverse tower leaf <player> <faith,hope,love,luck,devil> <0-100>` | sets a leaf, opens what it opens. `devil` only with a contract |
| `/multiverse tower coin <player> <heads,tails,reset>` | forces the coin, or gives it back |
| `/multiverse tower jump <hall,gallery,stars>` | tries the jump stones |
| `/multiverse exam coliseum <where,place,rebuild 1-4>` | place of the building, build it here (asks twice), build a copy again |
| `/multiverse exam squad <player> <squad,none>` | sets the squad and its gift |
| `/multiverse tower week <player> next` | new tasks now |
| `/multiverse tower task <player> <id> done <way>` | finishes a task in one way |
| `/multiverse tower open <player> <milestone id>` | gives one milestone (beast, Djinn whisper, fourth leaf, devil gifts) |
| `/multiverse tower reset <player>` | clears the tower record. Keeps the grimoire |
| `/multiverse wizard choice <player> <full,chosen,fate> [magic] [leaves]` | forces a path. From the old plan |
| `/multiverse wizard fate <player> <small,medium,big>` | forces a Fate gift |
| `/multiverse exam start <player> [test]` | starts at any test, no line |
| `/multiverse exam score <player> <flight> <power> <aim> <seed> <duel>` | percent values, shows which hands go up |
| `/multiverse exam pass <player> <squad>` | passed |
| `/multiverse exam reset <player>` | takes the exam mark away |
| `/multiverse exam rival <player> <rival>` | the next duel is against this one |
| `/multiverse exam emptyroad <player> give / offer / clear` | sets or clears the empty road |
| `/multiverse exam par` | logs your hits, for the wall test |
| `/multiverse exam stopall` | ends all exams, sends everybody back |

`/multiverse profile class <player> <class>` exists. Use it to test classes.
**Players:** `/multiverse path tower`, `/multiverse path coliseum`, `/multiverse exam`, `/multiverse exam leave`, `/multiverse path`.

**Game rules** (in `NUGameRules`, prefix `nusmp`): `nusmpTowerSkipWaits` (no waits for week and exam), `nusmpTowerFreeEntry` (no EP rule for tower and exam). Both false.

## Pure tests (no Minecraft)
- `TowerQuestRulesTest`: the draw is the same for the same player and week; three different tasks; at least two leaves; no more than 12 marks; leaves stop at 100 and never fall; each milestone once.
- `MysticLuckTest`: the coin always gives 5, tails keep half rounded up, once a week, never touches devil marks.
- `DevilLeafTest`: no contract = the packet holds no word about a devil; each finished task calls `Mastery.used` once and never passes the daily cap; two devils keep two numbers; gifts stop when the contract ends; 25 % + 10 % = 35 %.
- `SquadGiftsTest`: nine squads, nine gifts, each id exists in `SquadStyle`; 0 % = nothing; the need of a mission is never passed twice by one kill.
- `MagicTabsTest`: every magic of `MagicFlavors.pool()` is in exactly one tab.
- `TowerPlacementTest`: 1,000 seeds, the boxes of Gateway, tower and coliseum never touch; no piece is longer than 48; nothing is more than 120 blocks from the middle.
- `UiFitTest`: see 06.
- `TowerChoiceRulesTest`: 60,000 rolls give class 45 / 30 / 20 / 5 and leaves 78 / 22 / 0 within 1 %; a magic outside the list is refused; no five leaves; big Fate gift once.
- `ExamRulesTest`: tastes sum to 100; the seven rows of the table in 04 come out the same; rival chances sum to 100 and never the same twice; seed steps go 0 to 5 and never below 0; win = 40, loss at most 28; empty road is rolled once; no hands leads to the last question; stars by hands.
- `ClassRulesTest`: not accepted = no effect; strength 0 = no effect; `class.rework=false` = today's numbers; gains add up, they do not multiply.
- `PathGuideTest`: extend it for the new lines and the tower hint.
- `TowerDataTest`: every id in the JSON files exists (squads, affinities, NPCs, dialogue).

## Self-tests in the server smoke test
Prefixes: `tower.find`, `tower.guard`, `tower.devil`, `exam.gifts`, `exam.build`, `tower.choice`, `tower.quests`, `class.rules`, `exam.rules`, `exam.session`. Put them into `SMOKE_EXPECT` in `.github/workflows/smoke.yml` **before `tier`. `tier` stays last.**
`exam.session` starts two exams with fake players, ends one by logout and looks: no entity left, place free again. It also starts a duel with each of the seven rivals and looks: the rival casts at least one page of its own book, a blow of 1,000,000 leaves both sides at 1 health, a third player in the arena takes no damage.

`exam.build` builds one copy and looks: never more than the set number of blocks in one tick.

Then the usual sweep of rule 12: all tests that read files, `ServerSafetyTest`, `ConfigFileNamesTest`, language, textures.

## What only a person can test
Time from letter to grimoire (stop watch). Is the walk nice or boring? Do healers pass? Does a normal player win about half of the duels? Is the broom easy to steer? Does a flying race have it easier than the broom? Is the walk to the coliseum too far? Frames per second at the tower with 10 players and on a weak computer. Two players in the tower at once. Old world with no tower.
