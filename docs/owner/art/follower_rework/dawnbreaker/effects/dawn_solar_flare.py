"""Solar Flare (nova, 46 ticks, lands at 14): the halo folds shut, he bows his head and closes his arms, silence; it opens, and he throws arms and wings wide. The magic is DawnKnightMoves.flare."""
from dk import *
DURATION = 46
SHUT = dict(arm_r=(66, -30, 0), aim=(.30, -.92, .24), arm_l=(70, -34, 0), head=(26, 0, 0), body=(9, 0, 0))
OPEN = dict(arm_r=(82, 78, 0), aim=(-.80, .58, .16), arm_l=(76, 82, 0), head=(-16, 0, 0), body=(-9, 0, 0), leg_r=(-6, 8, 0), leg_l=(6, 8, 0))
pose, turns = move(DURATION, (6, smooth, SHUT), (12, line, dict(SHUT, head=(30, 0, 0), body=(12, 0, 0))), (14.5, snap, OPEN), (26, line, dict(OPEN, head=(-12, 0, 0), body=(-6, 0, 0))), (40, smooth, {}),
                   extra=lambda t: {"halo": (0, 0, -90 * smooth(t / 10) + 90 * smooth((t - 13) / 5)), "wing": (wings(t, (0, 0), (7, 30), (12, 34), (15, -32), (26, -20), (40, 0)), 0, 0), "cape": sway(t, 13, 24, 18, 4, .9, 3)})
def effect(m, t): pass
if __name__ == "__main__": pose.say(12, 16)
