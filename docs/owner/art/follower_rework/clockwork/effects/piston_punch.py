"""Piston Punch: it plants its feet, the arm goes up level into the barrel, is drawn back with the pressure, and drives through. Only the body is baked here; the piston is in ClockAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clock_poses import *
DURATION = 36
BACK = dict(arm_r=(84, 14, 0), arm_l=(44, 40, 0), body=(-5, 0, 0), leg_r=(-16, 6, 0), leg_l=(18, 6, 0), root=(-.05,), head=(4, 0, 0)); HIT = dict(arm_r=(90, 8, 0), arm_l=(26, 46, 0), body=(11, 0, 0), leg_r=(-26, 6, 0), leg_l=(26, 6, 0), root=(-.10,), head=(-8, 0, 0))
pose = lambda t: at(t, (4, smooth, dict(arm_r=(76, 12, 0), leg_r=(-10, 6, 0), leg_l=(12, 6, 0), root=(-.02,))), (9.5, smooth, BACK), (12, snap, HIT), (13.5, smooth, dict(HIT, body=(6, 0, 0))), (18, smooth, HIT), (27, smooth, dict(arm_r=(80, 12, 0), body=(2, 0, 0), leg_r=(-10, 6, 0), leg_l=(10, 6, 0), root=(-.02,))), (35, smooth, {}))
def effect(m, t): pass
