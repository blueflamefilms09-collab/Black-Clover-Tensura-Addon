"""Waning Flurry: the left hand throws a folded letter up, he looks after it and crosses the blades before his face; four quick cuts, left, right, left, both; he stands with the blades apart while the last rabbit lands. The magic is MoonbladeMoves.flurry."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mb import *
DURATION = 46
FOES = [(-3.4, 8.2), (-1.2, 10.2), (1.4, 8.6), (3.6, 9.8)]
THROW = dict(arm_l=(150, 12, 0), arm_r=(10, 26, 0), body=(6, 0, 0), head=(24, 0, 0), hair=(-6, 0, 0))
CROSS = dict(arm_l=(104, -34, 0), arm_r=(104, -34, 0), body=(-4, 0, 0), head=(4, 0, 0), leg_r=(-16, 5, 0), leg_l=(18, 5, 0), root=(-.08,))
L = dict(arm_l=(34, 62, 0), arm_r=(120, -30, 0), body=(-6, 16, 0), head=(0, -8, 0), leg_r=(-22, 5, 0), leg_l=(24, 5, 0), root=(-.10,), yaw=(12,), hair=(0, 0, 10))
R_ = dict(arm_l=(120, -30, 0), arm_r=(34, 62, 0), body=(-6, -16, 0), head=(0, 8, 0), leg_r=(22, 5, 0), leg_l=(-22, 5, 0), root=(-.10,), yaw=(-12,), hair=(0, 0, -10))
BOTH = dict(arm_l=(30, 74, 0), arm_r=(30, 74, 0), body=(-12, 0, 0), head=(6, 0, 0), leg_r=(-28, 6, 0), leg_l=(28, 6, 0), root=(-.14,), hair=(14, 0, 0), coat=(10, 0, 0))
pose, turns = move(46, (2.6, ease, THROW), (4, smooth, THROW), (7.4, smooth, CROSS), (9.6, snap, L), (12, snap, R_), (14.4, snap, L), (16, smooth, {**CROSS, "root": (-.12,)}), (18, snap, BOTH), (27, smooth, {**BOTH, "arm_l": (44, 60, 0), "arm_r": (44, 60, 0), "hair": (2, 0, 0), "coat": (0, 0, 0)}), (36, smooth, dict(arm_l=(8, 26, 0), arm_r=(22, 30, 0))))
