# Bone Magic: movements and wiring
Plain player, six normal parts. Directions: forward / up / right. Zenon is cold: upright, no wasted step, the head hardly moves.

## Rows for spell_arts.txt
```
ossuary BONE_FX2=front*6:46!
demon_sword_dainsleif BONE_FX2=hide +cast@5:44
spatial_rupture BONE_FX3=burst*2:16 +cast@22:26
bone_spear BONE_FX1=hide BONE_FX3=burst*3:20 MAGIC_CIRCLE_EXPLOSION=hide +cast@3:30
bone_armor WEAPON_CONSTRUCTS=front
rib_cage BONE_FX2=front*1.3
bone_rain BONE_FX1=front*1.6:80!
```
The factors of rib_cage and bone_rain are carried over by reckoning (drawn radius 1.9 and 4.5) and have to be checked in the game.

## Wishes to whoever wires it (looks only, damage and timing stay)
1. Server props FANG, DAINSLEIF and SLASH are hidden while this drawing is on (else everything is there twice).
2. The sword needs the real hand: `HqBone.hand`, `HqBone.dir`, `HqBone.edge` as in Sword Magic; `HqBoneSpace.sword(...)` can also be drawn by the prop.
3. Bone Bullets: with length under 5 only the barrel at the hand is drawn, the flying bullets are the server's (they spread by chance, only it knows where to). Their painter should use the model `bo_bullet`. Without that: `+cast@28:30`, then five drawn bullets fly nearly straight ahead and go through a foe that stands nearer.
4. Spatial Rupture always draws three cuts; the server sends one to three. The number should be handed over.
5. Bone Armor lasts 240 ticks and is drawn for as long as the shape is sent. The plates stand on the body, but do not follow a turning trunk or a moving arm: for the game better worn (model `bo_plate`: shoulder, breast, back).

## Eternal Fangs (46 ticks)
| ticks | body | bone |
|---|---|---|
| 0-3 | right hand from the hip straight up (.35, 1, .1), fingers spread; left arm hangs, legs a step apart | wave 1 (hit 1): eight low fangs out of the ground |
| 6-9 | stands; the shoulders jerk back 4 degrees | wave 2 (hit 7) |
| 12-15 | the same | wave 3, the tall ones (hit 13) |
| 22-28 | hand sinks | they stand |
| 26-46 | turns the head away | they crack from the point down, fall, dust |

## Bone Bullets (30 ticks)
| ticks | body | bone |
|---|---|---|
| 0-1 | right arm straight ahead (.85, -.35, -.25), palm open; left arm hangs; right foot back | a hollow barrel of six staves in front of the palm |
| 0, 2, 4, 6, 8 | the arm jerks back 6 degrees each time, the shoulder follows | a shot each, the barrel springs open |
| 13-20 | arm sinks | the barrel breaks up stave by stave |

## Bone Armor
| ticks | body | bone |
|---|---|---|
| 0-3 | right hand ahead, closes to a fist; left arm a little off the body | six staves out of the ground |
| 2, 3, 4, 5 | a short jolt of the trunk (3 degrees) per plate | shoulder, shoulder, breast, back snap shut |
| 9-16 | arm sinks | the staves break |

## Rib Cage (60 ticks)
| ticks | body | bone |
|---|---|---|
| 0-3 | right palm at the foe | nine staves past him in three thrusts |
| 4-7 | fingers close | short bars across |
| 10, 20, 30, 40 | the fist turns a little | the cage jerks tighter, splinters |
| 42-48 | arm sinks | it breaks from above |

## Bone Rain (80 ticks)
| ticks | body | bone |
|---|---|---|
| 0-3 | right hand up | six posts, arms over the field |
| each beat (15) | the hand drops by a third and goes up again | spears grow down from the frame from five ticks before, shoot down on the beat |
| 60-66 | hand sinks | the frame breaks from above |

## dainsleif
Both hands on the grip. Degrees, vanilla pitch/yaw/roll; keys for the mod in poses/dainsleif.json.
0-2 the sword grows out of the hands; cuts on 3 (upper left to lower right), 9 (back, rising), 15 (straight down into the ground); hold to 21; it cracks from 30.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/10 | 4/-14 | -34/-16/-14 | -32/0/24 | -6 | 8 |
| 1 | EASEINQUAD | 0/20 | 4/-26 | -65/-34/1 | -61/23/0 | -10 | 12 |
| 2 | EASEINQUAD | 0/26 | 8/-33 | -159/-5/69 | -124/-30/0 | -14 | 12 |
| 3 | LINEAR | 0/1 | 8/-1 | -106/-18/53 | -84/20/0 | -22 | 20 |
| 4 | EASEOUTCUBIC | 0/-25 | 15/31 | -35/-3/25 | -62/68/0 | -30 | 28 |
| 5 | EASEINOUTSINE | 0/-28 | 14/35 | -34/5/21 | -61/68/0 | -30 | 28 |
| 6 | EASEINOUTSINE | 0/-30 | 5/41 | -39/5/39 | -71/70/0 | 18 | -18 |
| 8 | EASEINQUAD | 0/-29 | 8/37 | -40/-1/43 | -71/70/0 | -14 | 12 |
| 9 | LINEAR | 0/-1 | 8/1 | -106/-14/67 | -82/24/0 | -22 | 20 |
| 10 | EASEOUTCUBIC | 0/28 | 8/-36 | -160/-4/80 | -104/-38/0 | -30 | 28 |
| 11 | EASEINOUTSINE | 0/32 | 8/-40 | -160/-2/80 | -105/-40/0 | -30 | 28 |
| 12 | EASEINOUTSINE | 0/5 | -12/-7 | -155/-10/31 | -144/34/0 | -8 | 16 |
| 14 | EASEINQUAD | 0/5 | 8/-6 | -154/-9/31 | -143/34/0 | -14 | 12 |
| 15 | LINEAR | 0/0 | 8/-0 | -89/-22/6 | -85/22/0 | -27 | 25 |
| 16 | EASEOUTCUBIC | 0/-4 | 31/5 | -30/-8/-15 | -26/0/30 | -40 | 38 |
| 17 | EASEINOUTSINE | 0/-5 | 34/6 | -26/-7/-16 | -23/0/30 | -40 | 38 |
| 21 | EASEINOUTSINE | 0/-5 | 34/6 | -26/-7/-16 | -23/0/30 | -40 | 38 |
| 27 | EASEINOUTSINE | 0/4 | 4/-4 | -29/4/-25 | -25/0/21 | -10 | 10 |
| 34 | LINEAR | 0/0 | 0/0 | -3/-0/3 | -3/0/-3 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -55/-39/-47 | 0.43 / 0.86 / 0.81 |
| 1 | LINEAR | -70/-45/-28 | 0.45 / 0.97 / 0.77 |
| 1.71 | LINEAR | -76/-42/9 | 0.38 / 1.19 / 0.60 |
| 2 | EASEINQUAD | -82/-55/41 | 0.42 / 1.43 / 0.48 |
| 3 | LINEAR | -82/-55/41 | 0.42 / 1.36 / 0.68 |
| 3.33 | LINEAR | -47/-44/13 | 0.39 / 1.44 / 0.62 |
| 3.67 | LINEAR | -23/-28/-8 | 0.45 / 1.51 / 0.63 |
| 4 | EASEOUTCUBIC | -8/-5/-51 | 0.56 / 1.41 / 0.92 |
| 8 | LINEAR | 3/-19/-55 | 0.66 / 1.43 / 0.98 |
| 8.71 | LINEAR | 14/-47/-52 | 0.75 / 1.50 / 0.85 |
| 9 | LINEAR | 95/-133/-120 | 0.36 / 1.40 / 0.58 |
| 9.5 | LINEAR | 134/-129/-157 | 0.43 / 1.56 / 0.39 |
| 10 | LINEAR | 156/-144/-177 | 0.47 / 1.64 / 0.18 |
| 10.5 | LINEAR | 139/-141/-185 | 0.39 / 1.51 / 0.40 |
| 11.2 | LINEAR | 115/-142/-180 | 0.31 / 1.33 / 0.50 |
| 14 | EASEINQUAD | 93/-143/-179 | 0.31 / 1.13 / 0.56 |
| 15 | LINEAR | 93/-143/-179 | 0.31 / 1.01 / 0.60 |
| 15.3 | LINEAR | 124/-145/-200 | 0.31 / 1.17 / 0.63 |
| 15.7 | LINEAR | 153/-154/-226 | 0.42 / 1.25 / 0.72 |
| 16 | EASEOUTCUBIC | 169/-175/-252 | 0.54 / 1.18 / 0.83 |
| 16.8 | LINEAR | 169/-175/-252 | 0.54 / 1.18 / 0.83 |
| 17.9 | LINEAR | 154/-175/-264 | 0.36 / 1.08 / 0.86 |
| 19 | EASEINOUTSINE | 138/-173/-270 | 0.21 / 1.02 / 0.84 |
| 25 | EASEINOUTSINE | 151/-169/-273 | 0.27 / 1.01 / 0.82 |
| 38 | LINEAR | 151/-171/-276 | 0.27 / 0.76 / 0.84 |

## spatial_rupture
Both hands on the grip. Degrees, vanilla pitch/yaw/roll; keys for the mod in poses/spatial_rupture.json.
0-3 the sword grows; one wide cut on 4, three cuts fly off; hold to 12; it cracks from 13.

| Tick | Easing | Head p/y | Torso p/y | Right arm p/y/r | Left arm p/y/r | Right leg p | Left leg p |
|---|---|---|---|---|---|---|---|
| 0 | EASEINOUTSINE | 0/10 | 4/-14 | -34/-16/-14 | -32/0/24 | -6 | 8 |
| 1 | EASEINQUAD | 0/20 | 4/-26 | -65/-34/1 | -61/23/0 | -10 | 12 |
| 3 | EASEINQUAD | 0/26 | 8/-33 | -159/-5/69 | -124/-30/0 | -14 | 12 |
| 4 | LINEAR | 0/1 | 8/-1 | -106/-18/53 | -84/20/0 | -27 | 25 |
| 5 | EASEOUTCUBIC | 0/-20 | 21/25 | -43/-10/27 | -63/63/0 | -40 | 38 |
| 6 | EASEINOUTSINE | 0/-28 | 23/35 | -38/-8/26 | -62/66/0 | -40 | 38 |
| 12 | EASEINOUTSINE | 0/-28 | 23/35 | -38/-8/26 | -62/66/0 | -40 | 38 |
| 18 | EASEINOUTSINE | 0/4 | 4/-4 | -29/4/-25 | -25/0/21 | -10 | 10 |
| 24 | LINEAR | 0/0 | 0/0 | -3/-0/3 | -3/0/-3 | 0 | 0 |

First person (right arm only):

| Tick | Easing | Right arm p/y/r | Shoulder, blocks ahead / up / right |
|---|---|---|---|
| 0 | EASEINOUTSINE | -55/-39/-47 | 0.43 / 0.86 / 0.81 |
| 1 | LINEAR | -70/-45/-28 | 0.45 / 0.97 / 0.77 |
| 2.41 | LINEAR | -76/-42/9 | 0.38 / 1.19 / 0.60 |
| 3 | EASEINQUAD | -82/-55/41 | 0.42 / 1.43 / 0.48 |
| 4 | LINEAR | -82/-55/41 | 0.42 / 1.36 / 0.68 |
| 4.33 | LINEAR | -47/-44/13 | 0.39 / 1.44 / 0.62 |
| 4.67 | LINEAR | -23/-28/-8 | 0.45 / 1.51 / 0.63 |
| 5 | EASEOUTCUBIC | -8/-5/-51 | 0.56 / 1.41 / 0.92 |
| 5.8 | EASEINOUTSINE | -8/-5/-51 | 0.56 / 1.41 / 0.92 |
| 12 | EASEINOUTSINE | -42/-2/-82 | 0.21 / 1.10 / 0.82 |
| 18 | EASEINOUTSINE | -30/-9/-87 | 0.27 / 1.06 / 0.81 |
| 26 | LINEAR | -29/-7/-90 | 0.27 / 0.81 / 0.84 |

## Cost (faces at most, whole cast, counted every quarter tick from three cameras)
ossuary 1582, demon_sword_dainsleif 619, bone_spear 556 with all bullets and one hit counted per shot, spatial_rupture 1196, bone_armor 764, rib_cage 618, bone_rain 815. Limit 2300. One drawing per cast (bone_spear also one small hit per bullet; spatial_rupture one per cut that ends (that hit, `passed`, was not filmed or counted)), nothing new sent.
