"""Lucky Iron. Four glowing horseshoes hang on the fingers of the forge arm, one is tapped with the hammer, then the arm swings through from below and they fly. The effect: ArtificerMoves.java."""
from smith import *
DURATION = 44
FOES = [(-1.6, 8.5), (1.4, 10), (-.5, 12.5), (2.2, 13)]
def effect(m, t): pass
def pose(t):
    return pose_of(t, 44, lift=-.05 * span(t, 8, 10, 11, 15),
        arm_l=[(3, (92, 6, 0)), (5.6, (92, 6, 0)), (7.8, (-46, 14, 0)), (10.2, (138, 0, 0), "x"), (17, (118, 4, 0)), (30, (70, 24, 0))],
        arm_r=[(3, (92, -6, -30)), (4.6, (100, -8, -30)), (5.6, (80, -26, -20), "x"), (8, (70, -4, -40)), (11, (24, 20, -50)), (22, (50, 14, -56))],
        head=[(3, (6, 10, 0)), (6.5, (6, 12, 6)), (9, (-4, 0, 0)), (12, (-18, 0, 0)), (20, (-8, 0, 0)), (30, (-2, 6, 5))],
        body=[(5, (0, 4, 0)), (7.8, (8, 22, 0)), (10.2, (-7, -14, 0), "x"), (19, (-3, -6, 0))],
        leg_r=[(8, (6, 4, 0)), (11.6, (-20, 5, 0)), (20, (-12, 5, 0))], leg_l=[(8, (-8, 4, 0)), (11.6, (22, 5, 0)), (20, (14, 5, 0))])
def turns(t):
    b = span(t, 10.5, 12, 14, 22); return {"coat": (10 * b, 0, 0), "hair": (7 * b, 0, 0), "mane": (6 * b, 0, 0)}
