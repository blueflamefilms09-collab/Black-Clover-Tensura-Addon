# Body moves, tick by tick

Degrees, pivots of the plain player model. p = pitch, y = yaw, r = roll. The front of the arm always looks the way the blade goes.

## Slash Wave
`poses/slash_wave.json`. Crouched, right arm crossed deep to the left; torn up and out to the right (ticks 2 to 5), the back goes with it, the left arm is thrown behind.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -12/38 | 18/-46 | -1/0/-58 | -17/0/-39 | -10 | 18 |
| 3 | LINEAR | -10/24 | 14/-28 | -32/2/-59 | -6/0/-37 | -22 | 22 |
| 4 | LINEAR | -4/-6 | 4/8 | -109/3/-62 | 34/10/-26 | -32 | 28 |
| 5 | EASEOUTCUBIC | 0/-28 | -6/34 | -164/1/-64 | 34/10/-26 | -36 | 30 |
| 7 | EASEINOUTSINE | 2/-38 | -8/44 | -188/-0/-64 | 34/10/-26 | -36 | 30 |
| 15 | EASEINOUTSINE | 0/-34 | -4/38 | -183/-0/-64 | 34/10/-26 | -32 | 28 |
| 24 | LINEAR | 0/0 | 0/0 | -363/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/slash_wave_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -48/5/-39 | -57/-4/-9 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -54/8/-51 | -57/-4/-9 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -99/2/-62 | -57/-4/-9 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -129/10/-73 | -34/-0/-6 | 0 | 0 |
| 7 | EASEINOUTSINE | 0/0 | 0/0 | -137/9/-78 | -34/-0/-6 | 0 | 0 |
| 14 | EASEINOUTSINE | 0/0 | 0/0 | -136/10/-77 | -34/-0/-6 | 0 | 0 |
| 24 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Death Scythe
`poses/death_scythe.json`. Turns his back in, then one full turn to the left with the right arm stretched out (the whole body: HqSlash.whirl), lands low with the feet apart.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -16/-20 | 22/26 | 33/10/73 | -102/43/-74 | -18 | 26 |
| 4 | LINEAR | -10/0 | 14/0 | -6/0/88 | -8/180/-76 | -34 | 22 |
| 9 | EASEINOUTSINE | -8/0 | 10/0 | -6/0/88 | -8/180/-76 | -34 | 30 |
| 11 | EASEINOUTSINE | -12/16 | 20/-20 | -26/-5/80 | -8/180/-76 | -40 | 32 |
| 19 | EASEINOUTSINE | -10/12 | 16/-14 | -27/-7/74 | -8/180/-61 | -34 | 28 |
| 30 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/death_scythe_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 2 | LINEAR | 0/0 | 0/0 | -39/-4/96 | -34/-0/-6 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -39/-3/95 | -34/-0/-6 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -36/1/92 | -34/-0/-6 | 0 | 0 |
| 5 | LINEAR | 0/0 | 0/0 | -82/2/90 | -34/-0/-6 | 0 | 0 |
| 6 | EASEINOUTSINE | 0/0 | 0/0 | -103/-53/90 | -34/-0/-6 | 0 | 0 |
| 8 | EASEINOUTSINE | 0/0 | 0/0 | -41/-39/59 | -34/-0/-6 | 0 | 0 |
| 10 | EASEINOUTSINE | 0/0 | 0/0 | -41/-12/82 | -34/-0/-6 | 0 | 0 |
| 19 | EASEINOUTSINE | 0/0 | 0/0 | -41/-12/82 | -34/-0/-6 | 0 | 0 |
| 30 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Death Scythe: Lunatic Slash
`poses/lunatic_slash.json`. Right and left arm by turns, ten cuts in ticks 2 to 20, no two the same way; ends bent forward with both blades down.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 1 | LINEAR | -10/16 | 17/-22 | -18/1/-61 | -18/-1/64 | -30 | 24 |
| 2 | LINEAR | -10/0 | 14/0 | -89/3/-64 | -18/-1/64 | -24 | 24 |
| 3 | LINEAR | -10/-17 | 17/22 | -161/1/-67 | -18/-1/64 | -24 | 24 |
| 4 | LINEAR | -10/0 | 14/0 | -161/1/-67 | -89/-3/67 | -30 | 24 |
| 5 | LINEAR | -10/-15 | 10/20 | -199/181/-61 | -161/-1/70 | -30 | 24 |
| 6 | LINEAR | -10/0 | 14/0 | -272/183/-58 | -161/-1/70 | -24 | 24 |
| 7 | LINEAR | -10/15 | 9/-20 | -342/181/-56 | -199/-181/58 | -24 | 24 |
| 8 | LINEAR | -10/0 | 14/0 | -342/181/-56 | -272/-183/56 | -30 | 24 |
| 9 | LINEAR | -10/18 | 15/-24 | -378/1/-78 | -342/-181/53 | -30 | 24 |
| 10 | LINEAR | -10/0 | 14/0 | -449/3/-81 | -342/-181/53 | -24 | 24 |
| 11 | LINEAR | -10/-17 | 12/23 | -521/1/-85 | -379/-1/104 | -24 | 24 |
| 12 | LINEAR | -10/0 | 14/0 | -521/1/-85 | -451/-3/107 | -30 | 24 |
| 13 | LINEAR | -10/-16 | 18/21 | -558/181/-121 | -522/-1/110 | -30 | 24 |
| 14 | LINEAR | -10/0 | 14/0 | -628/183/-119 | -522/-1/110 | -24 | 24 |
| 15 | LINEAR | -10/16 | 18/-21 | -701/181/-116 | -558/-181/121 | -24 | 24 |
| 16 | LINEAR | -10/0 | 14/0 | -701/181/-116 | -628/-183/119 | -30 | 24 |
| 17 | LINEAR | -10/13 | 9/-18 | -739/361/-130 | -701/-181/116 | -30 | 24 |
| 18 | LINEAR | -10/0 | 14/0 | -812/363/-133 | -701/-181/116 | -24 | 24 |
| 19 | LINEAR | -10/-13 | 9/18 | -882/361/-135 | -739/-361/130 | -24 | 24 |
| 20 | LINEAR | -10/0 | 14/0 | -882/361/-135 | -812/-363/133 | -30 | 24 |
| 21 | LINEAR | -10/13 | 19/-18 | -882/361/-135 | -882/-361/135 | -30 | 24 |
| 23 | EASEINOUTSINE | -22/0 | 30/0 | -893/360/-135 | -893/-360/135 | -40 | 34 |
| 34 | EASEINOUTSINE | -22/0 | 30/0 | -893/360/-135 | -893/-360/135 | -40 | 34 |
| 44 | LINEAR | 0/0 | 0/0 | -903/540/-174 | -903/-540/174 | 0 | 0 |

His own view, `poses/lunatic_slash_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 1 | LINEAR | 0/0 | 0/0 | -51/6/-45 | -53/-6/49 | 0 | 0 |
| 2 | LINEAR | 0/0 | 0/0 | -90/-1/-64 | -53/-6/49 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -140/6/-82 | -53/-6/49 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -140/6/-82 | -90/1/67 | 0 | 0 |
| 5 | LINEAR | 0/0 | 0/0 | -221/-173/-80 | -141/-5/83 | 0 | 0 |
| 6 | LINEAR | 0/0 | 0/0 | -269/-181/-58 | -141/-5/83 | 0 | 0 |
| 7 | LINEAR | 0/0 | 0/0 | -313/-174/-39 | -222/172/80 | 0 | 0 |
| 8 | LINEAR | 0/0 | 0/0 | -313/-174/-39 | -269/181/56 | 0 | 0 |
| 9 | LINEAR | 0/0 | 0/0 | -242/-183/107 | -315/174/36 | 0 | 0 |
| 10 | LINEAR | 0/0 | 0/0 | -270/-179/99 | -315/174/36 | 0 | 0 |
| 11 | LINEAR | 0/0 | 0/0 | -323/-182/94 | -243/182/-79 | 0 | 0 |
| 12 | LINEAR | 0/0 | 0/0 | -323/-182/94 | -270/179/-73 | 0 | 0 |
| 13 | LINEAR | 0/0 | 0/0 | -216/-179/239 | -324/180/-72 | 0 | 0 |
| 14 | LINEAR | 0/0 | 0/0 | -271/-181/241 | -324/180/-72 | 0 | 0 |
| 15 | LINEAR | 0/0 | 0/0 | -296/-176/254 | -396/1/-59 | 0 | 0 |
| 16 | LINEAR | 0/0 | 0/0 | -296/-176/254 | -451/-1/-61 | 0 | 0 |
| 17 | LINEAR | 0/0 | 0/0 | -244/-187/428 | -476/4/-74 | 0 | 0 |
| 18 | LINEAR | 0/0 | 0/0 | -269/-179/407 | -476/4/-74 | 0 | 0 |
| 19 | LINEAR | 0/0 | 0/0 | -325/-181/404 | -424/-7/-248 | 0 | 0 |
| 20 | LINEAR | 0/0 | 0/0 | -325/-181/404 | -449/1/-227 | 0 | 0 |
| 21 | LINEAR | 0/0 | 0/0 | -325/-181/404 | -505/-1/-224 | 0 | 0 |
| 24 | EASEINOUTSINE | 0/0 | 0/0 | -265/-190/562 | -445/-10/-382 | 0 | 0 |
| 34 | EASEINOUTSINE | 0/0 | 0/0 | -265/-190/562 | -445/-10/-382 | 0 | 0 |
| 44 | LINEAR | 0/0 | 0/0 | -214/-180/546 | -394/-0/-366 | 0 | 0 |
