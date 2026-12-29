"""The Quenching Trough. The left fist pulls the trough down with a jerk, both hands lower the tongs that hang over the spot, then the arm goes before the face against the steam. The effect: ArtificerMoves.java."""
from smith import *
DURATION = 58
def effect(m, t): pass
def pose(t):
    return pose_of(t, 58, lift=-.10 * span(t, 3.5, 5, 6, 10) - .05 * span(t, 15, 18, 24, 30),
        arm_l=[(2.5, (150, 8, 0)), (5, (36, 12, 0), "x"), (11, (138, -8, 0)), (15, (134, -8, 0)), (18, (56, -10, 0)), (23, (110, -36, 0)), (33, (112, -38, 0)), (39, (64, 6, 0)), (46, (128, 10, 0))],
        arm_r=[(3, (70, 14, -50)), (11, (128, 2, -24)), (15, (124, 2, -24)), (18, (58, -4, -24)), (26, (48, 20, -46)), (36, (56, 6, -40)), (46, (88, 6, -36))],
        head=[(2.5, (-20, 0, 0)), (5, (8, 0, 0)), (11, (-18, 0, 0)), (18, (8, 0, 0)), (24, (6, 18, 0)), (33, (6, 18, 0)), (45, (-16, 0, 0))],
        body=[(2.5, (-6, 0, 0)), (5, (12, 0, 0), "x"), (11, (-5, 0, 0)), (18, (13, 0, 0)), (24, (-6, 10, 0)), (33, (-6, 10, 0)), (45, (-4, 0, 0))],
        leg_r=[(5, (-14, 5, 0)), (18, (-18, 5, 0)), (30, (-14, 5, 0))], leg_l=[(5, (18, 5, 0)), (18, (22, 5, 0)), (30, (12, 5, 0))])
def turns(t):
    b = span(t, 18, 21, 28, 40); return {"hair": (-9 * b, 0, 0), "mane": (-8 * b, 0, 0), "coat": ((9 + 3 * sin(t)) * b, 0, 0), "front": (-6 * b, 0, 0)}
