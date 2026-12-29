"""Sunrise Reckoning (ultimate): the sword is set upright on the sigil, both hands on it; the disc lifts him; in the blue shadow he raises the sword to the sky, and drives it into the disc: the knights charge.
The magic is DawnKnightMoves.reckoning (discY is the same line here)."""
from dk import *
DURATION = 92
PLANT = dict(arm_r=(100, -16, 0), arm_l=(98, -20, 0), aim=(.02, -1, .06), up=(1, 0, 0), both=True)
UP = dict(arm_r=(172, -8, 0), arm_l=(168, -12, 0), aim=(0, 1, .05), up=(1, 0, 0), both=True)
def disc(t): return -.85 + 1.35 * smooth((t - 11) / 12.5)
def lift(t): return max(0, disc(t) + .52) * (1 - smooth((t - 36) / 6))
pose, turns = move(DURATION, (4, smooth, dict(PLANT, arm_r=(140, -12, 0), head=(-8, 0, 0))), (8, pull, dict(PLANT, head=(16, 0, 0), body=(5, 0, 0))), (22, smooth, dict(PLANT, head=(20, 0, 0), body=(5, 0, 0))), (29, smooth, dict(UP, head=(-26, 0, 0), body=(-5, 0, 0))), (32, line, dict(UP, head=(-28, 0, 0), body=(-7, 0, 0))),
                   (34, pull, dict(PLANT, arm_r=(78, -16, 0), head=(14, 0, 0), body=(16, 0, 0), leg_r=(-22, 0, 0), leg_l=(26, 0, 0))), (46, line, dict(PLANT, arm_r=(80, -16, 0), head=(4, 0, 0), body=(12, 0, 0), leg_r=(-20, 0, 0), leg_l=(24, 0, 0))), (56, smooth, dict(PLANT, head=(-6, 0, 0))), (74, line, dict(PLANT, head=(-8, 0, 0))), (84, smooth, {}),
                   lift=lift, extra=lambda t: {"wing": (wings(t, (0, 0), (8, 10), (22, -6), (30, 26), (33, 30), (36, -16), (48, 4), (60, 12), (78, 0), (92, 0)), 0, 0), "cape": sway(t, 33, 40, 14, 4, .9, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(0, 8, 30, 34)
