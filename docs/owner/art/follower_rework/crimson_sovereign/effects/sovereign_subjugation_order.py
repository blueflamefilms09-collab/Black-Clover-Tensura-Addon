"""Subjugation Order: he lifts one finger, slowly; everything is silent; then the open hand sinks, and does not hurry. The great hand does what his does. The magic is CrimsonBMoves.subjugationOrder."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cb import *
DURATION = 58
ONE = dict(arm_l=(158, 8, 0), head=(6, 0, 0), body=(2, 0, 0), arm_r=(8, 12, 0), tip=(-.26, -.42, .87))
FLAT = dict(arm_l=(112, 6, 0), head=(2, 0, 0), arm_r=(6, 14, 0), tip=(-.28, -.46, .84))
PRESS = dict(arm_l=(62, 8, 0), head=(-12, 0, 0), body=(-6, 0, 0), leg_l=(10, 3, 0), leg_r=(-8, 4, 0), root=-.04, arm_r=(0, 18, 0), tip=(-.32, -.50, .80))
pose, turns = act(58, (5, smooth, ONE), (8.5, smooth, ONE), (12, smooth, FLAT), (18, pull, PRESS), (40, smooth, {**PRESS, "arm_l": (56, 8, 0)}), (48, smooth, dict(arm_l=(84, 10, 0))), more=lambda t: cloth(t, 16, 40, -8, 2, .5))
