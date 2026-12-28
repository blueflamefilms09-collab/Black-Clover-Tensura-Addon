# The moves, as key frames for the plain Minecraft player

Only the six parts of the normal player model are turned: head, torso, two arms, two legs. No bent elbows, no own model. Angles are degrees, pitch / yaw / roll as a vanilla ModelPart takes them (applied roll, then yaw, then pitch); ticks are whole ticks; the easing of a key leads to the next key.
The same moves lie ready as `poses/<name>.json` in the form the mod's own player_animation files have (radians, `rightArm`, `leftArm`, `torso` ...). In those files head and arms also have x / y / z in pixels: the torso turns round the hips and must carry them along, and the hips sink a little when the legs are apart. The files are made by `poses.py`.
The first-person tables are for his own eyes only: the left arm is hidden and the right one gets its own shoulder point, so that the skin stays at the lower right edge.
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

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.72 / 0.51 |
| 1 | EASEINOUTSINE | -107/31/98 | 0.36 / 1.10 / 0.49 |
| 4 | LINEAR | -107/31/98 | 0.35 / 1.19 / 0.85 |
| 5.41 | LINEAR | -97/36/80 | 0.32 / 1.03 / 0.35 |
| 6 | EASEINQUAD | -87/39/63 | 0.30 / 0.99 / -0.18 |
| 7 | LINEAR | -87/39/63 | 0.30 / 0.91 / 0.06 |
| 7.33 | LINEAR | -57/34/82 | 0.27 / 0.98 / 0.01 |
| 7.67 | LINEAR | -30/23/102 | 0.34 / 0.98 / -0.03 |
| 8 | LINEAR | -7/5/177 | 0.49 / 0.70 / 0.47 |
| 8.62 | LINEAR | -9/-18/200 | 0.43 / 0.72 / 0.62 |
| 11 | EASEINOUTSINE | -26/-37/220 | 0.32 / 0.75 / 0.64 |
| 26 | LINEAR | -26/-37/220 | 0.32 / 0.75 / 0.64 |
| 27.6 | LINEAR | -21/-10/208 | 0.33 / 0.81 / 0.70 |
| 28.4 | LINEAR | -23/18/200 | 0.37 / 0.88 / 0.76 |
| 30 | LINEAR | -34/44/185 | 0.43 / 0.93 / 0.80 |
| 32 | LINEAR | -60/62/150 | 0.50 / 0.97 / 0.83 |
| 34 | EASEINOUTSINE | -112/61/91 | 0.56 / 1.02 / 0.86 |
| 38 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 40 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 44 | LINEAR | -112/61/91 | 0.57 / 0.52 / 0.56 |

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
| 23 | EASEINQUAD | -4/0 | -20/0 | -139/-8/6 | -128/19/0 | -10 | 26 |
| 24 | LINEAR | -2/0 | 0/0 | -73/-9/-4 | -62/13/0 | -24 | 28 |
| 25 | LINEAR | -8/0 | 18/0 | -34/-4/-9 | -28/0/12 | -36 | 32 |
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

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.72 / 0.51 |
| 1 | EASEINOUTSINE | -107/31/98 | 0.36 / 1.10 / 0.49 |
| 3 | LINEAR | -107/31/98 | 0.35 / 1.19 / 0.85 |
| 4 | LINEAR | -106/19/74 | 0.29 / 1.11 / 0.70 |
| 4.41 | LINEAR | -105/9/50 | 0.25 / 1.08 / 0.59 |
| 4.73 | LINEAR | -103/-2/25 | 0.22 / 1.06 / 0.50 |
| 5 | EASEINOUTSINE | -100/-9/0 | 0.21 / 1.03 / 0.42 |
| 13 | EASEINOUTSINE | -110/-15/3 | 0.26 / 0.94 / 0.48 |
| 20 | EASEINOUTSINE | -120/-17/6 | 0.31 / 0.81 / 0.51 |
| 23 | LINEAR | -132/-18/11 | 0.30 / 1.15 / 0.53 |
| 23.7 | LINEAR | -102/-30/1 | 0.18 / 1.30 / 0.55 |
| 24 | LINEAR | -67/-34/-20 | 0.19 / 1.48 / 0.57 |
| 24.5 | LINEAR | -42/-31/-39 | 0.27 / 1.53 / 0.57 |
| 25 | LINEAR | -23/-21/-58 | 0.39 / 1.51 / 0.59 |
| 26 | EASEOUTCUBIC | -10/6/-87 | 0.46 / 1.23 / 0.62 |
| 40 | EASEINOUTSINE | -10/6/-87 | 0.46 / 1.23 / 0.62 |
| 45 | LINEAR | -22/48/-158 | 0.51 / 0.96 / 0.87 |
| 46.5 | LINEAR | -56/64/-206 | 0.53 / 0.96 / 0.84 |
| 48 | EASEINOUTSINE | -113/64/-270 | 0.59 / 1.01 / 0.86 |
| 52 | EASEINOUTSINE | -113/64/-270 | 0.60 / 0.92 / 0.50 |
| 54 | EASEINOUTSINE | -113/64/-270 | 0.60 / 0.92 / 0.50 |
| 58 | LINEAR | -113/64/-270 | 0.60 / 0.51 / 0.56 |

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

## Origin Flash Barrage (cuts on ticks 4, 7, 10, 13, 17; they burst at 24)
`poses/origin_flash_barrage.json`. 0-2 grip and draw, five cuts to and fro, the blade never stops between them, 17-32 hold, 32-44 sheathe.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINQUAD | 2/24 | 8/-30 | -124/-30/83 | -12/0/-1 | -6 | 8 |
| 3 | EASEINQUAD | 2/27 | 3/-36 | -164/-5/74 | -12/0/-1 | -12 | 12 |
| 4 | LINEAR | 2/1 | 8/-1 | -88/-8/60 | -12/0/-1 | -18 | 18 |
| 5 | EASEOUTCUBIC | 2/-26 | 13/35 | -15/-0/59 | 33/0/-27 | -25 | 25 |
| 6 | EASEINQUAD | 2/-26 | 14/34 | -14/-0/54 | -12/0/-1 | -12 | 12 |
| 7 | LINEAR | 2/-1 | 8/1 | -82/-7/55 | -12/0/-1 | -6 | 6 |
| 8 | EASEOUTCUBIC | 2/25 | 2/-33 | -162/-6/69 | 33/0/-27 | 1 | -1 |
| 9 | EASEINQUAD | 2/16 | -1/-21 | -161/-5/41 | -12/0/-1 | -12 | 12 |
| 10 | LINEAR | 2/1 | 8/-1 | -85/-4/29 | -12/0/-1 | -18 | 18 |
| 11 | EASEOUTCUBIC | 2/-15 | 17/20 | -16/0/30 | 33/0/-27 | -25 | 25 |
| 12 | EASEINQUAD | 2/-31 | 7/41 | -14/-0/84 | -12/0/-1 | -12 | 12 |
| 13 | LINEAR | 2/-1 | 8/2 | -87/-8/91 | -12/0/-1 | -6 | 6 |
| 14 | EASEOUTCUBIC | 2/30 | 9/-40 | -165/-3/101 | 33/0/-27 | 1 | -1 |
| 16 | EASEINQUAD | 2/30 | 5/-40 | -165/-5/84 | -12/0/-1 | -12 | 12 |
| 17 | LINEAR | 2/1 | 8/-1 | -90/-8/72 | -12/0/-1 | -21 | 21 |
| 18 | EASEOUTCUBIC | 2/-29 | 11/38 | -15/-0/68 | 33/0/-27 | -30 | 30 |
| 20 | EASEINOUTSINE | 2/-34 | 18/44 | 3/1/67 | 33/0/-27 | -34 | 30 |
| 32 | EASEINOUTSINE | 2/-34 | 18/44 | 3/1/67 | 33/0/-27 | -34 | 30 |
| 37 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 41 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 44 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 45 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 46 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 50 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.74 / 0.51 |
| 1 | LINEAR | -107/31/98 | 0.35 / 1.16 / 0.75 |
| 2.41 | LINEAR | -97/36/83 | 0.32 / 1.02 / 0.31 |
| 3 | EASEINQUAD | -88/35/68 | 0.27 / 1.00 / -0.14 |
| 4 | LINEAR | -88/35/68 | 0.27 / 0.94 / 0.12 |
| 4.33 | LINEAR | -57/32/88 | 0.26 / 0.97 / 0.05 |
| 4.67 | LINEAR | -29/24/111 | 0.35 / 0.93 / 0.03 |
| 5 | EASEOUTCUBIC | -8/5/171 | 0.48 / 0.72 / 0.44 |
| 6 | LINEAR | -0/21/172 | 0.57 / 0.69 / 0.42 |
| 6.71 | LINEAR | 7/49/168 | 0.69 / 0.71 / 0.25 |
| 7 | LINEAR | -80/59/73 | 0.45 / 0.81 / 0.04 |
| 7.5 | LINEAR | -48/49/100 | 0.40 / 0.90 / -0.19 |
| 8 | LINEAR | -27/35/118 | 0.41 / 0.97 / -0.40 |
| 8.21 | LINEAR | -40/53/94 | 0.46 / 0.99 / -0.38 |
| 9 | EASEINQUAD | -84/50/42 | 0.38 / 1.05 / -0.30 |
| 10 | LINEAR | -85/47/41 | 0.35 / 0.95 / -0.14 |
| 10.3 | LINEAR | -50/42/68 | 0.34 / 1.01 / -0.18 |
| 10.7 | LINEAR | -26/26/87 | 0.38 / 1.05 / -0.20 |
| 11 | EASEOUTCUBIC | -5/1/198 | 0.50 / 0.70 / 0.54 |
| 12 | LINEAR | -5/22/196 | 0.53 / 0.85 / 0.72 |
| 12.7 | LINEAR | -5/51/189 | 0.62 / 0.83 / 0.57 |
| 13 | LINEAR | -53/76/139 | 0.63 / 0.81 / 0.41 |
| 13.5 | LINEAR | -23/58/169 | 0.56 / 0.81 / 0.20 |
| 14 | LINEAR | -13/38/178 | 0.52 / 0.80 / -0.01 |
| 14.4 | LINEAR | -22/58/157 | 0.56 / 0.79 / -0.06 |
| 16 | EASEINQUAD | -74/67/97 | 0.53 / 0.81 / -0.09 |
| 17 | LINEAR | -74/67/97 | 0.53 / 0.77 / 0.20 |
| 17.3 | LINEAR | -32/52/135 | 0.48 / 0.77 / 0.24 |
| 17.7 | LINEAR | -16/30/151 | 0.47 / 0.77 / 0.29 |
| 18 | LINEAR | -10/5/165 | 0.46 / 0.76 / 0.41 |
| 18.4 | LINEAR | -11/-18/203 | 0.42 / 0.75 / 0.67 |
| 20 | EASEINOUTSINE | -28/-36/224 | 0.30 / 0.76 / 0.66 |
| 32 | LINEAR | -28/-36/224 | 0.30 / 0.76 / 0.66 |
| 33.6 | LINEAR | -21/-9/211 | 0.32 / 0.83 / 0.72 |
| 34.4 | LINEAR | -23/18/200 | 0.37 / 0.88 / 0.76 |
| 36 | LINEAR | -34/44/185 | 0.43 / 0.93 / 0.80 |
| 38 | LINEAR | -60/62/150 | 0.50 / 0.97 / 0.83 |
| 40 | EASEINOUTSINE | -112/61/91 | 0.56 / 1.02 / 0.86 |
| 44 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 46 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 50 | LINEAR | -112/61/91 | 0.57 / 0.52 / 0.56 |

## Demon-Dweller Sword (the cut strikes on tick 26)
`poses/demon_dweller.json`. 0-3 reach into the open book at the left hip, 3-6 pull the sword up, 6-11 swing it out and hold it upright, 11-22 hold while it drinks, 22-25 wind up, 25-27 cut, 27-38 hold, 38-50 lower; no sheath.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -7/1/6 | -3/0/-7 | 0 | 0 |
| 3 | EASEINOUTSINE | 14/22 | 10/-30 | 87/129/3 | -38/0/-8 | -4 | 6 |
| 6 | EASEINOUTSINE | -8/10 | -4/-14 | 150/177/8 | -29/0/-7 | 0 | 2 |
| 8 | EASEINOUTSINE | -4/-10 | 0/14 | 63/205/84 | -12/0/-1 | -4 | 4 |
| 11 | EASEINOUTSINE | -4/-8 | 0/10 | 80/173/180 | -12/0/-1 | -8 | 10 |
| 22 | EASEINOUTSINE | -6/-12 | -4/16 | 77/173/180 | -12/0/-1 | -12 | 14 |
| 24 | EASEINOUTSINE | 2/41 | -1/-54 | 33/186/280 | -12/0/-1 | -14 | 13 |
| 25 | EASEINQUAD | 2/45 | -1/-58 | 33/184/281 | -12/0/-1 | -20 | 18 |
| 26 | LINEAR | 2/4 | 14/-4 | 94/195/246 | -3/0/-7 | -34 | 31 |
| 27 | EASEOUTCUBIC | 2/-24 | 17/33 | 168/180/242 | 33/0/-27 | -36 | 32 |
| 29 | EASEINOUTSINE | 2/-33 | 17/45 | 193/178/243 | 33/0/-27 | -34 | 31 |
| 32 | EASEINOUTSINE | 2/-32 | 15/41 | 183/179/242 | 33/0/-27 | -32 | 29 |
| 38 | EASEINOUTSINE | 2/-32 | 15/41 | 183/179/242 | 33/0/-27 | -32 | 29 |
| 44 | EASEINOUTSINE | 4/0 | 4/0 | 147/167/182 | -12/0/-1 | -10 | 10 |
| 50 | LINEAR | 0/0 | 0/0 | 173/179/186 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | 88/113/-20 | 0.84 / 0.79 / 0.51 |
| 3 | EASEINOUTSINE | 88/113/-20 | 0.96 / 1.29 / 0.12 |
| 5 | LINEAR | 88/113/-20 | 1.00 / 1.35 / 0.14 |
| 5.67 | LINEAR | 116/124/27 | 0.88 / 1.42 / 0.23 |
| 6.33 | LINEAR | 122/143/50 | 0.72 / 1.41 / 0.25 |
| 7 | LINEAR | 119/172/60 | 0.57 / 1.21 / 0.21 |
| 7.5 | LINEAR | 122/184/76 | 0.49 / 1.16 / 0.33 |
| 8 | LINEAR | 120/196/92 | 0.42 / 1.11 / 0.46 |
| 9.18 | LINEAR | 122/212/114 | 0.43 / 1.09 / 0.57 |
| 9.82 | LINEAR | 111/221/145 | 0.41 / 1.14 / 0.65 |
| 11 | EASEINOUTSINE | 89/223/183 | 0.39 / 1.20 / 0.70 |
| 18 | EASEINOUTSINE | 88/223/185 | 0.39 / 1.18 / 0.71 |
| 22 | LINEAR | 86/223/186 | 0.40 / 1.17 / 0.73 |
| 23.5 | LINEAR | 92/228/210 | 0.35 / 1.43 / 0.52 |
| 25 | EASEINQUAD | 92/147/255 | 0.26 / 0.99 / -0.11 |
| 26 | LINEAR | 92/147/255 | 0.26 / 0.95 / 0.17 |
| 26.3 | LINEAR | 121/150/272 | 0.25 / 0.97 / 0.10 |
| 26.7 | LINEAR | 150/157/296 | 0.34 / 0.92 / 0.08 |
| 27 | LINEAR | 171/175/348 | 0.47 / 0.74 / 0.43 |
| 27.6 | LINEAR | 169/198/383 | 0.42 / 0.75 / 0.67 |
| 30 | EASEINOUTSINE | 152/216/404 | 0.30 / 0.76 / 0.66 |
| 38 | EASEINOUTSINE | 152/216/404 | 0.30 / 0.76 / 0.66 |
| 46 | LINEAR | 148/213/406 | 0.31 / 0.44 / 0.66 |

## Demon-Destroyer Sword (the cut strikes on tick 24)
`poses/demon_destroyer.json`. 0-11 out of the book as above, 11-18 hold still, 18-22 raise, 22-25 one quiet cut straight down, 25-40 hold, 40-52 lower; no sheath.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/0 | 0/0 | -7/1/6 | -3/0/-7 | 0 | 0 |
| 3 | EASEINOUTSINE | 14/22 | 10/-30 | 87/129/3 | -38/0/-8 | -4 | 6 |
| 6 | EASEINOUTSINE | -8/10 | -4/-14 | 150/177/8 | -29/0/-7 | 0 | 2 |
| 8 | EASEINOUTSINE | -4/-10 | 0/14 | 63/205/84 | -12/0/-1 | -4 | 4 |
| 11 | EASEINOUTSINE | -4/-8 | 0/10 | 80/173/180 | -12/0/-1 | -8 | 10 |
| 18 | EASEINOUTSINE | -6/-12 | -4/16 | 77/173/180 | -12/0/-1 | -12 | 14 |
| 22 | EASEINQUAD | -2/-8 | -14/10 | 30/184/184 | -12/0/-1 | -6 | 16 |
| 23 | LINEAR | 0/-4 | 0/6 | 84/186/180 | -12/0/-1 | -20 | 22 |
| 24 | LINEAR | -6/-4 | 14/6 | 150/182/175 | -3/0/-7 | -30 | 26 |
| 25 | EASEOUTCUBIC | -10/-8 | 20/10 | 196/177/175 | 33/0/-27 | -34 | 28 |
| 30 | EASEINOUTSINE | -10/-8 | 20/10 | 196/177/175 | 33/0/-27 | -34 | 28 |
| 40 | EASEINOUTSINE | -10/-8 | 20/10 | 196/177/175 | 33/0/-27 | -34 | 28 |
| 46 | EASEINOUTSINE | 4/0 | 4/0 | 147/167/182 | -12/0/-1 | -10 | 10 |
| 52 | LINEAR | 0/0 | 0/0 | 173/179/186 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | 88/113/-20 | 0.84 / 0.79 / 0.51 |
| 3 | EASEINOUTSINE | 88/113/-20 | 0.96 / 1.29 / 0.12 |
| 5 | LINEAR | 88/113/-20 | 1.00 / 1.35 / 0.14 |
| 5.67 | LINEAR | 116/124/27 | 0.88 / 1.42 / 0.23 |
| 6.33 | LINEAR | 122/143/50 | 0.72 / 1.41 / 0.25 |
| 7 | LINEAR | 119/172/60 | 0.57 / 1.21 / 0.21 |
| 7.5 | LINEAR | 122/184/76 | 0.49 / 1.16 / 0.33 |
| 8 | LINEAR | 120/196/92 | 0.42 / 1.11 / 0.46 |
| 9.18 | LINEAR | 122/212/114 | 0.43 / 1.09 / 0.57 |
| 9.82 | LINEAR | 111/221/145 | 0.41 / 1.14 / 0.65 |
| 11 | EASEINOUTSINE | 89/223/183 | 0.39 / 1.20 / 0.70 |
| 18 | EASEINOUTSINE | 88/223/185 | 0.39 / 1.18 / 0.71 |
| 20 | EASEINOUTSINE | 86/222/182 | 0.39 / 1.15 / 0.69 |
| 22 | LINEAR | 49/215/199 | 0.36 / 1.21 / 0.65 |
| 22.7 | LINEAR | 74/219/184 | 0.25 / 1.29 / 0.59 |
| 23 | LINEAR | 100/220/166 | 0.22 / 1.40 / 0.55 |
| 23.5 | LINEAR | 136/215/140 | 0.27 / 1.51 / 0.55 |
| 24 | LINEAR | 163/199/112 | 0.42 / 1.50 / 0.59 |
| 24.5 | LINEAR | 170/181/99 | 0.48 / 1.38 / 0.61 |
| 25 | EASEOUTCUBIC | 169/163/87 | 0.49 / 1.24 / 0.61 |
| 36 | EASEINOUTSINE | 169/163/87 | 0.49 / 1.24 / 0.61 |
| 44 | LINEAR | 169/163/87 | 0.47 / 0.90 / 0.83 |

## Blade Flurry (steel; cuts on ticks 4, 7, 11)
`poses/blade_flurry.json`. 0-2 grip and draw, one steep cut down to the right, one back up to the left, one across to the upper right, 11-18 hold, 18-30 sheathe.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINQUAD | 2/24 | 8/-30 | -124/-30/83 | -12/0/-1 | -6 | 8 |
| 3 | EASEINQUAD | 2/14 | -2/-19 | -160/-4/37 | -12/0/-1 | -12 | 12 |
| 4 | LINEAR | 2/1 | 8/-1 | -85/-4/26 | -12/0/-1 | -18 | 18 |
| 5 | EASEOUTCUBIC | 2/-14 | 17/18 | -16/0/28 | 33/0/-27 | -25 | 25 |
| 6 | EASEINQUAD | 2/-30 | 11/40 | -14/-0/70 | -12/0/-1 | -12 | 12 |
| 7 | LINEAR | 2/-1 | 8/1 | -85/-8/73 | -12/0/-1 | -6 | 6 |
| 8 | EASEOUTCUBIC | 2/29 | 5/-39 | -164/-5/86 | 33/0/-27 | 1 | -1 |
| 10 | EASEINQUAD | 2/28 | 12/-38 | -166/-1/117 | -12/0/-1 | -12 | 12 |
| 11 | LINEAR | 2/1 | 8/-1 | -96/-8/113 | -12/0/-1 | -21 | 21 |
| 12 | EASEOUTCUBIC | 2/-27 | 4/37 | -17/-1/101 | 33/0/-27 | -30 | 30 |
| 14 | EASEINOUTSINE | 2/-33 | 13/42 | 3/1/108 | 33/0/-27 | -34 | 30 |
| 18 | EASEINOUTSINE | 2/-33 | 13/42 | 3/1/108 | 33/0/-27 | -34 | 30 |
| 23 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 27 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 30 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 31 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 32 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 36 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.74 / 0.51 |
| 1 | LINEAR | -107/31/98 | 0.35 / 1.16 / 0.75 |
| 2.15 | LINEAR | -100/30/77 | 0.30 / 1.06 / 0.45 |
| 2.63 | LINEAR | -92/47/58 | 0.37 / 0.97 / 0.06 |
| 3 | EASEINQUAD | -84/51/40 | 0.38 / 1.06 / -0.28 |
| 4 | LINEAR | -85/48/38 | 0.36 / 0.96 / -0.16 |
| 4.33 | LINEAR | -51/41/64 | 0.33 / 1.04 / -0.20 |
| 4.67 | LINEAR | -28/25/80 | 0.37 / 1.10 / -0.24 |
| 5 | EASEOUTCUBIC | -5/0/204 | 0.50 / 0.72 / 0.54 |
| 6 | LINEAR | 4/18/204 | 0.61 / 0.81 / 0.69 |
| 6.71 | LINEAR | 13/47/196 | 0.73 / 0.77 / 0.46 |
| 7 | LINEAR | -71/69/103 | 0.55 / 0.77 / 0.22 |
| 7.5 | LINEAR | -35/55/136 | 0.49 / 0.80 / 0.03 |
| 8 | LINEAR | -19/37/151 | 0.48 / 0.83 / -0.15 |
| 8.41 | LINEAR | -50/46/140 | 0.37 / 0.86 / 0.06 |
| 10 | EASEINQUAD | -86/46/124 | 0.34 / 0.97 / 0.26 |
| 11 | LINEAR | -86/46/124 | 0.34 / 1.02 / 0.48 |
| 11.3 | LINEAR | -52/40/150 | 0.33 / 0.96 / 0.45 |
| 11.7 | LINEAR | -25/27/173 | 0.39 / 0.90 / 0.48 |
| 12 | LINEAR | -11/5/192 | 0.45 / 0.89 / 0.58 |
| 12.4 | LINEAR | -12/-17/201 | 0.41 / 0.80 / 0.61 |
| 14 | EASEINOUTSINE | -26/-37/220 | 0.32 / 0.75 / 0.64 |
| 18 | LINEAR | -26/-37/220 | 0.32 / 0.75 / 0.64 |
| 19.6 | LINEAR | -21/-10/208 | 0.33 / 0.81 / 0.70 |
| 20.4 | LINEAR | -23/18/200 | 0.37 / 0.88 / 0.76 |
| 22 | LINEAR | -34/44/185 | 0.43 / 0.93 / 0.80 |
| 24 | LINEAR | -60/62/150 | 0.50 / 0.97 / 0.83 |
| 26 | EASEINOUTSINE | -112/61/91 | 0.56 / 1.02 / 0.86 |
| 30 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 32 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 36 | LINEAR | -112/61/91 | 0.57 / 0.52 / 0.56 |

## Sword Step (steel; he runs on ticks 3-6, the cut strikes on 5)
`poses/sword_step.json`. 0-3 crouch with the hand on the grip, 3-4 drawn while running, 4-6 level cut in passing, 6-13 low stance, 13-25 sheathe; the way itself is the dash of the page.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINQUAD | -20/38 | 30/-44 | -53/-65/0 | -12/0/-1 | -40 | 34 |
| 3 | LINEAR | -26/42 | 36/-48 | -53/-65/0 | -12/0/-1 | -58 | 46 |
| 4 | LINEAR | -26/34 | 36/-40 | -135/-33/94 | -12/0/-1 | -20 | 20 |
| 5 | LINEAR | -22/6 | 30/-8 | -91/-10/80 | -3/0/-7 | 40 | -44 |
| 6 | EASEOUTCUBIC | -20/-26 | 28/30 | -15/-1/71 | 33/0/-27 | -30 | 26 |
| 8 | EASEINOUTSINE | -18/-34 | 26/40 | 3/2/71 | 33/0/-27 | -52 | 42 |
| 13 | EASEINOUTSINE | -18/-34 | 26/40 | 3/2/71 | 33/0/-27 | -52 | 42 |
| 18 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 22 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 25 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 26 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 27 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 31 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.72 / 0.51 |
| 2 | EASEINQUAD | -107/31/98 | 0.33 / 1.08 / 0.49 |
| 3 | EASEINQUAD | -107/31/98 | 0.33 / 1.10 / 0.55 |
| 4 | EASEINQUAD | -88/31/87 | 0.24 / 1.00 / -0.04 |
| 5 | LINEAR | -88/31/87 | 0.24 / 0.98 / 0.26 |
| 5.33 | LINEAR | -58/31/105 | 0.25 / 0.96 / 0.18 |
| 5.67 | LINEAR | -28/25/132 | 0.36 / 0.87 / 0.20 |
| 6 | LINEAR | -10/6/171 | 0.46 / 0.77 / 0.48 |
| 6.62 | LINEAR | -11/-17/203 | 0.41 / 0.77 / 0.68 |
| 9 | EASEINOUTSINE | -28/-36/224 | 0.30 / 0.76 / 0.66 |
| 13 | LINEAR | -28/-36/224 | 0.30 / 0.76 / 0.66 |
| 14.6 | LINEAR | -21/-9/211 | 0.32 / 0.83 / 0.72 |
| 15.4 | LINEAR | -23/18/200 | 0.37 / 0.88 / 0.76 |
| 17 | LINEAR | -34/44/185 | 0.43 / 0.93 / 0.80 |
| 19 | LINEAR | -60/62/150 | 0.50 / 0.97 / 0.83 |
| 21 | EASEINOUTSINE | -112/61/91 | 0.56 / 1.02 / 0.86 |
| 25 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 27 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 31 | LINEAR | -112/61/91 | 0.57 / 0.52 / 0.56 |

## Crescent Wave (steel; the cut leaves the blade on tick 5, lands on 14)
`poses/crescent_wave.json`. 0-2 draw, 2-4 the sword sinks behind the right hip, 4-6 the body turns through to the left, 9-18 hold, 18-30 sheathe.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINOUTSINE | 0/16 | 10/-20 | -124/-30/83 | -12/0/-1 | -6 | 8 |
| 4 | EASEINQUAD | -10/-50 | 18/58 | -168/26/229 | -44/-31/0 | 24 | -26 |
| 5 | LINEAR | -6/-8 | 14/8 | -98/7/254 | -12/0/-1 | -6 | 4 |
| 6 | EASEOUTCUBIC | 0/32 | 4/-40 | -16/1/260 | -3/0/-7 | -34 | 30 |
| 9 | EASEINOUTSINE | 0/42 | 4/-50 | -6/-1/260 | -3/0/-7 | -34 | 32 |
| 18 | EASEINOUTSINE | 0/42 | 4/-50 | -6/-1/260 | -3/0/-7 | -34 | 32 |
| 23 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/380 | -12/0/-1 | -12 | 12 |
| 27 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/466 | -12/0/-1 | -8 | 10 |
| 30 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/499 | -12/0/-1 | -4 | 6 |
| 31 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 32 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 36 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.72 / 0.51 |
| 1 | LINEAR | -107/31/98 | 0.36 / 1.10 / 0.49 |
| 1.54 | LINEAR | -74/36/130 | 0.31 / 1.05 / 0.43 |
| 1.78 | LINEAR | -47/26/162 | 0.30 / 1.01 / 0.42 |
| 2 | LINEAR | -34/7/187 | 0.29 / 1.00 / 0.45 |
| 2.22 | LINEAR | -36/-16/206 | 0.27 / 1.00 / 0.44 |
| 2.46 | LINEAR | -51/-36/230 | 0.24 / 1.00 / 0.40 |
| 3 | EASEINQUAD | -83/-46/267 | 0.25 / 0.99 / 0.34 |
| 4 | EASEINQUAD | -88/-32/247 | 0.19 / 1.11 / 0.21 |
| 5 | LINEAR | -88/-32/247 | 0.19 / 1.15 / -0.08 |
| 5.33 | LINEAR | -62/-21/238 | 0.15 / 1.15 / 0.06 |
| 5.67 | LINEAR | -38/-11/233 | 0.23 / 1.12 / 0.18 |
| 6 | LINEAR | -15/-2/231 | 0.40 / 1.09 / 0.23 |
| 6.38 | LINEAR | -1/15/223 | 0.56 / 0.98 / 0.36 |
| 6.92 | LINEAR | 6/37/213 | 0.66 / 0.84 / 0.40 |
| 9 | EASEINOUTSINE | -5/62/193 | 0.66 / 0.73 / 0.42 |
| 18 | EASEINOUTSINE | -5/62/193 | 0.66 / 0.73 / 0.42 |
| 22 | LINEAR | -34/44/185 | 0.43 / 0.93 / 0.80 |
| 24 | LINEAR | -60/62/150 | 0.50 / 0.97 / 0.83 |
| 26 | EASEINOUTSINE | -112/61/91 | 0.56 / 1.02 / 0.86 |
| 30 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 32 | EASEINOUTSINE | -112/61/91 | 0.57 / 0.93 / 0.50 |
| 36 | LINEAR | -112/61/91 | 0.57 / 0.52 / 0.56 |

## Light Thrust (steel; strikes on tick 5)
`poses/light_thrust.json`. 0-2 draw, 2-4 the sword back to the ribs, the left hand aims, 4-6 lunge with the right shoulder in front, 6-13 hold, 13-25 sheathe.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINOUTSINE | 2/22 | 8/-26 | -124/-30/83 | -12/0/-1 | -4 | 6 |
| 4 | EASEINQUAD | 4/-44 | -8/48 | 20/-8/13 | -84/-15/0 | 10 | -14 |
| 5 | EASEOUTCUBIC | -12/10 | 18/-14 | -3/-2/6 | -12/0/-15 | -34 | 26 |
| 6 | EASEINOUTSINE | -22/40 | 30/-48 | -10/-3/2 | 33/0/-21 | -56 | 44 |
| 13 | EASEINOUTSINE | -22/40 | 30/-48 | -10/-3/2 | 33/0/-21 | -56 | 44 |
| 18 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 22 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 25 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 26 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 27 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 31 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.72 / 0.51 |
| 1 | LINEAR | -107/31/98 | 0.36 / 1.10 / 0.49 |
| 2 | LINEAR | -78/34/112 | 0.23 / 1.05 / 0.49 |
| 3 | LINEAR | -47/33/131 | 0.20 / 0.99 / 0.50 |
| 3.71 | LINEAR | -25/26/147 | 0.20 / 0.87 / 0.47 |
| 4 | EASEINQUAD | -8/13/166 | 0.21 / 0.75 / 0.53 |
| 5 | EASEOUTCUBIC | -6/10/169 | 0.76 / 0.78 / 0.34 |
| 6 | EASEINOUTSINE | -5/9/169 | 0.86 / 0.79 / 0.32 |
| 9 | EASEINOUTSINE | -9/3/177 | 0.68 / 0.69 / 0.46 |
| 13 | LINEAR | -12/-6/183 | 0.53 / 0.64 / 0.52 |
| 15 | LINEAR | -24/18/184 | 0.42 / 0.78 / 0.64 |
| 17 | LINEAR | -43/39/171 | 0.35 / 0.92 / 0.72 |
| 19 | LINEAR | -68/54/140 | 0.43 / 0.99 / 0.80 |
| 21 | EASEINOUTSINE | -109/52/94 | 0.49 / 1.06 / 0.86 |
| 25 | EASEINOUTSINE | -109/52/94 | 0.50 / 0.97 / 0.50 |
| 27 | EASEINOUTSINE | -109/52/94 | 0.50 / 0.97 / 0.50 |
| 31 | LINEAR | -109/52/94 | 0.50 / 0.56 / 0.56 |

## Rising Cleave (steel; strikes on tick 5)
`poses/rising_cleave.json`. 0-2 draw, 2-4 deep into the knees, the point behind him, 4-6 one cut from the heel to the sky, 8-16 hold, 16-28 sheathe.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINOUTSINE | 0/10 | 12/-10 | -124/-30/83 | -12/0/-1 | -10 | 12 |
| 4 | EASEINQUAD | -26/-18 | 38/22 | -196/0/171 | -12/0/-1 | -46 | 36 |
| 5 | LINEAR | -10/-4 | 16/6 | -110/0/171 | -3/0/-7 | -34 | 28 |
| 6 | EASEOUTCUBIC | -14/0 | -8/0 | -21/-0/171 | 33/0/-27 | -22 | 20 |
| 8 | EASEINOUTSINE | -22/0 | -14/8 | 9/0/171 | 33/0/-27 | -18 | 16 |
| 16 | EASEINOUTSINE | -22/0 | -14/8 | 9/0/171 | 33/0/-27 | -18 | 16 |
| 21 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/20 | -12/0/-1 | -12 | 12 |
| 25 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/106 | -12/0/-1 | -8 | 10 |
| 28 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/139 | -12/0/-1 | -4 | 6 |
| 29 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 30 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 34 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.72 / 0.51 |
| 1 | LINEAR | -107/31/98 | 0.36 / 1.10 / 0.49 |
| 1.33 | LINEAR | -81/37/135 | 0.31 / 1.12 / 0.55 |
| 1.5 | LINEAR | -63/26/170 | 0.25 / 1.15 / 0.58 |
| 1.67 | LINEAR | -56/11/199 | 0.20 / 1.19 / 0.60 |
| 2 | LINEAR | -61/-4/225 | 0.15 / 1.21 / 0.57 |
| 3.41 | LINEAR | -72/12/202 | 0.15 / 1.29 / 0.57 |
| 4 | EASEINQUAD | -89/22/175 | 0.20 / 1.33 / 0.61 |
| 5 | LINEAR | -89/22/175 | 0.20 / 1.45 / 0.66 |
| 5.33 | LINEAR | -61/26/191 | 0.22 / 1.29 / 0.72 |
| 5.67 | LINEAR | -35/18/205 | 0.29 / 1.17 / 0.75 |
| 6 | LINEAR | -14/4/219 | 0.42 / 1.12 / 0.81 |
| 6.38 | LINEAR | -9/-18/229 | 0.47 / 1.09 / 0.85 |
| 6.92 | LINEAR | -11/-42/239 | 0.48 / 1.06 / 0.87 |
| 9 | EASEINOUTSINE | -27/-64/258 | 0.50 / 1.01 / 0.87 |
| 16 | LINEAR | -29/-60/259 | 0.46 / 0.99 / 0.87 |
| 17.3 | LINEAR | -11/-36/252 | 0.47 / 1.09 / 0.96 |
| 18 | LINEAR | 1/-10/246 | 0.56 / 1.13 / 1.00 |
| 18.7 | LINEAR | 7/18/241 | 0.64 / 1.10 / 0.99 |
| 20 | LINEAR | 5/47/238 | 0.67 / 1.07 / 0.97 |
| 22 | LINEAR | -51/66/159 | 0.56 / 0.96 / 0.85 |
| 24 | EASEINOUTSINE | -113/64/90 | 0.59 / 1.01 / 0.86 |
| 28 | EASEINOUTSINE | -113/64/90 | 0.60 / 0.92 / 0.50 |
| 30 | EASEINOUTSINE | -113/64/90 | 0.60 / 0.92 / 0.50 |
| 34 | LINEAR | -113/64/90 | 0.60 / 0.51 / 0.56 |

## Sovereign Blade (steel; strikes on tick 9)
`poses/sovereign_blade.json`. 0-2 draw, 2-6 the sword circles down and behind him, 6-10 over the head like a wheel with a long step, 12-24 hold, 24-36 sheathe.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 4/16 | 6/-24 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 2 | EASEINOUTSINE | 0/10 | 8/-10 | -124/-30/83 | -12/0/-1 | -6 | 8 |
| 4 | EASEINOUTSINE | -6/-40 | 16/46 | -186/7/189 | -68/-24/0 | -20 | 22 |
| 6 | EASEINQUAD | 0/-44 | 4/50 | -246/15/176 | -93/-21/0 | -6 | 14 |
| 7 | LINEAR | -2/-20 | -14/26 | -201/-5/352 | -103/-24/0 | -26 | 14 |
| 8 | LINEAR | -4/-8 | -6/10 | -147/4/356 | -3/0/-7 | -44 | 30 |
| 9 | LINEAR | -14/-4 | 18/6 | -96/4/360 | 33/0/-27 | -56 | 42 |
| 10 | EASEOUTCUBIC | -24/-6 | 30/8 | -65/2/362 | 33/0/-27 | -62 | 48 |
| 12 | EASEINOUTSINE | -30/-6 | 36/8 | -124/-14/526 | 33/0/-27 | -62 | 48 |
| 24 | EASEINOUTSINE | -30/-6 | 36/8 | -124/-14/526 | 33/0/-27 | -62 | 48 |
| 29 | EASEINOUTSINE | 4/4 | 4/-6 | -56/-7/380 | -12/0/-1 | -12 | 12 |
| 33 | EASEINOUTSINE | 12/22 | 6/-30 | -136/-8/466 | -12/0/-1 | -8 | 10 |
| 36 | EASEINOUTSINE | 14/18 | 8/-26 | -158/25/499 | -12/0/-1 | -4 | 6 |
| 37 | EASEINOUTSINE | 14/18 | 8/-26 | -53/-65/0 | -12/0/-1 | -4 | 6 |
| 38 | EASEINOUTSINE | 6/14 | 6/-20 | -53/-65/0 | -12/0/-1 | 0 | 0 |
| 42 | LINEAR | 0/0 | 0/0 | -7/0/6 | -3/0/-7 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -107/31/98 | 0.36 / 0.72 / 0.51 |
| 1 | LINEAR | -107/31/98 | 0.36 / 1.10 / 0.49 |
| 1.67 | LINEAR | -92/36/132 | 0.32 / 1.13 / 0.60 |
| 2 | LINEAR | -78/34/166 | 0.27 / 1.17 / 0.69 |
| 2.33 | LINEAR | -72/26/196 | 0.21 / 1.22 / 0.71 |
| 3 | EASEINOUTSINE | -73/15/221 | 0.15 / 1.22 / 0.67 |
| 5 | LINEAR | -94/18/208 | -0.06 / 1.13 / 0.73 |
| 5.33 | LINEAR | -97/14/232 | -0.06 / 1.24 / 0.57 |
| 5.5 | LINEAR | -100/9/257 | -0.06 / 1.27 / 0.43 |
| 5.67 | LINEAR | -103/1/282 | -0.06 / 1.19 / 0.37 |
| 6 | LINEAR | -106/-5/307 | -0.05 / 1.13 / 0.41 |
| 6.5 | LINEAR | -106/-7/325 | 0.01 / 1.23 / 0.41 |
| 7 | EASEINQUAD | -106/-17/344 | 0.09 / 1.35 / 0.50 |
| 8 | LINEAR | -111/-24/365 | 0.21 / 1.29 / 0.52 |
| 8.5 | LINEAR | -82/-32/350 | 0.17 / 1.42 / 0.54 |
| 9 | LINEAR | -49/-32/327 | 0.24 / 1.53 / 0.57 |
| 9.5 | LINEAR | -24/-22/303 | 0.37 / 1.50 / 0.63 |
| 10 | EASEOUTCUBIC | -11/-3/282 | 0.48 / 1.35 / 0.66 |
| 12 | EASEINOUTSINE | -14/25/260 | 0.51 / 1.11 / 0.73 |
| 24 | LINEAR | -14/25/260 | 0.51 / 1.11 / 0.73 |
| 26 | LINEAR | -13/35/231 | 0.53 / 0.99 / 0.84 |
| 28 | LINEAR | -18/49/206 | 0.53 / 0.97 / 0.89 |
| 30 | LINEAR | -56/64/154 | 0.53 / 0.96 / 0.84 |
| 32 | EASEINOUTSINE | -113/64/90 | 0.59 / 1.01 / 0.86 |
| 36 | EASEINOUTSINE | -113/64/90 | 0.60 / 0.92 / 0.50 |
| 38 | EASEINOUTSINE | -113/64/90 | 0.60 / 0.92 / 0.50 |
| 42 | LINEAR | -113/64/90 | 0.60 / 0.51 / 0.56 |
