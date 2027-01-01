"""Veil of Crimson Mist (control, 62 ticks, lands at 18): the left hand brings out the flask, shows it, holds it forward and sprays once; then he lets the ball go on with a slow wave and closes the flask again. The magic is CrimsonAMoves.veil."""
from ca import *
DURATION = 62
LOW = dict(arm_r=(2, 12, 0), tip=(-.30, -.60, .72), edge=(0, -1, -.5))
FL = lambda x, y, z: dict(LOW, reach=1., at=(x, y, z))
pose, turns = act(DURATION, (3.5, smooth, dict(FL(.64, 1.16, .40), head=(6, -8, 0), body=(0, -4, 0))), (8, line, dict(FL(.66, 1.22, .38), head=(-4, -10, 0), body=(-2, -4, 0))), (10, smooth, dict(FL(.64, 1.18, .24), body=(-6, 14, 0), head=(-4, -8, 0), leg_r=(12, 2, 0), leg_l=(-10, 2, 0))), (11.6, snap, dict(FL(.52, 1.24, .52), body=(10, -14, 0), head=(-2, 6, 0), leg_l=(24, 2, 0), leg_r=(-20, 2, 0))), (17, line, dict(FL(.52, 1.25, .52), body=(8, -12, 0), head=(-4, 6, 0), leg_l=(24, 2, 0), leg_r=(-20, 2, 0))),
                  (23, smooth, dict(FL(.68, 1.12, .34), arm_r=(64, 30, 0), tip=(-.62, .50, .60), edge=(0, -.7, .7), body=(-3, 6, 0), head=(-8, 0, 0))), (33, smooth, dict(FL(.68, 1.15, .34), arm_r=(58, -14, 0), tip=(.30, .60, .74), edge=(0, -.7, .7), body=(-2, -8, 0), head=(-8, 0, 0))), (43, smooth, dict(FL(.68, 1.12, .34), arm_r=(52, 26, 0), tip=(-.60, .40, .69), edge=(0, -.7, .7), body=(-2, 6, 0), head=(-6, 0, 0))), (50, smooth, dict(FL(.62, 1.08, .36), head=(6, -6, 0))), (59, smooth, {}), more=lambda t: cloth(t, 11, 40, -10, 5, .4, 5))
def effect(m, t): pass
if __name__ == "__main__": pose.say(3.5, 8, 10, 11.6, 23, 50); pose.left(range(0, 61))
