"""Between Two Lights: a long gliding step through both gates, the sceptre carried level at her side; then both hands part as the gates clap shut. Only the body is baked here; the things and the light are in EclipseAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from eclipsea_lib import *
DURATION = 36
LOW = dict(arm_r=(30, 0, -50), arm_l=(40, 44, 0), leg_r=(18, 0, 0), leg_l=(-16, 0, 0), root=(-.06, 0, 0, 0)); RUN = dict(arm_r=(18, 0, -40), fist=(-14,), arm_l=(98, 18, 0), leg_r=(-34, 0, 0), leg_l=(34, 0, 0), root=(.10, 0, 0, 0), head=(4, 0, 0)); STOP = dict(arm_r=(44, 0, -56), arm_l=(44, 60, 0), leg_r=(16, 0, 0), leg_l=(-18, 0, 0), root=(-.05, 0, 0, 0))
pose, turns = moves((6, smooth, LOW), (10, swing, RUN), (14, smooth, RUN), (18, smooth, STOP), (23, smooth, dict(STOP, arm_l=(60, 70, 0))), (32, smooth, {}))
def effect(m, t): pass
