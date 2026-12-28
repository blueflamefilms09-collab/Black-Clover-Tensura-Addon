"""The String Breaks: both arms are lifted from the sides as if to carry a heavy necklace, drawn apart until it creaks; it tears, the hands fly out, and the knight looks after the teeth, then down at the beads.
The magic is TemplarMoves.string."""
from tp import *
DURATION = 46
FOES = [(-2.6, 7.0), (.3, 8.6), (2.8, 6.6), (-1.0, 11.0), (1.9, 12.0)]
OUT = dict(aim=(-.92, .10, .38))
pose, turns = move(DURATION, (7, smooth, dict(OUT, arm_r=(50, 34, 0), arm_l=(60, 34, 0), head=(-10, 0, 0))), (12, smooth, dict(OUT, arm_r=(30, 66, 0), arm_l=(34, 72, 0), head=(-6, 0, 0), body=(-6, 0, 0))), (14, line, dict(OUT, arm_r=(28, 72, 0), arm_l=(30, 78, 0), head=(-4, 0, 0), body=(-8, 0, 0))), (17, snap, dict(OUT, arm_r=(56, 40, 0), arm_l=(78, 24, 0), head=(-2, 0, 0), body=(10, 0, 0), leg_r=(-16, 4, 0), leg_l=(16, 4, 0))),
                   (26, line, dict(OUT, arm_r=(48, 38, 0), arm_l=(70, 24, 0), head=(-4, 0, 0), body=(8, 0, 0), leg_r=(-14, 4, 0), leg_l=(14, 4, 0))), (33, smooth, dict(aim=(-.6, -.45, .55), up=(0, .6, .7), arm_r=(8, 20, 0), arm_l=(10, 14, 0), head=(24, 16, 0))), (38, line, dict(aim=(-.6, -.45, .55), up=(0, .6, .7), arm_r=(8, 20, 0), arm_l=(10, 14, 0), head=(24, -14, 0))),
                   extra=lambda t: {"cloak": sway(t, 14, 18, -18, 5, 1., 3), "beard": sway(t, 14, 18, 10, 4, 1., 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 7, 14, 17)
