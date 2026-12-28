# Moves for the three flagships (tick by tick, 20 ticks = 1 s)

"Swing" = the direction the player's own swing already has (`EpicSlash.roll`): 0 = left to right, a quarter turn = straight up or down. Angles are from the body's front. Right-handed; mirror for left. Legs only move if the player is standing; a walking player keeps the walk.

The films show exactly these moves (`SwordFilm.java`, method `move`: hips, shoulders, elbow, wrist one after the other; every held pose is reached with a small overshoot that settles). `body_*.mp4` show the body alone, without the magic.

## A. Licht's body language (all pages of half A)
Upright, face calm, no shout, no big jump. The sword hangs loose in the right hand. The cut itself starts in the hips and arrives last in the point of the blade. After it he stands still until everything has fallen, only then does he come home. (Yami = low draw from the sheath; Asta = whole body thrown behind the sword. Never mix them.)

### flying_blade, Origin Flash (46 ticks, one hand, cut at tick 7)
| Tick | Right arm (sword) | Left arm | Hips, shoulders, head | Legs |
|---|---|---|---|---|
| 0 | hangs, point down in front, elbow bent 25 deg | bent, hand at the belt | straight | feet together |
| 0-5 | wind up: hand rises to the START side of the swing at shoulder height, elbow folds to about 90 deg, the blade tips back past the shoulder | hand comes forward | hips turn 25 deg away, shoulders 45 deg; head stays on the target | knees bend 15 deg |
| 4-7 | holds, wrist cocked | same | hips already turn back at 5.6, shoulders at 6.1 | right foot is lifted and set half a block forward, lands at 7 |
| 6.1-8 | hand whips through the front, elbow opens; the blade follows a third of a tick later and passes the middle at 7 | thrown back 30 deg as a counterweight | hips 25 deg, shoulders 37 deg to the other side, 10 deg forward (17 for a cut from above) | weight on the right foot, knees deepest |
| 8-10 | runs past the end by about 10 deg and settles back; arm stretched | stays back | rises a little | knees come half up |
| 10-26 | stays out, drifts 3 deg | open | still: silence (10-15), then the ground breaks (15) | still |
| 26-37 | hand sinks in a small bow to the side, elbow bends, point goes down | back to the belt | turns home | right foot steps back |

Every direction of swing uses the same move, turned to `EpicSlash.roll`. First person: the sword stands at the right edge, is drawn across the lower left at 2-6, sweeps through the picture at 6.1-7.5, leaves it to the right and comes back after 30; the picture tilts 4 deg with the cut and swings back over 8 ticks.
Screen: grey 0-15, one drawn black and white frame at 7, colour back by 20, shake from 7.

### blade_domain, Conquering Eon (60 ticks, both hands, lands at tick 26)
| Tick | Both arms | Hips, shoulders, head | Legs |
|---|---|---|---|
| 0-5 | left hand joins below the right; sword goes from low in front straight up over the head | stretches, chin up | feet apart |
| 5-19 | elbows fold as it grows heavy, the blade leans 20 deg behind upright, a small tremble | leans back 10 deg | knees bend slowly to 25 deg |
| 19-23 | still | still | still |
| 23-26 | down to 6 deg below level, slow for one tick, then all at once, arms stretched at the end | folds forward 40 deg from the hips | right foot steps half a block forward, lands with the blade; deepest at 26 |
| 26-30 | press down, spring back a little | head comes up | springs up a little |
| 30-40 | stay down while the ground opens | same | hold |
| 40-51 | left hand lets go, sword sinks to the right side | straightens | right foot steps back |

First person: both hands leave the picture upwards by tick 4 and fall through the middle with the sword at 25-26.
Screen: grey until 26, black and white frame at 26, colour back by 31, hard shake 26-35.

## B. The summoner's body language (Sword Summoning)
The hands are always EMPTY. The left hand lies at the back; only the right one calls, throws, flicks and closes.

### sword_storm (100 ticks)
| Tick | Right arm | Hips, shoulders | Legs |
|---|---|---|---|
| 0-5 | goes up beside the head, elbow slightly bent, palm open | shoulders turn 20 deg back, lean back 6 deg | knees 10 deg |
| 5-12 | stays up while the slits open | still | still |
| 12-15 | thrown forward from the shoulder to level, runs past and settles | turns 34 deg into it, 14 deg forward | right foot steps half a block at 11.5-14.5 |
| 35-42, 55-62 | flick: hand 30 deg up and down again | shoulders give 17 deg | still |
| 70-75 | big wind-up over the head | turns back, leans back | rises |
| 76-80 | thrown down with the greatsword, which lands at 80 | 14 deg forward, short dip at 81 | dips |
| 86-95 | arm falls, the swords break | straight | right foot steps back |

Screen: cold grey only from 0 to 27; shake at the first hit (better: small at each beat, big at 80).
