# Body moves, tick by tick

Degrees, pivots of the plain player model. p = pitch, y = yaw, r = roll. The poses are ours; how he moves while casting could not be found.

## Magic Cherry Blossom Blizzard (`poses/magic_cherry_blossom_blizzard`)
The right arm swings from low behind him up to the sky, the left hand goes to the hip, chin up. As long as the storm blows he conducts it with slow sways of the raised arm, a full sway in 56 ticks. At 163 he sweeps the arm out and bows, the left hand on his chest. In the game the still part (24 to 158) runs as long as the storm.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEINQUAD | -6/-10 | 12/14 | 29/14/57 | -54/38/17 | -14 | 16 |
| 9 | EASEOUTCUBIC | -16/6 | -12/-10 | -118/62/45 | 17/0/-62 | -26 | 22 |
| 24 | EASEINOUTSINE | -10/-3 | -8/3 | -151/-19/-7 | 15/-0/-39 | -22 | 18 |
| 52 | EASEINOUTSINE | -10/5 | -8/-7 | -114/62/44 | 15/-0/-39 | -22 | 18 |
| 80 | EASEINOUTSINE | -10/-3 | -8/3 | -151/-19/-7 | 15/-0/-39 | -22 | 18 |
| 108 | EASEINOUTSINE | -10/5 | -8/-7 | -114/62/44 | 15/-0/-39 | -22 | 18 |
| 136 | EASEINOUTSINE | -10/-3 | -8/3 | -151/-19/-7 | 15/-0/-39 | -22 | 18 |
| 158 | EASEINQUAD | -10/0 | -10/0 | -131/56/34 | 15/-0/-39 | -20 | 16 |
| 163 | EASEOUTCUBIC | 16/0 | 18/6 | -36/60/40 | -54/38/17 | -24 | 14 |
| 172 | EASEINOUTSINE | 18/0 | 24/4 | -12/60/41 | -54/38/17 | -20 | 10 |
| 187 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 4 | EASEINQUAD | 0/0 | 0/0 | -40/11/40 | -61/25/10 | 0 | 0 |
| 9 | EASEOUTCUBIC | 0/0 | 0/0 | -90/17/7 | -36/0/-63 | 0 | 0 |
| 24 | EASEINOUTSINE | 0/0 | 0/0 | -92/-3/-1 | -35/0/-37 | 0 | 0 |
| 52 | EASEINOUTSINE | 0/0 | 0/0 | -88/23/9 | -35/0/-37 | 0 | 0 |
| 80 | EASEINOUTSINE | 0/0 | 0/0 | -92/-3/-1 | -35/0/-37 | 0 | 0 |
| 108 | EASEINOUTSINE | 0/0 | 0/0 | -88/23/9 | -35/0/-37 | 0 | 0 |
| 136 | EASEINOUTSINE | 0/0 | 0/0 | -92/-3/-1 | -35/0/-37 | 0 | 0 |
| 158 | EASEINQUAD | 0/0 | 0/0 | -91/13/5 | -35/0/-37 | 0 | 0 |
| 163 | EASEOUTCUBIC | 0/0 | 0/0 | -60/46/23 | -61/25/10 | 0 | 0 |
| 172 | EASEINOUTSINE | 0/0 | 0/0 | -47/38/17 | -61/25/10 | 0 | 0 |
| 187 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Dance of 100 Million Cherry Blossoms (`poses/dance_of_100_million_cherry_blossoms`)
The fan is thrown open before him, then swung from side to side; the turn of the arm is that of the server (sin 0.2 age), the whole body goes with it, one step to each side, the left arm held out behind. At 83 it snaps shut, a flick to the right, a small bow.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEOUTCUBIC | -4/-12 | 4/22 | -99/-20/-8 | 15/-0/-39 | -18 | 16 |
| 8 | EASEINOUTSINE | -4/12 | 4/-20 | -74/54/31 | 26/0/-61 | -30 | 28 |
| 16 | EASEINOUTSINE | -4/-1 | 4/1 | -100/-3/-1 | 16/0/-61 | -22 | 20 |
| 24 | EASEINOUTSINE | -4/-12 | 4/20 | -74/-53/-30 | 26/0/-61 | -14 | 12 |
| 31 | EASEINOUTSINE | -4/-1 | 4/2 | -100/-5/-2 | 16/-0/-61 | -21 | 19 |
| 39 | EASEINOUTSINE | -4/12 | 4/-20 | -74/54/30 | 26/0/-61 | -30 | 28 |
| 47 | EASEINOUTSINE | -4/0 | 4/-0 | -100/1/1 | 16/0/-61 | -22 | 20 |
| 55 | EASEINOUTSINE | -4/-12 | 4/20 | -74/-54/-31 | 26/0/-61 | -14 | 12 |
| 63 | EASEINOUTSINE | -4/0 | 4/-1 | -100/2/1 | 16/-0/-61 | -22 | 20 |
| 71 | EASEINOUTSINE | -4/12 | 4/-20 | -74/54/30 | 26/0/-61 | -30 | 28 |
| 78 | EASEINOUTSINE | -4/1 | 4/-2 | -100/6/2 | 16/0/-61 | -23 | 21 |
| 83 | EASEOUTCUBIC | -2/0 | 2/0 | -96/7/2 | 15/-0/-39 | -18 | 16 |
| 88 | EASEINOUTSINE | -8/8 | -8/-10 | -71/61/42 | 15/-0/-39 | -16 | 12 |
| 97 | EASEINOUTSINE | 10/0 | 12/0 | -57/19/7 | -54/38/17 | -12 | 8 |
| 105 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEOUTCUBIC | 0/0 | 0/0 | -82/-15/-6 | -35/0/-37 | 0 | 0 |
| 8 | EASEINOUTSINE | 0/0 | 0/0 | -67/46/23 | -38/0/-61 | 0 | 0 |
| 16 | EASEINOUTSINE | 0/0 | 0/0 | -84/-2/-1 | -38/0/-61 | 0 | 0 |
| 24 | EASEINOUTSINE | 0/0 | 0/0 | -73/-37/-16 | -38/0/-61 | 0 | 0 |
| 31 | EASEINOUTSINE | 0/0 | 0/0 | -84/-4/-1 | -38/0/-61 | 0 | 0 |
| 39 | EASEINOUTSINE | 0/0 | 0/0 | -67/46/23 | -38/0/-61 | 0 | 0 |
| 47 | EASEINOUTSINE | 0/0 | 0/0 | -84/1/0 | -38/0/-61 | 0 | 0 |
| 55 | EASEINOUTSINE | 0/0 | 0/0 | -72/-37/-16 | -38/0/-61 | 0 | 0 |
| 63 | EASEINOUTSINE | 0/0 | 0/0 | -84/1/1 | -38/0/-61 | 0 | 0 |
| 71 | EASEINOUTSINE | 0/0 | 0/0 | -67/46/23 | -38/0/-61 | 0 | 0 |
| 78 | EASEINOUTSINE | 0/0 | 0/0 | -84/5/2 | -38/0/-61 | 0 | 0 |
| 83 | EASEOUTCUBIC | 0/0 | 0/0 | -84/5/2 | -35/0/-37 | 0 | 0 |
| 88 | EASEINOUTSINE | 0/0 | 0/0 | -68/45/22 | -35/0/-37 | 0 | 0 |
| 97 | EASEINOUTSINE | 0/0 | 0/0 | -62/17/7 | -60/33/14 | 0 | 0 |
| 105 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Clones of the Beautiful Me (`poses/clones_of_the_beautiful_me`)
Arms crossed before the chest, then thrown wide with the head back. While the clones fight he only poses: a hand to the hair and one on the hip, later a hand on the chest. At the end he opens both arms and lets them go. In the game the part between 26 and 104 runs on to tick 220.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEINQUAD | 12/0 | 14/0 | -67/-24/-10 | -67/24/10 | -6 | 6 |
| 9 | EASEOUTCUBIC | -16/0 | -12/0 | -17/69/92 | -17/-69/-92 | -18 | 16 |
| 18 | EASEINOUTSINE | -12/0 | -8/0 | -25/69/77 | -25/-69/-77 | -16 | 14 |
| 26 | EASEINOUTSINE | -8/14 | -6/10 | -27/77/139 | 15/-0/-39 | -12 | 12 |
| 60 | EASEINOUTSINE | -8/20 | -6/14 | -27/77/139 | 15/-0/-39 | -14 | 12 |
| 68 | EASEINOUTSINE | -6/-12 | -4/-10 | -17/0/15 | -54/38/17 | -12 | 12 |
| 104 | EASEINOUTSINE | -6/-16 | -4/-14 | -17/0/15 | -54/38/17 | -12 | 14 |
| 114 | EASEINOUTSINE | -8/0 | -4/0 | -41/57/36 | -41/-57/-36 | -12 | 12 |
| 132 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 4 | EASEINQUAD | 0/0 | 0/0 | -73/-19/-7 | -73/19/7 | 0 | 0 |
| 9 | EASEOUTCUBIC | 0/0 | 0/0 | -70/51/27 | -70/-51/-27 | 0 | 0 |
| 18 | EASEINOUTSINE | 0/0 | 0/0 | -69/51/28 | -69/-51/-28 | 0 | 0 |
| 26 | EASEINOUTSINE | 0/0 | 0/0 | -52/20/8 | -52/-20/-8 | 0 | 0 |
| 60 | EASEINOUTSINE | 0/0 | 0/0 | -52/20/8 | -52/-20/-8 | 0 | 0 |
| 68 | EASEINOUTSINE | 0/0 | 0/0 | -35/0/14 | -62/22/9 | 0 | 0 |
| 104 | EASEINOUTSINE | 0/0 | 0/0 | -35/0/14 | -62/22/9 | 0 | 0 |
| 114 | EASEINOUTSINE | 0/0 | 0/0 | -60/45/22 | -60/-45/-22 | 0 | 0 |
| 132 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Sakura Strike (`poses/cherry_blossom_strike`)
The hand is drawn to the left shoulder and thrown straight out with a long step at tick 3, the left arm goes back. The arm stays on the line until the ink is dry, then sinks.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 1 | EASEINQUAD | 0/-16 | 4/26 | -72/-42/-20 | 9/0/-21 | -10 | 10 |
| 3 | EASEOUTCUBIC | -4/16 | 12/-22 | -91/3/1 | 34/0/-14 | -30 | 26 |
| 13 | EASEINOUTSINE | -4/14 | 10/-18 | -89/7/3 | 34/0/-14 | -28 | 24 |
| 22 | EASEINOUTSINE | 4/4 | 2/-4 | -39/20/8 | 9/0/-21 | -12 | 12 |
| 35 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -32/0/18 | -32/-0/-18 | 0 | 0 |
| 1 | EASEINQUAD | 0/0 | 0/0 | -84/26/10 | -34/0/-20 | 0 | 0 |
| 3 | EASEOUTCUBIC | 0/0 | 0/0 | -87/17/6 | -38/0/-23 | 0 | 0 |
| 13 | EASEINOUTSINE | 0/0 | 0/0 | -87/17/6 | -38/0/-23 | 0 | 0 |
| 22 | EASEINOUTSINE | 0/0 | 0/0 | -44/20/8 | -34/0/-20 | 0 | 0 |
| 35 | LINEAR | 0/0 | 0/0 | -32/0/18 | -32/-0/-18 | 0 | 0 |

## Razor Petal Stream (`poses/razor_petal_stream`)
Both hands are flung apart at 3; as the six blades close on the foe the palms clap together (8); then the arms sink.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 1 | EASEINQUAD | -6/0 | -8/0 | -97/51/27 | -97/-51/-27 | -8 | 8 |
| 3 | EASEOUTCUBIC | -2/0 | 10/0 | -85/30/13 | -85/-30/-13 | -24 | 18 |
| 6 | EASEINOUTSINE | -2/0 | 8/0 | -85/33/14 | -85/-33/-14 | -22 | 18 |
| 8 | EASEOUTCUBIC | 4/0 | 16/0 | -83/-7/-3 | -83/7/3 | -26 | 20 |
| 20 | EASEINOUTSINE | 2/0 | 12/0 | -80/-6/-2 | -80/6/2 | -22 | 16 |
| 28 | EASEINOUTSINE | 2/0 | 0/0 | -32/22/9 | -32/-22/-9 | -10 | 8 |
| 41 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 1 | EASEINQUAD | 0/0 | 0/0 | -81/25/10 | -81/-25/-10 | 0 | 0 |
| 3 | EASEOUTCUBIC | 0/0 | 0/0 | -82/26/11 | -82/-26/-11 | 0 | 0 |
| 6 | EASEINOUTSINE | 0/0 | 0/0 | -82/29/12 | -82/-29/-12 | 0 | 0 |
| 8 | EASEOUTCUBIC | 0/0 | 0/0 | -87/-6/-2 | -87/6/2 | 0 | 0 |
| 20 | EASEINOUTSINE | 0/0 | 0/0 | -85/-5/-2 | -85/5/2 | 0 | 0 |
| 28 | EASEINOUTSINE | 0/0 | 0/0 | -42/17/6 | -42/-17/-6 | 0 | 0 |
| 41 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Petal Fan (`poses/petal_fan`)
He winds up to his left and sweeps the open hand level from left to right in six ticks, the whole trunk behind it; he stands turned away until the surf has broken.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 1 | EASEOUTCUBIC | 4/-26 | 10/40 | -55/-54/-31 | 9/0/-21 | -20 | 14 |
| 7 | EASEOUTCUBIC | -4/24 | 6/-36 | -47/65/54 | -19/-0/-52 | -14 | 26 |
| 14 | EASEINOUTSINE | -6/30 | 0/-40 | 17/68/108 | -12/0/-45 | -12 | 24 |
| 26 | EASEINOUTSINE | 2/10 | 0/-12 | -11/55/32 | 9/0/-21 | -10 | 14 |
| 48 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 1 | EASEOUTCUBIC | 0/0 | 0/0 | -71/-39/-18 | -35/-0/-20 | 0 | 0 |
| 7 | EASEOUTCUBIC | 0/0 | 0/0 | -65/48/25 | -38/-0/-52 | 0 | 0 |
| 14 | EASEINOUTSINE | 0/0 | 0/0 | -64/49/25 | -37/0/-44 | 0 | 0 |
| 26 | EASEINOUTSINE | 0/0 | 0/0 | -44/31/13 | -35/-0/-20 | 0 | 0 |
| 48 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Blossom Snare (`poses/blossom_snare`)
The hand strokes low over the ground, then points at the foe. With every draw of the bud (each 10 ticks) he pulls the arm back a little. At 84 he opens the arm to the side and the bud opens with it. In the game the pulls repeat as long as the control lasts (bosses: 20 ticks).

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEOUTCUBIC | 6/-6 | 20/10 | -41/13/5 | 9/0/-21 | -22 | 16 |
| 5 | EASEOUTCUBIC | -4/8 | 4/-10 | -95/9/4 | 9/0/-21 | -20 | 18 |
| 9 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 11 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 19 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 21 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 29 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 31 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 39 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 41 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 49 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 51 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 59 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 61 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 69 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 71 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 79 | EASEOUTCUBIC | -2/8 | 4/-10 | -93/10/4 | 9/0/-21 | -20 | 18 |
| 81 | EASEINOUTSINE | 0/14 | -4/-18 | -79/22/9 | 18/0/-22 | -22 | 20 |
| 84 | EASEOUTCUBIC | -6/6 | 4/-8 | -102/7/3 | 9/0/-21 | -18 | 16 |
| 90 | EASEINOUTSINE | -6/8 | -4/-16 | -62/59/39 | 9/0/-21 | -14 | 14 |
| 100 | EASEINOUTSINE | 2/2 | 0/-4 | -24/39/18 | 9/0/-21 | -8 | 8 |
| 114 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -32/0/18 | -32/-0/-18 | 0 | 0 |
| 2 | EASEOUTCUBIC | 0/0 | 0/0 | -44/20/8 | -34/0/-20 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 9 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 11 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 19 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 21 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 29 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 31 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 39 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 41 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 49 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 51 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 59 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 61 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 69 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 71 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 79 | EASEOUTCUBIC | 0/0 | 0/0 | -86/17/7 | -34/0/-20 | 0 | 0 |
| 81 | EASEINOUTSINE | 0/0 | 0/0 | -85/20/8 | -36/0/-21 | 0 | 0 |
| 84 | EASEOUTCUBIC | 0/0 | 0/0 | -85/18/7 | -34/0/-20 | 0 | 0 |
| 90 | EASEINOUTSINE | 0/0 | 0/0 | -69/48/25 | -34/0/-20 | 0 | 0 |
| 100 | EASEINOUTSINE | 0/0 | 0/0 | -42/26/11 | -34/0/-20 | 0 | 0 |
| 114 | LINEAR | 0/0 | 0/0 | -32/0/18 | -32/-0/-18 | 0 | 0 |

## Petal Veil (`poses/petal_veil`)
He bends over his joined hands and throws them up over his head (10). Then he is invisible. At 108 he stands there again, arms open to both sides. In the game the invisible part runs to the end of the veil.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEINQUAD | 24/0 | 22/0 | -45/-10/-4 | -45/10/4 | -14 | 14 |
| 10 | EASEOUTCUBIC | -26/0 | -10/0 | -16/43/159 | -16/-43/-159 | -10 | 10 |
| 14 | EASEINOUTSINE | 0/0 | 0/0 | -16/68/114 | -16/-68/-114 | -6 | 6 |
| 108 | EASEINOUTSINE | -6/0 | 0/0 | -14/65/52 | -14/-65/-52 | -8 | 8 |
| 112 | EASEINOUTSINE | -8/0 | -2/0 | -15/61/44 | -15/-61/-44 | -8 | 8 |
| 124 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 4 | EASEINQUAD | 0/0 | 0/0 | -49/-9/-3 | -49/9/3 | 0 | 0 |
| 10 | EASEOUTCUBIC | 0/0 | 0/0 | -94/13/5 | -94/-13/-5 | 0 | 0 |
| 14 | EASEINOUTSINE | 0/0 | 0/0 | -77/45/22 | -77/-45/-22 | 0 | 0 |
| 108 | EASEINOUTSINE | 0/0 | 0/0 | -56/43/21 | -56/-43/-21 | 0 | 0 |
| 112 | EASEINOUTSINE | 0/0 | 0/0 | -51/40/18 | -51/-40/-18 | 0 | 0 |
| 124 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Petal Step (`poses/petal_step`)
He ducks, shoots forward bent low with both arms swept back, the front leg far out (4 to 7); he brakes leaning back with the arms opened and comes upright.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEOUTCUBIC | -18/0 | 32/0 | -55/136/-21 | -55/-136/21 | -48 | 26 |
| 4 | LINEAR | -34/0 | 44/0 | -82/148/-13 | -82/-148/13 | -62 | 38 |
| 7 | EASEOUTCUBIC | -28/0 | 36/0 | -88/142/-17 | -88/-142/17 | -50 | 34 |
| 11 | EASEINOUTSINE | -6/-8 | -10/14 | -13/63/48 | -198/-180/126 | -34 | 18 |
| 22 | EASEINOUTSINE | 0/0 | 0/6 | -11/55/32 | -193/-180/146 | -16 | 12 |
| 40 | LINEAR | 0/0 | 0/0 | -3/0/6 | -183/-180/174 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEOUTCUBIC | 0/0 | 0/0 | -44/17/7 | -44/-17/-7 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -68/29/12 | -68/-29/-12 | 0 | 0 |
| 7 | EASEOUTCUBIC | 0/0 | 0/0 | -67/34/15 | -67/-34/-15 | 0 | 0 |
| 11 | EASEINOUTSINE | 0/0 | 0/0 | -52/42/20 | -37/0/-54 | 0 | 0 |
| 22 | EASEINOUTSINE | 0/0 | 0/0 | -44/31/13 | -37/0/-32 | 0 | 0 |
| 40 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Beautifying Bloom (`poses/beautifying_bloom`)
A small bow with both hands low over the water, then he lifts them slowly open to both sides, the face to the falling petals; at the end the hands sink and he bows again.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 5 | EASEINOUTSINE | 20/0 | 16/0 | -36/7/3 | -36/-7/-3 | -6 | 6 |
| 16 | EASEINOUTSINE | -12/0 | -6/0 | -86/46/23 | -86/-46/-23 | -8 | 8 |
| 34 | EASEINOUTSINE | -16/0 | -8/0 | -80/55/33 | -80/-55/-33 | -8 | 8 |
| 50 | EASEINOUTSINE | -10/0 | -4/0 | -81/48/24 | -81/-48/-24 | -8 | 8 |
| 60 | EASEINOUTSINE | 14/0 | 10/0 | -45/15/6 | -45/-15/-6 | -6 | 6 |
| 73 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 5 | EASEINOUTSINE | 0/0 | 0/0 | -42/6/2 | -42/-6/-2 | 0 | 0 |
| 16 | EASEINOUTSINE | 0/0 | 0/0 | -68/36/16 | -68/-36/-16 | 0 | 0 |
| 34 | EASEINOUTSINE | 0/0 | 0/0 | -65/41/19 | -65/-41/-19 | 0 | 0 |
| 50 | EASEINOUTSINE | 0/0 | 0/0 | -66/39/17 | -66/-39/-17 | 0 | 0 |
| 60 | EASEINOUTSINE | 0/0 | 0/0 | -52/12/5 | -52/-12/-5 | 0 | 0 |
| 73 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Blossom Blessing (`poses/blossom_blessing`)
Both fists are laid crossed before the chest while the petals settle, then a guard. The three blows in the film (26 right, 35 left, 46 right) only show what the petals do; in the game he fights on as usual.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEINOUTSINE | 12/0 | 10/0 | -74/-19/-7 | -74/19/7 | -6 | 6 |
| 14 | EASEINOUTSINE | 4/0 | 0/0 | -91/-19/-7 | -91/19/7 | -8 | 8 |
| 20 | EASEINOUTSINE | 0/-8 | 6/12 | -81/15/6 | -90/-15/-6 | -22 | 18 |
| 24 | EASEINQUAD | 0/-20 | 4/28 | -31/40/18 | -90/-15/-6 | -24 | 20 |
| 26 | EASEOUTCUBIC | 0/20 | 12/-26 | -91/-3/-1 | -39/-40/-18 | -32 | 26 |
| 30 | EASEINOUTSINE | 0/-4 | 6/6 | -81/15/6 | -90/-15/-6 | -22 | 18 |
| 33 | EASEINQUAD | 0/18 | 4/-26 | -81/15/6 | -31/-40/-18 | -22 | 18 |
| 35 | EASEOUTCUBIC | 0/-20 | 12/28 | -45/38/17 | -91/3/1 | 24 | -26 |
| 40 | EASEINOUTSINE | 0/-6 | 6/8 | -81/15/6 | -90/-15/-6 | -20 | 18 |
| 43 | EASEINQUAD | 0/-24 | 2/34 | -12/57/35 | -90/-15/-6 | -26 | 22 |
| 46 | EASEOUTCUBIC | -4/24 | 14/-32 | -99/2/1 | -12/-55/-32 | -36 | 30 |
| 54 | EASEINOUTSINE | 0/-6 | 4/8 | -81/15/6 | -90/-15/-6 | -18 | 16 |
| 66 | EASEINOUTSINE | 0/-4 | 2/6 | -81/15/6 | -90/-15/-6 | -14 | 12 |
| 83 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -36/0/21 | -36/0/-21 | 0 | 0 |
| 4 | EASEINOUTSINE | 0/0 | 0/0 | -89/21/8 | -89/-21/-8 | 0 | 0 |
| 14 | EASEINOUTSINE | 0/0 | 0/0 | -94/22/9 | -94/-22/-9 | 0 | 0 |
| 20 | EASEINOUTSINE | 0/0 | 0/0 | -94/23/9 | -94/-21/-8 | 0 | 0 |
| 24 | EASEINQUAD | 0/0 | 0/0 | -60/27/11 | -94/-21/-8 | 0 | 0 |
| 26 | EASEOUTCUBIC | 0/0 | 0/0 | -94/17/7 | -66/-29/-12 | 0 | 0 |
| 30 | EASEINOUTSINE | 0/0 | 0/0 | -94/23/9 | -94/-21/-8 | 0 | 0 |
| 33 | EASEINQUAD | 0/0 | 0/0 | -94/23/9 | -60/-27/-11 | 0 | 0 |
| 35 | EASEOUTCUBIC | 0/0 | 0/0 | -70/29/12 | -94/-17/-7 | 0 | 0 |
| 40 | EASEINOUTSINE | 0/0 | 0/0 | -94/23/9 | -94/-21/-8 | 0 | 0 |
| 43 | EASEINQUAD | 0/0 | 0/0 | -56/34/14 | -94/-21/-8 | 0 | 0 |
| 46 | EASEOUTCUBIC | 0/0 | 0/0 | -94/18/7 | -56/-31/-13 | 0 | 0 |
| 54 | EASEINOUTSINE | 0/0 | 0/0 | -94/23/9 | -94/-21/-8 | 0 | 0 |
| 66 | EASEINOUTSINE | 0/0 | 0/0 | -94/23/9 | -94/-21/-8 | 0 | 0 |
| 83 | LINEAR | 0/0 | 0/0 | -36/0/21 | -36/0/-21 | 0 | 0 |

## Everlasting Sakura Grove (`poses/everlasting_sakura_grove`)
One long stroke from low left to high right, as with a brush; then both arms go up and the trees flower (14). With each turn, every 20 ticks, the right hand sweeps from one tree over to the one across from it. In the game the sweeps go on to tick 270; if he does something else the spell runs without him.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEINQUAD | 10/-14 | 16/24 | -10/-54/-31 | 9/0/-21 | -14 | 14 |
| 9 | EASEOUTCUBIC | -14/18 | -4/-26 | -104/50/26 | 9/0/-21 | -22 | 20 |
| 14 | EASEOUTCUBIC | -20/0 | -10/0 | -94/63/48 | -94/-63/-48 | -12 | 12 |
| 20 | EASEINQUAD | -4/8 | 0/-14 | -101/32/13 | -34/0/-48 | -16 | 14 |
| 27 | EASEOUTCUBIC | 0/-12 | 6/20 | -74/37/16 | -23/0/-47 | -20 | 18 |
| 34 | EASEINOUTSINE | -2/0 | 2/0 | -92/17/7 | -28/-0/-48 | -16 | 14 |
| 40 | EASEINQUAD | -4/-8 | 0/14 | -85/49/25 | -34/0/-48 | -16 | 14 |
| 47 | EASEOUTCUBIC | 0/12 | 6/-20 | -78/-28/-11 | -23/0/-47 | -20 | 18 |
| 54 | EASEINOUTSINE | -2/0 | 2/0 | -92/17/7 | -28/-0/-48 | -16 | 14 |
| 60 | EASEINQUAD | -4/8 | 0/-14 | -101/32/13 | -34/0/-48 | -16 | 14 |
| 67 | EASEOUTCUBIC | 0/-12 | 6/20 | -74/37/16 | -23/0/-47 | -20 | 18 |
| 74 | EASEINOUTSINE | -2/0 | 2/0 | -92/17/7 | -28/-0/-48 | -16 | 14 |
| 80 | EASEINQUAD | -4/-8 | 0/14 | -85/49/25 | -34/0/-48 | -16 | 14 |
| 87 | EASEOUTCUBIC | 0/12 | 6/-20 | -78/-28/-11 | -23/0/-47 | -20 | 18 |
| 94 | EASEINOUTSINE | -2/0 | 2/0 | -92/17/7 | -28/-0/-48 | -16 | 14 |
| 100 | EASEINQUAD | -4/8 | 0/-14 | -101/32/13 | -34/0/-48 | -16 | 14 |
| 107 | EASEOUTCUBIC | 0/-12 | 6/20 | -74/37/16 | -23/0/-47 | -20 | 18 |
| 114 | EASEINOUTSINE | -2/0 | 2/0 | -92/17/7 | -28/-0/-48 | -16 | 14 |
| 120 | EASEINQUAD | -4/-8 | 0/14 | -85/49/25 | -34/0/-48 | -16 | 14 |
| 127 | EASEOUTCUBIC | 0/12 | 6/-20 | -78/-28/-11 | -23/0/-47 | -20 | 18 |
| 134 | EASEINOUTSINE | -2/0 | 2/0 | -92/17/7 | -28/-0/-48 | -16 | 14 |
| 136 | EASEINOUTSINE | -10/0 | -4/0 | -33/55/33 | -33/-55/-33 | -8 | 8 |
| 154 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 4 | EASEINQUAD | 0/0 | 0/0 | -42/-30/-13 | -35/-0/-20 | 0 | 0 |
| 9 | EASEOUTCUBIC | 0/0 | 0/0 | -82/36/16 | -35/-0/-20 | 0 | 0 |
| 14 | EASEOUTCUBIC | 0/0 | 0/0 | -81/37/16 | -81/-37/-16 | 0 | 0 |
| 20 | EASEINQUAD | 0/0 | 0/0 | -88/23/9 | -47/0/-49 | 0 | 0 |
| 27 | EASEOUTCUBIC | 0/0 | 0/0 | -81/34/14 | -41/0/-47 | 0 | 0 |
| 34 | EASEINOUTSINE | 0/0 | 0/0 | -90/15/6 | -44/0/-48 | 0 | 0 |
| 40 | EASEINQUAD | 0/0 | 0/0 | -80/39/18 | -47/0/-49 | 0 | 0 |
| 47 | EASEOUTCUBIC | 0/0 | 0/0 | -84/-25/-10 | -41/0/-47 | 0 | 0 |
| 54 | EASEINOUTSINE | 0/0 | 0/0 | -90/15/6 | -44/0/-48 | 0 | 0 |
| 60 | EASEINQUAD | 0/0 | 0/0 | -88/23/9 | -47/0/-49 | 0 | 0 |
| 67 | EASEOUTCUBIC | 0/0 | 0/0 | -81/34/14 | -41/0/-47 | 0 | 0 |
| 74 | EASEINOUTSINE | 0/0 | 0/0 | -90/15/6 | -44/0/-48 | 0 | 0 |
| 80 | EASEINQUAD | 0/0 | 0/0 | -80/39/18 | -47/0/-49 | 0 | 0 |
| 87 | EASEOUTCUBIC | 0/0 | 0/0 | -84/-25/-10 | -41/0/-47 | 0 | 0 |
| 94 | EASEINOUTSINE | 0/0 | 0/0 | -90/15/6 | -44/0/-48 | 0 | 0 |
| 100 | EASEINQUAD | 0/0 | 0/0 | -88/23/9 | -47/0/-49 | 0 | 0 |
| 107 | EASEOUTCUBIC | 0/0 | 0/0 | -81/34/14 | -41/0/-47 | 0 | 0 |
| 114 | EASEINOUTSINE | 0/0 | 0/0 | -90/15/6 | -44/0/-48 | 0 | 0 |
| 120 | EASEINQUAD | 0/0 | 0/0 | -80/39/18 | -47/0/-49 | 0 | 0 |
| 127 | EASEOUTCUBIC | 0/0 | 0/0 | -84/-25/-10 | -41/0/-47 | 0 | 0 |
| 134 | EASEINOUTSINE | 0/0 | 0/0 | -90/15/6 | -44/0/-48 | 0 | 0 |
| 136 | EASEINOUTSINE | 0/0 | 0/0 | -54/41/19 | -54/-41/-19 | 0 | 0 |
| 154 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Petal Burst (`poses/petal_burst`)
Arms crossed before the bent body like a bud (3), then arms and chest thrown wide open (5).

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 3 | EASEINQUAD | 30/0 | 30/0 | -72/-39/-17 | -72/39/17 | -20 | 10 |
| 5 | EASEOUTCUBIC | -18/0 | -14/0 | -8/69/85 | -8/-69/-85 | -20 | 20 |
| 13 | EASEINOUTSINE | -14/0 | -10/0 | -8/69/79 | -8/-69/-79 | -18 | 18 |
| 24 | EASEINOUTSINE | 4/0 | 4/0 | -11/53/30 | -11/-53/-30 | -10 | 10 |
| 42 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 3 | EASEINQUAD | 0/0 | 0/0 | -74/-34/-15 | -74/34/15 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -64/50/26 | -64/-50/-26 | 0 | 0 |
| 13 | EASEINOUTSINE | 0/0 | 0/0 | -64/50/26 | -64/-50/-26 | 0 | 0 |
| 24 | EASEINOUTSINE | 0/0 | 0/0 | -44/29/12 | -44/-29/-12 | 0 | 0 |
| 42 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Blossom Spring (`poses/blossom_spring`)
A deep crouch (1), then the right arm shoots up and the front knee with it (3). At the top (11) he opens both arms and sinks, rocking from side to side like a petal. He lands low in a step (42). In the game the landing pose waits for the real landing.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 1 | EASEINQUAD | -10/0 | 30/0 | 92/68/108 | 92/-68/-108 | -34 | 34 |
| 3 | EASEOUTCUBIC | -24/0 | -4/0 | 91/111/264 | 15/0/-16 | -44 | 10 |
| 11 | EASEINOUTSINE | -10/0 | -6/0 | 163/111/275 | -17/-69/-95 | -24 | 14 |
| 18 | EASEINOUTSINE | 10/-6 | 4/10 | 160/111/264 | -20/-69/-84 | -12 | 16 |
| 26 | EASEINOUTSINE | 10/6 | 4/-10 | 160/111/269 | -20/-69/-89 | -18 | 10 |
| 34 | EASEINOUTSINE | 12/-6 | 4/8 | 160/111/264 | -20/-69/-84 | -12 | 16 |
| 42 | EASEOUTCUBIC | 8/0 | 26/0 | 147/120/221 | -33/-60/-41 | -34 | 26 |
| 50 | EASEINOUTSINE | 4/0 | 8/0 | 166/136/201 | -14/-44/-21 | -10 | 8 |
| 64 | LINEAR | 0/0 | 0/0 | 177/180/186 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 1 | EASEINQUAD | 0/0 | 0/0 | -38/13/5 | -38/-13/-5 | 0 | 0 |
| 3 | EASEOUTCUBIC | 0/0 | 0/0 | -85/9/4 | -35/0/-15 | 0 | 0 |
| 11 | EASEINOUTSINE | 0/0 | 0/0 | -67/49/25 | -67/-49/-25 | 0 | 0 |
| 18 | EASEINOUTSINE | 0/0 | 0/0 | -66/50/26 | -66/-50/-26 | 0 | 0 |
| 26 | EASEINOUTSINE | 0/0 | 0/0 | -67/49/26 | -67/-49/-26 | 0 | 0 |
| 34 | EASEINOUTSINE | 0/0 | 0/0 | -66/50/26 | -66/-50/-26 | 0 | 0 |
| 42 | EASEOUTCUBIC | 0/0 | 0/0 | -61/45/22 | -61/-45/-22 | 0 | 0 |
| 50 | EASEINOUTSINE | 0/0 | 0/0 | -42/24/10 | -42/-24/-10 | 0 | 0 |
| 64 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Sakura Lance (`poses/sakura_lance`)
The right fist drawn back to the hip, the left hand aims (2); a deep lunge, the fist driven straight out (4). He holds it to 12; with a turn of the wrist the head of the lance opens.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | 0/-30 | 4/38 | -95/127/-30 | -95/-14/-5 | -22 | 26 |
| 4 | EASEOUTCUBIC | -6/26 | 16/-34 | -91/2/1 | 34/0/-14 | -42 | 36 |
| 12 | EASEINOUTSINE | -6/24 | 14/-30 | -90/3/1 | 34/0/-14 | -40 | 34 |
| 15 | EASEOUTCUBIC | -6/14 | 6/-18 | -99/20/8 | 34/0/-14 | -32 | 28 |
| 26 | EASEINOUTSINE | 4/4 | 2/-4 | -33/26/10 | 9/0/-21 | -14 | 12 |
| 44 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -31/0/20 | -31/0/-20 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -69/34/15 | -84/-21/-8 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -85/19/7 | -37/0/-25 | 0 | 0 |
| 12 | EASEINOUTSINE | 0/0 | 0/0 | -85/19/7 | -37/0/-25 | 0 | 0 |
| 15 | EASEOUTCUBIC | 0/0 | 0/0 | -85/20/8 | -37/0/-25 | 0 | 0 |
| 26 | EASEINOUTSINE | 0/0 | 0/0 | -43/22/9 | -34/0/-23 | 0 | 0 |
| 44 | LINEAR | 0/0 | 0/0 | -31/0/20 | -31/0/-20 | 0 | 0 |

## Petal Cyclone (`poses/petal_cyclone`)
He winds up to his left and turns once right round on his heel with both arms out (the whole body, 360 degrees, 2 to 14; only the figure turns, his view does not), then stops dead with one arm before and one behind him.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | 4/-30 | 12/60 | -44/-45/-22 | 12/-0/-54 | -16 | 16 |
| 5 | LINEAR | 0/10 | 6/-40 | -16/68/72 | -16/-68/-72 | -20 | 26 |
| 8 | LINEAR | -4/10 | 0/-30 | -8/69/88 | -8/-69/-88 | 20 | -22 |
| 11 | LINEAR | -6/10 | -2/-20 | -8/69/91 | -8/-69/-91 | -20 | 24 |
| 14 | EASEOUTCUBIC | -8/20 | -4/-24 | -67/61/42 | 39/-66/-121 | -24 | 22 |
| 24 | EASEINOUTSINE | 0/10 | 0/-12 | -30/51/27 | 6/-0/-43 | -12 | 12 |
| 42 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -59/-34/-15 | -37/0/-54 | 0 | 0 |
| 5 | LINEAR | 0/0 | 0/0 | -63/49/26 | -63/-49/-26 | 0 | 0 |
| 8 | LINEAR | 0/0 | 0/0 | -63/50/26 | -63/-50/-26 | 0 | 0 |
| 11 | LINEAR | 0/0 | 0/0 | -63/49/26 | -63/-49/-26 | 0 | 0 |
| 14 | EASEOUTCUBIC | 0/0 | 0/0 | -66/46/23 | -64/-49/-25 | 0 | 0 |
| 24 | EASEINOUTSINE | 0/0 | 0/0 | -50/36/16 | -38/-0/-42 | 0 | 0 |
| 42 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Scent of Spring (`poses/scent_of_spring`)
The twig is lifted to the face, the left hand cupped behind it; he breathes in with the chest up (8), bends forward and breathes over it (14), then looks after the scent to both sides.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEINOUTSINE | 8/0 | 4/0 | -91/-11/-4 | -61/9/3 | -6 | 6 |
| 8 | EASEINOUTSINE | -12/0 | -10/0 | -109/-14/-5 | -84/11/4 | -8 | 8 |
| 14 | EASEOUTCUBIC | 10/0 | 12/0 | -99/-5/-2 | -79/-24/-10 | -14 | 12 |
| 28 | EASEINOUTSINE | 0/10 | 2/-10 | -98/11/4 | -30/0/-63 | -10 | 10 |
| 48 | EASEINOUTSINE | -2/-12 | 0/10 | -93/18/7 | -27/-0/-55 | -10 | 10 |
| 60 | EASEINOUTSINE | 6/0 | 4/0 | -45/22/9 | 9/0/-21 | -6 | 6 |
| 70 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -31/0/20 | -31/0/-20 | 0 | 0 |
| 4 | EASEINOUTSINE | 0/0 | 0/0 | -74/26/11 | -67/-26/-11 | 0 | 0 |
| 8 | EASEINOUTSINE | 0/0 | 0/0 | -73/27/11 | -73/-27/-11 | 0 | 0 |
| 14 | EASEOUTCUBIC | 0/0 | 0/0 | -76/23/9 | -76/-23/-9 | 0 | 0 |
| 28 | EASEINOUTSINE | 0/0 | 0/0 | -75/25/10 | -43/0/-66 | 0 | 0 |
| 48 | EASEINOUTSINE | 0/0 | 0/0 | -74/26/11 | -42/-0/-56 | 0 | 0 |
| 60 | EASEINOUTSINE | 0/0 | 0/0 | -57/24/10 | -34/0/-23 | 0 | 0 |
| 70 | LINEAR | 0/0 | 0/0 | -31/0/20 | -31/0/-20 | 0 | 0 |

## Falling Petal Rain (`poses/falling_petal_rain`)
The arm wipes from left to right high over his head, as one wets paper with a broad brush (3 to 8), then falls and points at the place (10). Every 18 ticks he lifts it and brings it down again.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 3 | EASEINQUAD | -14/-8 | -4/24 | -61/-69/-85 | 9/0/-21 | -12 | 14 |
| 8 | EASEOUTCUBIC | -20/10 | -6/-20 | -104/63/46 | 9/0/-21 | -18 | 18 |
| 10 | EASEOUTCUBIC | 4/6 | 16/-8 | -84/7/3 | 34/0/-14 | -26 | 22 |
| 24 | EASEINQUAD | -12/2 | -2/-4 | -134/35/15 | 9/0/-21 | -18 | 16 |
| 28 | EASEOUTCUBIC | 2/6 | 12/-8 | -85/6/2 | 34/0/-14 | -24 | 20 |
| 42 | EASEINQUAD | -12/2 | -2/-4 | -134/35/15 | 9/0/-21 | -18 | 16 |
| 46 | EASEOUTCUBIC | 2/6 | 12/-8 | -85/6/2 | 34/0/-14 | -24 | 20 |
| 60 | EASEINQUAD | -12/2 | -2/-4 | -134/35/15 | 9/0/-21 | -18 | 16 |
| 64 | EASEOUTCUBIC | 2/6 | 12/-8 | -85/6/2 | 34/0/-14 | -24 | 20 |
| 78 | EASEINQUAD | -12/2 | -2/-4 | -134/35/15 | 9/0/-21 | -18 | 16 |
| 82 | EASEOUTCUBIC | 2/6 | 12/-8 | -85/6/2 | 34/0/-14 | -24 | 20 |
| 96 | EASEINOUTSINE | 2/2 | 2/-6 | -40/39/17 | 9/0/-21 | -12 | 12 |
| 114 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINQUAD | 0/0 | 0/0 | -32/0/13 | -32/-0/-13 | 0 | 0 |
| 3 | EASEINQUAD | 0/0 | 0/0 | -89/20/8 | -35/-0/-20 | 0 | 0 |
| 8 | EASEOUTCUBIC | 0/0 | 0/0 | -85/30/13 | -35/-0/-20 | 0 | 0 |
| 10 | EASEOUTCUBIC | 0/0 | 0/0 | -88/13/5 | -39/0/-17 | 0 | 0 |
| 24 | EASEINQUAD | 0/0 | 0/0 | -89/20/8 | -35/-0/-20 | 0 | 0 |
| 28 | EASEOUTCUBIC | 0/0 | 0/0 | -89/13/5 | -39/0/-17 | 0 | 0 |
| 42 | EASEINQUAD | 0/0 | 0/0 | -89/20/8 | -35/-0/-20 | 0 | 0 |
| 46 | EASEOUTCUBIC | 0/0 | 0/0 | -89/13/5 | -39/0/-17 | 0 | 0 |
| 60 | EASEINQUAD | 0/0 | 0/0 | -89/20/8 | -35/-0/-20 | 0 | 0 |
| 64 | EASEOUTCUBIC | 0/0 | 0/0 | -89/13/5 | -39/0/-17 | 0 | 0 |
| 78 | EASEINQUAD | 0/0 | 0/0 | -89/20/8 | -35/-0/-20 | 0 | 0 |
| 82 | EASEOUTCUBIC | 0/0 | 0/0 | -89/13/5 | -39/0/-17 | 0 | 0 |
| 96 | EASEINOUTSINE | 0/0 | 0/0 | -51/30/13 | -35/-0/-20 | 0 | 0 |
| 114 | LINEAR | 0/0 | 0/0 | -32/0/13 | -32/-0/-13 | 0 | 0 |

## Ten Thousand Petals (`poses/ultimate_cherryblossom`)
A low bow, the hands over the ground (10 to 34). The arms rise wide and slowly, the two waves with them (34 to 128), until he leans back under his raised hands. At 140 he claps before him with a long step; twice more at 150 and 160 for the second and third surge. Then he stands with open arms and looks up into the falling petals. A longer wind-up only stretches 34 to 128.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 10 | EASEINOUTSINE | 26/0 | 24/0 | -20/25/10 | -20/-25/-10 | -10 | 10 |
| 34 | EASEINOUTSINE | 16/0 | 18/0 | -25/34/15 | -25/-34/-15 | -14 | 14 |
| 70 | EASEINOUTSINE | -6/0 | 0/0 | -37/65/53 | -37/-65/-53 | -18 | 18 |
| 108 | EASEINOUTSINE | -26/0 | -14/0 | -12/60/139 | -12/-60/-139 | -22 | 22 |
| 128 | EASEINOUTSINE | -30/0 | -18/0 | -3/46/158 | -3/-46/-158 | -24 | 24 |
| 134 | EASEINQUAD | -32/0 | -24/0 | 13/48/155 | 13/-48/-155 | -28 | 22 |
| 140 | EASEOUTCUBIC | 6/0 | 26/0 | 92/189/176 | 92/-189/-176 | -42 | 32 |
| 147 | EASEINOUTSINE | -2/0 | 6/0 | 87/156/190 | 87/-156/-190 | -34 | 28 |
| 150 | EASEOUTCUBIC | 2/0 | 18/0 | 93/186/178 | 93/-186/-178 | -38 | 30 |
| 157 | EASEINOUTSINE | -2/0 | 4/0 | 87/156/190 | 87/-156/-190 | -32 | 26 |
| 160 | EASEOUTCUBIC | 0/0 | 14/0 | 94/168/185 | 94/-168/-185 | -34 | 28 |
| 176 | EASEINOUTSINE | -22/0 | -6/0 | 142/126/211 | 142/-126/-211 | -16 | 14 |
| 190 | EASEINOUTSINE | -14/0 | -2/0 | 158/138/200 | 158/-138/-200 | -10 | 10 |
| 204 | LINEAR | 0/0 | 0/0 | 177/180/186 | 177/-180/-186 | 0 | 0 |

His own view:

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 10 | EASEINOUTSINE | 0/0 | 0/0 | -37/16/6 | -37/-16/-6 | 0 | 0 |
| 34 | EASEINOUTSINE | 0/0 | 0/0 | -40/23/9 | -40/-23/-9 | 0 | 0 |
| 70 | EASEINOUTSINE | 0/0 | 0/0 | -70/51/27 | -70/-51/-27 | 0 | 0 |
| 108 | EASEINOUTSINE | 0/0 | 0/0 | -84/35/15 | -84/-35/-15 | 0 | 0 |
| 128 | EASEINOUTSINE | 0/0 | 0/0 | -89/26/10 | -89/-26/-10 | 0 | 0 |
| 134 | EASEINQUAD | 0/0 | 0/0 | -82/38/17 | -82/-38/-17 | 0 | 0 |
| 140 | EASEOUTCUBIC | 0/0 | 0/0 | -92/-8/-3 | -92/8/3 | 0 | 0 |
| 147 | EASEINOUTSINE | 0/0 | 0/0 | -90/21/8 | -90/-21/-8 | 0 | 0 |
| 150 | EASEOUTCUBIC | 0/0 | 0/0 | -92/-5/-2 | -92/5/2 | 0 | 0 |
| 157 | EASEINOUTSINE | 0/0 | 0/0 | -90/21/8 | -90/-21/-8 | 0 | 0 |
| 160 | EASEOUTCUBIC | 0/0 | 0/0 | -91/11/4 | -91/-11/-4 | 0 | 0 |
| 176 | EASEINOUTSINE | 0/0 | 0/0 | -57/42/20 | -57/-42/-20 | 0 | 0 |
| 190 | EASEINOUTSINE | 0/0 | 0/0 | -44/27/11 | -44/-27/-11 | 0 | 0 |
| 204 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
