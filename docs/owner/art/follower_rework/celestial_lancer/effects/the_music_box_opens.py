"""The Music Box Opens: the free hand winds a key in seven small jerks, then they stand on one toe on the round plate, lance high, and turn slowly like the figure in the box; a small bow when the tune ends. The magic is LancerMoves.musicbox."""
from lancer_pose import *
DURATION = 62
TOE = dict(arm_r=(158, 8, -6), arm_l=(64, 70, 0), leg_r=(-2, 0, 0), leg_l=(48, 30, -20), body=(-5, 0, 0), head=(14, 0, 0), aim=(-.10, .99, .06))
def wind(i): return (2 + i, line, dict(arm_r=(56, 8, -40), arm_l=(58 + 5 * (i % 2), 62 - 6 * (i % 2), 0), body=(8, 8, 0), head=(-10, -26, 0), aim=(-.30, .92, .26)))
def yaw(t): k = smooth((t - 14) / 4) * (1 - 0 * t); return 360 * smooth((t - 14) / 40)
pose, turns = move(DURATION, *[wind(i) for i in range(8)], (15, smooth, TOE), (46, line, dict(TOE, arm_l=(70, 66, 0))), (54, smooth, dict(arm_r=(60, 30, -34), arm_l=(30, 50, 0), body=(22, 0, 0), head=(-6, 0, 0), leg_r=(-14, 4, 0), leg_l=(10, 4, 0), aim=(-.6, .78, .1))),
                   lift=lambda t: .66 * smooth((t - 7) / 6) * (1 - smooth((t - 53) / 7)) + .06 * smooth((t - 13) / 3) * (1 - smooth((t - 47) / 4)),
                   extra=lambda t: {"root": (0, yaw(t) % 360, 0), "ribbon": (-14 * smooth((t - 15) / 5) * (1 - smooth((t - 46) / 7)), 14 * smooth((t - 15) / 5) * (1 - smooth((t - 46) / 7)) + 4 * math.sin(t * .4) * smooth((t - 12) / 5) * (1 - smooth((t - 48) / 8)), 0), "skirt": (-18 * smooth((t - 15) / 5) * (1 - smooth((t - 46) / 7)), 0, 0), "hair": (0, 8 * smooth((t - 15) / 5) * (1 - smooth((t - 46) / 7)), 0)})
def effect(m, t): pass
