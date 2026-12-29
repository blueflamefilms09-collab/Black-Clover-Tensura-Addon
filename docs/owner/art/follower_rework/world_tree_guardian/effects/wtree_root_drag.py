"""Root Drag: he stamps the roots down, reaches after them, and hauls them back with his whole body"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 56
stance = lambda t: at(t, (3, snap, dict(arm_r=(40, 26, -20), body=(12, 0, 0), leg_r=(-10, 6, 0), leg_l=(18, 6, 0), root=(-.08,), leaves=-4)), (14, smooth, dict(arm_r=(92, 6, -20), arm_l=(30, 16, 30), body=(12, 0, 0), leg_r=(20, 5, 0), leg_l=(-20, 5, 0), root=(-.06,))), (18, smooth, dict(arm_r=(98, 2, -20), arm_l=(34, 14, 30), body=(15, 0, 0), leg_r=(22, 5, 0), leg_l=(-22, 5, 0), root=(-.07,))), (22, snap, dict(arm_r=(44, 20, -50), body=(-5, 0, 0), yaw=-12, leg_r=(-22, 6, 0), leg_l=(20, 6, 0), root=(-.09,), leaves=5)), (30, smooth, dict(arm_r=(10, 26, -56), arm_l=(22, 18, 30), body=(-12, 0, 0), head=(4, 0, 0), yaw=-20, leg_r=(-24, 6, 0), leg_l=(22, 6, 0), root=(-.10,), leaves=7, beard=-4)), (38, smooth, dict(arm_r=(18, 24, -50), body=(-7, 0, 0), yaw=-12, leg_r=(-18, 6, 0), leg_l=(16, 6, 0), root=(-.07,))), (50, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
