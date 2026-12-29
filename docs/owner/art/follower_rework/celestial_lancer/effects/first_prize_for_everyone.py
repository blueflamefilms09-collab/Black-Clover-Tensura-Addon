"""First Prize for Everyone: lance to the shoulder like a herald, the cushion floats up over the open hand, a wide gesture that sends the rosettes round, a hand on the heart. The magic is LancerMoves.prize."""
from lancer_pose import *
DURATION = 54
ALLIES = [(3.2, 3.4), (-3.4, 2.6), (.6, 6.0), (-4.6, -2.0), (4.4, -1.6)]
HOLD = dict(arm_r=(54, 2, -30), arm_l=(72, -18, 0), body=(-4, 0, 0), head=(-6, 0, 0), leg_r=(0, 3, 0), leg_l=(0, 3, 0), aim=(-.16, .98, .10))
pose, turns = move(DURATION, (4, smooth, dict(HOLD, arm_l=(24, 24, 0), body=(-8, 0, 0), head=(14, 0, 0))), (8, smooth, HOLD), (11, line, HOLD), (15, snap, dict(HOLD, arm_l=(86, 74, 0), arm_r=(72, 34, -30), body=(-6, 10, 0), head=(6, -8, 0), aim=(-.5, .85, .1))), (20, line, dict(HOLD, arm_l=(94, 66, 0), arm_r=(72, 34, -30), body=(-8, 6, 0), head=(8, 0, 0), aim=(-.5, .85, .1))), (30, smooth, dict(HOLD, arm_l=(84, -46, 0), body=(8, 0, 0), head=(-12, 0, 0), aim=(-.28, .94, .2))), (42, line, dict(HOLD, arm_l=(80, -44, 0), body=(6, 0, 0), head=(-8, 0, 0), aim=(-.28, .94, .2))),
                   extra=lambda t: (lambda b: {"ribbon": (-16 * b, 0, 0), "hair": (-8 * b, 0, 0), "skirt": (-8 * b, 0, 0), "wing": (0, 14 * b, 0), "charm": (-12 * b, 0, 0)})(smooth((t - 18) / 3) * (1 - smooth((t - 24) / 14))))
def effect(m, t): pass
if __name__ == "__main__": pose.say(8, 15, 30)
