"""Coronation Storm: the rod is raised to the sky and writes there in small strokes while the seal is stamped; both arms hold the crown up, lower it slowly with it, and press it down: set. Only the body is baked here; the rest is StormcallerMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 96
from sc import smooth, snap
UP = dict(arm_r=(146, 14, 0), rod=(24, 0), arm_l=(66, 0, -44), head=(22, 0, 0), body=(-4, 0, 0), hair=(-7, 0, 0), leg_l=(10, 0, -3), leg_r=(-8, 0, 3))
w = lambda f, o, r, q: {**UP, "arm_r": (f, 14 - o * .4, 0), "rod": (r, q)}
HOLD = dict(arm_r=(152, 26, 0), rod=(10, -40), arm_l=(150, 34, 0), head=(24, 0, 0), body=(-6, 0, 0), hair=(-9, 0, 0), mantle=(8, 0, 0), leg_l=(12, 0, -4), leg_r=(-10, 0, 4))
SET = dict(arm_r=(58, 0, -34), rod=(8, 0), arm_l=(54, 0, -34), head=(-12, 0, 0), body=(7, 0, 0), hair=(5, 0, 0), mantle=(14, 0, 0), train=(10, 0, 0), leg_l=(22, 0, -4), leg_r=(-20, 0, 4), root=(-.07,))
sc.make(globals(), (5, smooth, UP), (8, smooth, w(142, -30, 34, -30)), (11, smooth, w(156, 6, 18, 60)), (14, smooth, w(138, -26, 36, -20)), (17, smooth, w(152, 4, 22, 30)), (24, smooth, HOLD), (33, smooth, {**HOLD, "arm_r": (128, 26, -8), "arm_l": (126, 32, -8), "head": (14, 0, 0), "body": (-2, 0, 0)}), (40, snap, SET), (64, smooth, SET), (72, smooth, dict(arm_r=(66, 0, -40), arm_l=(60, 0, -36), head=(2, 0, 0))), (96, smooth, {}))
