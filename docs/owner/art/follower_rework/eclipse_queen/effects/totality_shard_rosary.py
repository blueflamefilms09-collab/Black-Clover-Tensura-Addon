"""Shard Rosary: the left hand holds the rosary up; with each bead she gives it a small flick forward. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 50
FOES = [(-3.2, 10.5), (.4, 13), (3.6, 10), (.9, 8)]
HIGH = dict(arm_l=(128, 14, 0), head=(2, 0, 4), arm_r=(48, 0, -48)); FLICK = dict(HIGH, arm_l=(112, 8, 0), head=(-3, 0, 0), leg_l=(-6, 0, 0))
pose, turns = moves((6, smooth, HIGH), (10, smooth, HIGH), *[r for i in range(4) for r in ((12.4 + 4 * i, snap, FLICK), (15 + 4 * i, smooth, HIGH))], (34, smooth, HIGH), (46, smooth, {}))
def effect(m, t): pass
