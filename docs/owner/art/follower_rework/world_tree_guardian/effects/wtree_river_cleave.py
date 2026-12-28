"""River Cleave: he tips the shield so that the river runs over its rim, draws it back and cuts forward with it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 48
stance = lambda t: at(t, (5, smooth, dict(arm_l=(76, 8, 26), body=(-3, 0, 0), arm_r=(50, 14, -30))), (11, smooth, dict(arm_l=(98, 14, 20), body=(-9, 0, 0), head=(-5, 0, 0), yaw=12, leg_r=(-6, 4, 0), leg_l=(6, 4, 0))), (15, snap, dict(arm_l=(44, 8, 30), arm_r=(20, 26, -30), body=(14, 0, 0), yaw=-6, leg_r=(-24, 5, 0), leg_l=(22, 5, 0), root=(-.08,), leaves=-6, beard=6)), (24, smooth, dict(arm_l=(40, 10, 30), arm_r=(24, 24, -30), body=(10, 0, 0), leg_r=(-20, 5, 0), leg_l=(19, 5, 0), root=(-.06,))), (38, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
