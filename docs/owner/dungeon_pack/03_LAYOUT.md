# 03 - Layout: rooms, walls, hallways, doors

## 1. The rule in one line
Every room is a **closed box with stone walls**, and rooms are joined only by **corridors that end in doors**. A room never runs straight into the next one.

## 2. What is wrong today
The current generator (`docs/labyrinth/mega_v2_gen2.md`, `rooms_rebuilt.md`) places room templates on a grid with links between them. When two templates sit side by side, their open edges can merge, and that is what the owner sees as "a room bleeding into the next". Corridors are 34 % of all pieces, but many are short stubs, not real hallways.

## 3. The new rules

| Rule | Value (proposal) |
|---|---|
| Grid slot | 28 x 28 blocks per room slot (a boss arena takes 3 slots in a row: 84 blocks) |
| Solid rock between two rooms | at least 4 blocks on every side (the unbreakable dungeon stone) |
| Small room | 13 x 13 inside, height 7 |
| Normal room | 17-21 x 17-21, height 8 |
| Large hall | 25 x 25, height 10 |
| Boss arena | 31-35 across (Illfang 31, Erza 35 x 25), height 14 |
| Escape room | 21-31 across, **exactly one door** |
| Corridor | 3 wide, 4 high, **at least one 90-degree turn**, 8-30 blocks long |
| Door | 3 wide, 4 high, a door frame block, an optional real door (iron bars or a sealed barrier when locked) |
| Doors per room | 1-4. Dead ends (escape rooms, hidden doors, vaults) have exactly 1 |
| Loops | 2 per floor in the training band, up to 8 on Overstay-friendly floors, so a chase never pins you in a dead end |
| Dead ends | an ordinary room is never more than 3 rooms deep in a dead-end branch |
| IN to OUT | at least 4 doors apart (today's rule), and the goal room is on the way |

**Why one door for escape rooms.** The lock-in then closes a single 3x4 opening. A single barrier is cheap: one block-state change, no world scan.

**Corridors with turns.** Seeing a whole hall from one end kills tension and makes ranged monsters unfair. One turn per corridor fixes both.

## 4. How it is built (for the code session)
1. The floor plan is made first, as data: a grid of slots, a spanning tree with a few loops (seeded per party and floor, so it never changes), then dead-end rooms hung on one neighbour. This is what `_tools/draw_plans.py` does to draw the pictures. The real generator does the same in Java, as a pure class with a test.
2. Each slot gets a room template (the existing 27 themes) **trimmed to its box**. The walls are always placed, even where the template had an opening, and a door frame is cut only where a corridor arrives.
3. Corridors are placed along their path, 3x4, with dungeon stone walls and lights every 7 blocks.
4. It is placed in slices like today (2,500 blocks a tick, the pocket-tomb method). Empty chunks are not saved (already fixed, `dungeon_storage.md`).

**Worst case.** A 30-room floor is about the size of today's 28-room floor plus corridors: about 30 x 21 x 21 x 8 room volume + 34 x 20 x 12 corridor volume, roughly 120,000 blocks placed once per floor per party, in slices. No more than today in practice, because the room count stays about the same.

**Setting:** `layoutV2 = false` keeps today's generator. Floors that were already built are never rebuilt (rooms are built when first made, then kept).

## 5. Floor plans (pictures in `plans/`)
Drawn by `_tools/draw_plans.py` (seeded). 1 slot = 28 blocks, and the brown marks are doors.

| File | What it shows |
|---|---|
| `plans/01_training_floor.png` | Training floor (1-10): 12 rooms, 3 guaranteed squads, the goal room before the stairs |
| `plans/02_low_floor.png` | Low floor (11-50): 20 rooms, 4 squads, an escape-room door |
| `plans/03_deep_floor.png` | Deep floor (101-200): 30 rooms, 5 squads, more loops |
| `plans/04_boss_floor.png` | Boss floor: the arena is 3 slots wide, then the vault with the Crucible, then the stairs. The stairs room has a Gatekeeper door that opens when the boss dies, so a side path cannot skip the boss |
| `plans/05_escape_wing.png` | Three escape rooms, each with one door |
| `plans/06_hidden_door_floor.png` | A floor with a hidden-world door (?) |
| `plans/07_overstay_loop.png` | 8 loops, so a party can run from the Overstay Boss to the stairs |
| `plans/08_abyss_shafts.png` | Mid band, Holy: vertical shafts with rooms on ledges |
| `plans/09_great_tomb.png` | Mid band, Abyssal: a tomb around a throne room (the Monster Rex sits on the throne) |
| `plans/10_labyrinth_floor.png` | Tensura-labyrinth floor: 36 rooms, a pure maze with no loops |
| `plans/11_hidden_temple.png` | Hidden world: the Temple of Commandments |
| `plans/12_knights_hall.png` | Hidden world: the Knight's Hall |

These are study pictures of the **topology** (which room joins which). The real rooms use the themed templates.
