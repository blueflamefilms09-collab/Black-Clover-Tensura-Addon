"""The Shoulder Bites First: the knight does nothing but look at the beast on the shoulder and sigh. The head pulls the right shoulder back, drags them half a step forward when it snaps, and they shake their own head at it.
The magic is TemplarMoves.bite."""
from tp import *
DURATION = 44
LOW = dict(aim=(-.52, -.60, .60), up=(0, .6, .7), arm_r=(6, 20, 0), arm_l=(6, 14, 0))
pose, turns = move(DURATION, (5, smooth, dict(LOW, head=(-8, -38, 0), body=(-2, -4, 0))), (9, smooth, dict(LOW, head=(16, -10, 0), body=(-6, -10, -3), arm_l=(20, 20, 0), leg_r=(10, 4, 0), leg_l=(-10, 4, 0))), (12, smooth, dict(LOW, head=(14, 0, 0), body=(-12, -14, -5), arm_l=(34, 28, 0), leg_r=(18, 4, 0), leg_l=(-16, 4, 0))),
                   (15, pull, dict(LOW, head=(10, 0, 0), body=(16, 10, 3), arm_l=(-34, 24, 0), leg_r=(-26, 4, 0), leg_l=(26, 4, 0))), (21, line, dict(LOW, head=(14, 0, 0), body=(12, 6, 2), arm_l=(-24, 22, 0), leg_r=(-24, 4, 0), leg_l=(24, 4, 0))), (26, smooth, dict(LOW, head=(20, 14, 0), body=(2, 0, 0))), (29, smooth, dict(LOW, head=(20, -16, 0))), (32, smooth, dict(LOW, head=(20, 14, 0))), (36, smooth, dict(LOW, head=(6, -30, 0))),
                   extra=lambda t: {"cloak": sway(t, 13, 19, -30, 6, 1.0, 3), "hair": sway(t, 13, 18, -20, 5, 1.0, 3)})
def effect(m, t): pass
