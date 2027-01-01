"""Phoenix Dart: she lifts her open palm, two small phoenixes hatch in it, and she sends them off with a push of the hand. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 36
FOES = [(2.0, 9.0), (-2.0, 10.0), (2.0, 9.0), (-2.0, 10.0)]
C = Cast(DURATION, (5, dict(arm_l=(78, 10, 0), head=(4, 0, 0))), (8.5, dict(arm_l=(70, 14, 0), head=(6, 0, 0), body=(3, 0, 0))), (11, dict(arm_l=(98, -4, 0), body=(-5, 0, 0), leg_l=(14, 0, 0), leg_r=(-10, 0, 0))), (20, dict(arm_l=(90, -2, 0), body=(-4, 0, 0), leg_l=(12, 0, 0), leg_r=(-8, 0, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
