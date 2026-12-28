"""Shadow Dial: she sets the sceptre upright like the blade of a sundial, turns it with the shadow and stamps it down at noon. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 62
UP = dict(arm_r=(96, 0, -20), arm_l=(74, 44, 0), fist=(48,), head=(-4, 0, 0)); HIGH = dict(UP, arm_r=(118, 4, -14), fist=(66,), arm_l=(96, 50, 0), root=(.05, 0, 0, 0)); HIT = dict(arm_r=(74, 0, -20), fist=(28,), arm_l=(60, 14, 0), head=(-12, 0, 0), root=(-.05, 0, 0, 0), leg_l=(10, 0, 0), leg_r=(-8, 0, 0))
pose, turns = moves((5, smooth, UP), (15, smooth, HIGH), (20, snap, HIT), (46, smooth, dict(HIT, root=(0, 0, 0, 0))), (58, smooth, {}))
def effect(m, t): pass
