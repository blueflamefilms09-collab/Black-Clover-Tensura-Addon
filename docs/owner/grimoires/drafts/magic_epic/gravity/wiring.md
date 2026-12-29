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
- **All pages**: the painted pressure lies in the free middle of `magic_kit_draft.png` (y 128 to 424), because the game takes colours only from a firm sheet. When the sheets of the magics are joined, this part has to come along (`paint.py` makes it from `kit_base.png`). The free sheet `magic_own_draft` is not used by Gravity.
- **weighted_blows, first person**: the stones sit at the lower edge of a straight look. The drawing is not tilted with the look: looking steeply up or down they leave the picture.
- **featherfall**: is sent one block above the feet; the drawing wants the feet as its zero. It follows the caster and must not turn with them, else the feathers whirl; in first person six feathers lie at the edges of a look along +x, so there `front` would be right for the caster's own eyes.
- **anchor_weight**: drawn from the eye to the foe's middle, both about 1.5 above the ground. The tugs every 15 ticks are only a picture; the server holds the foe all the time. If the foe is freed early, the picture has to be stopped.
- **weightless_burst**: the picture gives the weight back at tick 16. The lift itself is the server's (a push of 0.7); in the film the foes are lifted 1.25 and come down with the stones.
- **falling_weight**: the damage comes at tick 0, the weight lands at tick 2 (as with the old picture). Nothing solid stands there.
- **ultimate_gravity**: ONE run of 200 ticks for the wind-up; the server sends GRAVITY_WELL again and again, only the first may start the drawing. It has to stop if the wind-up is broken off. The star hangs 13 blocks in FRONT of the caster while the server's middle is the caster: the direction of the first tick has to be kept for the burst, or star and crater lie in different places. The second and third wave sit in the one burst drawing (ticks 10 and 20 = the server's echoes), so GRAVITY_IMPACT is hidden.

## Cost (faces, limit 2300; highest number met in the films)
| page | faces |
|---|---|
| demon_king | 876 |
| evil_gods_pressure_craft | 830 |
| gravity_singularity | 870 |
| heavy_infighting | 223 |
| heavy_infighting_gladiator | 651 |
| gravity_sphere | 352 |
| gravity_well | 315 |
| crushing_weight | 764 |
| lightened_step | 275 |
| weighted_blows | 274 |
| gravity_jab | 152 |
| ground_slam | 209 |
| featherfall | 131 |
| pressure_lane | 384 |
| inward_pull | 301 |
| anchor_weight | 165 |
| weightless_burst | 514 |
| falling_weight | 182 |
| ultimate_gravity | 777 |

## Last changes
- crushing_weight: the server hits once, at tick 0; there is no second beat, so the ground drops once. The plate is painted: turf lowered by about a quarter with its broken rim standing up a quarter, together half a block. The foes sink with it only in the film; in the game they stand on the real ground.
- inward_pull: the second, smaller tug at tick 18 is only a picture; the server pulls once.
- Stones that have sunk away are no longer drawn as flat tiles; holes close as soft earth. This reaches every page that uses them.
