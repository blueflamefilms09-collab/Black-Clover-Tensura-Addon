"""Reef in Bloom: the harpoon goes up, its butt knocks on the ground, both arms open while the reef grows round him, and sink with it when it turns to sand. The magic is HarpoonerMoves.reef."""
from harpoon_pose import *
DURATION = 52
pose, turns = move(DURATION, (2, smooth, dict(arm_r=(70, 12, 0), arm_l=(40, 16, 0), body=(-4, 0, 0), leg_r=(6, 5, 0), leg_l=(-6, 5, 0), aim=(-.04, 1, .05))), (4, snap, dict(arm_r=(8, 12, 0), arm_l=(34, 14, 0), body=(10, 0, 0), leg_r=(-12, 6, 0), leg_l=(12, 6, 0), head=(10, 0, 0), aim=(-.02, 1, .03))), (8, line, dict(arm_r=(10, 12, 0), arm_l=(30, 14, 0), body=(12, 0, 0), leg_r=(-12, 6, 0), leg_l=(12, 6, 0), head=(12, 0, 0), aim=(-.02, 1, .03))),
                   (14, snap, dict(arm_r=(60, 40, 0), arm_l=(96, 62, 0), body=(-10, 0, 0), leg_r=(-10, 7, 0), leg_l=(10, 7, 0), head=(-14, 0, 0), aim=(-.18, 1, .05))), (30, line, dict(arm_r=(58, 42, 0), arm_l=(90, 70, 0), body=(-8, 0, 0), leg_r=(-10, 7, 0), leg_l=(10, 7, 0), head=(-10, 0, 0), aim=(-.18, 1, .05))), (42, smooth, dict(arm_r=(42, 16, -10), arm_l=(22, 20, 0), body=(6, 0, 0), leg_r=(-2, 3, 0), leg_l=(2, 3, 0), head=(14, 0, 0), aim=(-.25, .8, .5))))
def effect(m, t): pass
