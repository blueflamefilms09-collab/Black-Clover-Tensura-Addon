# Body moves, tick by tick (20 ticks = 1 second)

Angles: arm "down" hangs, "forward" points at the crosshair, "up" over the head. In the film only the arms move; body and legs are written here for the game. Everything eases, nothing jumps.

## 1. storm_of_light_imperial_swords, Patry (48 ticks)
He does not move. That is the point: only one hand.
| tick | right arm | left arm | body, head | legs |
|---|---|---|---|---|
| 0-4 | from the hip straight up over the head, slightly out, palm open to the front | hangs, book hand half bent in front of the belly | upright, chin up | together, still |
| 4-14 | stays up; fingers spread a little at every row of swords | still | still; robe and hair lift 10 degrees | still |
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
