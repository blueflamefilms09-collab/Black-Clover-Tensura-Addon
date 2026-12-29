"""Phoenix Tears: she looks up to the great head that bows out of the light, opens her hands under it, and lays one on her heart when the tears fall. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 60
ALLIES = [(3.2, 3.0), (-3.4, 2.4), (2.2, -3.6)]
C = Cast(DURATION, (8, dict(arm_l=(74, 34, 0), arm_r=(62, 14, -44), head=(26, 0, 0), body=(4, 0, 0))), (17, dict(arm_l=(82, 28, 0), arm_r=(64, 16, -44), head=(30, 0, 0), body=(5, 0, 0))), (24, dict(arm_l=(66, -22, 0), head=(-10, 0, 0))), (44, dict(arm_l=(62, -24, 0), head=(-12, 0, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
