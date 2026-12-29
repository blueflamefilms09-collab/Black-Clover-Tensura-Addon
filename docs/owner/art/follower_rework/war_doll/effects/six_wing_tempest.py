"""Six-Wing Tempest: she bows behind her closed wings; the locks click, and she throws herself open, chest up, arm wide. The magic is DollMoves.tempest."""
from doll_pose import *
DURATION = 56
def HIDE(t): return ("wings",) if 2 <= t <= 53 else ()
def extra(t): f = span(t, 17, 19, 24, 40); return {"halo": (20 * f - 8 * span(t, 4, 10, 14, 17), 0, 0), "tail": (-26 * f + 4 * f * math.sin(t * 1.3), 0, 0), "tabard": (14 * f + 3 * f * math.sin(t * 1.5), 0, 0)}
SHUT = dict(arm_r=(56, 0, -56), arm_l=(74, -38, 0), head=(26, 0, 0), body=(14, 0, 0), leg_r=(-14, 2, 0), leg_l=(16, 2, 0), aim=(-.10, .99, .08)); OPEN = dict(arm_r=(50, 0, -64), arm_l=(74, 84, 0), head=(-16, 0, 0), body=(-10, 0, 0), leg_r=(12, 5, 0), leg_l=(-12, 5, 0), aim=(-.24, .96, -.10))
pose, turns = move(DURATION, (8, smooth, SHUT), (15, line, dict(SHUT, body=(17, 0, 0))), (18, snap, OPEN), (32, line, dict(OPEN, arm_l=(66, 78, 0))), (46, smooth, dict(arm_l=(8, 12, 0))))
def effect(m, t): pass
