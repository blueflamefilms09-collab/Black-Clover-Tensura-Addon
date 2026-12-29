"""Fathomtooth: he leans back until the harpoon lies beside his ear, throws it with the whole body, takes the chain in both fists when it bites and hauls it home. The magic is HarpoonerMoves.fathomtooth."""
from harpoon_pose import *
DURATION = 46
PULL = lambda k: dict(arm_r=(74 - 52 * k, 4, -18), arm_l=(40 + 44 * k, -6, 14), leg_r=(18, 6, 0), leg_l=(-24, 6, 0), body=(-4 - 8 * k, 0, 0), head=(2, 0, 0), aim=(0, .05, 1))
pose, turns = move(DURATION, (7, smooth, dict(arm_r=(214, 26, 0), arm_l=(86, 10, 0), leg_r=(26, 6, 0), leg_l=(-20, 6, 0), body=(-16, 0, 0), head=(12, 0, 0), aim=(.06, .02, 1))), (8.5 // 1, line, dict(arm_r=(218, 26, 0), arm_l=(90, 10, 0), leg_r=(28, 6, 0), leg_l=(-20, 6, 0), body=(-18, 0, 0), head=(14, 0, 0), aim=(.06, .02, 1))),
                   (11, snap, dict(arm_r=(72, -4, 0), arm_l=(-24, 24, 0), leg_r=(-32, 6, 0), leg_l=(30, 6, 0), body=(20, 0, 0), head=(-14, 0, 0), aim=(0, -.02, 1))), (16, smooth, dict(arm_r=(84, -4, 0), arm_l=(20, 10, 0), leg_r=(-30, 6, 0), leg_l=(28, 6, 0), body=(16, 0, 0), head=(-12, 0, 0), aim=(0, 0, 1))),
                   (19, snap, PULL(1)), (23, smooth, PULL(0)), (26, snap, PULL(1)), (30, smooth, PULL(0)), (33, snap, PULL(1)), (37, smooth, dict(arm_r=(80, 4, -8), arm_l=(30, 6, 0), leg_r=(6, 5, 0), leg_l=(-10, 5, 0), body=(2, 0, 0), aim=(0, .05, 1))), (40, snap, dict(arm_r=(60, 8, -14), arm_l=(20, 8, 0), leg_r=(10, 5, 0), leg_l=(-10, 5, 0), body=(-6, 0, 0), aim=(-.05, .25, 1))))
HIDE = (10, 39, ("weapon",))
def effect(m, t): pass
