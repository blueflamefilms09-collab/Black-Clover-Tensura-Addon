"""Resurrection Core: head back, the free hand opens the armour over her chest; the core floats out and up, both arms follow it. With every beat her body answers. While the shell stands she kneels a little, then the core comes home and the hand closes over it. The magic is DollMoves.core."""
from doll_pose import *
DURATION = 88
ALLIES = [(3.4, 1.6), (-3.2, 2.6), (-.4, -3.6)]
beat = lambda t: max(0, math.sin((t - 6) * math.tau / 12)) ** 6
def extra(t): w = span(t, 6, 24, 60, 80); return {"wings": (18 * w + 7 * w * beat(t), 0, 0), "halo": (10 * w + 6 * w * beat(t), 0, 0), "tail": (-10 * w - 5 * w * beat(t), 0, 0)}
OPEN = dict(arm_r=(60, 0, -66), arm_l=(96, 40, 0), head=(-24, 0, 0), body=(-8, 0, 0), aim=(-.16, .98, .02))
pose, turns = move(DURATION, (6, click, dict(arm_l=(62, -26, 0), head=(14, 0, 0))), (12, smooth, dict(arm_l=(70, 10, 0), head=(-4, 0, 0), body=(-8, 0, 0))), (24, smooth, dict(OPEN, arm_l=(150, 26, 0))), (31, snap, dict(OPEN, arm_l=(128, 58, 0))), (58, line, dict(OPEN, arm_l=(118, 60, 0), head=(-18, 0, 0))), (72, smooth, dict(arm_l=(80, 4, 0), head=(-4, 0, 0))), (78, click, dict(arm_l=(62, -28, 0), head=(12, 0, 0))), (82, line, dict(arm_l=(60, -28, 0), head=(12, 0, 0))))
def effect(m, t): pass
