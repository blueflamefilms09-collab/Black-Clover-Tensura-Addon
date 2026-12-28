# The three roads to a grimoire (7.25.0)

Speak to the Tower Wizard (the summons and the EP gate are the same as before) and three books float in front of you.

| Road | You decide | The tower rolls | Leaves |
|---|---|---|---|
| **The Full Trial** | the wizard's questions, as before | what the answers leave open | by your answers |
| **The Chosen Path** | your magic | class, kingdom, blood, leaves | 78 in 100 three, 22 in 100 four |
| **Fate** | nothing | everything, magic too | the same |

- **Class odds** of the two short roads: Royalty 5, Noble 20, Commoner 45, Peasant 30 in 100. Kingdoms are even, bloods are even (a devil's blood becomes human). Never five leaves.
- **Heart Kingdom:** it has no four-leaf cover, so the other three kingdoms carry its share. The 22 in 100 is true over all grimoires.
- **Which magics are offered:** the same ones the questions can give (server setting for all magics, soul type, rebirth rites). A restricted magic (Anti-Magic, Kotodama, Curse, the Demon magics) is never offered, and the server refuses it.
- **The Second Book rite** (rebirth) uses the same screen; there only the magic counts: cover, kingdom, blood and class stay what they are.
- **Bookmarks:** `data/anime_multiverse/tower/magic_tabs.json` (a datapack can replace it, `/reload` applies it). A magic the file does not name goes by its soul. A bad file writes one line in the log.

## Fate's gift

| In 100 | Gift |
|---|---|
| 70 | +10 % mastery for 1 hour of play |
| 25 | +25 % mastery for 3 hours of play, and the next closed page of the new grimoire opens |
| 5 | +5 % EP for good, once per player (after that these 5 count as the middle gift) |

The hours count only while you are online. A stronger gift that still runs is not replaced by a weaker one. The bonuses are added to the social class (`social_class.md`), not multiplied, and reach the same places.

## Settings and admin

- **Server settings** (`anime_multiverse/multiverse-server.toml`, section `tower`): `choice.enabled` (true; false = the wizard only asks his questions, exactly as before) and `fate.gift` (true; false = no gift, and gifts already given rest while it is off).
- **Which roads are offered (7.57.0):** `choice.full`, `choice.chosen`, `choice.fate` (all true), one, two or three in any mix. In the game: `/multiverse wizard roads` (shows), `roads full|chosen|fate on|off`, `roads only <road>`, `roads all`. The server refuses a shut road; one always stays open; with only the Full Trial open the wizard starts his questions at once.
- `/multiverse wizard choice <player>`: shows the open roads, no summons, no EP needed.
- `/multiverse wizard choice <player> full` or `fate`, `/multiverse wizard choice <player> chosen <magic> [3|4]`: walks that road at once.
- `/multiverse wizard fate <player>`: what the player has; `small`, `medium`, `big` give that gift, `clear` forgets all of them.
- A player who has a grimoire is refused: `/multiverse ceremony reset <player>` first.
- **Quest events:** `tower.choice` (full, chosen, fate) and `tower.fate` (small, medium, big). `wizard.questionnaire` still fires on every road, so no quest gets stuck.

## The screen

`client/wizard/TowerPage` is the page (layout, keys, clicks), `TowerChoiceScreen` puts it on the screen, scaled to the window: it looks the same at every GUI Scale. Keys: arrows, Enter, Esc, Tab for the next bookmark, letters to search, mouse wheel to scroll. Its one sheet is `textures/gui/tower/choice.png`, painted by `tools/gui/gen_tower_choice.py` out of the mod's own parchment. Pictures without the game: `tools/gui/preview_tower_choice.py`.

## Cost, worst case

- **Server:** nothing per tick. Opening builds one list of about 100 magics and one packet of about 2 KB; the answer is one small packet. An answer without an open choice is dropped after one map lookup. No new entities (the flying book is the one from before).
- **Client:** only the player with the screen open. Under 3,000 quads a frame (`TowerPageTest` holds it), 1,430 of them are the 13 real grimoires. The page is laid out once per change, not per frame.
- **Tests:** `TowerChoiceRulesTest`, `TowerPageTest`, self-test `tower.choice`.
