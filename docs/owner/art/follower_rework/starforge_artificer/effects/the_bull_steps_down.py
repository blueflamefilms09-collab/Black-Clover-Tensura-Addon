"""The Bull Steps Down. The forge arm throws nine rivets up from the belt, one after the other; they follow the lines with the hammer as with a pointer, stamp the ground when the bull comes down, and send it off with a wide low swing. The effect: ArtificerMoves.java."""
from smith import *
DURATION = 82
def effect(m, t): pass
def pose(t):
    toss = span(t, .5, 1.4, 7.6, 9.5); beat = toss * sin((t - .8) / .85 * 2 * pi)
    p = pose_of(t, 82, lift=-.06 * span(t, 23.5, 25.5, 26, 30) - .09 * span(t, 27, 29, 34, 42),
        arm_l=[(1.5, (120, 4, 0)), (8.5, (132, 4, 0)), (13, (60, 16, 0)), (20, (52, 20, 0)), (24, (118, 20, 0)), (26, (40, 24, 0), "x"), (30, (-30, 24, 0)), (44, (-20, 22, 0)), (52, (72, 14, 0)), (64, (60, 12, 0))],
        arm_r=[(8, (58, 12, -52)), (11, (104, 10, -20)), (15, (128, -14, -14)), (19, (112, 22, -20)), (23, (150, 14, -22)), (27, (132, 40, -34)), (30.5, (40, -22, -34), "x"), (40, (44, -18, -36)), (52, (58, 6, -54))],
        head=[(8, (-26, 6, 0)), (16, (-22, -4, 0)), (21, (-24, 4, 0)), (26, (2, 0, 0)), (30, (4, 8, 0)), (42, (-2, 0, 0)), (52, (-16, 0, 0)), (66, (-14, 0, 6))],
        body=[(8, (-6, 6, 0)), (20, (-5, -4, 0)), (26, (5, 0, 0)), (28, (-3, -12, 0)), (30.5, (13, 16, 0)), (42, (9, 10, 0))],
        leg_r=[(20, (-6, 4, 0)), (24, (-4, 5, 0)), (28, (-22, 6, 0)), (42, (-16, 6, 0))], leg_l=[(20, (8, 4, 0)), (23, (50, 6, 0)), (25.2, (8, 6, 0), "x"), (28, (28, 6, 0)), (42, (22, 6, 0))])
    p["arm_l"][0] += 22 * beat; return p
def turns(t):
    b = span(t, 28, 30.5, 34, 46); s = span(t, 24.6, 25.6, 26, 31); return {"weapon": (-10 * b, 0, 0), "hair": (-6 * s + (14 + 3 * sin(t * 1.5)) * b, 0, 0), "mane": (-5 * s + (13 + 3 * sin(t * 1.3)) * b, 0, 0), "coat": (6 * s + (18 + 4 * sin(t * 1.4)) * b, 0, 0), "front": (4 * s, 0, 0)}
