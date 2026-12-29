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

## Forearm Blades
`poses/forearm_blades.json`. Both arms crossed before the chest, torn apart in an X (ticks 6 to 8), then low and open, ready.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINOUTSINE | 12/0 | 10/0 | -88/-35/-18 | -88/35/18 | -8 | 8 |
| 5 | EASEINQUAD | -14/0 | 26/0 | -80/-38/-20 | -80/38/20 | -22 | 20 |
| 6 | LINEAR | -6/0 | 10/0 | -83/3/-66 | -83/-3/66 | -28 | 24 |
| 7 | EASEOUTCUBIC | 14/0 | -10/0 | -167/1/-69 | -167/-1/69 | -32 | 28 |
| 12 | EASEINOUTSINE | 12/0 | -8/0 | -173/0/-69 | -173/-0/69 | -32 | 28 |
| 20 | EASEINOUTSINE | -14/12 | 18/0 | -14/0/30 | -14/0/-30 | -26 | 24 |
| 40 | EASEINOUTSINE | -12/10 | 16/0 | -14/0/30 | -14/0/-30 | -24 | 22 |
| 52 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/forearm_blades_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 2 | EASEINOUTSINE | 0/0 | 0/0 | -89/-21/-10 | -89/21/10 | 0 | 0 |
| 5 | EASEINQUAD | 0/0 | 0/0 | -89/-21/-10 | -89/21/10 | 0 | 0 |
| 6 | LINEAR | 0/0 | 0/0 | -85/-1/-66 | -85/1/66 | 0 | 0 |
| 7 | EASEOUTCUBIC | 0/0 | 0/0 | -131/9/-76 | -131/-9/76 | 0 | 0 |
| 13 | EASEINOUTSINE | 0/0 | 0/0 | -128/9/-75 | -128/-9/75 | 0 | 0 |
| 22 | EASEINOUTSINE | 0/0 | 0/0 | -75/10/16 | -75/-10/-16 | 0 | 0 |
| 40 | EASEINOUTSINE | 0/0 | 0/0 | -74/9/16 | -74/-9/-16 | 0 | 0 |
| 52 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Adaptive Edge
`poses/adaptive_edge.json`. Right, left, right on the same spot; the third stroke has the whole body in it.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | LINEAR | -10/16 | 16/-21 | -18/1/-59 | -41/-11/-23 | -22 | 20 |
| 3 | LINEAR | -6/0 | 10/0 | -88/3/-61 | -41/-11/-23 | -26 | 24 |
| 4 | EASEOUTCUBIC | 0/-16 | 4/21 | -161/1/-64 | -41/-11/-23 | -28 | 26 |
| 7 | LINEAR | -10/-16 | 16/22 | -41/11/23 | -18/-1/63 | -22 | 20 |
| 8 | LINEAR | -6/0 | 10/0 | -41/11/23 | -89/-3/66 | -29 | 24 |
| 9 | EASEOUTCUBIC | 0/16 | 4/-22 | -41/11/23 | -161/-1/69 | -31 | 26 |
| 12 | LINEAR | -10/9 | 16/-12 | -19/1/-148 | -41/-11/-23 | -22 | 20 |
| 13 | LINEAR | -6/0 | 10/0 | -93/2/-150 | -41/-11/-23 | -32 | 24 |
| 14 | EASEOUTCUBIC | 0/-9 | 4/12 | -163/1/-152 | -41/-11/-23 | -34 | 26 |
| 22 | EASEINOUTSINE | -14/-12 | 20/16 | -168/0/-152 | -80/-24/-8 | -32 | 28 |
| 36 | LINEAR | 0/0 | 0/0 | -183/180/-174 | -3/-0/-6 | 0 | 0 |

His own view, `poses/adaptive_edge_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | LINEAR | 0/0 | 0/0 | -56/13/-16 | -48/-10/-21 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -88/7/-61 | -48/-10/-21 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -139/9/-92 | -48/-10/-21 | 0 | 0 |
| 7 | LINEAR | 0/0 | 0/0 | -48/10/21 | -61/-13/20 | 0 | 0 |
| 8 | LINEAR | 0/0 | 0/0 | -48/10/21 | -88/-7/66 | 0 | 0 |
| 9 | EASEOUTCUBIC | 0/0 | 0/0 | -48/10/21 | -141/-8/92 | 0 | 0 |
| 12 | LINEAR | 0/0 | 0/0 | -98/8/-124 | -48/-10/-21 | 0 | 0 |
| 13 | LINEAR | 0/0 | 0/0 | -97/2/-150 | -48/-10/-21 | 0 | 0 |
| 14 | EASEOUTCUBIC | 0/0 | 0/0 | -146/1/-153 | -48/-10/-21 | 0 | 0 |
| 22 | EASEINOUTSINE | 0/0 | 0/0 | -147/1/-153 | -79/-20/-7 | 0 | 0 |
| 36 | LINEAR | 0/0 | 0/0 | -213/180/-175 | -33/-0/-5 | 0 | 0 |

## Ripper Dash
`poses/ripper_dash.json`. Low, both arms spread like the legs of a mantis; they shut before the chest while running past, then open again.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINOUTSINE | -28/0 | 34/0 | 39/-0/59 | 39/0/-59 | -44 | 30 |
| 3 | EASEINQUAD | -34/0 | 40/0 | 39/-0/59 | 39/0/-59 | -20 | 50 |
| 4 | LINEAR | -36/0 | 44/0 | -6/-0/87 | -6/0/-87 | 40 | -40 |
| 5 | LINEAR | -34/0 | 40/0 | -27/0/87 | -27/-0/-87 | -50 | 40 |
| 6 | EASEOUTCUBIC | -24/0 | 30/0 | -105/-6/90 | -105/6/-90 | -52 | 42 |
| 9 | EASEINOUTSINE | -18/0 | 24/0 | 39/-0/59 | 39/0/-59 | -50 | 44 |
| 18 | EASEINOUTSINE | -12/0 | 18/0 | 39/-0/59 | 39/0/-59 | -40 | 36 |
| 32 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/ripper_dash_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 2 | EASEINOUTSINE | 0/0 | 0/0 | -48/-0/70 | -48/0/-70 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -49/0/83 | -49/0/-83 | 0 | 0 |
| 5 | LINEAR | 0/0 | 0/0 | -82/-7/90 | -82/7/-90 | 0 | 0 |
| 6 | EASEINOUTSINE | 0/0 | 0/0 | -85/-28/90 | -85/28/-90 | 0 | 0 |
| 12 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 32 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Final Slash
`poses/final_slash.json`. Both arms wide out, held, then shut in front of the chest with the back thrown forward.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEINQUAD | 14/0 | -16/0 | 20/-3/98 | 20/3/-98 | -14 | 22 |
| 5 | LINEAR | 8/0 | -8/0 | -19/-1/98 | -19/1/-98 | -26 | 24 |
| 6 | LINEAR | -10/0 | 14/0 | -79/-3/101 | -79/3/-101 | -36 | 26 |
| 7 | EASEOUTCUBIC | -22/0 | 30/0 | -134/-2/104 | -134/2/-104 | -46 | 32 |
| 18 | EASEINOUTSINE | -20/0 | 28/0 | -136/-2/104 | -136/2/-104 | -44 | 32 |
| 26 | EASEINOUTSINE | -12/0 | 18/0 | -14/0/30 | -14/0/-30 | -30 | 26 |
| 40 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/final_slash_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 4 | EASEINQUAD | 0/0 | 0/0 | -36/12/61 | -36/-12/-61 | 0 | 0 |
| 5 | LINEAR | 0/0 | 0/0 | -36/-8/75 | -36/8/-75 | 0 | 0 |
| 6 | LINEAR | 0/0 | 0/0 | -83/-18/98 | -83/18/-98 | 0 | 0 |
| 7 | EASEOUTCUBIC | 0/0 | 0/0 | -107/-17/118 | -107/17/-118 | 0 | 0 |
| 18 | EASEINOUTSINE | 0/0 | 0/0 | -108/-17/120 | -108/17/-120 | 0 | 0 |
| 26 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/29 | -34/0/-29 | 0 | 0 |
| 40 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Rending Cut
`poses/rending_cut.json`. The right arm from above the head down across to the left hip.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | 2/-14 | -4/20 | -16/-1/136 | -3/-0/-6 | -8 | 10 |
| 3 | LINEAR | -4/0 | 6/0 | -93/-2/139 | -3/-0/-6 | -16 | 14 |
| 4 | EASEOUTCUBIC | -8/16 | 12/-22 | -162/-1/141 | -3/-0/-6 | -20 | 16 |
| 9 | EASEINOUTSINE | -6/14 | 10/-18 | -165/-1/141 | -3/-0/-6 | -18 | 16 |
| 18 | LINEAR | 0/0 | 0/0 | -183/-180/186 | -3/-0/-6 | 0 | 0 |

His own view, `poses/rending_cut_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -49/-9/104 | -33/-0/-5 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -89/1/139 | -33/-0/-5 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -141/-5/153 | -33/-0/-5 | 0 | 0 |
| 9 | EASEINOUTSINE | 0/0 | 0/0 | -142/-4/154 | -33/-0/-5 | 0 | 0 |
| 18 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Cross Slash
`poses/cross_slash.json`. Right arm up and out, then the left arm up and out.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -6/18 | 10/-24 | -15/1/-52 | -3/-0/-6 | -10 | 12 |
| 3 | LINEAR | -4/0 | 6/0 | -88/3/-54 | -3/-0/-6 | -18 | 16 |
| 4 | LINEAR | 0/-18 | 0/24 | -161/1/-57 | -41/-11/-23 | -20 | 18 |
| 5 | EASEINQUAD | -4/-20 | 8/26 | -167/1/-57 | -15/-1/52 | -20 | 18 |
| 6 | LINEAR | -4/0 | 6/0 | -167/0/-57 | -88/-3/54 | -24 | 20 |
| 7 | EASEOUTCUBIC | 0/16 | 0/-22 | -167/0/-57 | -161/-1/57 | -26 | 22 |
| 14 | EASEINOUTSINE | 0/6 | 0/-8 | -167/0/-57 | -167/-1/57 | -24 | 20 |
| 26 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/cross_slash_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -44/5/-34 | -33/-0/-5 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -91/-1/-54 | -33/-0/-5 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -137/8/-79 | -48/-10/-21 | 0 | 0 |
| 5 | EASEINQUAD | 0/0 | 0/0 | -138/6/-81 | -44/-5/34 | 0 | 0 |
| 6 | LINEAR | 0/0 | 0/0 | -139/5/-83 | -91/1/54 | 0 | 0 |
| 7 | EASEOUTCUBIC | 0/0 | 0/0 | -139/5/-83 | -137/-8/79 | 0 | 0 |
| 14 | EASEINOUTSINE | 0/0 | 0/0 | -139/5/-83 | -138/-6/81 | 0 | 0 |
| 26 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Razor Flurry
`poses/razor_flurry.json`. Two turns on the spot (the whole body: HqSlash.flurry), arms out at two heights.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -8/8 | 12/-10 | -57/11/-90 | -45/-24/90 | -10 | 10 |
| 3 | LINEAR | -4/0 | 6/0 | -6/-0/87 | -185/-0/109 | -22 | 18 |
| 11 | EASEINOUTSINE | -4/0 | 6/0 | -6/-0/87 | -185/-0/109 | -24 | 22 |
| 16 | EASEINOUTSINE | -6/0 | 10/0 | -14/0/30 | -194/180/150 | -22 | 20 |
| 26 | LINEAR | 0/0 | 0/0 | -3/0/6 | -183/180/174 | 0 | 0 |

His own view, `poses/razor_flurry_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -49/0/83 | -110/10/-90 | 0 | 0 |
| 5 | LINEAR | 0/0 | 0/0 | -108/-1/90 | -50/10/-90 | 0 | 0 |
| 7 | LINEAR | 0/0 | 0/0 | -45/-3/83 | -102/5/-90 | 0 | 0 |
| 9 | LINEAR | 0/0 | 0/0 | -105/-1/90 | -50/10/-90 | 0 | 0 |
| 13 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 26 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Edge Guard
`poses/edge_guard.json`. Both forearms up before the face; at the blow both are thrown open.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 3 | EASEOUTCUBIC | -4/0 | 8/0 | -48/11/-153 | -53/-13/151 | -16 | 16 |
| 15 | LINEAR | -6/0 | 10/0 | -48/11/-153 | -53/-13/151 | -18 | 18 |
| 16 | LINEAR | 4/0 | -4/0 | -48/11/-153 | -53/-13/151 | -10 | 26 |
| 17 | LINEAR | 0/0 | 4/0 | -131/-14/-73 | -131/10/73 | -22 | 24 |
| 20 | EASEINOUTSINE | -4/0 | 8/0 | -131/-14/-73 | -131/10/73 | -26 | 22 |
| 28 | EASEINOUTSINE | -6/0 | 10/0 | -48/11/-153 | -53/-13/151 | -18 | 18 |
| 40 | EASEINOUTSINE | -6/0 | 10/0 | -48/11/-153 | -53/-13/151 | -18 | 18 |
| 50 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/edge_guard_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 3 | EASEOUTCUBIC | 0/0 | 0/0 | -91/-20/-27 | -86/18/25 | 0 | 0 |
| 15 | LINEAR | 0/0 | 0/0 | -91/-20/-27 | -86/18/25 | 0 | 0 |
| 17 | EASEINOUTSINE | 0/0 | 0/0 | -123/9/-73 | -122/-11/73 | 0 | 0 |
| 20 | EASEINOUTSINE | 0/0 | 0/0 | -123/9/-73 | -122/-11/73 | 0 | 0 |
| 28 | EASEINOUTSINE | 0/0 | 0/0 | -91/-20/-27 | -86/18/25 | 0 | 0 |
| 40 | EASEINOUTSINE | 0/0 | 0/0 | -91/-20/-27 | -86/18/25 | 0 | 0 |
| 50 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Crescent Salvo
`poses/crescent_salvo.json`. One wide level swing of the right arm from the left to the right.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -8/28 | 12/-36 | -7/0/-82 | -3/-0/-6 | -10 | 14 |
| 4 | LINEAR | -4/0 | 6/0 | -90/3/-85 | -3/-0/-6 | -20 | 18 |
| 6 | EASEOUTCUBIC | 0/-24 | -2/32 | -167/1/-89 | 34/10/-26 | -24 | 22 |
| 14 | EASEINOUTSINE | 0/-22 | -2/28 | -167/1/-89 | 34/10/-26 | -22 | 20 |
| 24 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/crescent_salvo_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -63/1/-80 | -33/-0/-5 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -90/-1/-85 | -33/-0/-5 | 0 | 0 |
| 6 | EASEOUTCUBIC | 0/0 | 0/0 | -144/0/-87 | -41/16/-45 | 0 | 0 |
| 14 | EASEINOUTSINE | 0/0 | 0/0 | -144/0/-87 | -41/16/-45 | 0 | 0 |
| 24 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Severing Line
`poses/severing_line.json`. The right arm straight up, straight down, the back goes with it.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 3 | EASEINQUAD | 6/0 | -10/0 | -9/-1/177 | -21/-0/-41 | -8 | 14 |
| 4 | LINEAR | -6/0 | 8/0 | -87/0/180 | 12/0/-32 | -24 | 18 |
| 5 | EASEOUTCUBIC | -18/0 | 24/0 | -153/0/180 | 32/0/-30 | -34 | 26 |
| 13 | EASEINOUTSINE | -16/0 | 22/0 | -153/0/180 | 32/0/-30 | -32 | 26 |
| 24 | LINEAR | 0/0 | 0/0 | -183/180/186 | -3/-0/-6 | 0 | 0 |

His own view, `poses/severing_line_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 3 | EASEINQUAD | 0/0 | 0/0 | -79/-10/180 | -34/-0/-6 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -88/-1/180 | -34/-0/-6 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -116/0/180 | -34/-0/-6 | 0 | 0 |
| 13 | EASEINOUTSINE | 0/0 | 0/0 | -119/0/180 | -34/-0/-6 | 0 | 0 |
| 24 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
