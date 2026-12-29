"""Halo Convergence: she plants the halberd and lifts the open hand; the halo leaves her head. While the blades hang still she stands like a statue, arm up; as they meet she closes the fist and strikes the halberd's foot on the ground, wings thrown open. The magic is DollMoves.convergence."""
from doll_pose import *
DURATION = 92
def HIDE(t): return ("halo",) if 6 <= t <= 86 else ()
UP = dict(arm_r=(70, 0, -58), arm_l=(168, 14, 0), head=(-20, 0, 0), body=(-4, 0, 0), aim=(-.12, .99, .05))
def extra(t):
    w = span(t, 4, 18, 32, 35) * 16 + span(t, 35, 37, 46, 70) * 30; f = 4 * span(t, 36, 38, 44, 60) * math.sin(t * 1.4)
    return {"wings": (w, 0, 0), "tail": (-18 * span(t, 35, 38, 44, 64) + f, 0, 0), "tabard": (8 * span(t, 35, 38, 42, 60), 0, 0)}
pose, turns = move(DURATION, (8, smooth, dict(arm_r=(60, 0, -56), arm_l=(80, 20, 0), head=(-8, 0, 0))), (16, click, UP), (33, line, dict(UP, arm_l=(172, 10, 0))), (36, snap, dict(arm_r=(46, 0, -50), arm_l=(74, 30, 0), head=(10, 0, 0), body=(8, 0, 0), leg_r=(-10, 4, 0), leg_l=(12, 4, 0), aim=(-.10, .99, .08))),
                   (50, line, dict(arm_r=(46, 0, -50), arm_l=(70, 34, 0), head=(8, 0, 0), body=(6, 0, 0), leg_r=(-10, 4, 0), leg_l=(12, 4, 0), aim=(-.10, .99, .08))), (64, smooth, dict(UP, arm_l=(120, 16, 0), body=(0, 0, 0), head=(-10, 0, 0))), (78, line, dict(UP, arm_l=(110, 14, 0), body=(0, 0, 0), head=(-6, 0, 0))))
def effect(m, t): pass
