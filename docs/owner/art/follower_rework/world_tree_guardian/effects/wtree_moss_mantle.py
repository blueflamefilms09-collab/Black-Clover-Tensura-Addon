"""Moss Mantle: he bows under the weight that grows up his back, and shakes himself like a wet bear"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 54
stance = lambda t: at(t, (9, smooth, dict(arm_r=(34, 12, -20), arm_l=(22, 10, 26), body=(12, 0, 0), head=(12, 0, 0), leg_r=(-8, 7, 0), leg_l=(10, 7, 0), root=(-.06,), beard=5)), (13, smooth, dict(arm_r=(30, 12, -20), arm_l=(20, 10, 26), body=(8, 0, 0), head=(8, 0, 0), yaw=-15, leg_r=(-8, 7, 0), leg_l=(10, 7, 0), root=(-.07,))), (15.7, smooth, dict(arm_r=(34, 16, -20), arm_l=(20, 14, 28), yaw=18, head=(-4, 0, 0), leg_r=(-8, 7, 0), leg_l=(10, 7, 0), root=(-.05,), leaves=9, tree=6)),
    (18.4, smooth, dict(yaw=-12, leg_r=(-8, 7, 0), leg_l=(10, 7, 0), root=(-.05,), leaves=-7, tree=-5)), (21.1, smooth, dict(yaw=7, leaves=5, tree=4)), (24, smooth, dict(yaw=-3, leaves=-2)), (28, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
