"""Kettledrum March: the sceptre is a drumstick: lifted slowly, then three strokes, each from higher up; the other hand keeps time; a small bow at the end."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sc
DURATION = 50
from sc import smooth, snap
up = lambda k: dict(arm_r=(134 + 9 * k, 16 + 6 * k, 0), rod=(12 + 16 * k, 180), arm_l=(70 + 8 * k, 10, -34), head=(4 + 3 * k, 0, 0), body=(-3 - 3 * k, 8 + 5 * k, 0), hair=(-4 - 3 * k, 0, 0), leg_l=(-6, 0, -4), leg_r=(8, 0, 4), root=(0,))
down = lambda k: dict(arm_r=(66 - 4 * k, 6, -8), rod=(66 + 5 * k, 0), arm_l=(44 - 6 * k, 16 + 5 * k, -36), head=(-8 - 2 * k, 0, 0), body=(7 + 4 * k, -8 - 4 * k, 0), hair=(6 + 3 * k, 0, 0), mantle=(8 + 7 * k, 0, 0), leg_l=(18 + 3 * k, 0, -4), leg_r=(-18 - 3 * k, 0, 4), root=(-.03 - .02 * k,))
sc.make(globals(), (5.5, smooth, up(0)), (8, snap, down(0)), (9, smooth, down(0)), (12.5, smooth, up(1)), (15, snap, down(1)), (16, smooth, down(1)), (19.5, smooth, up(2)), (22, snap, down(2)), (29, smooth, down(2)), (37, smooth, dict(arm_r=(58, 8, -40), rod=(4, 0), head=(-14, 0, 0), body=(6, 0, 0))), (50, smooth, {}))
