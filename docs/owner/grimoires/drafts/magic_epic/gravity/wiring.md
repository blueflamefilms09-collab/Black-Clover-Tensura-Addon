# What the drawing needs from the code (Gravity)
- `HqGravity.sky / ground / first` have to be filled in before drawing, as for `HqSpatial`.
- **demon_king**: the picture follows the caster (radius 8 = the server's). Its blows are at ticks 12, 50 and 88; the server pulls all the time, nothing is changed there. If the domain ends early, the picture has to be stopped.
- **evil_gods_pressure_craft**: the prop GRAVITY_2 (old stone sword) still draws over the new sword and has to be hidden for this page. GRAVITY_FX3 is told apart by its length: 22 ticks = goes through somebody, 26 = the end. In first person the sword is drawn 1.15 blocks to the right while it is made and 2.3 farther ahead when it leaves, so the middle stays free; both are gone 5 ticks after the launch. The hit does not move.
- **gravity_singularity**: middle 1.2 above the ground is taken as given; where it hangs over a slope or in the air the pit is drawn at that height.
- The pit is not dug: it is projected onto the ground and needs level ground of the place's colour. On stairs or in water it lies wrong.
- **The foes going to their knees** is film only. In the game a pose for affected creatures would be needed.

## Cost (faces, limit 2300)
| page | whole scene | one drawing |
|---|---|---|
| demon_king | 876 | 876 |
| evil_gods_pressure_craft | 830 | 387 |
| gravity_singularity | 870 | 870 |
