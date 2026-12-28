# The moves, as key frames for the plain Minecraft player

Only the six parts of the normal player model are turned: head, torso, two arms, two legs. No bent elbows, no own model. Angles are degrees, pitch / yaw / roll as a vanilla ModelPart takes them (applied roll, then yaw, then pitch); ticks are whole ticks; the easing of a key leads to the next key.
The same moves lie ready as `poses/<name>.json` in the form the mod's own player_animation files have (radians, `rightArm`, `leftArm`, `torso` ...). In those files head and arms also have x / y / z in pixels: the torso turns round the hips and must carry them along, and the hips sink a little when the legs are apart. The files are made by `poses.py`.
Not tried in the game: the sign of the x / y / z values, and whether the player's own look direction should be added to the head.
The sword sits in the right hand like a held item: blade 80 degrees off the arm. The sheath is only a prop of the film; the mod has none yet.

## Origin Flash (slanted cut, spell strikes on tick 7)
`poses/origin_flash.json`. 0-2 hand to the grip, 2-3 draw (the sword leaves the sheath at 2.5), 3-6 wind up with the whole body turned left, 6-8 cut through, 8-26 hold, 26-38 sheathe, 38-44 hand off.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINQUAD | 2/26 | 12/-34 | -53/-65/0 | -12/0/-1 | -6 | 8 |
| 3 | LINEAR | 2/28 | 8/-36 | -124/-30/83 | -12/0/-1 | -8 | 7 |
| 5 | EASEINOUTSINE | 2/36 | -4/-47 | -147/-8/98 | -12/0/-1 | -14 | 13 |
| 6 | EASEINQUAD | 2/39 | -4/-50 | -147/-5/100 | -12/0/-1 | -20 | 18 |
| 7 | LINEAR | 2/3 | 15/-3 | -83/-14/53 | -3/0/-7 | -34 | 31 |
| 8 | EASEOUTCUBIC | 2/-21 | 20/29 | -12/-0/49 | 33/0/-27 | -36 | 32 |
| 10 | EASEINOUTSINE | 2/-29 | 20/39 | 12/2/50 | 33/0/-27 | -34 | 31 |
| 13 | EASEINOUTSINE | 2/-28 | 18/36 | 3/1/49 | 33/0/-27 | -32 | 29 |
| 26 | EASEINOUTSINE | 2/-28 | 18/36 | 3/1/49 | 33/0/-27 | -32 | 29 |
| 31 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 35 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 38 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 39 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 40 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 44 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

## Origin Flash, level cut
`poses/origin_flash_level.json`. the same, the blade level.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINQUAD | 2/26 | 12/-34 | -53/-65/0 | -12/0/-1 | -6 | 8 |
| 3 | LINEAR | 2/28 | 8/-36 | -124/-30/83 | -12/0/-1 | -8 | 7 |
| 5 | EASEINOUTSINE | 2/44 | 4/-58 | -147/-2/102 | -12/0/-1 | -14 | 13 |
| 6 | EASEINQUAD | 2/48 | 4/-62 | -147/-2/103 | -12/0/-1 | -20 | 18 |
| 7 | LINEAR | 2/4 | 12/-4 | -92/-17/88 | -3/0/-7 | -34 | 31 |
| 8 | EASEOUTCUBIC | 2/-26 | 12/36 | -13/-0/83 | 33/0/-27 | -36 | 32 |
| 10 | EASEINOUTSINE | 2/-36 | 12/48 | 13/3/84 | 33/0/-27 | -34 | 31 |
| 13 | EASEINOUTSINE | 2/-34 | 10/44 | 3/2/83 | 33/0/-27 | -32 | 29 |
| 26 | EASEINOUTSINE | 2/-34 | 10/44 | 3/2/83 | 33/0/-27 | -32 | 29 |
| 31 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 35 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 38 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 39 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 40 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 44 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

## Conquering Eon (strikes on tick 26)
`poses/conquering_eon.json`. 0-2 grip, 2-5 draw and raise beside the right shoulder, 5-20 hold, the body gives way under the weight, 20-23 wind up over the head, 23-26 one blow from above with a long step, 26-40 hold, 40-52 sheathe.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINQUAD | 2/22 | 8/-30 | -124/-30/83 | -12/0/-1 | -4 | 4 |
| 5 | EASEINOUTSINE | -6/20 | -2/-26 | -100/7/-0 | -87/13/0 | -10 | 12 |
| 13 | EASEINOUTSINE | -8/24 | -6/-30 | -110/7/-1 | -97/13/0 | -16 | 18 |
| 20 | EASEINOUTSINE | -8/28 | -10/-34 | -120/7/-2 | -107/14/0 | -22 | 24 |
| 23 | EASEINQUAD | -4/0 | -20/0 | -151/-6/8 | -140/24/0 | -10 | 26 |
| 25 | LINEAR | 0/0 | 6/0 | -93/-10/-1 | -81/12/0 | -34 | 30 |
| 26 | EASEOUTCUBIC | -20/0 | 40/0 | -4/1/-10 | -3/0/10 | -50 | 38 |
| 28 | EASEINOUTSINE | -16/0 | 28/0 | -13/-1/-10 | -11/0/10 | -44 | 34 |
| 31 | EASEINOUTSINE | -18/0 | 30/0 | -4/1/-10 | -3/0/10 | -44 | 34 |
| 40 | EASEINOUTSINE | -18/0 | 30/0 | -4/1/-10 | -3/0/10 | -44 | 34 |
| 45 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 49 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 52 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 53 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 54 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 58 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

## Sword Storm (empty hand; swords land at 20, 40, 60, 80)
`poses/sword_storm.json`. 0-12 call upwards, 12-14 throw, 38-40 and 58-60 a flick from the shoulder, 68-80 the whole body winds up and throws the great sword down, 88-96 hand down.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/0/-7 | 0 | 0 |
| 5 | EASEINOUTSINE | -14/-14 | -8/20 | -171/40/0 | 22/0/21 | 4 | -4 |
| 12 | EASEINQUAD | -16/-18 | -10/26 | -185/0/-6 | 22/0/21 | 6 | -6 |
| 14 | EASEOUTCUBIC | -2/24 | 12/-34 | -84/6/0 | 22/0/21 | -30 | 24 |
| 17 | EASEINOUTSINE | -2/20 | 8/-28 | -93/6/0 | 22/0/21 | -26 | 22 |
| 35 | EASEINOUTSINE | -2/20 | 8/-28 | -93/6/0 | 22/0/21 | -26 | 22 |
| 38 | EASEINQUAD | -6/8 | 2/-10 | -138/9/0 | 22/0/21 | -24 | 20 |
| 40 | EASEOUTCUBIC | -2/24 | 12/-36 | -83/6/0 | 22/0/21 | -30 | 24 |
| 55 | EASEINOUTSINE | -2/20 | 8/-28 | -93/6/0 | 22/0/21 | -26 | 22 |
| 58 | EASEINQUAD | -8/0 | -2/0 | -155/14/0 | 22/0/21 | -20 | 18 |
| 60 | EASEOUTCUBIC | -4/28 | 18/-42 | -76/6/0 | 22/0/21 | -36 | 28 |
| 68 | EASEINOUTSINE | -2/20 | 8/-28 | -93/6/0 | 22/0/21 | -26 | 22 |
| 75 | EASEINQUAD | -12/-16 | -16/24 | -204/0/-6 | 22/0/21 | -6 | 10 |
| 80 | EASEOUTCUBIC | -14/24 | 30/-36 | -64/6/0 | 22/0/21 | -46 | 36 |
| 84 | EASEINOUTSINE | -10/20 | 22/-32 | -73/6/0 | 22/0/21 | -40 | 32 |
| 88 | EASEINOUTSINE | 0/10 | 8/-20 | -84/6/0 | 22/0/21 | -16 | 14 |
| 96 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/0/-7 | 0 | 0 |
