"""Steam Vent Burst: it hunches and shakes while the pressure climbs, then throws chest and arms open. Only the body is baked here; vents and steam are in ClockAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clock_poses import *
from math import sin
DURATION = 50
def HUNCH(t): j = 2.2 * sin(t * 2.9) * smooth((t - 5) / 9); return dict(arm_r=(48 + j, 10, 0), arm_l=(52 - j, 30, 0), body=(14 + j * .5, 0, 0), head=(14 - j, j, 0), leg_r=(-10, 9, 0), leg_l=(10, 9, 0), root=(-.09,))
OPEN = dict(arm_r=(-8, 74, 0), arm_l=(20, 74, 0), body=(-11, 0, 0), head=(-20, 0, 0), leg_r=(-6, 12, 0), leg_l=(6, 12, 0), root=(-.02,))
pose = lambda t: at(t, (7, smooth, HUNCH(t)), (15, smooth, HUNCH(t)), (17, snap, OPEN), (31, smooth, dict(OPEN, body=(-7, 0, 0), head=(-12, 0, 0), arm_r=(0, 62, 0), arm_l=(24, 64, 0))), (45, smooth, {}))
def effect(m, t): pass
