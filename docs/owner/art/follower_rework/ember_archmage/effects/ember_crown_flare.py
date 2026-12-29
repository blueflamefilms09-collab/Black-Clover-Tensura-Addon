"""Crown Flare: both arms go up under the growing crown, press it down to her shoulders, and are thrown open when its spikes lash out. The magic itself is drawn by EmberAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ember_hold import Cast
DURATION = 44
HIDE = (1, 38, ("crown_flames",))
C = Cast(DURATION, (6, dict(arm_l=(150, 26, 0), arm_r=(120, 26, -30), head=(8, 0, 0))), (11.5, dict(arm_l=(156, 24, 0), arm_r=(124, 26, -30), head=(10, 0, 0))), (15, dict(arm_l=(60, 40, 0), arm_r=(64, 30, -40), head=(-8, 0, 0), body=(-8, 0, 0), root=(-.10,), leg_l=(20, 6, 0), leg_r=(-14, 6, 0))), (18, dict(arm_l=(40, 78, 0), arm_r=(56, 56, -40), body=(4, 0, 0), root=(-.05,), leg_l=(12, 8, 0), leg_r=(-10, 8, 0))), (30, dict(arm_l=(34, 66, 0), arm_r=(52, 48, -40), leg_l=(8, 6, 0), leg_r=(-8, 6, 0))))
pose, turns = C.pose, C.turns
def effect(m, t): pass
