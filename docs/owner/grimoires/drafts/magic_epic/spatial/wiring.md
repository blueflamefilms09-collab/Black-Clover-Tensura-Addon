# Spatial Magic, new drawings: wiring
Class `HqSpatial`, three pages so far (rows in rows.txt). Replaces the rows of the same three pages in work/spatial/rows.txt. No damage or timing changed. Picture sheet: `tex/magic_kit_draft.png` made by `kit.py`; it needs its OWN name when merged, the other magics have a sheet of the same draft name.

## Needs code
- `HqSpatial.first` must be set before drawing (true for the caster in first person).
- `MagicProps` gate frames (SPATIAL_1: fallen_angel_gate) and rifts (SPATIAL_2: dimension_collapse) still draw over the new drawings; a row cannot hide them.
- Fallen Angel Gate: the drawing stands at the gate and looks toward the player it was sent to; the picture inside follows the eye of whoever looks. Both gates of a pair are drawn alike.
- The place seen through the gate is PAINTED (hut, tree, meadow, evening sky). It is not the real surroundings of the other gate; that would mean drawing the world a second time.
- Archangel's Crash: the server takes the foe's health at tick 0; the foe vanishes in the film because it dies there. A foe that survives stays standing in the hole.
- Body movements (MOVES.md) have no animation in the mod yet.
- Darkening of the screen is made by the film, not by the spell.

## Known bug in the mod, seen on the way
`SpatialArmourCast.on()` does nothing since 1.99.0: Dimensional Armour shows one flash and no garb, though its text promises one.

## Cost
| page | whole scene | one drawing |
|---|---|---|
| fallen_angel_gate (two gates and the ally) | 707 | 385 |
| langris_archangel_crash | 320 | 320 |
| dimension_collapse | 528 | 528 |
