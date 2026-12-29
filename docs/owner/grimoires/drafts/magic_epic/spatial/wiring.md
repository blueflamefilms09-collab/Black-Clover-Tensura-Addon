# Spatial Magic, new drawings: wiring
Class `HqSpatial`, nineteen pages (rows in rows.txt). Replaces the rows of the same pages in work/spatial/rows.txt. No damage or timing changed. Picture sheet: `tex/magic_kit_draft.png` made by `kit.py`; it needs its OWN name when merged, the other magics have a sheet of the same draft name.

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
- Spatial Cut, Gate Strike, Gate Swap, Unopening Red Room: the server also sets up props (`riftProp`, `gateProp`) and Spatial Cut its flying shot; they still draw over the new drawings, a row cannot hide them. The four gates of the Red Room stand exactly where its four new doors stand.
- Gate Swap: with a boss nobody changes places, but the drawing is the same.
- Crevice Men: two of the three men hold a foe who stands at 0.6 of the length (9.6 of 16 blocks). The server sends no place of a foe, so with a foe anywhere else they grab at the air. The game needs the distance to the first foe hit (or a length that is that distance / 0.6).
- Rift Step, first person: the folds are drawn in the ground AHEAD of the arrival point (up to 5 blocks), other players see them between the start and the arrival.
- The picture sheet has three new fields (planks, iron, chain links); `kit.py` writes them, everything older on it is unchanged.
- Rift Step: drawn 26 ticks long (`cast:26`); the server sends 12.
- Rift Burst: drawn flat on the ground at the aimed point; aimed at a wall it stands out of the wall's block edge.
- Light rule: the film darkens by at most a quarter for eight ticks at the hit (`SpaceFilm.dark`), for all nineteen pages. The game must keep to the same limit. No drawing asks for more, and the one-tick black and white pictures are gone.
- Body movements (MOVES.md) have no animation in the mod yet.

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
| archangel_shootdown (with its hit) | 662 | 618 |
| archangel_destruction (five pieces, five hits) | 1271 | 238 |
| blackout | 691 | 691 |
| myriad_black (five casts) | 924 | 256 |
| domination (both places) | 1604 | 802 |
| space_cut | 755 | 755 |
| gate_strike | 725 | 454 |
| gate_swap | 1096 | 1096 |
| rift_step | 1434 | 1434 |
| rift_burst | 1233 | 1233 |
| unopening_red_room | 1230 | 1230 |
| crevice_men | 374 | 374 |
| different_dimension_sphere | 1190 | 1190 |
| ultimate_spatial | 1924 | 1924 |

## Needs code: the last two
- **ultimate_spatial**: the wind-up picture runs 170 ticks from the FIRST SPACE_CRACK; the repeats every 40 ticks must not be drawn. If the cast is cancelled, the picture has to be stopped. SPACE_CRACK sends power 12 for a radius of 18, the drawing multiplies by 1.5. The two echoes (SPACE_SHATTER power 10, ticks +10 and +20) are already in the picture as the second and third ground wave and must stay hidden.
- **different_dimension_sphere**: stays 60 ticks; if the foe is freed earlier, the picture has to be stopped.
