"""Solar Crown (ultimate): he hears the horses, looks up and lifts the sword to greet them; when the crown comes down he stands straight under it, the sword before his face, the wings wide.
The magic is DawnKnightMoves.crown."""
from dk import *
DURATION = 88
ALLIES = [(2.9, 1.0), (-2.7, 1.7), (1.5, -2.8), (-2.9, -1.7)]
HAIL = dict(arm_r=(158, 16, 0), aim=(-.18, 1, .12), up=(0, 0, 1), arm_l=(20, 26, 0))
pose, turns = move(DURATION, (6, smooth, dict(arm_r=(74, 18, 0), aim=(0, .5, .9), head=(-18, 24, 0))), (13, smooth, dict(HAIL, head=(-34, 14, 0), body=(-5, 0, 0))), (22, smooth, dict(HAIL, head=(-40, -6, 0), body=(-7, 0, 0))), (28, pull, dict(arm_r=(92, -10, 0), aim=(0, 1, .08), up=(0, 0, 1), arm_l=(26, 34, 0), head=(6, 0, 0), leg_r=(-6, 4, 0), leg_l=(8, 6, 0))),
                   (34, snap, dict(arm_r=(96, -10, 0), aim=(0, 1, .02), up=(0, 0, 1), arm_l=(34, 46, 0), head=(-8, 0, 0), body=(-3, 0, 0))), (66, line, dict(arm_r=(94, -10, 0), aim=(0, 1, .04), up=(0, 0, 1), arm_l=(30, 40, 0), head=(-4, 0, 0))), (80, smooth, {}),
                   extra=lambda t: {"wing": (wings(t, (0, 0), (12, 12), (26, -4), (32, 30), (62, 22), (80, 0), (88, 0)), 0, 0), "cape": sway(t, 24, 40, 12, 4, .8, 4)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 13, 28, 40)
