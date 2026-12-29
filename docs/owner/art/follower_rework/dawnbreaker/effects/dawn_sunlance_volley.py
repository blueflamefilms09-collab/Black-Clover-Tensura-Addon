"""Sunlance Volley (48 ticks, the three lances hit at 16, 20, 24): the halo turns a notch, three times; he shows each lance its foe with the sword. The magic is DawnKnightMoves.lances."""
from dk import *
DURATION = 48
FOES = [(0, 9), (-4.5, 8), (4.2, 7.4), (.6, 11)]
def back(x): return 0 if x <= 0 else 1 + (x - 1) ** 3 * 2.4 + 1.4 * (x - 1) ** 2
CALL = dict(arm_r=(120, 14, 0), aim=(-.1, .94, .3), arm_l=(20, 20, 0), body=(-4, 0, 0))
pose, turns = move(DURATION, (5, smooth, dict(CALL, head=(-8, 0, 0))), (10, line, CALL), (13, pull, dict(arm_r=(24, 14, 0), aim=(.14, .10, 1), body=(6, -8, 0), leg_r=(-14, 2, 0), leg_l=(14, 2, 0))), (17, smooth, dict(arm_r=(26, 24, 0), aim=(-.42, .08, .9), body=(6, 10, 0), leg_r=(-14, 2, 0), leg_l=(14, 2, 0))), (21, smooth, dict(arm_r=(26, 6, 0), aim=(.42, .08, .9), body=(6, -14, 0), leg_r=(-14, 2, 0), leg_l=(14, 2, 0))),
                   (29, line, dict(arm_r=(22, 10, 0), aim=(.2, .02, .98), body=(3, -8, 0), leg_r=(-10, 2, 0), leg_l=(10, 2, 0))), (42, smooth, {}),
                   extra=lambda t: {"halo": (0, 0, 45 * sum(back(clamp((t - a) / 2.5)) for a in (1.5, 4.5, 7.5)) + 45 * smooth((t - 26) / 14)), "wing": (wings(t, (0, 0), (8, 14), (13, -6), (24, 8), (42, 0)), 0, 0)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(10, 13)
