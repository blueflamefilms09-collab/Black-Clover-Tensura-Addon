"""Inferno Chain: she draws her free hand back and throws the burning serpent out of it; the hand follows its leaps. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 46
FOES = [(-2.4, 6.0), (2.6, 7.6), (-1.6, 11.0), (3.0, 12.4)]
C = Cast(DURATION, (5, dict(arm_l=(-38, 34, 0), body=(4, 0, 0), head=(0, 0, 0), leg_l=(-14, 0, 0), leg_r=(12, 0, 0))), (8, dict(arm_l=(104, 6, 0), body=(-12, 0, 0), leg_l=(26, 0, 0), leg_r=(-20, 0, 0), root=(-.06,))), (14, dict(arm_l=(92, -10, 0), body=(-9, 0, 0), leg_l=(22, 0, 0), leg_r=(-16, 0, 0), root=(-.05,))), (19, dict(arm_l=(118, 18, 0), body=(-6, 0, 0), leg_l=(18, 0, 0), leg_r=(-14, 0, 0))), (24, dict(arm_l=(92, 26, 0), body=(-5, 0, 0), leg_l=(14, 0, 0), leg_r=(-12, 0, 0))), (30, dict(arm_l=(66, 8, 0), body=(-4, 0, 0), leg_l=(10, 0, 0), leg_r=(-8, 0, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
