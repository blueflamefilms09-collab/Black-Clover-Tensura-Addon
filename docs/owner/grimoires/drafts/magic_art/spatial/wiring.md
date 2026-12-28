# Spatial Magic: wiring

Class `SpatialSpells` (package `com.newuniverse.nusmp.vfx.client.flow`), 19 pages. Colours are fixed in the class (Finral: lavender, night and stars. Langris: black spheres with a cold cyan outline. Red Room: red), so the book colour is not read.

## Files to take
- `SpatialSpells.java`
- `assets/anime_multiverse/paint_figures/spatial_{wing,feather,doorframe,doorleaf,redwall}.txt` (made in Blender by `models.py`, run with `build.sh`)
- `tex/magic_kit_draft.png` (the firm kit sheet those five models are painted on; the class reads it as `NAMES.length - 1`, so it has to be merged with or renamed beside the other lanes' kit sheets)

## Client and data
1. `MagicArts.ALL`: add `entry("spatial", SpatialSpells::new)`.
2. `assets/anime_multiverse/spell_arts.txt`, add:

```
@ spatial book_spatial
fallen_angel_wingbeat SPACE_PORTAL=cast SPACE_RINGGATE=burst SPACE_CRACK=hide
fallen_angel_gate SPACE_PORTAL=cast
space_cut SPATIAL_FX1=cast
unopening_red_room SPACE_CUBE=zone SPATIAL_FX2=hide
myriad_black SPATIAL_FX1=cast
door_of_fate SPACE_PORTAL=cast
domination SPATIAL_RIFT=burst
langris_archangel_crash SPACE_CRACK=cast SPACE_TEAR=burst SPATIAL_FX1=hide
langris_archangel_annihilation SPACE_CRACK=cast SPACE_SHATTER=burst SPACE_RINGGATE=hide
langris_spatial_auto_guard SPATIAL_FX2=zone SPACE_RINGGATE=hide SPACE_CUBE=hide
archangel_shootdown SPATIAL_FX1=cast SPATIAL_FX2=burst
archangel_destruction SPATIAL_FX1=cast MAGIC_CIRCLE_EXPLOSION=burst
gate_strike SPATIAL_FX1=cast SPATIAL_FX3=burst
gate_swap SPATIAL_FX3=cast
dimension_collapse SPATIAL_FX2=zone SPATIAL_FX3=burst
crevice_men SPATIAL_FX1=cast
blackout SPATIAL_RIFT=cast
rift_burst SPATIAL_FX3=burst
different_dimension_sphere SPATIAL_FX2=zone
rift_step SPATIAL_RIFT=cast:26
```

No server code change is required: `SpellArts` tags the effects, and an art burst sent at a ground point is already raised by 1. `MAGIC_CIRCLE` (castCircle) is left as it is everywhere.

## Still drawn on top (not VfxShapes, `spell_arts.txt` cannot hide them)
- `MagicProps` entities: `SPATIAL_1` gate frames (fallen_angel_gate, unopening_red_room, door_of_fate, gate_swap) and `SPATIAL_2` rifts (space_cut, myriad_black, gate_strike, dimension_collapse). They will overlap the new drawing. To hide them the server (or the prop renderer) has to skip them for these pages while `visual.flowingMagic` is on. Recommended for door_of_fate, fallen_angel_gate and unopening_red_room.
- Tensura `SPACE_CUT` projectiles (space_cut, myriad_black). They carry the damage; left alone.

## Hand movements
The traces are in the drawing: Finral's finger writes the ring (wingbeat, at the hand) or the rim of the gate; Langris sweeps an arc beside the shoulder (crash, annihilation, shootdown). The body movement is the page's own animation and was not changed; `sweep` fits the Langris attack pages that use something else.

## Per spell
`p` = the power the drawing reads (the sent power). `pw`, `s` are about 1.

| id | effects the server sends today (shape, from -> to, ticks, power, colour, delay) | takes its place | hide | server must also send | source |
|---|---|---|---|---|---|
| fallen_angel_wingbeat | SPACE_PORTAL eye -> target centre, 14, 1.0; SPACE_RINGGATE start -> +1y, 24, 1.4; SPACE_CRACK start+1 -> dest+1, 18, 1.0; SPACE_RINGGATE dest -> +1y, 24, 1.4 | cast (PORTAL), burst (both RINGGATE) | CRACK | nothing | Black Clover Wiki "Fallen Angel Flapping" (search summaries) |
| fallen_angel_gate | SPACE_PORTAL aim(24)+0.1 -> caster, 400, 1.0, pair seed; SPATIAL_1 prop 400t | cast (at the gate, facing the caster) | (prop, see above) | nothing | original |
| space_cut | SPACE_CUT projectile; SPATIAL_FX1 eye-0.25 -> aim(14), 14, pw; SPATIAL_2 prop 24t | cast | none | nothing | original |
| unopening_red_room | SPACE_CUBE pos -> +1y, up to 100, 1.5, red; SPATIAL_FX2 c -> c+1, same ticks, 2.2; 4 SPATIAL_1 props | zone on CUBE (r = half the side) | FX2 | nothing | Black Clover Wiki "Unopening Red Room" (search summaries) |
| myriad_black | 5 SPACE_CUT shots every 3t; per shot SPATIAL_FX1 eye-0.25 -> eye+look*(4,6,8,10,12), 10, 0.9, delay 0..12 | cast, once per shot (side and height come from the length) | none | nothing | wiki name and effect (search summaries); look own |
| door_of_fate | SPACE_PORTAL 2 blocks ahead on the ground -> caster, 80, 1.4; SPATIAL_1 prop 80t; teleport at tick 60 | cast (the door stands at `from`, opens, the step through at tick 60) | (prop) | nothing | Black Clover Wiki "Door of Fate" (search summaries) |
| domination | SPATIAL_RIFT at the caught shot -> +1y, 14, 0.5; or SPATIAL_RIFT at target and at destination, 14, 0.6 | burst (all) | none | nothing | Black Clover Wiki "Sacred Mana Domination" (search summaries) |
| langris_archangel_crash | SPATIAL_FX1 eye -> eye+2, 18, 1.0; SPACE_CRACK eye -> end (18), 16, 1.5s; SPACE_TEAR end -> end+1, 22, 1.3 | cast (CRACK), burst (TEAR) | FX1 | nothing | wiki / anime database "Archangel's Crash" (search summaries) |
| langris_archangel_annihilation | SPACE_RINGGATE, 40, 1.6; 3 x SPACE_CRACK eye -> 20 (-22/0/+22 deg), 14, 1.6s, delay 0/6/12; SPACE_SHATTER look*20 -> +1, 24, 1.8, delay 14 | cast on each CRACK, burst on SHATTER | RINGGATE | nothing | wiki / anime database (search summaries), Japanese summaries: effect details unknown, look own |
| langris_spatial_auto_guard | following SPACE_RINGGATE, 240, 1.8; following SPATIAL_FX2, 240, 1.4; SPACE_CUBE, 30, 1.2 | zone on FX2 (stays on the caster) | RINGGATE, CUBE | nothing | anime database "Auto-Guard" (search summaries) |
| archangel_shootdown | SPATIAL_FX1 eye -> eye+dir*38.4, 24, 0.9s; on impact SPATIAL_FX2 at -> at, 20, 2 | cast, burst | none | better: end the cast when the bolt hits, or the three spheres fly on past the target | Black Clover Wiki "Archangel Shootdown" (search summaries) |
| archangel_destruction | 5 x SPATIAL_FX1 eye -> target (fan), 14, 0.6; on hit or end MAGIC_CIRCLE_EXPLOSION, 20, 0.35 | cast, burst | none | nothing | Japanese summaries (name "daitenshi no gekimetsu"); look own |
| gate_strike | SPATIAL_2 prop; SPATIAL_FX1 behind foe +1.2 -> target centre, 12, 1.1pw; SPATIAL_FX3 centre -> behind, 22, 0.9pw | cast (gate behind the foe), burst (cut on the body) | none | nothing | original |
| gate_swap | SPATIAL_FX3 a+1 -> c+1 and c+1 -> a+1, 20, 0.9; SPATIAL_1 props | cast (both packets) | none | nothing | original |
| dimension_collapse | SPATIAL_FX2 c-0.3 -> c, 50, r = 6s; SPATIAL_2 prop; at tick 44 SPATIAL_FX3 c -> c+1, 30, r/2.2 | zone (FX2), burst (FX3) | none | nothing | original |
| crevice_men | SPATIAL_FX1 eye -> eye+dir*16s, 18, 1.2 | cast (floor taken 1.45 under the eye) | none | nothing | wiki category name only; look own |
| blackout | SPATIAL_RIFT from+1 -> dest+1 and dest+1 -> from+1, 24, 1.2 | cast (both packets: each end closes over, the roads meet half way) | none | nothing | Black Clover Wiki "Blackout" (search summaries) |
| rift_burst | SPATIAL_FX3 c -> c+1, 24, r/3 = 1.33 | burst (reaches about p*3 = 4) | none | nothing | original |
| different_dimension_sphere | SPATIAL_FX2 pos -> +1y, up to 60, about 1.5 | zone (r = power) | none | nothing | wiki category name only; look own |

## rift_step (added after the first 19)
Server: SPATIAL_RIFT from+1 -> dest+1, 12 ticks, power 1. Drawn as a cast over 26 ticks: two jagged tears aslant (where he left and just behind where he comes out), three flat shapes of him on the way, tiles of space lighting on the ground. No figure models, no new texture. Needs code: nothing. Source: original (`docs/magic/pages15_batch6.md`). Not happy with: the two shapes left behind are thin and small from the side; the tears are flat sheets.

## Left
- `dimensional_armour` (worn form, the model draws it) and `ultimate_spatial` (skipped by instruction).

## Seen in the server code, worth a look
`SpatialArmourCast.on()` does nothing since 1.99.0, so Dimensional Armour sends one `SPATIAL_FX3` flash and the Gate Garb aura (`client/aura/SpatialAura`) appears never to be switched on.
