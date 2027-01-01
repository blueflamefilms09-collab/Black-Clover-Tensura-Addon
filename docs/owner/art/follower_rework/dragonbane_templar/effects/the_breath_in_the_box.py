"""The Breath in the Box: the chest lands at their left hand; the knight looks at it, turns the great key with one long turn of the left hand, steps aside and holds the arm before the face while the breath roars out; at the end a pat on the lid.
The magic is TemplarMoves.box."""
from tp import *
DURATION = 54
LOW = dict(aim=(-.50, -.62, .60), up=(0, .6, .7), arm_r=(8, 20, 0))
pose, turns = move(DURATION, (4, smooth, dict(LOW, head=(6, 30, 0), arm_l=(-10, 40, 0), body=(0, 0, 0))), (7, snap, dict(LOW, head=(14, 44, 0), body=(6, 18, 0), arm_l=(40, 26, 0), leg_r=(6, 4, 0), leg_l=(-8, 6, 0))), (11, smooth, dict(LOW, head=(18, 44, 0), body=(10, 22, 0), arm_l=(62, 30, -40))), (16, smooth, dict(LOW, head=(18, 44, 0), body=(10, 22, 0), arm_l=(62, 30, 110))),
                   (18, snap, dict(LOW, head=(4, 24, 0), body=(-10, -10, 0), arm_l=(96, -10, 40), leg_r=(18, 8, 0), leg_l=(-14, 6, 0))), (37, line, dict(LOW, head=(6, 22, 0), body=(-8, -10, 0), arm_l=(92, -12, 40), leg_r=(16, 8, 0), leg_l=(-12, 6, 0))), (43, smooth, dict(LOW, head=(10, 40, 0), body=(2, 10, 0), arm_l=(50, 34, 0))), (46, snap, dict(LOW, head=(14, 40, 0), body=(6, 12, 0), arm_l=(30, 34, 0))),
                   extra=lambda t: {"cloak": sway(t, 17, 40, -34, 8, 1.2, 3), "hair": sway(t, 17, 40, -20, 7, 1.3, 3)})
def effect(m, t): pass
