# What the drawing needs from the code (Gravity)
- `HqGravity.sky / ground / first` have to be filled in before drawing, as for `HqSpatial`.
- **demon_king**: the picture follows the caster (radius 8 = the server's). Its blows are at ticks 12, 50 and 88; the server pulls all the time, nothing is changed there. If the domain ends early, the picture has to be stopped.
- **evil_gods_pressure_craft**: the prop GRAVITY_2 (old stone sword) still draws over the new sword and has to be hidden for this page. GRAVITY_FX3 is told apart by its length: 22 ticks = goes through somebody, 26 = the end. In first person the sword is drawn 1.15 blocks to the right while it is made and 2.3 farther ahead when it leaves, so the middle stays free; both are gone 5 ticks after the launch. The hit does not move.
- **gravity_singularity**: middle 1.2 above the ground is taken as given; where it hangs over a slope or in the air the pit is drawn at that height.
- The pit is not dug: it is projected onto the ground and needs level ground of the place's colour. On stairs or in water it lies wrong.
- **The foes going to their knees** is film only. In the game a pose for affected creatures would be needed.
- **heavy_infighting, gladiator, weighted_blows** need `frontburst` (+x = away from the caster), so the fists come from the caster's side.
- **heavy_infighting_gladiator**: one drawing of 32 ticks holds all three blows (0, 5, 10); it must start only with the first of the three GRAVITY_FX3 and stay where the foe stood. The old GRAVITY_FX1 is hidden.
- **gravity_sphere**: the old orb prop GRAVITY_1 has to be hidden for this page. The lump flies 1.2 blocks a tick from 0.9 ahead, as the bolt does; the server's line is 10.9 long but the bolt can fly up to 26, so a far shot is seen only for the first part of its way. For the whole way the drawing needs the bolt's real path (or has to ride on the bolt). `GRAVITY_FX1=cast:20` lets it run to the end of the line (10 ticks were too short). If the bolt strikes earlier, this flight must be stopped there. The end is drawn as 1.3 above the ground.
- **gravity_well**: pulls at every tenth tick, as on the server.
- **weighted_blows**: 20 ticks = the cast, 14 ticks = a weighted hit (told apart by length). The hit is sent outside a cast and needs its page name given along, otherwise it keeps its old look. The stones sit where the fists are in OUR movement; without that movement they hang beside the hands.
- **lightened_step**: the steps in the air are only a picture, nobody can stand on them. The floating of the caster in the film is the movement, not a rule.
- **gravity_jab, gravity_sphere**: take the eye at 1.62 (jab) and 1.37 (sphere) above the ground; aimed steeply up or down the falling pieces land wrong.

## Cost (faces, limit 2300)
| page | whole scene | one drawing |
|---|---|---|
| demon_king | 876 | 876 |
| evil_gods_pressure_craft | 830 | 387 |
| gravity_singularity | 870 | 870 |
| heavy_infighting | 207 | 207 |
| heavy_infighting_gladiator | 748 | 748 |
| gravity_sphere | 124 | 124 |
| gravity_well | 309 | 309 |
| crushing_weight | 285 | 285 |
| lightened_step | 275 | 275 |
| weighted_blows | 222 | 222 |
| gravity_jab | 141 | 141 |
| ground_slam | 201 | 201 |
