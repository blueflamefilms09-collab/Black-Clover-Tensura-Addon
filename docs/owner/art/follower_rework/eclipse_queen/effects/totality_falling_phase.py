"""Falling Phase: the free hand lifts the thin moon over the spot and holds it while it fills, then hand and sceptre come down with it. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 48
UP = dict(arm_l=(150, 14, 0), arm_r=(60, 0, -40), head=(14, 0, 0), fist=(10,), root=(.03, 0, 0, 0)); HIT = dict(arm_l=(66, 6, 0), arm_r=(78, 0, -24), head=(-10, 0, 0), fist=(26,), leg_r=(-14, 0, 0), leg_l=(16, 0, 0), root=(-.04, 0, 0, 0))
pose, turns = moves((5, smooth, UP), (14, smooth, dict(UP, arm_l=(162, 20, 0))), (20, snap, HIT), (30, smooth, HIT), (42, smooth, {}))
def effect(m, t): pass
