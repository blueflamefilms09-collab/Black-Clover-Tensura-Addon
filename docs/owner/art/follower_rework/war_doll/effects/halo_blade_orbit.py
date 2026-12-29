"""Halo Blade Orbit: the halo sinks round her waist, she draws herself in like a spring; as the knives shear past each other her arm flies out and her body turns with them. The magic is DollMoves.orbit."""
from doll_pose import *
DURATION = 46
def HIDE(t): return ("halo",) if 2 <= t <= 43 else ()
def extra(t): w = span(t, 3, 9, 11, 13) * -10 + span(t, 12, 14, 22, 36) * 24; return {"wings": (w, 0, 0), "tail": (-14 * span(t, 12, 15, 20, 34), 10 * span(t, 12, 15, 20, 34), 0), "tabard": (6 * span(t, 12, 15, 20, 34), 0, 0)}
WIND = dict(arm_l=(66, -34, 0), body=(6, 0, 24), head=(8, 0, -16), leg_r=(-8, 3, 0), leg_l=(10, 3, 0), aim=(-.20, .97, .12))
OUT = dict(arm_r=(48, 0, -58), arm_l=(20, 82, 0), body=(-4, 0, -22), head=(-6, 0, 14), leg_r=(12, 5, 0), leg_l=(-12, 5, 0), aim=(-.22, .96, -.16))
pose, turns = move(DURATION, (4, smooth, dict(head=(10, 0, 0))), (9, click, WIND), (12, line, WIND), (15, snap, OUT), (23, line, OUT), (32, smooth, dict(arm_l=(12, 26, 0), head=(4, 0, 0))), (42, click, dict(head=(-6, 0, 0))))
def effect(m, t): pass
