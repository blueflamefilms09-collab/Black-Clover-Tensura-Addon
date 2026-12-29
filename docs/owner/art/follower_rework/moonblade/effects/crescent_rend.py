"""Crescent Rend: he turns his left side away and draws the violet blade slowly from the hip, low and back; then one rising cut from below to above, straight ahead; the blade stays up while the crescent leaves. The magic is MoonbladeMoves.rend."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mb import *
DURATION = 42
HIP = dict(arm_l=(20, -34, 0), arm_r=(34, -8, 0), body=(-10, -16, 0), head=(0, 14, 0), leg_r=(16, 4, 0), leg_l=(-20, 4, 0), root=(-.07,), yaw=(-22,), hair=(0, 0, 6))
BACK = dict(arm_l=(-52, 30, 0), arm_r=(40, 16, 0), body=(-12, 18, 0), head=(2, -18, 0), leg_r=(26, 5, 0), leg_l=(-34, 5, 0), root=(-.15,), yaw=(26,), hair=(-8, 0, -8), coat=(-6, 0, 0))
CUT = dict(arm_l=(108, 4, 0), arm_r=(-28, 40, 0), body=(6, -14, 0), head=(4, 8, 0), leg_r=(-24, 5, 0), leg_l=(28, 5, 0), root=(-.05,), yaw=(-14,), hair=(16, 0, 10), coat=(12, 0, 0))
pose, turns = move(42, (3, smooth, HIP), (8.4, smooth, BACK), (9.2, smooth, BACK), (11.2, snap, CUT), (14, ease, {**CUT, "arm_l": (124, 12, 0), "body": (10, -18, 0)}), (24, smooth, {**CUT, "arm_l": (100, 22, 0), "arm_r": (-10, 34, 0), "hair": (4, 0, 2), "coat": (3, 0, 0)}), (33, smooth, dict(arm_l=(40, 30, 0), leg_r=(-12, 3, 0), leg_l=(14, 3, 0))))
