"""Rally of Dawn (buff, 66 ticks, lands at 20): the sword goes into the ground and he keeps the hand on it; the other fist goes up with the standard. The magic is DawnKnightMoves.rally."""
from dk import *
DURATION = 66
ALLIES = [(2.9, 1.0), (-2.7, 1.7), (1.5, -2.8), (-2.9, -1.7)]
STUCK = dict(arm_r=(62, 14, 0), aim=(-.06, -1, .10))
pose, turns = move(DURATION, (5, smooth, dict(arm_r=(120, 12, 0), aim=(-.05, -.72, .70), arm_l=(30, 14, 0), body=(-4, 0, 0))), (8, pull, dict(STUCK, arm_l=(20, 20, 0), body=(14, 0, 0), head=(8, 0, 0), leg_r=(-12, 0, 0), leg_l=(14, 0, 0))), (13, smooth, dict(STUCK, arm_l=(70, -8, 0), body=(6, 0, 0), leg_r=(-8, 0, 0), leg_l=(10, 0, 0))), (19, pull, dict(STUCK, arm_l=(176, 8, 0), body=(-5, 0, 0), head=(-20, 0, 0), leg_r=(-6, 4, 0), leg_l=(8, 4, 0))),
                   (30, line, dict(STUCK, arm_l=(168, 6, 0), body=(-3, 0, 0), head=(-14, 0, 0), leg_r=(-6, 4, 0), leg_l=(8, 4, 0))), (38, smooth, dict(STUCK, arm_l=(176, 8, 0), body=(-4, 0, 0), head=(-18, 0, 0), leg_r=(-6, 4, 0), leg_l=(8, 4, 0))), (48, line, dict(STUCK, arm_l=(166, 6, 0), head=(-10, 0, 0), leg_r=(-6, 4, 0), leg_l=(8, 4, 0))), (60, smooth, {}),
                   extra=lambda t: {"wing": (wings(t, (0, 0), (13, -10), (20, 30), (30, 14), (38, 26), (48, 10), (60, 0)), 0, 0), "cape": sway(t, 18, 48, 12, 6, .5, 5)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(8, 20, 40)
