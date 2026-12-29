# The great entrance (7.73.0)

Idea 5 of `docs/owner/dungeon_rework_2_plan.md`, after the drawing `docs/previews/entrance/first_draft.jpg` the owner chose.

**Replacement** for the Gateway ruin (1.55.0) in land that is not explored yet; the ruin and its files stay (`newEntrance = false`, and in worlds too shallow for the stairway, such as flat ones).

## What it is
- `EntrancePlan`: every block as pure maths, tested by `EntrancePlanTest` (walk from the gate to the plaza in half-block steps, shaft closed, gate whole). 87 x 87 blocks, 62 up, 36 down.
- `EntranceStructure`: the structure `anime_multiverse:mega_gateway` (same id, so `/locate`, tags, quests and advancements are unchanged). Old worlds: a saved ruin keeps its own pieces.
- `EntranceSite`: where entrances stand (saved in `nusmp_world_sites`). They are held like the great tower (`TowerGuard`, `LevelGuardMixin`), switch `gatewayUnbreakable`. Players may still fight each other there.
- `GateHeartBlock` + `GateHeartRenderer`: the turning gate (`tools/entrance_ui/swirl.py`) and the pillar of light.
- `labyrinth_gate_pool` (7.74.0): the gate blocks around the heart are not drawn, the heart draws the whole disc. 40 invisible light blocks light the shaft.
- Built by script from the drawing's maths, not in Blockbench or Blender: it is made of ordinary blocks.

## Admin
`/multiverse entrance jump | place confirm | edit on|off | forget`. Test on a server: self-test `entrance.stands`. Pictures: commit token `[shot-entrance]`.

## Cost
- World: one entrance a world, about 36 chunks, each writes its own columns once (at most 256 x 99 cells). The plan is 750 kB, computed once in about 25 ms. An admin's `place` writes one chunk every second tick, about 4 seconds.
- Server: no ticking, no entities, no packets. Each block change of the server asks a short list (normally one entry) by plain numbers.
- Client: one block entity, at most 27 quads a frame within 64 blocks, 25 from further, none from 192 on; no allocation that grows. The gate blocks' motes are the same few as before.

## Not seen
Several real players on it, and every kind of land it can stand on. Sounds are the old gate's.
