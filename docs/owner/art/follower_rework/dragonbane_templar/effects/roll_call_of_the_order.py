"""Roll Call of the Order: the sword is set upright on the ground, both hands on the grip, the head low, as at a grave. At the knock of the shields the knight looks up; when the dead salute he bows to them.
The magic is TemplarMoves.order."""
from tp import *
DURATION = 64
STAND = dict(arm_r=(108, -16, 0), arm_l=(106, -20, 0), aim=(.02, -1, .05), up=(1, 0, 0), both=True)
pose, turns = move(DURATION, (5, smooth, dict(STAND, arm_r=(150, -12, 0), head=(-6, 0, 0))), (8, pull, dict(STAND, head=(14, 0, 0))), (14, smooth, dict(STAND, head=(24, 0, 0), body=(4, 0, 0))), (18, snap, dict(STAND, head=(-8, 0, 0), body=(-2, 0, 0))), (26, smooth, dict(STAND, head=(0, 12, 0))), (40, line, dict(STAND, head=(0, -12, 0))), (47, smooth, dict(STAND, head=(22, 0, 0), body=(6, 0, 0))), (55, line, dict(STAND, head=(24, 0, 0), body=(6, 0, 0))),
                   extra=lambda t: {"cloak": sway(t, 15, 19, -20, 5, .9, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 5, 14, 40)
