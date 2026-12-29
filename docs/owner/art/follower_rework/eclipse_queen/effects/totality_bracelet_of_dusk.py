"""Bracelet of Dusk: the open left hand lifts the heavy gold, closes into the snap and turns with the key. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 60
LOW = dict(arm_l=(50, 34, 0), head=(-8, 0, 0)); LIFT = dict(arm_l=(98, 40, 0), arm_r=(56, 0, -42), fist=(8,), head=(-2, 0, 0), root=(.03, 0, 0, 0)); SHUT = dict(arm_l=(80, -4, 10), arm_r=(64, 0, -34), fist=(16,), root=(-.05, 0, 0, 0), leg_r=(-10, 0, 0), leg_l=(12, 0, 0))
pose, turns = moves((5, smooth, LOW), (13, smooth, LIFT), (16, snap, SHUT), (24, smooth, dict(SHUT, arm_l=(76, -4, 40))), (44, smooth, SHUT), (56, smooth, {}))
def effect(m, t): pass
