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

## Blade Cyclone
`poses/blade_cyclone.json`. Three turns on the heel (the whole body, `HqSlash.whirl` for this page), both arms out, the right a little higher; at the end the arms fall and he stands low.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -10/-14 | 14/20 | -39/24/-90 | -47/-32/90 | -12 | 12 |
| 3 | LINEAR | -2/0 | 4/0 | -6/0/-269 | -185/0/107 | -20 | 18 |
| 9 | LINEAR | 0/0 | 0/0 | -5/0/-253 | -186/-0/87 | -18 | 22 |
| 15 | EASEINOUTSINE | 4/0 | -4/0 | -5/-0/-246 | -185/0/73 | -24 | 24 |
| 22 | EASEINOUTSINE | -6/0 | 10/0 | -14/0/-330 | -194/180/150 | -22 | 20 |
| 32 | LINEAR | 0/0 | 0/0 | -3/0/-354 | -183/180/174 | 0 | 0 |

His own view, `poses/blade_cyclone_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -49/0/83 | -109/14/-90 | 0 | 0 |
| 6 | LINEAR | 0/0 | 0/0 | -105/2/90 | -50/10/-90 | 0 | 0 |
| 9 | LINEAR | 0/0 | 0/0 | -46/1/92 | -102/1/-90 | 0 | 0 |
| 12 | LINEAR | 0/0 | 0/0 | -102/3/90 | -50/-3/-90 | 0 | 0 |
| 17 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 32 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Hamstring Cut
`poses/hamstring_cut.json`. A deep lunge: the trunk goes down over the front leg, the right arm sweeps flat from the right to the left, a hand over the ground, and he comes up again.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 3 | EASEINQUAD | -24/-18 | 30/26 | -3/-0/65 | -17/-0/-43 | -58 | 34 |
| 4 | LINEAR | -28/0 | 34/0 | -85/-35/90 | 6/-0/-53 | -62 | 38 |
| 5 | EASEOUTCUBIC | -26/22 | 32/-28 | -153/-16/118 | 24/0/-56 | -64 | 40 |
| 14 | EASEINOUTSINE | -24/20 | 30/-24 | -156/-16/118 | 24/0/-56 | -60 | 38 |
| 26 | LINEAR | 0/0 | 0/0 | -183/-180/186 | -3/-0/-6 | 0 | 0 |

His own view, `poses/hamstring_cut_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 3 | EASEINQUAD | 0/0 | 0/0 | -34/0/65 | -36/0/-42 | 0 | 0 |
| 4 | LINEAR | 0/0 | 0/0 | -85/-31/90 | -35/0/-53 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -129/-20/125 | -38/0/-57 | 0 | 0 |
| 9 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 26 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Parrying Blades
`poses/parrying_blades.json`. A loose guard, both blades forward; each shot is met with one short flick, right and left by turns.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | LINEAR | -6/0 | 10/0 | -71/-20/-58 | -71/20/58 | -12 | 12 |
| 4 | EASEOUTCUBIC | 0/0 | 2/0 | -124/56/-58 | -124/-56/58 | -20 | 18 |
| 6 | EASEINQUAD | -4/-9 | 6/-3 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 7 | LINEAR | -6/-9 | 8/-5 | -42/19/18 | -34/-17/-53 | -22 | 20 |
| 8 | EASEOUTCUBIC | -4/-7 | 6/-9 | -42/19/18 | -94/-17/-53 | -24 | 20 |
| 9 | EASEOUTCUBIC | -2/-5 | 4/-10 | -42/19/18 | -121/-17/-53 | -24 | 20 |
| 12 | EASEINOUTSINE | -4/0 | 6/0 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 14 | EASEINQUAD | -4/22 | 6/7 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 15 | LINEAR | -6/22 | 8/13 | -8/29/57 | -42/-19/-18 | -22 | 20 |
| 16 | EASEOUTCUBIC | -4/18 | 6/22 | -66/29/57 | -42/-19/-18 | -24 | 20 |
| 17 | EASEOUTCUBIC | -2/13 | 4/24 | -95/29/57 | -42/-19/-18 | -24 | 20 |
| 20 | EASEINOUTSINE | -4/0 | 6/0 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 21 | EASEINQUAD | -4/-40 | 6/-12 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 22 | LINEAR | -6/-40 | 8/-24 | -42/19/18 | 86/-16/-107 | -22 | 20 |
| 23 | EASEOUTCUBIC | -4/-32 | 6/-40 | -42/19/18 | 27/-16/-107 | -24 | 20 |
| 24 | EASEOUTCUBIC | -2/-24 | 4/-44 | -42/19/18 | -1/-16/-107 | -24 | 20 |
| 27 | EASEINOUTSINE | -4/0 | 6/0 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 31 | EASEINQUAD | -4/-2 | 6/-1 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 32 | LINEAR | -6/-2 | 8/-1 | -41/-3/-142 | -42/-19/-18 | -22 | 20 |
| 33 | EASEOUTCUBIC | -4/-2 | 6/-2 | -96/-3/-142 | -42/-19/-18 | -24 | 20 |
| 34 | EASEOUTCUBIC | -2/-1 | 4/-2 | -128/-3/-142 | -42/-19/-18 | -24 | 20 |
| 37 | EASEINOUTSINE | -4/0 | 6/0 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 40 | EASEINQUAD | -4/40 | 6/12 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 41 | LINEAR | -6/40 | 8/24 | -25/160/41 | -42/-19/-18 | -22 | 20 |
| 42 | EASEOUTCUBIC | -4/32 | 6/40 | -81/160/41 | -42/-19/-18 | -24 | 20 |
| 43 | EASEOUTCUBIC | -2/24 | 4/44 | -112/160/41 | -42/-19/-18 | -24 | 20 |
| 46 | EASEINOUTSINE | -4/0 | 6/0 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 49 | EASEINQUAD | -4/-19 | 6/-6 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 50 | LINEAR | -6/-19 | 8/-12 | -42/19/18 | -88/-18/72 | -22 | 20 |
| 51 | EASEOUTCUBIC | -4/-15 | 6/-19 | -42/19/18 | -146/-18/72 | -24 | 20 |
| 52 | EASEOUTCUBIC | -2/-12 | 4/-21 | -42/19/18 | -175/-18/72 | -24 | 20 |
| 55 | EASEINOUTSINE | -4/0 | 6/0 | -42/19/18 | -42/-19/-18 | -20 | 18 |
| 64 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/parrying_blades_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 3 | EASEINOUTSINE | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 6 | EASEINQUAD | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 7 | LINEAR | 0/0 | 0/0 | -46/18/16 | -39/-16/-52 | 0 | 0 |
| 8 | EASEOUTCUBIC | 0/0 | 0/0 | -46/18/16 | -92/-12/-52 | 0 | 0 |
| 9 | EASEOUTCUBIC | 0/0 | 0/0 | -46/18/16 | -96/-7/-50 | 0 | 0 |
| 12 | EASEINOUTSINE | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 14 | EASEINQUAD | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 15 | LINEAR | 0/0 | 0/0 | -29/20/50 | -46/-18/-16 | 0 | 0 |
| 16 | EASEOUTCUBIC | 0/0 | 0/0 | -71/28/57 | -46/-18/-16 | 0 | 0 |
| 17 | EASEOUTCUBIC | 0/0 | 0/0 | -89/14/45 | -46/-18/-16 | 0 | 0 |
| 20 | EASEINOUTSINE | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 31 | EASEINQUAD | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 32 | LINEAR | 0/0 | 0/0 | -81/-7/-142 | -46/-18/-16 | 0 | 0 |
| 33 | EASEOUTCUBIC | 0/0 | 0/0 | -92/-5/-142 | -46/-18/-16 | 0 | 0 |
| 34 | EASEOUTCUBIC | 0/0 | 0/0 | -124/-2/-142 | -46/-18/-16 | 0 | 0 |
| 37 | EASEINOUTSINE | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 49 | EASEINQUAD | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 50 | LINEAR | 0/0 | 0/0 | -46/18/16 | -88/-15/69 | 0 | 0 |
| 51 | EASEOUTCUBIC | 0/0 | 0/0 | -46/18/16 | -141/-12/67 | 0 | 0 |
| 52 | EASEOUTCUBIC | 0/0 | 0/0 | -46/18/16 | -151/-17/71 | 0 | 0 |
| 55 | EASEINOUTSINE | 0/0 | 0/0 | -46/18/16 | -46/-18/-16 | 0 | 0 |
| 64 | LINEAR | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |

## Reaper Field
`poses/reaper_field.json`. Every ten ticks one long low cut, right and left arm by turns; the trunk turns with it, the feet stay.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | LINEAR | -10/-18 | 14/26 | -24/-70/90 | 6/-0/-53 | -26 | 22 |
| 3 | LINEAR | -12/0 | 18/0 | -82/-23/90 | 6/-0/-53 | -32 | 26 |
| 4 | EASEOUTCUBIC | -10/20 | 14/-28 | -141/-43/90 | 6/-0/-53 | -34 | 28 |
| 8 | EASEINOUTSINE | -8/14 | 10/-20 | -140/-46/90 | 6/-0/-53 | -28 | 24 |
| 12 | LINEAR | -10/18 | 14/-26 | 6/0/53 | -21/67/-90 | -26 | 22 |
| 13 | LINEAR | -12/0 | 18/0 | 6/0/53 | -82/20/-90 | -32 | 26 |
| 14 | EASEOUTCUBIC | -10/-20 | 14/28 | 6/0/53 | -142/39/-90 | -34 | 28 |
| 18 | EASEINOUTSINE | -8/-14 | 10/20 | 6/0/53 | -142/42/-90 | -28 | 24 |
| 22 | LINEAR | -10/-18 | 14/26 | -19/-63/90 | 6/-0/-53 | -26 | 22 |
| 23 | LINEAR | -12/0 | 18/0 | -82/-17/90 | 6/-0/-53 | -32 | 26 |
| 24 | EASEOUTCUBIC | -10/20 | 14/-28 | -144/-34/90 | 6/-0/-53 | -34 | 28 |
| 28 | EASEINOUTSINE | -8/14 | 10/-20 | -144/-37/90 | 6/-0/-53 | -28 | 24 |
| 32 | LINEAR | -10/18 | 14/-26 | 6/0/53 | -24/70/-90 | -26 | 22 |
| 33 | LINEAR | -12/0 | 18/0 | 6/0/53 | -82/23/-90 | -32 | 26 |
| 34 | EASEOUTCUBIC | -10/-20 | 14/28 | 6/0/53 | -141/43/-90 | -34 | 28 |
| 38 | EASEINOUTSINE | -8/-14 | 10/20 | 6/0/53 | -140/46/-90 | -28 | 24 |
| 42 | LINEAR | -10/-18 | 14/26 | -21/-67/90 | 6/-0/-53 | -26 | 22 |
| 43 | LINEAR | -12/0 | 18/0 | -82/-20/90 | 6/-0/-53 | -32 | 26 |
| 44 | EASEOUTCUBIC | -10/20 | 14/-28 | -142/-39/90 | 6/-0/-53 | -34 | 28 |
| 48 | EASEINOUTSINE | -8/14 | 10/-20 | -142/-42/90 | 6/-0/-53 | -28 | 24 |
| 52 | LINEAR | -10/18 | 14/-26 | 6/0/53 | -19/63/-90 | -26 | 22 |
| 53 | LINEAR | -12/0 | 18/0 | 6/0/53 | -82/17/-90 | -32 | 26 |
| 54 | EASEOUTCUBIC | -10/-20 | 14/28 | 6/0/53 | -144/34/-90 | -34 | 28 |
| 58 | EASEINOUTSINE | -8/-14 | 10/20 | 6/0/53 | -144/37/-90 | -28 | 24 |
| 68 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

His own view, `poses/reaper_field_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | LINEAR | 0/0 | 0/0 | -39/-30/90 | -35/0/-53 | 0 | 0 |
| 3 | LINEAR | 0/0 | 0/0 | -83/-19/90 | -35/0/-53 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -98/-30/90 | -35/0/-53 | 0 | 0 |
| 8 | EASEINOUTSINE | 0/0 | 0/0 | -98/-30/90 | -35/0/-53 | 0 | 0 |
| 12 | LINEAR | 0/0 | 0/0 | -35/-0/53 | -38/25/-90 | 0 | 0 |
| 13 | LINEAR | 0/0 | 0/0 | -35/-0/53 | -83/16/-90 | 0 | 0 |
| 14 | EASEOUTCUBIC | 0/0 | 0/0 | -35/-0/53 | -99/25/-90 | 0 | 0 |
| 18 | EASEINOUTSINE | 0/0 | 0/0 | -35/-0/53 | -99/25/-90 | 0 | 0 |
| 22 | LINEAR | 0/0 | 0/0 | -37/-20/90 | -35/0/-53 | 0 | 0 |
| 23 | LINEAR | 0/0 | 0/0 | -83/-12/90 | -35/0/-53 | 0 | 0 |
| 24 | EASEOUTCUBIC | 0/0 | 0/0 | -99/-20/90 | -35/0/-53 | 0 | 0 |
| 28 | EASEINOUTSINE | 0/0 | 0/0 | -99/-20/90 | -35/0/-53 | 0 | 0 |
| 32 | LINEAR | 0/0 | 0/0 | -35/-0/53 | -39/30/-90 | 0 | 0 |
| 33 | LINEAR | 0/0 | 0/0 | -35/-0/53 | -83/19/-90 | 0 | 0 |
| 34 | EASEOUTCUBIC | 0/0 | 0/0 | -35/-0/53 | -98/30/-90 | 0 | 0 |
| 38 | EASEINOUTSINE | 0/0 | 0/0 | -35/-0/53 | -98/30/-90 | 0 | 0 |
| 42 | LINEAR | 0/0 | 0/0 | -38/-25/90 | -35/0/-53 | 0 | 0 |
| 43 | LINEAR | 0/0 | 0/0 | -83/-16/90 | -35/0/-53 | 0 | 0 |
| 44 | EASEOUTCUBIC | 0/0 | 0/0 | -99/-25/90 | -35/0/-53 | 0 | 0 |
| 48 | EASEINOUTSINE | 0/0 | 0/0 | -99/-25/90 | -35/0/-53 | 0 | 0 |
| 52 | LINEAR | 0/0 | 0/0 | -35/-0/53 | -37/20/-90 | 0 | 0 |
| 53 | LINEAR | 0/0 | 0/0 | -35/-0/53 | -83/12/-90 | 0 | 0 |
| 54 | EASEOUTCUBIC | 0/0 | 0/0 | -35/-0/53 | -99/20/-90 | 0 | 0 |
| 58 | EASEINOUTSINE | 0/0 | 0/0 | -35/-0/53 | -99/20/-90 | 0 | 0 |
| 68 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Dimension-Cleaving Heaven
`poses/ultimate_slash.json`. Slow, separate cuts for 140 ticks, each held a moment; then the arms are crossed, and torn apart.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 8 | EASEINOUTSINE | 0/0 | 4/0 | -31/7/17 | -31/-7/-17 | -14 | 14 |
| 11 | LINEAR | -10/14 | 4/-18 | -21/1/-59 | -31/-8/-20 | -18 | 16 |
| 12 | LINEAR | -10/0 | 2/0 | -88/3/-61 | -31/-8/-20 | -20 | 18 |
| 13 | EASEOUTCUBIC | -10/-12 | -2/20 | -158/1/-64 | -31/-8/-20 | -22 | 18 |
| 39 | LINEAR | -11/-14 | 4/18 | -31/8/20 | -22/-1/128 | -18 | 16 |
| 40 | LINEAR | -11/0 | 2/0 | -31/8/20 | -92/-3/130 | -20 | 18 |
| 41 | EASEOUTCUBIC | -11/12 | -2/-20 | -31/8/20 | -160/-1/132 | -22 | 18 |
| 54 | LINEAR | -12/14 | 4/-18 | -21/1/-81 | -211/-172/160 | -18 | 16 |
| 55 | LINEAR | -12/0 | 2/0 | -90/3/-84 | -211/-172/160 | -20 | 18 |
| 56 | EASEOUTCUBIC | -12/-12 | -2/20 | -159/1/-87 | -211/-172/160 | -22 | 18 |
| 66 | LINEAR | -13/-14 | 4/18 | -31/8/20 | -200/-179/217 | -18 | 16 |
| 67 | LINEAR | -13/0 | 2/0 | -31/8/20 | -267/-178/218 | -20 | 18 |
| 68 | EASEOUTCUBIC | -13/12 | -2/-20 | -31/8/20 | -338/-179/221 | -22 | 18 |
| 77 | LINEAR | -14/14 | 4/-18 | -22/1/-110 | -211/-172/160 | -18 | 16 |
| 78 | LINEAR | -14/0 | 2/0 | -91/3/-113 | -211/-172/160 | -20 | 18 |
| 79 | EASEOUTCUBIC | -14/-12 | -2/20 | -159/1/-116 | -211/-172/160 | -22 | 18 |
| 86 | LINEAR | -15/-14 | 4/18 | -211/172/-160 | -201/-179/233 | -18 | 16 |
| 87 | LINEAR | -15/0 | 2/0 | -211/172/-160 | -268/-177/236 | -20 | 18 |
| 88 | EASEOUTCUBIC | -15/12 | -2/-20 | -211/172/-160 | -338/-179/238 | -22 | 18 |
| 96 | LINEAR | -16/14 | 4/-18 | -202/179/-325 | -211/-172/160 | -18 | 16 |
| 97 | LINEAR | -16/0 | 2/0 | -273/178/-327 | -211/-172/160 | -20 | 18 |
| 98 | EASEOUTCUBIC | -16/-12 | -2/20 | -340/179/-329 | -211/-172/160 | -22 | 18 |
| 104 | LINEAR | -17/-14 | 4/18 | -391/8/-340 | -201/-179/255 | -18 | 16 |
| 105 | LINEAR | -17/0 | 2/0 | -391/8/-340 | -269/-177/259 | -20 | 18 |
| 106 | EASEOUTCUBIC | -17/12 | -2/-20 | -391/8/-340 | -339/-179/262 | -22 | 18 |
| 112 | LINEAR | -18/14 | 4/-18 | -380/1/-405 | -211/-172/160 | -18 | 16 |
| 113 | LINEAR | -18/0 | 2/0 | -448/3/-407 | -211/-172/160 | -20 | 18 |
| 114 | EASEOUTCUBIC | -18/-12 | -2/20 | -518/1/-409 | -211/-172/160 | -22 | 18 |
| 120 | LINEAR | -19/-14 | 4/18 | -391/8/-340 | -202/-179/302 | -18 | 16 |
| 121 | LINEAR | -19/0 | 2/0 | -391/8/-340 | -272/-177/304 | -20 | 18 |
| 122 | EASEOUTCUBIC | -19/12 | -2/-20 | -391/8/-340 | -339/-179/307 | -22 | 18 |
| 127 | LINEAR | -20/14 | 4/-18 | -381/1/-427 | -391/-8/340 | -18 | 16 |
| 128 | LINEAR | -20/0 | 2/0 | -449/3/-430 | -391/-8/340 | -20 | 18 |
| 129 | EASEOUTCUBIC | -20/-12 | -2/20 | -518/1/-433 | -391/-8/340 | -22 | 18 |
| 134 | EASEINOUTSINE | -14/0 | 24/0 | -448/-38/-380 | -448/38/380 | -20 | 20 |
| 138 | EASEINQUAD | -20/0 | 32/0 | -441/-41/-382 | -441/41/382 | -26 | 24 |
| 140 | LINEAR | -6/0 | 6/0 | -449/3/-426 | -449/-3/426 | -30 | 26 |
| 141 | EASEOUTCUBIC | -24/0 | -14/0 | -533/0/-429 | -533/-0/429 | -34 | 30 |
| 166 | EASEINOUTSINE | -26/0 | -12/0 | -536/0/-429 | -536/-0/429 | -32 | 28 |
| 176 | EASEINOUTSINE | -8/0 | 12/0 | -374/0/-330 | -374/0/330 | -22 | 20 |
| 190 | LINEAR | 0/0 | 0/0 | -363/0/-354 | -363/-0/354 | 0 | 0 |

His own view, `poses/ultimate_slash_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 8 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/6 | -34/-0/-6 | 0 | 0 |
| 11 | LINEAR | 0/0 | 0/0 | -54/10/-40 | -40/-7/-18 | 0 | 0 |
| 12 | LINEAR | 0/0 | 0/0 | -91/-1/-61 | -40/-7/-18 | 0 | 0 |
| 13 | EASEOUTCUBIC | 0/0 | 0/0 | -136/8/-74 | -40/-7/-18 | 0 | 0 |
| 39 | LINEAR | 0/0 | 0/0 | -40/7/18 | -70/-3/124 | 0 | 0 |
| 40 | LINEAR | 0/0 | 0/0 | -40/7/18 | -89/1/130 | 0 | 0 |
| 41 | EASEOUTCUBIC | 0/0 | 0/0 | -40/7/18 | -142/-2/132 | 0 | 0 |
| 54 | LINEAR | 0/0 | 0/0 | -71/3/-79 | -40/-7/-18 | 0 | 0 |
| 55 | LINEAR | 0/0 | 0/0 | -90/-1/-84 | -40/-7/-18 | 0 | 0 |
| 56 | EASEOUTCUBIC | 0/0 | 0/0 | -140/-1/-83 | -40/-7/-18 | 0 | 0 |
| 66 | LINEAR | 0/0 | 0/0 | -40/7/18 | -41/-8/23 | 0 | 0 |
| 67 | LINEAR | 0/0 | 0/0 | -40/7/18 | -91/1/38 | 0 | 0 |
| 68 | EASEOUTCUBIC | 0/0 | 0/0 | -40/7/18 | -125/-13/60 | 0 | 0 |
| 77 | LINEAR | 0/0 | 0/0 | -70/-1/-114 | -40/-7/-18 | 0 | 0 |
| 78 | LINEAR | 0/0 | 0/0 | -90/-1/-113 | -40/-7/-18 | 0 | 0 |
| 79 | EASEOUTCUBIC | 0/0 | 0/0 | -140/1/-114 | -40/-7/-18 | 0 | 0 |
| 86 | LINEAR | 0/0 | 0/0 | -40/7/18 | -50/-10/35 | 0 | 0 |
| 87 | LINEAR | 0/0 | 0/0 | -40/7/18 | -91/1/56 | 0 | 0 |
| 88 | EASEOUTCUBIC | 0/0 | 0/0 | -40/7/18 | -134/-10/71 | 0 | 0 |
| 96 | LINEAR | 0/0 | 0/0 | -71/6/-134 | -40/-7/-18 | 0 | 0 |
| 97 | LINEAR | 0/0 | 0/0 | -89/-1/-147 | -40/-7/-18 | 0 | 0 |
| 98 | EASEOUTCUBIC | 0/0 | 0/0 | -143/1/-150 | -40/-7/-18 | 0 | 0 |
| 104 | LINEAR | 0/0 | 0/0 | -220/173/-162 | -68/-6/66 | 0 | 0 |
| 105 | LINEAR | 0/0 | 0/0 | -220/173/-162 | -90/1/79 | 0 | 0 |
| 106 | EASEOUTCUBIC | 0/0 | 0/0 | -220/173/-162 | -140/-1/81 | 0 | 0 |
| 112 | LINEAR | 0/0 | 0/0 | -225/171/-208 | -40/-7/-18 | 0 | 0 |
| 113 | LINEAR | 0/0 | 0/0 | -271/181/-227 | -40/-7/-18 | 0 | 0 |
| 114 | EASEOUTCUBIC | 0/0 | 0/0 | -310/168/-246 | -40/-7/-18 | 0 | 0 |
| 120 | LINEAR | 0/0 | 0/0 | -220/173/-162 | -70/-2/121 | 0 | 0 |
| 121 | LINEAR | 0/0 | 0/0 | -220/173/-162 | -89/1/124 | 0 | 0 |
| 122 | EASEOUTCUBIC | 0/0 | 0/0 | -220/173/-162 | -141/-1/127 | 0 | 0 |
| 127 | LINEAR | 0/0 | 0/0 | -241/171/-231 | -40/-7/-18 | 0 | 0 |
| 128 | LINEAR | 0/0 | 0/0 | -270/181/-250 | -40/-7/-18 | 0 | 0 |
| 129 | EASEOUTCUBIC | 0/0 | 0/0 | -318/175/-257 | -40/-7/-18 | 0 | 0 |
| 134 | EASEINOUTSINE | 0/0 | 0/0 | -275/195/-187 | -95/15/7 | 0 | 0 |
| 138 | EASEINQUAD | 0/0 | 0/0 | -275/195/-187 | -95/15/7 | 0 | 0 |
| 140 | LINEAR | 0/0 | 0/0 | -270/181/-246 | -90/1/66 | 0 | 0 |
| 141 | EASEOUTCUBIC | 0/0 | 0/0 | -317/174/-256 | -137/-6/76 | 0 | 0 |
| 166 | EASEINOUTSINE | 0/0 | 0/0 | -317/174/-256 | -137/-6/76 | 0 | 0 |
| 176 | EASEINOUTSINE | 0/0 | 0/0 | -214/180/-174 | -34/-0/-6 | 0 | 0 |
| 190 | LINEAR | 0/0 | 0/0 | -214/180/-174 | -34/-0/-6 | 0 | 0 |
