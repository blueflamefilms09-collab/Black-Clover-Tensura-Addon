"""Diving Bell: he looks up for the chain, crouches as the bell comes down over him, stands behind the glass with the harpoon planted, and gives the sign to hoist. The magic is HarpoonerMoves.bell."""
from harpoon_pose import *
DURATION = 56
IN = dict(arm_r=(48, 10, 0), arm_l=(16, 6, 0), leg_r=(0, 5, 0), leg_l=(0, 5, 0), head=(0, 0, 0), aim=(-.02, 1, .06))
pose, turns = move(DURATION, (4, smooth, dict(arm_r=(44, 14, -10), arm_l=(150, 16, 0), head=(-30, 0, 0), body=(-6, 0, 0), aim=(-.25, .85, .45))), (10, line, dict(arm_r=(46, 12, 0), arm_l=(156, 10, 0), head=(-34, 0, 0), body=(-8, 0, 0), aim=(-.06, 1, .10))), (14, pull, dict(IN, arm_l=(60, 4, 20), body=(12, 0, 0), leg_r=(-18, 8, 0), leg_l=(18, 8, 0), head=(12, 0, 0))),
                   (19, smooth, IN), (34, line, dict(IN, body=(2, 0, 0))), (39, smooth, dict(IN, arm_l=(140, 6, 0), head=(-14, 0, 0))), (42, line, dict(IN, arm_l=(146, 6, 0), head=(-18, 0, 0))), (50, smooth, dict(arm_r=(40, 10, -14), arm_l=(30, 10, 0), head=(-16, 0, 0), aim=(-.3, .8, .5))))
def effect(m, t): pass
