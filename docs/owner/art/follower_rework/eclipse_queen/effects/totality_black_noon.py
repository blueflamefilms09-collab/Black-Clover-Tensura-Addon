"""Black Noon: both arms rise slowly with the black sun, stand still while all goes grey, and press the darkness outward. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 56
UP = dict(arm_r=(128, 0, -40), fist=(84,), arm_l=(142, 34, 0), head=(16, 0, 0), root=(.10, 0, 0, 0)); HIT = dict(arm_r=(56, 24, -40), fist=(8,), arm_l=(50, 74, 0), head=(-10, 0, 0), root=(-.05, 0, 0, 0), leg_l=(10, 0, 0), leg_r=(-8, 0, 0))
pose, turns = moves((14, smooth, UP), (19, smooth, dict(UP, root=(.14, 0, 0, 0))), (23, snap, HIT), (38, smooth, HIT), (52, smooth, {}))
def effect(m, t): pass
