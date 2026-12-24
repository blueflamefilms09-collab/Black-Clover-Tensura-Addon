# 07 - Hidden worlds (the "double dungeon" rooms)

Like the Double Dungeon in Solo Leveling: a huge room, written rules you must obey, and a deadly price for breaking them. Sources: [Fiction Horizon, the Double Dungeon](https://fictionhorizon.com/solo-leveling-what-is-the-cartenon-temple-double-dungeon-what-happened-there/), [Fiction Horizon, the commandments](https://fictionhorizon.com/solo-leveling-what-are-the-cartenon-temple-commandments-what-do-they-mean/).

## 1. The six worlds of the first set

| World | Boss | Rules (short) | Size | Sheet |
|---|---|---|---|---|
| The Temple of Commandments | The Statue of God | Kneel; praise in order; cross without light | 41 across | `04` part 1 #5 |
| The Knight's Hall | Igris | Survive the waves; only the neck is weak | 45 x 29 | `04` part 1 #6 |
| The Dragon's Nest | Kamish | Do not look while it sleeps; hide when it breathes; take nothing | 61 x 61 | `04` part 2 |
| The Island of the Cursed | Zeref | Do not heal near him; do not stand together; do not run | 51 x 51 | `04` part 2 |
| The Silent Belfry | The Bell-Wraith | Make no sound; ring the last bell yourself | 31 x 31 x 40 | `04` part 2 |
| The Hall of Reflections | The Mirror Court | Never strike your own reflection; break the mirror that does not move with you | 41 x 41 | `04` part 2 |

## 2. How you find the way in
- About 1 floor in 15 (from floor 21) has a **hidden door**: a cracked wall in a dead-end room (see `plans/06_hidden_door_floor.png`).
- The clue is a **lore room** on the same floor with a carved line that hints at it ("Where the wall weeps, the god listens"). The door shows a faint glow only to a player who has read that lore tablet.
- Opening it costs nothing. The door leads to a far pocket cell (the pocket-tomb method; a new dimension cannot be made while the server runs).
- Each world appears at most once per party per 50 floors, and the first clear of each world is announced to the server (floor only, no coordinates).

## 3. How the player learns the rules
1. **A stone tablet at the entrance** shows the rules in the old tongue; plain English shows after you stand in front of it for 5 s.
2. **The first break is a warning:** the boss's "watch" reacts (the statue smiles, the bell tolls once), and the breaker takes a heavy but not deadly hit (95 % of max health, never from full to death).
3. **The second break in the same phase is deadly** (death, with the hidden-world death rules below).
4. Each world has one **"meaning" hint** after 60 s of fighting (Igris: "Even a knight's armour has a seam").

## 4. Death and safety inside a hidden world
- **Death:** you respawn at the entry of the floor the door was on, with **all your items** (`keepItemsOnDeath` inside hidden worlds, as in the pocket tombs). The world keeps going for the rest of the party. If nobody is left inside, it closes after 12 s.
- **Logout:** you are taken out. On login you are at the floor entry; the world does not wait.
- **Restart or crash:** hidden worlds are never saved. On start every cell is freed, and players are put at their floor entry.
- **Time limit:** 20 minutes. When it runs out, everyone is put out and nobody gets a reward.
- **Teleports:** blocked inside, including fully mastered ones (the rules must hold). `/dungeon unstuck` works after 2 minutes standing still, and admins can use `/multiverse hidden free <player>`.
- **A rule that cannot be kept** (a plate broken, a bell missing): the watchdog counts that rule as kept after 60 s with no way to do it, and logs it.
- **Flight:** no flying here either (`09`). The bosses' ANTI_FLY moves back it up.

## 5. How many can exist at once
- **At most 4 hidden worlds open on the whole server** (`hiddenWorldsMax` = 4). They use cells of the existing 64-slot pocket field. The pocket tombs keep their own cap (`maxTombs` = 4), so at most 8 cells are busy at once. **Owner choice:** a separate cap (my advice, 8 busy cells is still small), or one cap of 4 shared by tombs and hidden worlds.
- A party that finds a door when all slots are busy sees *"The way is closed for now"*, and the door stays found for 30 minutes.
- **Build cost:** one world is 20,000-60,000 blocks, placed in slices (2,500 a tick, about 1-2 seconds of slices) with chunk tickets that expire by themselves, then cleared section by section after the run (empty sections skipped). The 192 x 192 cell is reused, so the save file does not grow.

**Worst case (4 worlds open at once):** entities: Kamish 1, Zeref 1, Wraith 1, Mirror Court 1 + 4 copies, the Statue 1 + 4 soldiers, Igris 1 + 8. At most 4 of these at once, so at most about 40 entities. Blocks: about 240,000 placed over a few seconds of slices in total, and the same number cleared.
