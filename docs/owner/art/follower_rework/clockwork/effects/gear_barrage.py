"""Gear Barrage: it stretches so that the joints spring open, then throws its fist forward once for every gear that goes. Only the body is baked here; the gears are in ClockAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clock_poses import *
DURATION, FOES = 46, [(-4.2, 9.5), (-1.4, 12.), (1.6, 10.5), (4.4, 12.5)]
UP = dict(arm_r=(150, 26, 0), arm_l=(60, 62, 0), body=(-9, 0, 0), head=(-16, 0, 0), leg_r=(-8, 8, 0), leg_l=(8, 8, 0)); DOWN = dict(arm_r=(70, 12, 0), arm_l=(44, 48, 0), body=(9, 0, 0), head=(-2, 0, 0), leg_r=(-16, 6, 0), leg_l=(16, 6, 0), root=(-.05,)); MID = dict(DOWN, arm_r=(116, 18, 0), body=(1, 0, 0))
rows = [(5, smooth, UP)]
for i in range(4): rows += [(7 + 4 * i, snap, DOWN), (9.4 + 4 * i, smooth, MID if i < 3 else DOWN)]
rows += [(29, smooth, dict(DOWN, body=(4, 0, 0))), (41, smooth, {})]
pose = lambda t: at(t, *rows)
def effect(m, t): pass
