# Dungeon monsters, group 1 (7.72.0)

Six monsters with a body, a texture and moves of their own on floors 1 to 20 (owner: "Do both", 2026-12-28; looks approved from `docs/previews/monsters/group1_before_after.jpg`).

| New | Comes in place of | How it fights |
|---|---|---|
| Goblin Raider `goblin_raider` | `torch_raid_goblin` | runs in, chops from over its head, hides behind its shield |
| Grave Guard `grave_guard` | `tomb_wight_sentry` | holds the line, thrusts past its shield; falls to pieces |
| Swallower Slime `swallower_slime` | `dewdrop_slimeling` | hops, leaps on you, spits acid; its last victims float inside |
| Bonemask Wolf `bonemask_wolf` | `black_wool_shepherd_dog` | circles; when one crouches to pounce, the wolves near it that hunt the same prey pounce with it |
| Stair Cutpurse `stair_cutpurse` | `tarnished_brigand_lieutenant` | steps behind you, two knives |
| Hollow Knight `hollow_knight` | `hollow_squire` | bashes, blocks, rallies the squad |

- The draw is the old one: `FoundryRoster.FRESH` swaps the drawn look-alike on floors 1 to 20 (both signs). The roster of 400 is untouched and every old monster still comes from floor 21 on.
- **Setting (server):** `foundry.newMonsters = false` brings the old six back on the first floors.
- **Numbers:** the health, damage, speed and ability numbers of the existing archetypes and abilities; nothing new.
- **Admin:** `/multiverse mega foundry spawn <id>`. Self-test `foundry.fresh`.
- **Files:** `tools/dungeon_monsters/group1.py` (looks) and `build_group1.py` (rest-pose model, texture, glow, eight clips, data). Made by script, not in Blockbench.
- **Cost:** they replace monsters one for one, so not one more entity or packet. At most 68 boxes (408 quads) each, drawn by `FoundryRenderer` like the others. The pack call is one search of 10 blocks when a wolf starts a pounce (at most one per wolf in 110 ticks).
