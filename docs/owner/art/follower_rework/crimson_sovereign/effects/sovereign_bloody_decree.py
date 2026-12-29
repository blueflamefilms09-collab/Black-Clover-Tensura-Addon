"""Bloody Decree (control, 54 ticks, lands at 16): the left hand draws the scroll open in the air, the point of the sword writes the name, the left fist goes up with the stamp and down with it. The magic is CrimsonAMoves.decree."""
from ca import *
DURATION = 54
PEN = lambda x, y, up=.42: dict(arm_r=(74 + 10 * y, -8 - 10 * x, 0), tip=(.10 - .22 * x, up + .2 * y, .9), edge=(0, -1, 0), head=(-14, 0, 0))
HOLD = dict(reach=1., at=(.62, 1.62, .28))
pose, turns = act(DURATION, (3, smooth, dict(PEN(.8, -1.5, .1), reach=1., at=(.30, 1.92, .30), body=(-4, -8, 0))), (6, snap, dict(PEN(1, 1), **HOLD, body=(-2, 4, 0))), (7.2, smooth, dict(PEN(.5, .2), **HOLD)), (8.2, smooth, dict(PEN(.2, 1.2), **HOLD)), (9.2, smooth, dict(PEN(-.3, .1), **HOLD)), (10.2, smooth, dict(PEN(-.7, 1.1), **HOLD)), (11, snap, dict(PEN(-1.2, .4), **HOLD)),
                  (14.4, smooth, dict(arm_r=(30, 24, 0), tip=(-.42, -.35, .78), edge=(0, -1, -.4), reach=1., at=(.36, 1.94, -.06), body=(-10, 0, 0), head=(-12, 0, 0), leg_r=(14, 2, 0), leg_l=(-12, 2, 0))), (16, pull, dict(arm_r=(6, 26, 0), tip=(-.42, -.45, .74), edge=(0, -1, -.4), reach=1., at=(.34, 1.02, .50), body=(18, 0, 0), head=(6, 0, 0), leg_r=(-26, 3, 0), leg_l=(24, 3, 0), root=-.06)),
                  (21, line, dict(arm_r=(6, 26, 0), tip=(-.42, -.45, .74), edge=(0, -1, -.4), reach=1., at=(.34, .98, .50), body=(19, 0, 0), head=(0, 0, 0), leg_r=(-26, 3, 0), leg_l=(24, 3, 0), root=-.07)), (28, smooth, dict(reach=1., at=(.46, 1.72, .42), body=(-3, 6, 0), head=(-8, 0, 0))), (40, line, dict(reach=1., at=(.46, 1.70, .42), body=(-3, 6, 0), head=(-8, 0, 0))), (50, smooth, {}), more=lambda t: cloth(t, 14, 24, -20, 5, .8, 3))
def effect(m, t): pass
if __name__ == "__main__": pose.say(3, 6, 11, 14.4, 16, 28)
