"""Meteor Rain: she lifts the staff to the sky and calls the stones, then her free hand pulls them down, one beat after the other. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 70
C = Cast(DURATION, (8, dict(arm_r=(140, 10, -20), arm_l=(120, 34, 0), head=(18, 0, 0), body=(4, 0, 0))), (20, dict(arm_r=(146, 10, -20), arm_l=(150, 26, 0), head=(20, 0, 0), body=(6, 0, 0))), (25, dict(arm_r=(112, 8, -20), arm_l=(70, 10, 0), head=(2, 0, 0), body=(-6, 0, 0), leg_l=(16, 0, 0), leg_r=(-12, 0, 0))), (36, dict(arm_r=(120, 8, -20), arm_l=(92, 14, 0), body=(-3, 0, 0), leg_l=(14, 0, 0), leg_r=(-10, 0, 0))), (48, dict(arm_r=(104, 8, -20), arm_l=(58, 8, 0), body=(-8, 0, 0), head=(-4, 0, 0), leg_l=(18, 0, 0), leg_r=(-14, 0, 0))), (58, dict(arm_r=(90, 6, -30), arm_l=(40, 10, 0), body=(-3, 0, 0), leg_l=(8, 0, 0), leg_r=(-6, 0, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
