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
