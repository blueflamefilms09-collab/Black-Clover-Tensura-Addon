"""One Barrel of Dragon Oil: a knock on the barrel with the left hand, the sword goes up with both hands, one blow from above splits it; then a step back with the arm before the face.
The magic is TemplarMoves.barrel."""
from tp import *
DURATION = 52
pose, turns = move(DURATION, (4, smooth, dict(aim=(-.5, -.5, .6), up=(0, .6, .7), arm_r=(6, 20, 0), head=(-14, 0, 0))), (6, snap, dict(aim=(-.5, -.5, .6), up=(0, .6, .7), arm_r=(6, 20, 0), head=(10, 0, 0), arm_l=(70, 0, 0), body=(8, 0, 0))), (8, smooth, dict(aim=(-.5, -.5, .6), up=(0, .6, .7), arm_r=(6, 20, 0), head=(10, 0, 0), arm_l=(54, 0, 0), body=(6, 0, 0))),
                   (13, smooth, dict(arm_r=(196, -10, 0), aim=(0, .75, -.66), both=True, body=(-12, 0, 0), head=(-6, 0, 0), leg_r=(16, 4, 0), leg_l=(-14, 4, 0))), (15, line, dict(arm_r=(202, -10, 0), aim=(0, .62, -.78), both=True, body=(-15, 0, 0), head=(-6, 0, 0), leg_r=(16, 4, 0), leg_l=(-14, 4, 0))), (17, pull, dict(arm_r=(84, -14, 0), aim=(0, -.30, 1), both=True, body=(20, 0, 0), head=(-6, 0, 0), leg_r=(-26, 4, 0), leg_l=(26, 4, 0))), (19, snap, dict(arm_r=(58, -16, 0), aim=(0, -.52, .85), both=True, body=(26, 0, 0), head=(-10, 0, 0), leg_r=(-28, 4, 0), leg_l=(28, 4, 0))),
                   (23, snap, dict(arm_r=(-10, 34, 0), aim=(-.7, -.5, .3), up=(0, .6, .7), arm_l=(112, -24, 30), body=(-12, -16, 0), head=(16, 0, 0), leg_r=(28, 6, 0), leg_l=(-18, 6, 0))), (34, line, dict(arm_r=(-8, 32, 0), aim=(-.7, -.5, .3), up=(0, .6, .7), arm_l=(108, -24, 30), body=(-9, -14, 0), head=(12, 0, 0), leg_r=(24, 6, 0), leg_l=(-14, 6, 0))), (41, smooth, dict(aim=(-.5, -.5, .6), up=(0, .6, .7), arm_r=(6, 20, 0), arm_l=(10, 14, 0), head=(4, 24, 0))),
                   extra=lambda t: {"cloak": sway(t, 19, 30, -44, 10, 1.1, 3), "hair": sway(t, 19, 30, -26, 8, 1.1, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 6, 13, 15, 17, 19, 23)
