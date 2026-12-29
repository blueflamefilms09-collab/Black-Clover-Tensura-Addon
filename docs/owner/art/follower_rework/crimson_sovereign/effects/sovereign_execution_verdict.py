"""Execution Verdict (line, 56 ticks, lands at 22): the point of the sword knocks twice on the ground like a drum, the left hand calls the headsman and holds him back one breath, then falls. The magic is CrimsonAMoves.verdict."""
from ca import *
DURATION = 56
LEAN = dict(tip=(.0, -1, .10), edge=(0, 0, 1), both=1., arm_r=(62, -20, 0))
CALL = dict(tip=(-.12, -.98, .12), edge=(-.1, 0, 1), arm_r=(44, 10, 0))
pose, turns = act(DURATION, (1.2, smooth, dict(LEAN, arm_r=(86, -22, 0), body=(-4, 0, 0))), (2.2, pull, dict(LEAN, body=(10, 0, 0), head=(6, 0, 0))), (5, smooth, dict(LEAN, arm_r=(88, -22, 0), body=(-5, 0, 0))), (6.2, pull, dict(LEAN, body=(11, 0, 0), head=(6, 0, 0))), (8, line, dict(LEAN, body=(9, 0, 0), head=(0, 0, 0))),
                  (12, smooth, dict(CALL, reach=1., at=(.60, 1.94, .22), body=(-6, 8, 0), head=(-14, 0, 0))), (19.6, line, dict(CALL, reach=1., at=(.62, 1.98, .16), body=(-8, 10, 0), head=(-16, 0, 0))), (22, pull, dict(CALL, arm_r=(40, 12, 0), reach=1., at=(.46, .98, .46), body=(12, -8, 0), head=(4, 0, 0), leg_l=(16, 2, 0), leg_r=(-12, 2, 0))), (31, line, dict(CALL, arm_r=(40, 12, 0), reach=1., at=(.46, .98, .46), body=(10, -8, 0), head=(-4, 0, 0), leg_l=(16, 2, 0), leg_r=(-12, 2, 0))),
                  (37, smooth, dict(CALL, reach=1., at=(.05, 1.12, .40), body=(6, 0, 0), head=(14, 0, 0))), (43, line, dict(CALL, reach=1., at=(.05, 1.12, .40), body=(6, 0, 0), head=(14, 0, 0))), (53, smooth, {}), more=lambda t: cloth(t, 20, 30, -14, 4, .7, 3))
def effect(m, t): pass
if __name__ == "__main__": pose.say(1.2, 2.2, 6.2, 12, 22, 37)
