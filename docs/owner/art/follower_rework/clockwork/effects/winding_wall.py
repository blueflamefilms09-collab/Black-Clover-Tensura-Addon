"""Winding Wall: it turns its fist like a hand on a great key, click by click, then stands locked behind its shield. Only the body is baked here; the wall is in ClockAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clock_poses import *
DURATION = 76
K = lambda f, o, b: dict(arm_r=(f, o, 0), arm_l=(52, 30, 0), body=(b, 0, 0), leg_r=(-8, 9, 0), leg_l=(8, 9, 0), root=(-.03,), head=(-3, 0, 0))
LOCK = dict(arm_r=(66, -6, 0), arm_l=(66, 12, 0), body=(6, 0, 0), head=(6, 0, 0), leg_r=(-8, 12, 0), leg_l=(8, 12, 0), root=(-.08,))
pose = lambda t: at(t, (8, smooth, K(84, 34, -4)), (10, click, K(80, 24, -2)), (12, click, K(76, 14, -1)), (14, click, K(72, 5, 0)), (16, click, K(68, -4, 1)), (18, click, K(64, -10, 2)), (20, snap, LOCK), (22, smooth, dict(LOCK, body=(2, 0, 0))), (26, smooth, LOCK), (58, smooth, LOCK), (72, smooth, {}))
def effect(m, t): pass
