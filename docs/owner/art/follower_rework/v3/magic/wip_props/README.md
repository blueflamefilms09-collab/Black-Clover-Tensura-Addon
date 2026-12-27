# Props of three follower moves (finished, NOT in the mod yet)
Throne swords (`sovereign_sword_rain`), rose columns (`veil_palace_garden`), bookcases (`pyre_of_the_last_library`): blocky meshes made in Blender by script (`props.py`, `props.blend`), one pixel atlas painted in Python (`new/magic_props.png`, 512x512, 50 KB).
They are drawn in the magic layer by `Props.java`; the baked files hold no props any more. Look at `before_after.png` (by day, near and middle) and `clips/`.

## Finished
The checker's faults 1 to 9, 11 and 12 are fixed; fault 10 (faces) stays under 1900 a move.

## Left: integrate (all steps together)
In the repo's root, M = `docs/owner/art/follower_rework/v3/magic`:
1. `for p in $M/wip_props/patches/*.patch; do patch -p1 < $p; done` (MagicMesh: PROPS = 36, the three moves, `follower_magic.fsh`, `tools/followers/magic_textures.py`, `tools/followers/film/Film.java`)
2. `new/Props.java`, `new/PropModels.java` -> `src/main/java/com/newuniverse/nusmp/vfx/client/follower/magic/`
3. `new/magic_props.png` -> `src/main/resources/assets/anime_multiverse/textures/particle/`
4. `baked/*.fx.gz` -> `src/main/resources/assets/anime_multiverse/follower_fx/` (with the old files the old props would be drawn as well) and -> `$M/solids/`
5. `solids/*.py` -> `$M/solids/`; `props.py`, `props.blend` -> `$M/models/`; `clips/*.mp4` -> `$M/`
6. Run `FollowerFxTest`. The golden file has no line for these three moves, so it needs no refresh.

The shader change: a firm body now takes the picture's colours too. The other firm pictures (moon, moon face, ice) are pure white there, so they stay as they are.
To rebuild the meshes: `<python with bpy> props.py <PropModels.java> tools/followers/magic_textures.py <magic_props.png>`

## Faces (every half tick, eyes on a grid at six heights, solids + magic)
| move | most in total | props alone |
|---|---|---|
| sword | 1800 | 742 |
| veil | 1873 | 559 |
| pyre | 1743 | 921 |

Solids alone: sword 0, veil 9, pyre 0.

## Checked
All patches apply to the present files; the patched follower classes compile (they name no Minecraft class); drawing allocates 0 bytes a frame, about 0.2 ms a frame for a whole move on the build machine; pose, length and target data in the baked files are the same as today's; the patched texture script paints this picture and leaves the 35 others pixel for pixel the same.

## Not checked, still weak
- The most-faces figures are sampled (a grid of eyes), not proven for every eye.
- Never seen in the running game: the shader line was not compiled by a graphics driver, no shader packs, JUnit not run. All pictures are from the film tool.
- The veins of the columns are rose stone, not light any more: light on white marble went white.
- Leaves, lilies and vine are thin cut-outs; seen exactly from the side they are paper thin.
- The gold arms of the sword are the smoothest part; their studs stretch a little toward the points.
- In the fallen pyre the flames hide most of the cases.
- No setting that brings the old props back.
