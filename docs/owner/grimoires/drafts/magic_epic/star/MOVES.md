# Star Magic: body movement, tick by tick
Yuno's way: upright, calm, two fingers (index and middle) stretched, the rest of the hand closed. Only the right arm works hard. All in and out with soft easing.

## quartile_hasta (30 ticks, shot at 9, hit at about 11)
| Tick | Right arm | Left arm | Body and head | Legs |
|---|---|---|---|---|
| 0-3 | from the side up to eye height, two fingers up, slightly across | hangs, elbow a little bent | turns 15 degrees right, looks at the target | right foot half a step back |
| 3-5 | fingers draw the square: small clockwise circle | opens the grimoire hand at the hip | still | weight goes on the back leg |
| 5-8.4 | drawn back beside the cheek like a bowstring | stretched forward, palm open, as if it held the bow | turned 35 degrees right, leans back 5 degrees | knees bend a little |
| 8.4-9 | held, trembles | held | held: the one moment of silence | held |
| 9-9.6 | thrust straight at the crosshair, two fingers in front | pulled back to the hip | snaps to the front, leans forward 10 degrees | weight on the front leg, back heel up |
| 9.6-14 | stays stretched, a short kick up 8 degrees and back | at the hip | kick back 4 degrees | front knee springs |
| 14-28 | sinks to the side | sinks | upright | feet together |

## quartile_flagellum (27 ticks, hits at 4, 8, 12, crack at 11.5)
| Tick | Right arm | Left arm | Body and head | Legs |
|---|---|---|---|---|
| 0-3.4 | up and behind the right shoulder, elbow high | forward and across, for balance | turns 45 degrees right, head stays on the target | right foot back |
| 3.4-4.6 | deepest point behind, wrist folds back | the same | leans back 8 degrees | weight on the back leg |
| 4.6-8 | swings flat across at shoulder height, elbow first, then hand, then wrist | swings back to the left | hips lead, shoulders follow 1 tick later, 45 degrees right to 20 left | step forward with the right foot |
| 8-10.2 | across the body to the left, low | behind the back | turned 40 degrees left, leans forward 12 | front knee bent |
| 10.2-12 | wrist snaps up and stops dead: that makes the tip crack | the same | stops dead | planted |
| 12-15 | shakes twice, small | sinks | springs back 5 degrees | the same |
| 15-24 | lets go, opens the fingers, sinks | sinks | upright | feet together |

First person: the whip leaves the hand at the lower right and must cross the picture from right to left.

## never_never_land (opening 15 ticks, holds, closing 18 ticks)
| Tick | Right arm | Left arm | Body and head | Legs |
|---|---|---|---|---|
| 0-3 | two fingers from the ground straight up over the head | palm to the ground | bends forward, then rises with the arm | both knees bend, then stretch |
| 3-15 | stays up until the ball has closed (13), turns slowly at the wrist with the stars | goes out to the side, palm up | looks up after the stars | floats 0.2 blocks if possible, else still |
| 15 to the end | sinks to the side: he is free to fight | sinks | normal | normal |
| last 18 | hand closes to a fist at chest height, opens at 6.5 ticks: the glass breaks | hangs | looks up for a moment | normal |

## black_neverland (closing up 13 ticks, a pulse every 20, breaks 16 ticks before the end at 100)
| Tick | Right arm | Left arm | Body and head | Legs |
|---|---|---|---|---|
| 0-4 | fist pressed down towards the ground, elbow stiff | mirrors it | bends forward 15 degrees, head low | knees bend, feet apart |
| 4-13 | both arms drawn up slowly with the rim of the glass, palms up, heavy, as if lifting | the same | straightens with them, looks up | legs stretch |
| 13-15 | both hands shut over the head: the ball closes | the same | still | planted |
| 15 on | free | free | normal; at every pulse a jolt of 3 degrees | normal |
| 84-90.5 | right hand closes at the chest, opens at 90.5: it breaks | hangs | looks up | normal |

# What the game has to send (not wired yet)
- hasta: one effect at the start of the charge (30 ticks, length = distance to the hit, shot at 9), instead of one effect at the shot.
- flagellum: one effect of 27 ticks, length 8 to 9, with the place of the hand each frame in `HqStar.hand` (from the drawing's zero).
- never_never_land: a zone round the caster with radius 8 that lasts as long as its effect (200 ticks); today the picture lasts 40. Opening and closing keep their length.
- black_neverland: the same as today (`STAR_DOME`, zone, radius 8, 100 ticks, pulse every 20 from tick 20).
- Both balls are `Dome.glass` (the mod's own dome), middle at 0.42 of the radius above the ground, widest at the radius of the zone.
All movements are turns of the six normal parts of the player.
