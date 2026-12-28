"""Struck While Hot. The forge arm holds the bar out with the tongs, the hammer goes up behind the head, one blow across it; then they hold the bar up and look at it with one eye. The effect: ArtificerMoves.java."""
from smith import *
DURATION = 40
def effect(m, t): pass
def pose(t):
    return pose_of(t, 40, lift=-.09 * span(t, 11, 13.2, 17, 24),
        arm_l=[(3, (72, -8, 0)), (11, (74, -6, 0)), (13, (68, -4, 0), "x"), (18, (72, -6, 0)), (24, (122, 2, 0)), (32, (122, 2, 0))],
        arm_r=[(8, (172, 16, -18)), (10.5, (180, 18, -16)), (13, (39, -24, -6), "x"), (17, (42, -24, -8)), (25, (58, 8, -52))],
        head=[(4, (4, -6, 0)), (10, (-4, 4, 0)), (13, (12, 0, 0)), (24, (-16, -14, 10)), (32, (-16, -14, 10))],
        body=[(9, (-9, -14, 0)), (13, (16, 14, 0), "x"), (17, (14, 12, 0)), (24, (-3, -4, 0)), (32, (-3, -4, 0))],
        leg_r=[(9, (-10, 5, 0)), (13, (-22, 5, 0)), (18, (-20, 5, 0))], leg_l=[(9, (6, 5, 0)), (13, (26, 5, 0)), (18, (24, 5, 0))])
def turns(t):
    b = span(t, 12.4, 14.5, 17, 26); return {"star": (0, 0, 40 * smooth(t / 11) * t * .9 * span(t, 0, 5, 12, 14)), "hair": (12 * b, 0, 0), "mane": (10 * b, 0, 0), "coat": (15 * b, 0, 0), "front": (-4 * b, 0, 0)}
