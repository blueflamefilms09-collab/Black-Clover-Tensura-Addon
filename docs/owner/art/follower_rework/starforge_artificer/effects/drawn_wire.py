"""Drawn Wire. A tap with the hammer sets the draw bench down; the forge arm reaches to the hole, takes hold and pulls with the whole body, far back; then two fingers pluck the wire once and the head listens. The effect: ArtificerMoves.java."""
from smith import *
DURATION = 44
def effect(m, t): pass
def pose(t):
    return pose_of(t, 44, lift=-.10 * span(t, 11, 14, 16, 21),
        arm_l=[(3, (40, 10, 0)), (7.5, (88, -8, 0)), (10.4, (88, -8, 0)), (14, (-52, 20, 0), "x"), (16.5, (-46, 20, 0)), (18.6, (92, -4, 0)), (19.6, (124, 10, 0), "x"), (27, (104, 26, 0)), (33, (60, 16, 0))],
        arm_r=[(1.6, (96, 0, -36)), (3.4, (56, -8, -30), "x"), (8, (60, 12, -50)), (14, (78, 26, -50)), (20, (54, 14, -54))],
        head=[(3, (8, 0, 0)), (10, (8, 6, 0)), (14, (-6, 0, 0)), (19.5, (0, 8, 4)), (25, (-3, 16, 12)), (32, (-3, 16, 12))],
        body=[(3, (8, 0, 0)), (10.4, (12, -10, 0)), (14, (-14, 24, 0), "x"), (16.5, (-12, 22, 0)), (19.6, (4, 0, 0)), (27, (-2, 4, 0))],
        leg_r=[(10.4, (-8, 5, 0)), (14, (24, 5, 0)), (16.5, (22, 5, 0)), (21, (2, 4, 0))], leg_l=[(10.4, (12, 5, 0)), (14, (-24, 5, 0)), (16.5, (-22, 5, 0)), (21, (-2, 4, 0))])
def turns(t):
    b = span(t, 11.5, 14, 16, 23); return {"coat": (9 * b, 0, 0), "hair": (-8 * b, 0, 0), "mane": (-7 * b, 0, 0), "front": (-8 * b, 0, 0)}
