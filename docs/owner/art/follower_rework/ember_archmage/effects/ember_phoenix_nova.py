"""Phoenix Nova: she rises off the ground while the ring of feathers opens round her, gathers it with both arms, and throws it open. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 66
C = Cast(DURATION, (8, dict(arm_l=(24, 30, 0), arm_r=(56, 16, -40), head=(6, 0, 0), root=(.85,), leg_l=(-10, 0, 0), leg_r=(6, 0, 0))), (18, dict(arm_l=(60, 74, 0), arm_r=(70, 50, -36), head=(12, 0, 0), body=(6, 0, 0), root=(1.25,), leg_l=(-20, 2, 0), leg_r=(-6, 2, 0))), (24, dict(arm_l=(92, -26, 0), arm_r=(76, 4, -30), head=(-8, 0, 0), body=(-10, 0, 0), root=(1.30,), leg_l=(30, 0, 0), leg_r=(6, 0, 0))), (27, dict(arm_l=(30, 100, 0), arm_r=(62, 78, -30), head=(16, 0, 0), body=(10, 0, 0), root=(1.20,), leg_l=(-16, 6, 0), leg_r=(-24, 6, 0))), (42, dict(arm_l=(26, 80, 0), arm_r=(58, 60, -36), head=(8, 0, 0), body=(5, 0, 0), root=(.80,), leg_l=(-8, 4, 0), leg_r=(-14, 4, 0))), (54, dict(root=(0,), leg_l=(14, 0, 0), body=(-6, 0, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
