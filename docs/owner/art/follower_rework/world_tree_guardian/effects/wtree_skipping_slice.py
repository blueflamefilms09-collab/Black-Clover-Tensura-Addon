"""Skipping Slice: four flicks of the shield from the hip, one for each slice"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 42
FOES = ((-2.6, 9.5), (1.2, 11.5), (3.4, 8.6), (-.6, 13.))
stance = lambda t: at(t, (3.2, smooth, dict(arm_l=(34, 26, 30), yaw=18, body=(4, 0, 0), leg_r=(-14, 5, 0), leg_l=(14, 5, 0), root=(-.04,))), (5, snap, dict(arm_l=(62, 4, 26), yaw=-8, body=(7, 0, 0), leg_r=(-16, 5, 0), leg_l=(16, 5, 0), root=(-.05,), leaves=-4)), (7.4, smooth, dict(arm_l=(36, 24, 30), yaw=14, body=(4, 0, 0), leg_r=(-14, 5, 0), leg_l=(14, 5, 0), root=(-.04,))), (9, snap, dict(arm_l=(62, 4, 26), yaw=-8, body=(7, 0, 0), leg_r=(-16, 5, 0), leg_l=(16, 5, 0), root=(-.05,), leaves=-4)),
    (11.4, smooth, dict(arm_l=(36, 24, 30), yaw=14, body=(4, 0, 0), leg_r=(-14, 5, 0), leg_l=(14, 5, 0), root=(-.04,))), (13, snap, dict(arm_l=(62, 4, 26), yaw=-8, body=(7, 0, 0), leg_r=(-16, 5, 0), leg_l=(16, 5, 0), root=(-.05,), leaves=-4)), (15.4, smooth, dict(arm_l=(36, 24, 30), yaw=14, body=(4, 0, 0), leg_r=(-14, 5, 0), leg_l=(14, 5, 0), root=(-.04,))), (17, snap, dict(arm_l=(66, 2, 24), yaw=-11, body=(9, 0, 0), leg_r=(-18, 5, 0), leg_l=(18, 5, 0), root=(-.06,), leaves=-6)), (24, smooth, dict(arm_l=(54, 6, 28), yaw=-6, body=(5, 0, 0))), (35, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
