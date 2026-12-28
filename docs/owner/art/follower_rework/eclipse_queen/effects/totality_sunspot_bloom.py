"""Sunspot Bloom: the sceptre points the dark spot onto the ground, the left hand opens upward with the petals and is thrown high with the fire. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 54
POINT = dict(arm_r=(84, 0, -14), fist=(56,), arm_l=(40, 24, 0), head=(-8, 0, 0)); OPEN = dict(arm_r=(74, 0, -24), fist=(40,), arm_l=(84, 26, 0), head=(-4, 0, 0)); HIT = dict(arm_r=(110, 6, -26), fist=(58,), arm_l=(156, 30, 0), head=(14, 0, 0), root=(.08, 0, 0, 0))
pose, turns = moves((5, smooth, POINT), (12, smooth, POINT), (18, smooth, OPEN), (23, snap, HIT), (33, smooth, HIT), (49, smooth, {}))
def effect(m, t): pass
