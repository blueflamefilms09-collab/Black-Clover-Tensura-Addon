# Body moves, tick by tick (20 ticks = 1 second)

Angles: arm "down" hangs, "forward" points at the crosshair, "up" over the head. In the film only the arms move; body and legs are written here for the game. Everything eases, nothing jumps.

## 1. storm_of_light_imperial_swords, Patry (48 ticks)
He does not move. That is the point: only one hand.
| tick | right arm | left arm | body, head | legs |
|---|---|---|---|---|
| 0-4 | from the hip straight up over the head, slightly out, palm open to the front | hangs, book hand half bent in front of the belly | upright, chin up | together, still |
| 4-14 | stays up; fingers spread a little at every row of swords | still | still; head tips back 10 degrees | still |
| 14-17 | trembles very slightly (the swords do too) | sinks to the side | head tips down 10 degrees, eyes on the foe | still |
| 17-28 | stays up while the storm flies | still | 3 degrees back against the wind | still |
| 28-30 | falls in one cut from up to straight forward, palm down | 15 degrees back | leans 8 degrees forward | right foot half a step ahead |
| 31-34 | held forward; recoil 5 degrees up at the hit | still | holds | holds |
| 34-48 | sinks to the hip, slow | hangs | upright | feet together |

## 2. conviction_dark, dark elf Patry (44 ticks)
Both arms tear. Bent, fast, ugly.
| tick | right arm | left arm | body, head | legs |
|---|---|---|---|---|
| 0-5 | out to the side and half down, fingers clawed | mirror image | bends 20 degrees forward, head hangs | knees give, feet wide |
| 5-9 | shakes, 3 degrees | same | chest comes up, head goes back 25 degrees | wide |
| 9-12 | torn forward, crossing a little inwards | same time | snaps from 10 back to 15 forward | left foot slams ahead |
| 12-24 | forward, twitches with each blade that turns (about every 2 ticks) | same, half a tick later | 15 forward, shoulders jerk | braced |
| 24-26 | both fists close at tick 25: the hit | same | jolt 5 degrees back | braced |
| 26-36 | opens, slowly falls | same, earlier | bent, head turned aside | knees give |
| 36-44 | hangs | hangs | half upright | stands |

## 3. lumiere_greatsword, Lumiere (54 ticks)
Both hands stay on the grip until the throw. In the game both arms must aim at the grip each tick: `HqLight.hold(t)` gives it (gx, gy, gz from eye height, tx, ty the blade's direction).
| tick | both arms | body, head | legs |
|---|---|---|---|
| 0-3 | reach down to the ground of light in front of the right foot | bends 35 degrees, looks at it | right foot ahead, knees bent |
| 3-8 | pull the grip up hand over hand, elbows out | rises to 15 | pushes up from the knees |
| 8-13 | swing it in a wide arc over the front until it stands over the head | from 15 forward to 10 back | weight to the back foot |
| 13-16.6 | hold it high, a little behind the head; elbows bent, tremble | arched 12 back, looks at the foe | back foot digs in |
| 16.6-19 | whole swing down and forward; hands open at tick 19 | from 12 back to 25 forward | long step with the left foot |
| 19-24 | follow through past the hip | 25 forward, turned 20 left | left knee bent, right leg stretched |
| 24-27 | hang; right hand half up against the glare | jolt 4 back when it hits | holds |
| 27-54 | sink to the sides | upright, slow | feet together |

# Second set (tick by tick; "same" = as the line before). Right arm / left arm / body and head / legs

## Patry: he judges, he hardly moves his feet
**judgment (24)** 0-4 both arms rise from the hips to the side, palms up, as if lifting the swords out of the ground; head lowered | 4-5 hold | 5-6.5 right arm sweeps from the side to the front, two fingers out; left stays out | 6.5-16 right hand twitches down once for every shard (ticks 5.5, 7.2, 8.9, 10.6, 12.3, 14), shoulders still, head turns a little to the side the shard comes from | 16-24 arms sink, chin comes up. Legs: closed, the right heel lifts at tick 14.
**divine_punishment (40)** 0-5 right arm straight up, palm to the sky, left hand on the book at the hip; head tips back 20 | 5-13 stands, fingers slowly close | 13-14 the fist drops to shoulder height: it comes | 14, 20, 26 the fist is pressed down a hand's width more, body gives 3 degrees each time | 30-40 hand opens, arm sinks. Legs: feet a shoulder apart, knees give at each stroke.
**arrows_of_judgment (40)** 0-4 right arm sweeps up in an arc from left to right (it draws the sky open) | 4-10 held high, hand flat | 10-22 hand turns palm down and beats time in short jerks | 22-28 stays | 28-40 sinks. Body: arched 8 back until tick 10, then straight; left arm hangs slightly behind. Legs: right foot half a step back.
**bright_judgment_whip (20)** 0-1 right hand back over the left shoulder | 1-2.6 lashes out flat to the right | 2.6-3.6 loops back up | 3.6-5.2 lashes out to the left | 5.2-6.2 straight up | 6.2-7.8 lashes down the middle | 8-12 arm stays stretched, wrist low | 12-20 sinks. Left arm goes the other way for balance. Body turns 25 right, 25 left, bends 15 forward. Legs: left foot ahead, weight follows, small step at tick 6.
**healing_ray (46)** 0-6 right hand forward, open, a little lower than the shoulder; left hand under the right wrist | 9, 19, 29 the fingers close gently: the strips pull tight | 32-40 hand turns over and opens | 40-46 sinks. Body bends 8 towards the hurt one, head tilted. Legs: right foot ahead, still.
**heaven_splitting_flash (26)** 0-7 palm forward, arm stretched, left hand draws back along the arm to the shoulder (it strings the points) | 7-8 body goes back 6 | 8 right arm is thrown forward, left arm flies back | 8-15 held against the push, slides back a hand's width | 15-26 sinks. Legs: wide, left ahead, back knee bent.
**quintet_sword_of_judgment (32)** 0-5 right arm straight up | 5-12 arm goes slowly back over the head, body arches 12 back, the left arm opens to the side | 12-14 whole arm swings down to the front, body 20 forward | 14-24 held on the target | 24-32 sinks. Legs: weight back, long step with the left foot at 12-14.

## Lumiere: he moves with his whole body and never stands still
**lumiere_clover_bow (40)** 0-5 left arm to the front, fist round the grip; right hand goes to it | 5-13 right hand draws back to the cheek, elbow high; the chest turns 60 to the right | 13-15 held, trembles | 15-16 lets go, right hand flies back; he jumps with both feet on to the arrow (needs code: from here to tick 20 the player IS on the arrow, right knee deep, left hand on the shaft) | 20-26 lands in a crouch, one hand on the ground, slides 2 blocks | 26-40 stands up.
**lamp_of_avior (44)** 0-6 right arm straight up, palm flat under the light | 6, 10.5, 14.5, 18, 21, 23.5 each jerk of the light pushes the arm down a little and he pushes it back up, knees give | 24-26 pulls the hand down to the head, body small | 26 arm and chest are thrown open, left arm too | 26-34 stays open | 34-44 sinks. Legs: from closed to wide at 26.
**avior_lamp (15 and 18)** 0-4 right palm up beside the head, left hand points at the foe | 4-7 arm goes back behind the head, body turned 30 | 7-9 throws overarm, left arm goes down and back | 9-16 follows through past the hip | 16-26 straightens. Legs: left leg lifts at 5, steps ahead at 8.
**protecting_light (40)** 0-3 right arm brings the sword up from the hip | 3-11 held straight up, left hand laid flat on the blade's root, light climbs | 11 a short jerk upward, on the toes | 11-14 stands, head turns to the friends on both sides | 14-30 holds | 30-40 lowers it. Legs: closed, on the toes at 11.

## Repairs
- heaven_splitting_flash: arm stretched and still from tick 0 (the hair of light hangs on the finger), at 8 the arm is knocked back a hand's width, at 10 to 16 it is torn up to the sky, following the cut; sinks 18 to 26.
- lumiere_clover_bow, first person: the bow arm is stretched on the right side, the drawing hand leaves the picture to the right.
- lumiere_greatsword, first person: at 15.5 to 17.5 both hands carry the sword over to the right shoulder, throw at 19, hands drop out of the picture at once.
- Demon Light pages: as the pages of Patry, but bent forward, fingers clawed, every movement begins with a jerk and stops dead.

## Demon Light, the rest of the book (film poses, six parts of the plain player)
- bright_judgment_whip (dark) `lash`: the arm is already forward at tick 0, back over the shoulder by 3.6, down again at 6.6.
- strike, prism, prison, step, ray: right arm forward (`palm`), 2.5 ticks. flash, purge, veil, eclipse, dawn, Fallen Dawn: right arm up (`up`), 3 ticks, down near the end.

## Basic Light pages, first half (six parts of the plain player)
- light_speed `palm`: he stands at the new place with the arm forward from tick 0. In the game better a short sprint lean of the body (10 degrees) for 4 ticks.
- photon_lance `palm` (in the mod "thrust"): the arm shoots forward in 2.5 ticks.
- radiant_flare `slam` (in the mod "slam"): both arms up at tick 0.5, down to the ground by tick 3, body bent, back upright by tick 20.

## Basic Light pages, second half
- radiant_ward `up`, dawn_beam `palm` (mod: "thrust"), ultimate_light `up` through the whole wind-up and the release.
