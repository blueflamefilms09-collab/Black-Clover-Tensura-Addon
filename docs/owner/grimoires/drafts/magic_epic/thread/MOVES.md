# Body moves, tick by tick

Degrees, pivots of the plain player model. p = pitch, y = yaw, r = roll.

## Arachne's Web
`poses/arachnes_web.json`. Both hands crossed low, thrown open with the fingers spread; when the wheel lies on the ground both fists pull back to the hips and she leans against it.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -10/0 | 18/0 | -56/-21/-7 | -56/21/7 | -8 | 8 |
| 5 | EASEOUTCUBIC | -4/0 | 2/0 | -98/26/9 | -98/-26/-9 | -20 | 18 |
| 12 | EASEINOUTSINE | -6/0 | 6/0 | -89/21/7 | -89/-21/-7 | -22 | 20 |
| 14 | EASEINQUAD | -8/0 | 12/0 | -89/17/6 | -89/-17/-6 | -24 | 22 |
| 16 | EASEOUTCUBIC | 10/0 | -16/0 | -43/52/25 | -43/-52/-25 | -34 | 30 |
| 24 | EASEINOUTSINE | 8/0 | -12/0 | -44/49/23 | -44/-49/-23 | -32 | 28 |
| 30 | EASEINOUTSINE | -4/0 | 4/0 | -68/24/8 | -68/-24/-8 | -20 | 18 |
| 42 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/arachnes_web_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -61/-19/-7 | -61/19/7 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -93/22/8 | -93/-22/-8 | 0 | 0 |
| 12 | EASEINOUTSINE | 0/0 | 0/0 | -94/18/6 | -94/-18/-6 | 0 | 0 |
| 14 | EASEINQUAD | 0/0 | 0/0 | -94/15/5 | -94/-15/-5 | 0 | 0 |
| 16 | EASEOUTCUBIC | 0/0 | 0/0 | -57/42/18 | -57/-42/-18 | 0 | 0 |
| 24 | EASEINOUTSINE | 0/0 | 0/0 | -56/40/16 | -56/-40/-16 | 0 | 0 |
| 30 | EASEINOUTSINE | 0/0 | 0/0 | -73/21/7 | -73/-21/-7 | 0 | 0 |
| 42 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Dancing Doll
`poses/dancing_doll.json`. Both hands thrown forward, then lifted like a puppet player: right and left hand rise by turns, every seven ticks, and the foe does the same. At the end the hands are torn apart and the strings snap.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -8/0 | 12/0 | -49/12/4 | -49/-12/-4 | -8 | 8 |
| 4 | EASEOUTCUBIC | -4/0 | 4/0 | -90/20/7 | -90/-20/-7 | -16 | 14 |
| 10 | EASEINQUAD | -6/0 | 8/0 | -87/17/6 | -87/-17/-6 | -18 | 16 |
| 12 | EASEOUTCUBIC | -4/0 | -8/0 | -120/46/20 | -120/-46/-20 | -20 | 18 |
| 16 | EASEINOUTSINE | -6/-5 | 0/7 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 21 | EASEINOUTSINE | -6/-4 | 2/5 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 23 | EASEINOUTSINE | -6/5 | 0/-7 | -83/23/15 | -104/-44/-36 | -16 | 14 |
| 28 | EASEINOUTSINE | -6/4 | 2/-5 | -83/23/15 | -104/-44/-36 | -16 | 14 |
| 30 | EASEINOUTSINE | -6/-5 | 0/7 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 35 | EASEINOUTSINE | -6/-4 | 2/5 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 37 | EASEINOUTSINE | -6/5 | 0/-7 | -83/23/15 | -104/-44/-36 | -16 | 14 |
| 42 | EASEINOUTSINE | -6/4 | 2/-5 | -83/23/15 | -104/-44/-36 | -16 | 14 |
| 44 | EASEINOUTSINE | -6/-5 | 0/7 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 49 | EASEINOUTSINE | -6/-4 | 2/5 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 51 | EASEINOUTSINE | -6/5 | 0/-7 | -83/23/15 | -104/-44/-36 | -16 | 14 |
| 56 | EASEINOUTSINE | -6/4 | 2/-5 | -83/23/15 | -104/-44/-36 | -16 | 14 |
| 58 | EASEINOUTSINE | -6/-5 | 0/7 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 63 | EASEINOUTSINE | -6/-4 | 2/5 | -104/44/36 | -83/-23/-15 | -16 | 14 |
| 64 | EASEINQUAD | -8/0 | 6/0 | -121/30/11 | -121/-30/-11 | -16 | 14 |
| 66 | EASEOUTCUBIC | -10/0 | 14/0 | -36/55/29 | -36/-55/-29 | -24 | 20 |
| 70 | EASEINOUTSINE | -8/0 | 10/0 | -35/53/27 | -35/-53/-27 | -22 | 18 |
| 78 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/dancing_doll_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -55/10/4 | -55/-10/-4 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -96/18/6 | -96/-18/-6 | 0 | 0 |
| 10 | EASEINQUAD | 0/0 | 0/0 | -92/15/5 | -92/-15/-5 | 0 | 0 |
| 12 | EASEOUTCUBIC | 0/0 | 0/0 | -106/34/13 | -106/-34/-13 | 0 | 0 |
| 16 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 21 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 23 | EASEINOUTSINE | 0/0 | 0/0 | -89/21/14 | -100/-32/-22 | 0 | 0 |
| 28 | EASEINOUTSINE | 0/0 | 0/0 | -89/21/14 | -100/-32/-22 | 0 | 0 |
| 30 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 35 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 37 | EASEINOUTSINE | 0/0 | 0/0 | -89/21/14 | -100/-32/-22 | 0 | 0 |
| 42 | EASEINOUTSINE | 0/0 | 0/0 | -89/21/14 | -100/-32/-22 | 0 | 0 |
| 44 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 49 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 51 | EASEINOUTSINE | 0/0 | 0/0 | -89/21/14 | -100/-32/-22 | 0 | 0 |
| 56 | EASEINOUTSINE | 0/0 | 0/0 | -89/21/14 | -100/-32/-22 | 0 | 0 |
| 58 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 63 | EASEINOUTSINE | 0/0 | 0/0 | -100/32/22 | -89/-21/-14 | 0 | 0 |
| 64 | EASEINQUAD | 0/0 | 0/0 | -109/23/8 | -109/-23/-8 | 0 | 0 |
| 66 | EASEOUTCUBIC | 0/0 | 0/0 | -53/43/18 | -53/-43/-18 | 0 | 0 |
| 70 | EASEINOUTSINE | 0/0 | 0/0 | -51/41/17 | -51/-41/-17 | 0 | 0 |
| 78 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Rouge
`poses/rouge.json`. Both arms spread, fingers open; then the hands come together before the chest and hold the cat's cradle, the eyes on it. The cat goes to the right shoulder, the arms sink; at the blow only the left hand is lifted.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 10/0 | -53/8/3 | -53/-8/-3 | -6 | 6 |
| 5 | EASEOUTCUBIC | -8/0 | -8/0 | -87/52/25 | -87/-52/-25 | -14 | 12 |
| 12 | EASEINOUTSINE | -8/0 | -8/0 | -86/54/27 | -86/-54/-27 | -14 | 12 |
| 18 | EASEINOUTSINE | 8/0 | 6/0 | -57/14/5 | -57/-14/-5 | -10 | 10 |
| 38 | EASEINOUTSINE | 16/0 | 8/0 | -57/14/5 | -57/-14/-5 | -10 | 10 |
| 41 | EASEINOUTSINE | 4/14 | 4/0 | -57/14/5 | -57/-14/-5 | -10 | 10 |
| 48 | EASEINOUTSINE | 0/16 | 0/0 | -15/16/5 | -15/-16/-5 | -8 | 8 |
| 60 | EASEINOUTSINE | 0/0 | 0/0 | -15/16/5 | -15/-16/-5 | -8 | 8 |
| 68 | EASEINOUTSINE | 0/0 | -4/0 | -18/0/16 | -54/-19/-7 | -14 | 12 |
| 72 | EASEINQUAD | 4/-4 | -10/8 | -21/-0/29 | -91/-20/-8 | -22 | 16 |
| 75 | EASEOUTCUBIC | 0/8 | -8/-10 | -20/0/32 | -101/-31/-13 | -22 | 18 |
| 86 | EASEINOUTSINE | 0/10 | -2/-6 | -18/-0/19 | -91/-27/-11 | -14 | 12 |
| 90 | EASEINOUTSINE | 0/18 | 0/0 | -15/16/5 | -15/-16/-5 | -6 | 6 |
| 98 | EASEINOUTSINE | 10/6 | 4/0 | -15/-0/10 | -52/-6/-2 | -6 | 6 |
| 110 | EASEINOUTSINE | 14/0 | 4/0 | -15/-0/10 | -52/-6/-2 | -6 | 6 |
| 117 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/rouge_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -58/7/2 | -58/-7/-2 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -82/45/20 | -82/-45/-20 | 0 | 0 |
| 12 | EASEINOUTSINE | 0/0 | 0/0 | -81/47/21 | -81/-47/-21 | 0 | 0 |
| 18 | EASEINOUTSINE | 0/0 | 0/0 | -71/17/6 | -71/-17/-6 | 0 | 0 |
| 38 | EASEINOUTSINE | 0/0 | 0/0 | -71/17/6 | -71/-17/-6 | 0 | 0 |
| 41 | EASEINOUTSINE | 0/0 | 0/0 | -71/17/6 | -71/-17/-6 | 0 | 0 |
| 48 | EASEINOUTSINE | 0/0 | 0/0 | -35/9/3 | -35/-9/-3 | 0 | 0 |
| 60 | EASEINOUTSINE | 0/0 | 0/0 | -35/9/3 | -35/-9/-3 | 0 | 0 |
| 68 | EASEINOUTSINE | 0/0 | 0/0 | -35/-0/15 | -59/-16/-6 | 0 | 0 |
| 72 | EASEINQUAD | 0/0 | 0/0 | -36/0/28 | -94/-17/-7 | 0 | 0 |
| 75 | EASEOUTCUBIC | 0/0 | 0/0 | -36/-0/31 | -92/-25/-10 | 0 | 0 |
| 86 | EASEINOUTSINE | 0/0 | 0/0 | -36/-0/18 | -93/-24/-9 | 0 | 0 |
| 90 | EASEINOUTSINE | 0/0 | 0/0 | -35/9/3 | -35/-9/-3 | 0 | 0 |
| 98 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/9 | -56/-6/-2 | 0 | 0 |
| 110 | EASEINOUTSINE | 0/0 | 0/0 | -34/0/9 | -56/-6/-2 | 0 | 0 |
| 117 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Arresting Dark Weave
`poses/arresting_dark_weave.json`. Both hands thrown forward low, opened wide while the cloth wheels, then both fists cross hard before the chest as it snaps shut.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -12/0 | 20/0 | -49/-14/-5 | -49/14/5 | -10 | 12 |
| 5 | EASEOUTCUBIC | -8/0 | 12/0 | -79/13/4 | -79/-13/-4 | -24 | 20 |
| 11 | EASEINQUAD | -4/0 | 4/0 | -89/32/12 | -89/-32/-12 | -24 | 20 |
| 13 | EASEOUTCUBIC | -8/0 | 14/0 | -71/-8/-3 | -71/8/3 | -28 | 24 |
| 22 | EASEINOUTSINE | -8/0 | 12/0 | -68/-7/-2 | -68/7/2 | -26 | 22 |
| 34 | EASEINOUTSINE | 0/0 | 0/0 | -18/14/5 | -18/-14/-5 | -8 | 8 |
| 86 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/arresting_dark_weave_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -52/-12/-4 | -52/12/4 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -83/12/4 | -83/-12/-4 | 0 | 0 |
| 11 | EASEINQUAD | 0/0 | 0/0 | -88/27/10 | -88/-27/-10 | 0 | 0 |
| 13 | EASEOUTCUBIC | 0/0 | 0/0 | -76/-7/-2 | -76/7/2 | 0 | 0 |
| 22 | EASEINOUTSINE | 0/0 | 0/0 | -72/-6/-2 | -72/6/2 | 0 | 0 |
| 34 | EASEINOUTSINE | 0/0 | 0/0 | -35/9/3 | -35/-9/-3 | 0 | 0 |
| 86 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Dancing Doll: Recall
`poses/dancing_doll_recall.json`. Both hands thrown at the foe, then two hard hauls, hand over hand, the whole back in it.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -6/0 | 8/0 | -57/8/3 | -57/-8/-3 | -8 | 8 |
| 4 | EASEOUTCUBIC | -6/0 | 8/0 | -92/13/4 | -92/-13/-4 | -18 | 16 |
| 7 | EASEINQUAD | -10/0 | 14/0 | -95/10/3 | -95/-10/-3 | -20 | 18 |
| 9 | EASEOUTCUBIC | 12/0 | -20/0 | -35/59/34 | -35/-59/-34 | -34 | 30 |
| 12 | EASEINOUTSINE | 8/0 | -10/0 | -76/34/13 | -76/-34/-13 | -32 | 28 |
| 14 | EASEINQUAD | 14/0 | -22/0 | -27/59/34 | -27/-59/-34 | -34 | 30 |
| 20 | EASEINOUTSINE | 4/0 | -8/0 | -33/43/18 | -33/-43/-18 | -28 | 24 |
| 30 | EASEINOUTSINE | 0/0 | 0/0 | -45/22/8 | -45/-22/-8 | -14 | 12 |
| 46 | EASEINOUTSINE | 0/0 | 0/0 | -32/17/6 | -32/-17/-6 | -8 | 8 |
| 58 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/dancing_doll_recall_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -63/7/2 | -63/-7/-2 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -92/11/4 | -92/-11/-4 | 0 | 0 |
| 7 | EASEINQUAD | 0/0 | 0/0 | -93/8/3 | -93/-8/-3 | 0 | 0 |
| 9 | EASEOUTCUBIC | 0/0 | 0/0 | -61/41/17 | -61/-41/-17 | 0 | 0 |
| 12 | EASEINOUTSINE | 0/0 | 0/0 | -83/31/11 | -83/-31/-11 | 0 | 0 |
| 14 | EASEINQUAD | 0/0 | 0/0 | -56/39/16 | -56/-39/-16 | 0 | 0 |
| 20 | EASEINOUTSINE | 0/0 | 0/0 | -49/31/11 | -49/-31/-11 | 0 | 0 |
| 30 | EASEINOUTSINE | 0/0 | 0/0 | -52/19/6 | -52/-19/-6 | 0 | 0 |
| 46 | EASEINOUTSINE | 0/0 | 0/0 | -42/13/4 | -42/-13/-4 | 0 | 0 |
| 58 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Thread Trap Generation
`poses/thread_trap.json`. She bows low and lets both hands run out wide over the grass, stands up and waits with one thread on the left little finger; the finger is jerked up when it rings.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | -14/0 | 22/0 | -42/-19/-7 | -42/19/7 | -12 | 14 |
| 5 | EASEOUTCUBIC | -12/0 | 16/0 | -58/40/16 | -58/-40/-16 | -34 | 30 |
| 16 | EASEINOUTSINE | -12/0 | 14/0 | -58/35/14 | -58/-35/-14 | -34 | 30 |
| 26 | EASEINOUTSINE | 0/0 | 2/0 | -12/-0/9 | -57/-16/-6 | -10 | 10 |
| 57 | EASEINOUTSINE | 0/0 | 2/0 | -12/-0/9 | -57/-16/-6 | -10 | 10 |
| 60 | EASEOUTCUBIC | 0/0 | -6/0 | -15/0/17 | -96/-15/-6 | -14 | 12 |
| 72 | EASEINOUTSINE | 0/0 | -2/0 | -15/0/17 | -90/-16/-6 | -12 | 10 |
| 98 | EASEINOUTSINE | 0/0 | 0/0 | -6/-0/6 | -18/0/-9 | -4 | 4 |
| 105 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/thread_trap_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -45/-17/-6 | -45/17/6 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -63/37/14 | -63/-37/-14 | 0 | 0 |
| 16 | EASEINOUTSINE | 0/0 | 0/0 | -62/32/12 | -62/-32/-12 | 0 | 0 |
| 26 | EASEINOUTSINE | 0/0 | 0/0 | -34/-0/8 | -62/-14/-5 | 0 | 0 |
| 57 | EASEINOUTSINE | 0/0 | 0/0 | -34/-0/8 | -62/-14/-5 | 0 | 0 |
| 60 | EASEOUTCUBIC | 0/0 | 0/0 | -34/-0/16 | -93/-12/-5 | 0 | 0 |
| 72 | EASEINOUTSINE | 0/0 | 0/0 | -34/-0/16 | -92/-14/-5 | 0 | 0 |
| 98 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -36/-0/-9 | 0 | 0 |
| 105 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Reinforcement and Mana Skin
`poses/reinforcement.json`. Arms crossed low, opened to the side while the threads lie down on her, then both fists drawn down hard; at the end she looks at her hands.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 3 | EASEINOUTSINE | 14/0 | 12/0 | -46/-33/-13 | -46/33/13 | -2 | 2 |
| 8 | EASEINOUTSINE | 0/0 | 0/0 | -67/59/33 | -67/-59/-33 | -2 | 2 |
| 15 | EASEINQUAD | 0/0 | 0/0 | -66/56/29 | -66/-56/-29 | -2 | 2 |
| 17 | EASEOUTCUBIC | -6/0 | 0/0 | -46/29/11 | -46/-29/-11 | -3 | 3 |
| 28 | EASEINOUTSINE | 0/0 | 0/0 | -39/27/10 | -39/-27/-10 | -2 | 2 |
| 42 | EASEINOUTSINE | 18/0 | 0/0 | -45/14/5 | -45/-14/-5 | -2 | 2 |
| 59 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/reinforcement_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 3 | EASEINOUTSINE | 0/0 | 0/0 | -55/-22/-8 | -55/22/8 | 0 | 0 |
| 8 | EASEINOUTSINE | 0/0 | 0/0 | -92/17/6 | -92/-17/-6 | 0 | 0 |
| 15 | EASEINQUAD | 0/0 | 0/0 | -93/15/5 | -93/-15/-5 | 0 | 0 |
| 17 | EASEOUTCUBIC | 0/0 | 0/0 | -94/5/2 | -94/-5/-2 | 0 | 0 |
| 28 | EASEINOUTSINE | 0/0 | 0/0 | -94/4/1 | -94/-4/-1 | 0 | 0 |
| 44 | EASEINOUTSINE | 0/0 | 0/0 | -94/3/1 | -94/-3/-1 | 0 | 0 |
| 51 | EASEINOUTSINE | 0/0 | 0/0 | -68/5/2 | -68/-5/-2 | 0 | 0 |
| 59 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Red Thread
`poses/red_thread.json`. One pointing finger, the left hand on the hip; then the finger is crooked and she leans back on the line.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 2 | EASEINQUAD | 0/-14 | 0/16 | 7/0/69 | -3/-0/-6 | -8 | 8 |
| 4 | EASEOUTCUBIC | -4/12 | 6/-14 | -93/7/2 | 6/0/-35 | -24 | 20 |
| 12 | EASEINQUAD | -4/8 | 2/-10 | -107/9/2 | 6/0/-35 | -24 | 20 |
| 15 | EASEOUTCUBIC | 6/-10 | -10/12 | -66/37/17 | 6/0/-35 | -28 | 24 |
| 30 | EASEINOUTSINE | 4/-8 | -7/10 | -67/29/12 | 6/0/-35 | -26 | 22 |
| 70 | EASEINOUTSINE | 4/-8 | -6/10 | -67/29/12 | 6/0/-35 | -26 | 22 |
| 76 | EASEINOUTSINE | 0/0 | 0/0 | -76/15/6 | -3/-0/-6 | -10 | 10 |
| 83 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/red_thread_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 2 | EASEINQUAD | 0/0 | 0/0 | -40/0/72 | -33/-0/-5 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -93/6/1 | -35/0/-33 | 0 | 0 |
| 12 | EASEINQUAD | 0/0 | 0/0 | -93/7/2 | -35/0/-33 | 0 | 0 |
| 15 | EASEOUTCUBIC | 0/0 | 0/0 | -73/34/15 | -35/0/-33 | 0 | 0 |
| 30 | EASEINOUTSINE | 0/0 | 0/0 | -73/26/11 | -35/0/-33 | 0 | 0 |
| 70 | EASEINOUTSINE | 0/0 | 0/0 | -73/26/11 | -35/0/-33 | 0 | 0 |
| 76 | EASEINOUTSINE | 0/0 | 0/0 | -81/13/5 | -33/-0/-5 | 0 | 0 |
| 83 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Thread Magic: Mending
`poses/thread_mending.json`. Both hands sew by turns, up and down, small and calm; the last pull goes out to the right and throws the poison away.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 4 | EASEOUTCUBIC | -2/0 | 4/0 | -84/21/7 | -84/-21/-7 | -10 | 10 |
| 7 | EASEINOUTSINE | 4/0 | 4/5 | -112/25/10 | -71/-12/-5 | -10 | 10 |
| 12 | EASEINOUTSINE | 4/0 | 4/-5 | -71/12/5 | -112/-25/-10 | -10 | 10 |
| 17 | EASEINOUTSINE | 4/0 | 4/5 | -112/25/10 | -71/-12/-5 | -10 | 10 |
| 22 | EASEINOUTSINE | 4/0 | 4/-5 | -71/12/5 | -112/-25/-10 | -10 | 10 |
| 27 | EASEINOUTSINE | 4/0 | 4/5 | -112/25/10 | -71/-12/-5 | -10 | 10 |
| 32 | EASEINOUTSINE | 4/0 | 4/-5 | -71/12/5 | -112/-25/-10 | -10 | 10 |
| 35 | EASEOUTCUBIC | 0/8 | -4/12 | -62/62/44 | -64/-16/-6 | -14 | 12 |
| 44 | EASEINOUTSINE | 6/0 | 0/0 | -45/14/5 | -45/-14/-5 | -8 | 8 |
| 61 | LINEAR | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/thread_mending_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 4 | EASEOUTCUBIC | 0/0 | 0/0 | -90/19/6 | -90/-19/-6 | 0 | 0 |
| 7 | EASEINOUTSINE | 0/0 | 0/0 | -96/19/7 | -75/-11/-4 | 0 | 0 |
| 12 | EASEINOUTSINE | 0/0 | 0/0 | -75/11/4 | -96/-19/-7 | 0 | 0 |
| 17 | EASEINOUTSINE | 0/0 | 0/0 | -96/19/7 | -75/-11/-4 | 0 | 0 |
| 22 | EASEINOUTSINE | 0/0 | 0/0 | -75/11/4 | -96/-19/-7 | 0 | 0 |
| 27 | EASEINOUTSINE | 0/0 | 0/0 | -96/19/7 | -75/-11/-4 | 0 | 0 |
| 32 | EASEINOUTSINE | 0/0 | 0/0 | -75/11/4 | -96/-19/-7 | 0 | 0 |
| 35 | EASEOUTCUBIC | 0/0 | 0/0 | -77/49/26 | -70/-14/-5 | 0 | 0 |
| 44 | EASEINOUTSINE | 0/0 | 0/0 | -49/12/4 | -49/-12/-4 | 0 | 0 |
| 61 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## Thread Whip
`poses/thread_whip.json`. Drawn back over the shoulder, thrown overhand, and hauled in past the hip with the whole back.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -3/0/6 | -3/-0/-6 | 0 | 0 |
| 3 | EASEINQUAD | 6/-16 | -14/20 | 21/8/154 | -52/-27/-11 | -14 | 16 |
| 5 | EASEOUTCUBIC | -6/8 | 10/-10 | 68/172/183 | 6/0/-49 | -30 | 26 |
| 8 | EASEINQUAD | -10/12 | 18/-16 | 93/175/182 | 12/0/-49 | -32 | 28 |
| 11 | EASEOUTCUBIC | 8/-20 | -14/24 | 164/114/239 | -63/-7/-3 | -34 | 30 |
| 18 | EASEINOUTSINE | 4/-14 | -8/18 | 166/117/228 | -45/-11/-4 | -30 | 26 |
| 32 | LINEAR | 0/0 | 0/0 | 177/180/186 | -3/-0/-6 | 0 | 0 |

Her own view, `poses/thread_whip_first.json` (arms only):

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |
| 3 | EASEINQUAD | 0/0 | 0/0 | -58/17/93 | -57/-24/-10 | 0 | 0 |
| 5 | EASEOUTCUBIC | 0/0 | 0/0 | -102/6/2 | -37/0/-49 | 0 | 0 |
| 8 | EASEINQUAD | 0/0 | 0/0 | -92/4/2 | -37/0/-49 | 0 | 0 |
| 11 | EASEOUTCUBIC | 0/0 | 0/0 | -63/45/22 | -69/-6/-2 | 0 | 0 |
| 18 | EASEINOUTSINE | 0/0 | 0/0 | -54/41/19 | -52/-9/-4 | 0 | 0 |
| 32 | LINEAR | 0/0 | 0/0 | -33/0/5 | -33/-0/-5 | 0 | 0 |

## The cat (`assets/anime_multiverse/paint_figures/thread_cat.txt`, built in Blender by `models.py`)
| Tick | What it does |
|---|---|
| 21 to 34 | knitted from the paws up on the threads between the hands, looks at her |
| 34 to 38 | lifts one paw |
| 41 to 47 | hops to the right shoulder, turns to the front, looks about, blinks |
| 68 to 73 | leaps ahead; at 73 the paw taps the shot |
| 78 to 85 | goes back to the shoulder |
| 86 to 95 | turns round, eyes shut, content |
| 96 to 111 | comes undone from the ears down, the thread runs back to the finger |
