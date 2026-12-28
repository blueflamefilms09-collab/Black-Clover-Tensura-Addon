"""Hook and Line: he looks up, whistles, one hand on a line nobody sees, waits, then tears the arm up and everything goes with it. The magic is HarpoonerMoves.hook; every foe has his own hook."""
from harpoon_pose import *
DURATION = 48
W = dict(arm_r=(28, 14, -14), arm_l=(82, 24, 0), body=(-6, 0, 0), leg_r=(6, 5, 0), leg_l=(-6, 5, 0), head=(-20, 0, 0), aim=(-.35, .7, .6))
pose, turns = move(DURATION, (5, smooth, W), (11, line, dict(W, head=(-24, 0, 0), body=(-8, 0, 0))), (15, smooth, dict(W, arm_l=(66, 12, 0), body=(10, 0, 0), leg_r=(-14, 6, 0), leg_l=(14, 6, 0), head=(-8, 0, 0))), (19, snap, dict(W, arm_l=(188, 16, 0), body=(-16, 0, 0), leg_r=(18, 6, 0), leg_l=(-16, 6, 0), head=(-18, 0, 0))), (30, line, dict(W, arm_l=(182, 14, 0), body=(-13, 0, 0), leg_r=(16, 6, 0), leg_l=(-14, 6, 0), head=(-18, 0, 0))), (34, snap, dict(W, arm_l=(120, 34, 0), body=(2, 0, 0), leg_r=(4, 5, 0), leg_l=(-4, 5, 0), head=(-10, 0, 0))))
FOES = ((-2.6, 7.0), (0, 8.4), (2.8, 6.8), (1.0, 11.0))
def effect(m, t): pass
