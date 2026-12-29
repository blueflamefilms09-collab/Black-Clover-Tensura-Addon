"""Daybreak Cleave (line, 44 ticks, lands at 13): the sword waits low behind him and shines along the grass; one upward cut, and he looks after the crescent. The magic is DawnKnightMoves.cleave."""
from dk import *
DURATION = 44
LOW = dict(arm_r=(-38, 26, 0), aim=(-.30, -.42, -.86), arm_l=(52, 10, 0), body=(10, 26, 0), head=(-4, -22, 0), leg_r=(24, 4, 0), leg_l=(-26, 2, 0))
pose, turns = move(DURATION, (5, smooth, LOW), (10, line, dict(LOW, aim=(-.34, -.46, -.82), body=(14, 32, 0), head=(-6, -28, 0))), (12, pull, dict(arm_r=(60, 4, 0), aim=(-.04, .10, 1), arm_l=(10, 30, 0), body=(8, -4, 0), leg_r=(-10, 2, 0), leg_l=(12, 2, 0))),
                   (14, snap, dict(arm_r=(168, -6, 0), aim=(.12, 1, .10), arm_l=(-24, 34, 0), body=(-8, -22, 0), head=(-6, 14, 0), leg_r=(-26, 2, 0), leg_l=(24, 2, 0))), (24, line, dict(arm_r=(160, -8, 0), aim=(.18, 1, .02), arm_l=(-18, 30, 0), body=(-5, -16, 0), head=(-3, 10, 0), leg_r=(-22, 2, 0), leg_l=(20, 2, 0))), (37, smooth, {}),
                   extra=lambda t: {"wing": (wings(t, (0, 0), (10, -14), (14, 24), (24, 12), (38, 0)), 0, 0), "cape": sway(t, 12, 22, 22, 5, .9, 4)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(8, 12, 14)
