"""Phoenix Dive: her arms open like its wings while the phoenix rises behind her, close when it folds them, and point where it strikes. She flies along in its wake. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 52
C = Cast(DURATION, (8, dict(arm_l=(30, 96, 0), arm_r=(60, 74, -30), head=(10, 0, 0), body=(5, 0, 0), root=(.10,))), (12, dict(arm_l=(20, 40, 0), arm_r=(50, 34, -40), body=(-10, 0, 0), root=(.16,), leg_l=(-10, 0, 0), leg_r=(-16, 0, 0))), (16, dict(arm_l=(128, 0, 0), arm_r=(70, 14, -40), body=(-26, 0, 0), head=(18, 0, 0), leg_l=(-26, 0, 0), leg_r=(-34, 0, 0), root=(.22,))), (21, dict(arm_l=(104, 6, 0), arm_r=(64, 20, -40), body=(-12, 0, 0), head=(6, 0, 0), leg_l=(18, 0, 0), leg_r=(-22, 0, 0), root=(0,))), (34, dict(arm_l=(80, 14, 0), arm_r=(58, 12, -44), body=(-5, 0, 0), leg_l=(12, 0, 0), leg_r=(-12, 0, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
