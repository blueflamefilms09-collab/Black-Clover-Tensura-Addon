# Spatial Magic: wiring (rows in rows.txt)

Class `SpatialSpells`, 20 pages. Own fixed colours (Finral lavender/night, Langris black with cyan, Red Room red).

## Figures and pictures
`assets/anime_multiverse/paint_figures/spatial_{wing,feather,doorframe,doorleaf,redwall}.txt` (Blender, `models.py` / `build.sh`), painted on `tex/magic_kit_draft.png` (merge with or rename beside the other kit sheets). Add `entry("spatial", SpatialSpells::new)` to `MagicArts.ALL`.

## Needs code
- `MagicProps` gate frames (SPATIAL_1: fallen_angel_gate, unopening_red_room, door_of_fate, gate_swap) and rifts (SPATIAL_2: space_cut, myriad_black, gate_strike, dimension_collapse) still draw over the new drawings; rows cannot hide them.
- Tensura SPACE_CUT projectiles (space_cut, myriad_black) still draw too.
- archangel_shootdown: end the cast when the bolt hits, or the three spheres fly on past the target.
- bug: `SpatialArmourCast.on()` does nothing since 1.99.0, so Dimensional Armour shows one SPATIAL_FX3 flash and no Gate Garb, although its text says the garb wraps you. No drawing for it here.

## Sources
English Black Clover wiki (search summaries): Fallen Angel Flapping, Unopening Red Room, Myriad Black (name, effect), Door of Fate, Sacred Mana Domination, Archangel's Crash, Auto-Guard, Archangel Shootdown, Blackout. Japanese summaries: Archangel's Annihilation / Destruction (details unknown, look own). Crevice Men and Different Dimension Sphere: names only. Rest original.

## Not happy with
Shootdown's three spheres are small once 15+ blocks away from straight behind; Domination and the Sphere sit largely behind the caster (the marker above shows); Gate Strike's gate hides the foe from behind.
