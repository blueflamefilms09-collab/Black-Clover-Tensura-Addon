# 10 Advancements

Tab: the mod's Black Clover part (`start/` and `arcs/`). No new tab. The quotes are **written for the mod** in the voice of the person, not copied from the anime.

| Id | After | Title | Text (quote, then what to do) | Event | Frame | XP |
|---|---|---|---|---|---|---|
| `start/tower_letter` | `root` | A Letter with a Clover Seal | "It found you. They always do." - the Tower Keeper. Reach the soul the tower listens for. | `tower.letter` | task | 5 |
| `start/tower_found` | `start/tower_letter` | Wipe Your Boots | "The door is never locked. We tried once." - the Tower Keeper. Find the Wizard Tower. | `tower.found` | goal | 15 |
| `start/mystic_met` | `start/tower_found` | Nine Roads, One Room | "You took the one with mud on it. Good." - the Mystic. Finish your first small task. | `tower.task1` | task | 15 |
| `start/tower_choice` | `start/mystic_met` | It Has Found You | "The shelf answers. It always answers somebody." - the Tower Wizard. Let a grimoire find you. | `tower.choice` | goal | 20 |
| `start/path_chosen` | `start/tower_choice` | I Know What I Want | "Then say its name out loud." - the Tower Wizard. Take the chosen path. | `tower.choice` = chosen | task | 5 |
| `start/path_fate` | `start/tower_choice` | Close Your Eyes | "Brave. Or lazy. Both have worked." - the Mystic. Leave it to Fate. | `tower.choice` = fate | task | 5 |
| `start/fate_big` | `start/path_fate` | Luck Has a Favourite | "Do not look so surprised. Well. Look a little surprised." - the Mystic. Get Fate's big gift. | `tower.fate` = big | challenge, hidden | 50 |
| `start/thief_beaten` | `start/tower_choice` | It Has an Owner | "Every year. Different thief, same coat." - the Tower Keeper. Show the thief your first spells. | `tower.first_spell` | task | 10 |
| `start/week_done` | `start/mystic_met` | Three for Three | "I ask for three things. Most people bring me two and a story." - the Mystic. Finish all three tasks of one week. | `tower.week` | goal | 25 |
| `start/fourth_leaf` | `start/week_done` | The Fourth Leaf | "They call it luck. I call it staying at the table." - the Mystic. Bring Luck to 50. | `tower.fourth_leaf` | challenge | 100 |
| `start/pell_walk` | `start/week_done` | Empty Hands | "I can wait. I am good at waiting. But today was better." - Pell. Finish Pell's side quest. | `tower.side.love` | task | 25 |
| `start/moss_coin` | `start/week_done` | Two Heads | "It is a perfectly normal coin. Do not look at it." - Moss. Win five rounds of the cups. | `tower.side.luck` | task | 25 |
| `start/devil_bond` | `start/week_done` | It Asked Nicely | "I did not ask nicely. I asked." - your devil. Bring the fifth leaf to 50. | `tower.devil_bond` = 50 | challenge, hidden | 75 |
| `arcs/exam_entered` | `arcs/entrance_exam` | The Birds Do Not Like Me | "If they peck you, just get louder!" - Asta. Enter the exam ground. | `exam.started` | task | 10 |
| `arcs/exam_passed` | `arcs/exam_entered` | A Hand Goes Up | "One hand is enough. I had one." - Asta. Pass the exam. | `exam.passed` | goal | 75 |
| `arcs/exam_nine` | `arcs/exam_passed` | Nine Hands | "I will choose the road that leads to the top." - Yuno. Make all nine captains raise a hand. | `exam.hands` = 9 | challenge | 150 |
| `arcs/exam_last` | `arcs/exam_passed` | Still Standing | "Good. Now surpass that." - Yami. Pass by the last question. | `exam.last` | challenge | 100 |
| `arcs/squad_gift` | `arcs/exam_passed` | The Robe Fits | "Wear it out. That is what it is for." - Yami. Use the gift of your squad for the first time. | `exam.gift` | task | 15 |
| `arcs/exam_empty_road` | `arcs/exam_entered` | Not Even a Sprout | "No mana? Great! Then nobody sees you coming!" - Asta. Take the empty road. | `exam.empty_road` | challenge, hidden | 50 |

## Rules
- `start/devil_bond` is hidden, so nobody without a contract learns about the fifth leaf from the list.
- Fire with `NusmpEvents.fire` / `fireOnce`. New event keys go into `tools/quests/ftbq_keys.json` if the checker wants them there.
- `wizard.questionnaire` is **still fired on every path**. So `start/questionnaire` and `arcs/entrance_exam` keep working for old quests.
- `start/tower_choice` is also given at the end of the old library way (03 says why).
- Add the rows to `tools/quests/spec_adv.py`, but **never run the full generator**. Write only the 19 new files and their language lines, then look at the diff: no other advancement may change.
- Icons: grimoire, Summons, clover, robe. All exist.
