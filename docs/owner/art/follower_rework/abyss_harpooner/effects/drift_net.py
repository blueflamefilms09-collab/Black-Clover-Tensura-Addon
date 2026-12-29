"""Drift Net: the free hand takes the net from the hip, swings it once over the hood, lets it go, and hauls the rope in with three long pulls. The magic is HarpoonerMoves.net."""
from harpoon_pose import *
DURATION = 54
H = lambda k: dict(arm_r=(28, 16, -14), arm_l=(96 - 66 * k, 2 + 6 * k, 0), leg_r=(-24 + 4 * k, 6, 0), leg_l=(20, 6, 0), body=(10 - 20 * k, 0, 0), head=(-2 + 8 * k, 0, 0), aim=(-.40, .55, .70))
pose, turns = move(DURATION, (2, smooth, dict(arm_r=(28, 16, -16), arm_l=(16, 30, 0), body=(4, 0, 0), leg_r=(6, 5, 0), leg_l=(-6, 5, 0), aim=(-.4, .55, .7))), (4, smooth, dict(arm_r=(26, 18, -14), arm_l=(150, 46, 0), body=(-6, 0, 0), leg_r=(12, 6, 0), leg_l=(-10, 6, 0), head=(-6, 0, 0), aim=(-.42, .55, .7))),
                   (6, line, dict(arm_r=(26, 18, -14), arm_l=(204, 20, 0), body=(-10, 0, 0), leg_r=(18, 6, 0), leg_l=(-14, 6, 0), head=(-8, 0, 0), aim=(-.42, .55, .7))), (10, snap, dict(H(0), arm_l=(112, 8, 0), body=(16, 0, 0))), (18, smooth, H(0)), (28, line, H(0)), (32, snap, H(1)), (34, smooth, H(0)), (38, snap, H(1)), (40, smooth, H(0)), (44, snap, H(1)))
HIDE = (2, 51, ("net",))
def effect(m, t): pass
