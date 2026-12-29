"""Radiant Smite (burst, 50 ticks, lands at 19): the sword points up at the cloud over the spot, stays, and comes down with the column. The magic is DawnKnightMoves.smite."""
from dk import *
DURATION = 50
UP = dict(arm_r=(164, 4, 0), aim=(0, 1, .22), arm_l=(24, 24, 0), head=(-20, 0, 0), body=(-6, 0, 0))
pose, turns = move(DURATION, (6, smooth, UP), (14, line, dict(UP, aim=(0, 1, .12), head=(-26, 0, 0), body=(-9, 0, 0), leg_r=(-8, 2, 0), leg_l=(8, 2, 0))), (19, pull, dict(arm_r=(8, 16, 0), aim=(0, -.34, .94), arm_l=(-20, 26, 0), head=(6, 0, 0), body=(18, 0, 0), leg_r=(-32, 0, 0), leg_l=(28, 0, 0))), (28, line, dict(arm_r=(8, 16, 0), aim=(0, -.30, .95), arm_l=(-16, 26, 0), head=(-4, 0, 0), body=(14, 0, 0), leg_r=(-28, 0, 0), leg_l=(26, 0, 0))), (43, smooth, {}),
                   extra=lambda t: {"wing": (wings(t, (0, 0), (14, 18), (19, -18), (28, -6), (43, 0)), 0, 0), "cape": sway(t, 18, 26, 20, 4, .9, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(8, 19)
