"""Corona Lash: the sceptre is raised far out at her side while its head opens, cracks forward like a whip and is swept from her right to her left. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 42
BACK = dict(arm_r=(66, 0, -52), fist=(4,), arm_l=(70, 40, 0), head=(6, 0, 0), leg_r=(14, 0, 0), leg_l=(-12, 0, 0), root=(.02, 0, 0, 0)); HIT = dict(arm_r=(94, 0, -20), fist=(82,), arm_l=(26, 48, 0), leg_r=(-22, 0, 0), leg_l=(24, 0, 0), head=(-4, 0, 0), root=(-.05, 0, 0, 0))
pose, turns = moves((8, smooth, BACK), (10, smooth, dict(BACK, arm_r=(72, 0, -54))), (14, snap, HIT), (21, smooth, dict(HIT, arm_r=(92, 0, 16))), (29, smooth, dict(HIT, arm_r=(90, 0, 14))), (39, smooth, {}))
def effect(m, t): pass
