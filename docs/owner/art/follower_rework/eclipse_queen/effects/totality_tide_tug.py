"""Tide Tug: the left hand reaches out over the water and is drawn back to her breast, slowly and heavily, as the ebb runs in. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 56
OUT = dict(arm_l=(96, 24, 0), arm_r=(64, 0, -36), fist=(14,), head=(-4, 0, 0), leg_l=(-10, 0, 0), leg_r=(8, 0, 0)); PULL = dict(arm_l=(62, -10, 24), arm_r=(80, 0, -24), fist=(32,), head=(2, 0, 0), leg_l=(12, 0, 0), leg_r=(-12, 0, 0), root=(-.05, 0, 0, 0))
pose, turns = moves((7, smooth, OUT), (13, smooth, dict(OUT, arm_l=(102, 30, 0))), (21, smooth, PULL), (38, smooth, PULL), (52, smooth, {}))
def effect(m, t): pass
