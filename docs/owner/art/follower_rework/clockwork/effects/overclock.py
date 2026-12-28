"""Overclock: it opens its arms, and trembles faster and faster while the train runs. Only the body is baked here; the housing, the gears and the keys are in ClockAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clock_poses import *
from math import sin
DURATION, ALLIES = 62, [(3.2, 1.6), (-3.2, 1.2), (.6, 4.2)]
def RUN(t): j = 1.6 * sin(t * 2.7) * smooth((t - 12) / 12) * (1 - smooth((t - 46) / 7)); return dict(arm_r=(34 + j, 46, 0), arm_l=(44 - j, 52, 0), body=(-5 + j * .4, 0, 0), head=(-9 + j, 2 * j, 0), leg_r=(-6, 9, 0), leg_l=(6, 9, 0), root=(-.02,))
pose = lambda t: at(t, (5, smooth, dict(arm_r=(62, 4, 0), arm_l=(58, 22, 0), body=(9, 0, 0), head=(10, 0, 0))), (10, smooth, RUN(t)), (18, smooth, RUN(t)), (20, snap, dict(RUN(t), arm_r=(150, 24, 0), body=(-8, 0, 0))), (30, smooth, dict(RUN(t), arm_r=(120, 34, 0))), (50, smooth, RUN(t)), (60, smooth, {}))
def effect(m, t): pass
