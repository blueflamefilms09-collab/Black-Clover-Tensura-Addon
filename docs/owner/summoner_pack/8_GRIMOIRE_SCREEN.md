# The Summoner's own screen: an open grimoire

The owner's wish: this skill gets a screen that belongs only to it, like the Shinso skill has its System and the Unlimited Gacha skill has its cards.

Pictures: `images/grimoire_pages.png` (all pages), `images/grimoire_opening.png` (the book opens, a page turns), `images/grimoire_unique.png` (how it looks before the Ultimate). They are drawn by the real screen code with Minecraft's own letters, but **not inside the game**.

## What it is

A real book instead of a glass window. Cards lie on the left page, the chosen follower is on the right page, coloured bookmarks on top change the page.

- **Summoner:** brown leather, silver corners, blue gem. The bookmark *God Arts* is grey and sealed.
- **Summoner of Beginnings:** dark blue leather, gold corners, red gem, a sun on the cover. All bookmarks are open.

| Bookmark | Left page | Right page |
|---|---|---|
| **Cards** | all your cards, 10 type filters, rank colours, how many, green dot = in the field | picture, health, hit, stars, special, awakened, blessing. Buttons: Summon, All, Recall, Awaken, Strengthen |
| **Create** | ranks H to S, all cards that can be made. Not found yet = only a dark shape | price, magicules, magic stones, Make 1, 5 or 10 |
| **Fuse** | all free cards; the line at the bottom says what two cards make, secrets stay hidden (file 9) | both cards, what comes out, Fuse |
| **Army** | everyone in the field with health and command | orders (Follow, Attack, Guard, Scout), promote to General or King, recall |
| **Power** | 6 blessings, Hell Mode level, mastery | the 14 passives with switches |
| **God Arts** | Spirit Power bar, 5 arts with price and waiting time | the 5 steps to God |

Moving things: the cover swings open (0.7 s), pages turn when you change them, a light runs over Rank A and S cards. With the "no motion" setting everything stands still.

Everything also works without a mouse: Tab and left/right change the page, up/down walk over the buttons, Enter presses, Esc closes. The line at the bottom explains whatever is under the mouse, also **why** a button is grey.

## Files (`grimoire_ui/`)

| File | What it does |
|---|---|
| `src/main/java/.../skill/summon/grimoire/GrimoireView.java` | All data the screen shows, the list of clicks, the fusion table |
| `.../skill/summon/grimoire/GrimoireNet.java` | The two packets: `View` to the player, `Req` to the server |
| `.../client/summon/grimoire/GrimoireBook.java` | The whole screen. No Minecraft classes |
| `.../client/summon/grimoire/GrimoireScreen.java` | Puts the book into the game: mouse, keys, sounds, size |
| `src/main/resources/.../textures/gui/summoner/` | Book, 10 type signs, 56 follower pictures |
| `lang_en_us_add.json` | 595 texts. Merge into `en_us.json` |
| `src/test/java/.../GrimoirePreview.java` | Draws all pages without Minecraft. Stops if a text is missing, leaves the page, or a button does not answer |
| `tools/make_art.py`, `tools/make_lang.py` | Make the pictures and texts again |

**A new follower** needs no screen work: add it to `data/summons.json`, run `make_lang.py`, build its model with the creature designer, run `make_art.py`. Without a picture the sign of its type is shown.

## What the server has to do (this part is not written)

I do not have your newest source, so the server side must be connected there.

1. **First look at the card menu that came with 6.71.** Use its data, its key and its command (`/multiverse summoner menu`). The grimoire replaces how it **looks**. Keep the old one behind the setting `summoner.screen = grimoire | old`. Do not run two systems side by side.
2. Fill a `GrimoireView` from the saved cards and from `Summons.owned(player)`. Send it when the book opens, after every click, and once a second while it is open.
3. The first view calls `GrimoireScreen.show(...)`. Every later one calls `GrimoireScreen.refresh(...)`, which never opens a book the player has closed.
4. Register both packets next to the gacha packets.
5. Check **every** click again on the server. At most one every 5 ticks.

| Click | a, b, n | The server checks | What already exists (6.68) |
|---|---|---|---|
| `SUMMON` | follower, -, how many | owned, not all out, room in the field, price, waiting time | `Summons.spawn`, `SummonerSkill.castCard` |
| `RECALL` | follower / `*` / empty, n = entity | the entity belongs to this player | `Summons.recall` (all) |
| `AWAKEN` | follower | in the field, waiting time is over, price | `SummonerSkill.awaken` |
| `STRENGTHEN` | follower | below +6, price | `Summons.strengthenCanon` (everyone in the field; per card is new) |
| `COMMAND` | n = entity | own follower, 3 Generals and 1 King for each kind, King only with the Ultimate | `Summons.deputize` |
| `CREATE` | follower, n = 1, 5, 10 | type and rank open, magicules, stones, free slots. Make as many as possible, never more than 10 | new |
| `FUSE` | two followers | both free, same rank and `GrimoireView.fuse` is not -1, **or** `GrimoireView.named` gives a fusion. Remove both and add one **in the same step**, so nothing can be doubled | `Summons.merge` (for followers in the field) |
| `RENAME` | follower, new name | own card, `GrimoireView.cleanName` | new (file 9) |
| `SPLIT` | named fusion | owned, not in the field, 2 free slots. One step | new (file 9) |
| `ORDER` | n = 0 to 3 | - | new; today `Summons.steer` decides alone |
| `PASSIVE` | passive, n = 0 or 1 | open, belongs to the list | new |
| `ART` | art | God step, Spirit Power, waiting time | new (file 3) |

Never use n or a name from a packet as an index without checking it. An unknown name is ignored.

Until a function exists, send the button as not possible (`ok = false`, state 0). No button may do nothing without a reason.

## Opening it

- The key that opens the card menu today. Pass its key code, so the same key closes the book.
- Also: use the mode *Storage* of the skill while sneaking.
- Do not add the screen to `GuiScaleRegistry`. It already fits itself to the window; a second scale would move the clicks.

## Check in the game

GUI size 1 to 4, a small window, 90 cards, no cards, a fight while the book is open, two players at once, closing while a view is on its way, switching from Unique to Ultimate, and one language other than English (missing texts must fall back to English).

## Prompt to copy

```
Read 8_GRIMOIRE_SCREEN.md and look at images/grimoire_pages.png, grimoire_opening.png and grimoire_unique.png.
My Summoner skill gets its own screen, like my Shinso System and my gacha screen have theirs.

1. Look at the card menu from 6.71 first and tell me in a few lines what it can do already.
2. Add grimoire_ui/ to the mod: code, pictures, texts. Run GrimoirePreview.
3. Connect the server side with the table in the guide. Use what exists, do not build a second card system.
4. The old menu stays behind the setting summoner.screen.
5. Show me pictures from the real game and wait for my yes.
No new dependencies. No Forge GUI and no paid picture tools. Tell me what you could not test.
```
