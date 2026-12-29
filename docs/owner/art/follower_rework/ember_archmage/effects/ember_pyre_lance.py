"""Pyre Lance: her free hand draws the lance out of the air from its point back to its butt, then she pushes it off with the whole body. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 46
C = Cast(DURATION, (3, dict(arm_l=(96, -18, 0), body=(-4, 0, 0))), (12, dict(arm_l=(62, 44, 0), body=(4, 0, 0), head=(0, 0, 0), leg_l=(-8, 0, 0), leg_r=(10, 0, 0))), (14, dict(arm_l=(50, 50, 0), body=(7, 0, 0), leg_l=(-12, 0, 0), leg_r=(14, 0, 0))), (16, dict(arm_l=(98, -6, 0), body=(-10, 0, 0), leg_l=(26, 0, 0), leg_r=(-20, 0, 0), root=(-.06,))), (28, dict(arm_l=(92, -4, 0), body=(-8, 0, 0), leg_l=(22, 0, 0), leg_r=(-18, 0, 0), root=(-.05,))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
