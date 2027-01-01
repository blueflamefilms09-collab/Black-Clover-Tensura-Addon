"""Manta Ride: a stamp with the heel, the manta takes him on its back, he rides low with the harpoon as balance and steps off when it dives. The magic is HarpoonerMoves.manta."""
from harpoon_pose import *
DURATION = 34
RIDE = dict(arm_r=(52, 44, 0), arm_l=(30, 74, 0), leg_r=(-30, 12, 0), leg_l=(34, 12, 0), body=(20, 0, 0), head=(-14, 0, 0), aim=(-.55, .12, .80))
pose, turns = move(DURATION, (3, smooth, dict(arm_r=(50, 20, -10), arm_l=(30, 30, 0), leg_r=(48, 4, 0), leg_l=(-6, 4, 0), body=(8, 0, 0), aim=(-.4, .5, .75))), (5, snap, dict(arm_r=(44, 26, -10), arm_l=(24, 44, 0), leg_r=(-20, 8, 0), leg_l=(20, 8, 0), body=(16, 0, 0), aim=(-.45, .35, .8))), (8, smooth, RIDE), (15, line, dict(RIDE, arm_l=(24, 84, 0), body=(24, 0, 0))), (22, line, RIDE), (28, smooth, dict(arm_r=(46, 20, -14), arm_l=(40, 40, 0), leg_r=(-10, 6, 0), leg_l=(26, 6, 0), body=(8, 0, 0), aim=(-.42, .45, .78))),
                   lift=lambda t: 1.66 * (smooth((t - 3) / 5) - smooth((t - 23) / 6)) + .10 * math.sin(t * .7) * smooth((t - 6) / 3) * (1 - smooth((t - 21) / 4)))
def effect(m, t): pass
