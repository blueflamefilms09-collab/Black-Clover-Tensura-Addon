"""Waxing Flourish: the golden blade goes down into the bowl at his right, stays a moment, comes up dripping behind him; one broad level sweep from right to left with the whole body; then he holds the blade before his breast while the light runs into him. The magic is MoonbladeMoves.flourish."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mb import *
DURATION = 44
DIP = dict(arm_r=(-22, 34, 0), arm_l=(-30, 34, 0), body=(-20, -16, 0), head=(-14, -14, 0), leg_r=(-26, 6, 0), leg_l=(26, 6, 0), root=(-.20,), yaw=(-24,))
LIFT = dict(arm_r=(38, 74, 0), arm_l=(30, 10, 0), body=(0, -26, 0), head=(4, 20, 0), leg_r=(18, 5, 0), leg_l=(-20, 5, 0), root=(-.06,), yaw=(-58,), hair=(0, 0, 8))
SWEEP = dict(arm_r=(26, -40, 0), arm_l=(-34, 42, 0), body=(-10, 28, 0), head=(0, -20, 0), leg_r=(-26, 6, 0), leg_l=(26, 6, 0), root=(-.12,), yaw=(52,), hair=(0, 0, -16), coat=(6, 0, 6))
HOLD = dict(arm_r=(74, -30, 0), arm_l=(44, -10, 0), body=(6, 0, 0), head=(-12, 0, 0), leg_r=(-4, 3, 0), leg_l=(4, 3, 0))
pose, turns = move(44, (3.6, smooth, DIP), (5.4, smooth, {**DIP, "root": (-.23,)}), (10.4, smooth, LIFT), (11.4, smooth, LIFT), (15.6, snap, SWEEP), (19, ease, {**SWEEP, "yaw": (60,)}), (26, smooth, HOLD), (36, smooth, {**HOLD, "head": (6, 0, 0), "body": (9, 0, 0)}))
