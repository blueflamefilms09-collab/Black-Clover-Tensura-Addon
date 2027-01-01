"""Rebirth Flame: she bends over the egg in its ash with a cupped hand, and lifts the hand as the chick stretches; at the end she lets the warm light run through her. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 72
ALLIES = [(4.6, 3.4), (-4.8, 3.0), (3.0, -4.6), (-3.4, -3.8)]
C = Cast(DURATION, (7, dict(arm_l=(62, 4, 0), body=(-14, 0, 0), head=(-14, 0, 0), leg_l=(16, 0, 0), leg_r=(-10, 0, 0))), (20, dict(arm_l=(68, 0, 0), body=(-16, 0, 0), head=(-14, 0, 0), leg_l=(18, 0, 0), leg_r=(-12, 0, 0))), (30, dict(arm_l=(128, 40, 0), arm_r=(80, 30, -40), body=(4, 0, 0), head=(18, 0, 0))), (52, dict(arm_l=(112, 46, 0), arm_r=(74, 30, -40), body=(3, 0, 0), head=(14, 0, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
