"""Year-Ring Wall: he lifts the shield, turns it like the wheel of a lock and slams it into its notch"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 66
stance = lambda t: at(t, (8, smooth, dict(arm_l=(74, 6, 24), arm_r=(60, 10, -30), body=(-4, 0, 0), leaves=3)), (15, smooth, dict(arm_l=(82, 2, 4), arm_r=(84, -6, -30), body=(-6, 0, 0), leg_r=(-14, 5, 0), leg_l=(14, 5, 0), root=(-.03,))), (18, snap, dict(arm_l=(62, 2, 34), arm_r=(66, -8, -30), body=(9, 0, 0), leg_r=(-20, 6, 0), leg_l=(20, 6, 0), root=(-.08,), leaves=-6, beard=6)), (46, smooth, dict(arm_l=(58, 4, 32), arm_r=(58, 0, -30), body=(5, 0, 0), leg_r=(-17, 6, 0), leg_l=(17, 6, 0), root=(-.06,))), (60, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
