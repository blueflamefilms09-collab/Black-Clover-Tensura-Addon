"""Flame Wall: her hand reaches down before her and lifts the columns out of the ground, then she spreads the arm and the curtains of fire fall open. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 62
C = Cast(DURATION, (3, dict(arm_l=(44, 6, 0), body=(-10, 0, 0), head=(-6, 0, 0), root=(-.10,), leg_l=(22, 0, 0), leg_r=(-14, 0, 0))), (10, dict(arm_l=(128, 6, 0), arm_r=(84, 4, -40), body=(4, 0, 0), head=(6, 0, 0))), (14, dict(arm_l=(96, 62, 0), arm_r=(80, 12, -40), body=(-3, 0, 0), leg_l=(12, 0, 0), leg_r=(-10, 0, 0))), (44, dict(arm_l=(90, 50, 0), arm_r=(76, 10, -40), body=(-2, 0, 0), leg_l=(10, 0, 0), leg_r=(-8, 0, 0))), (52, dict(arm_l=(50, 16, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
