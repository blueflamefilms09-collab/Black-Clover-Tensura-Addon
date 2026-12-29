"""Sliver Shield: the open left hand draws the thin gold moon in front of her from the side and stops it with a jerk. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 50
OUT = dict(arm_l=(70, 78, 0), head=(0, 0, 0), arm_r=(50, 0, -50)); HOLD = dict(arm_l=(88, 4, 0), arm_r=(54, 0, -46), leg_r=(12, 0, 0), leg_l=(-12, 0, 0), root=(-.03, 0, 0, 0))
pose, turns = moves((3, smooth, OUT), (12, snap, HOLD), (14, smooth, dict(HOLD, arm_l=(94, 4, 0))), (17, smooth, HOLD), (38, smooth, HOLD), (47, smooth, {}))
def effect(m, t): pass
