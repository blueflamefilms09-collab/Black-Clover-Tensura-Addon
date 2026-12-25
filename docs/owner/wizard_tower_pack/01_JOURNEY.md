# 01 The journey

**How long it takes:** the road to a grimoire has 3 steps. My guess is **7 to 22 minutes**, most of it depends on the walk and on the path you pick. The exam is separate, about **10 to 20 minutes**. These are guesses. Nobody has played it.

**The risk:** players already said the grimoire takes too long. Today's way is a teleport plus 30 questions. The new road adds a walk and one task. So: only 3 steps, never a fourth. The two fast paths save the 30 questions. If testers need more than 20 minutes, cut the task first (setting `tower.firstTask=false`).

## The road

| # | Step | Where | Who | You need | You get | How it can fail | Soft hint |
|---|---|---|---|---|---|---|---|
| 0 | **The Letter** arrives | anywhere | nobody | 20,000 EP (`multiverse.minEp`), no grimoire | the Grimoire Summons item, as today | it cannot | chat line and `/multiverse path`: "Next step: find the Wizard Tower" |
| 1 | **Find the tower** | Overworld, 139 blocks high | Tower Keeper at the door | the letter | the tower door talk, 15 XP | you walk the wrong way. Ask again after 60 s | `/multiverse path tower` or right-click the letter: "about 700 blocks to the north-east" |
| 2 | **One small task** | star room (jump stone goes up) | the Mystic | step 1 | 10 marks in one leaf, 30 XP | you die or lose the pages: just go on, no timer | the Mystic's screen shows the count |
| 3 | **The choice** | great hall | Tower Wizard | step 2 | your grimoire, class, kingdom, blood, leaves | closing the screen is fine, nothing is lost | the wizard waves when you are ready |
| 3b | **The thief wants it** (optional) | outside | Grimoire Thief | a new grimoire | 20 XP, you learn to cast | you may ignore it | one chat line |
| 4 | **Three weekly tasks** (optional) | star room | the Mystic | a grimoire | leaf marks, see 03 | a week ends, new tasks come, nothing is lost | Mystic's screen |
| 5 | **The entrance exam** | the coliseum | nine captains | a grimoire, **25,000 EP** and 25 spell casts | a squad **with its gift**, 1 to 5 stars, a robe | no captain raises a hand: last question, then try again after 20 min | `/multiverse path`: "Next step: the entrance exam. Ask the Tower Keeper" |

Canon behind it (English Fandom): the ceremony happens in a Grimoire Tower, books fly from the shelves to their owners, a thief (Revchi Salik) waits for the new book outside, and the exam comes six months later. The Mystic, the letter and the small task are **invented for the mod**.

## Who does what for a new player
`PathGuide.steps(...)` gets two new lines in place of the one line "Get your grimoire": "Find the Wizard Tower" and "Let a grimoire find you", then "Take the entrance exam". Keep it pure, it has unit tests. The old text stays for `tower.mode=LIBRARY`.

## Players who already play
| Player | What happens |
|---|---|
| Has a grimoire | Nothing is taken. Road counts as done. The Mystic is open at once. No Fate gift. |
| Did the old questionnaire, waits for nothing | Same as above. |
| Has a Summons item, no grimoire yet | The item still works. In tower mode it shows the way. If they were in the middle of the old sheet, they start step 3 directly. |
| Rank above 5th Class Junior, or has any star, or is in a squad | Counts as a Magic Knight already (`exam.passed=true`, reason "before the exam"). May take the exam to get a squad and its gift. No stars. |
| Reborn with the Sigil of Rebirth | Skips steps 1 and 2. The letter brings them straight to the tower door, because they have been there. |
| Second book (Sigil of the Second Book) | Not touched. `RebirthWizardHooks` stays the way it is and must be tested on all three paths. |

Nobody is ever forced through. Nobody loses anything.

## The old way stays
Setting `tower.mode`: `TOWER` (default), `LIBRARY` (exactly today), `BOTH` (the letter asks). The library dimension, the Summons item, the 30 questions, the altar and the small towers all stay registered.

## Old worlds
A new structure only appears in land that was never visited. So in an old world there may be no tower. Order of help:
1. `/multiverse path tower` finds the great tower: use it.
2. It finds none: it points to the nearest known small Grimoire Tower (`WorldSites`). The Tower Wizard there "speaks for the Mystic" and opens the **same screens**. Nothing is missing.
3. An operator can place the tower: `/multiverse tower place` (asks for a yes, never runs alone).
The server never builds on its own in land people may have used.

## Several players at once
One tower for all. Every step is saved per player (UUID). Every talk opens its own screen. Nobody waits, nobody can take your thief or your pages (they only count for you).
