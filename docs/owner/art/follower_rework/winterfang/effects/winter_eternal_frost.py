"""Eternal Frost: she sinks into herself with crossed blades while the frost draws her sign, lifts slowly with the great crystal, and opens both arms wide: that lets the cold go. She holds it, then the blades close and it breaks. The magic is WinterMoves.eternal."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wk import *
DURATION = 92
LOW = dict(arm_r=(62, -26, 0), arm_l=(54, -26, 0), body=(-16, 0, 0), head=(-20, 0, 0), leg_r=(-20, 6, 0), leg_l=(24, 6, 0), root=(-.12,), tail=(-14, 0, 0))
UP = dict(arm_r=(150, 26, 0), arm_l=(150, 26, 0), body=(8, 0, 0), head=(18, 0, 0), leg_r=(-6, 5, 0), leg_l=(6, 5, 0), root=(.02,), tail=(16, 0, 0), mane=(-6, 0, 0))
OPEN = dict(arm_r=(70, 62, 0), arm_l=(70, 62, 0), body=(-10, 0, 0), head=(4, 0, 0), leg_r=(-22, 8, 0), leg_l=(24, 8, 0), root=(-.08,), tail=(30, 0, 0), mane=(-16, 0, 0))
HOLD = {**OPEN, "arm_r": (74, 54, 0), "arm_l": (74, 54, 0), "tail": (18, 10, 0), "mane": (-6, 0, 0)}
pose, turns = move(92, (6, smooth, LOW), (18, smooth, {**LOW, "root": (-.15,), "head": (-24, 0, 0)}), (29, smooth, UP), (31.5, smooth, {**UP, "arm_r": (158, 24, 0), "arm_l": (158, 24, 0)}), (34, snap, OPEN), (44, ease, HOLD), (58, smooth, {**HOLD, "tail": (18, -10, 0), "head": (0, 14, 0)}), (68, smooth, {**HOLD, "head": (2, -10, 0)}), (71, snap, dict(arm_r=(66, -20, 0), arm_l=(58, -20, 0), body=(-10, 0, 0), head=(-14, 0, 0), root=(-.06,), tail=(-10, 0, 0))), (80, smooth, dict(arm_r=(52, -14, 0), arm_l=(44, -14, 0), body=(-6, 0, 0), head=(-10, 0, 0))))
