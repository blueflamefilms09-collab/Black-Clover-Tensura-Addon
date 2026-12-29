# Spatial Magic, new drawings: wiring
Class `HqSpatial`, twelve pages (rows in rows.txt). Replaces the rows of the same pages in work/spatial/rows.txt. No damage or timing changed. Picture sheet: `tex/magic_kit_draft.png` made by `kit.py`; it needs its OWN name when merged, the other magics have a sheet of the same draft name.

## Needs code
- `HqSpatial.first` must be set before drawing (true for the caster in first person).
- **`HqSpatial.sky` and `HqSpatial.ground`: two colours (0xFFRRGGBB) the game sets before drawing**: the sky at the horizon and the ground (for example the fog/sky colour and the map colour of the block below the caster). They colour the opening at the end of the gates and the plates of Dimension Collapse. Not set = clear day over grass. The film passes them already darkened, as its picture is.
- A gate shows these two colours of the place where it is DRAWN. The colours of the other gate's place would need two more values sent with the cast; within one spell the two gates are close, so it is mostly the same.
- `MagicProps` gate frames (SPATIAL_1: fallen_angel_gate, and the frame in door_of_fate) and rifts (SPATIAL_2: dimension_collapse) still draw over the new drawings; a row cannot hide them.
- Fallen Angel Wingbeat: damage and teleport happen at tick 0, so the way there takes one tick. In the story it is a slow mass that follows its foe; that would need a later teleport.
- Door of Fate: the server puts the gate 2 blocks in front of the caster, so in first person it fills most of the picture until tick 60, when everybody is taken home.
- Archangel's Annihilation: each stroke does its damage at its first tick, the last star of cuts comes at 14 and does none.
- Spatial Auto-Guard: the server sends nothing where it removes a shot. The piece that swallows a shot is drawn (`burst` of the page, 14 ticks, size 1) and shown in the film, but never appears in the game until such an event is sent.
- Archangel Shootdown: the server draws the flight 38.4 blocks long, past the foe it hits. The film ends it at the hit; the game needs the real length, or it flies on.
- Archangel Destruction: with a single foe all five casts and all five hits have the same place and look like one. A small shift per bolt would need a number sent along.
- Archangel's Crash: the server takes the foe's health at tick 0; the foe vanishes in the film because it dies there. A foe that survives stays standing in the hole.
- Blackout: the server sends two casts at the same moment, there and back. The row draws one of them (`cast!`), and that one shows both ends. If the game keeps the other direction the drawing is the same mirrored, but only the end at `len` is thrown open early in first person: the kept one must be the one FROM the old place TO the new one.
- Blackout takes friends from up to 5 blocks away; the black at the start only covers about 1.4 blocks round the caster, friends farther off vanish without it.
- Myriad Black: the prop (`riftProp`) and the flying shot (`SPACE_CUT`) still draw over the new drawing; a row cannot hide them.
- Domination: a caught shot is told from a caught foe only by its size (below .55 = shot). If the server's sizes change, this line must change too.
- Body movements (MOVES.md) have no animation in the mod yet.
- Darkening of the screen is made by the film, not by the spell.

## Later
Dimensional Armour gets its own effect. (`SpatialArmourCast.on()` does nothing on purpose: the armour rule of 1.99.0.)

## Cost (faces)
| page | whole scene | one drawing |
|---|---|---|
| fallen_angel_gate (two gates) | 728 | 397 |
| langris_archangel_crash | 320 | 320 |
| dimension_collapse | 218 | 218 |
| fallen_angel_wingbeat (the way there and two gates) | 1487 | 539 |
| door_of_fate | 517 | 517 |
| langris_archangel_annihilation | 518 | 306 |
| langris_spatial_auto_guard (with one swallowed shot) | 603 | 584 |
| archangel_shootdown | 561 | 315 |
| archangel_destruction (five pieces, five hits) | 1271 | 238 |
| blackout | 691 | 691 |
| myriad_black (five casts) | 924 | 256 |
| domination (both places) | 1604 | 802 |
