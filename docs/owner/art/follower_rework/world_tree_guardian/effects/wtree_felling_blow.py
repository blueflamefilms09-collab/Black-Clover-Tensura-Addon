"""Felling Blow: he lifts the shield high while the trunk creaks, and slams it down as the trunk falls beside him"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 58
stance = lambda t: at(t, (9, smooth, dict(arm_l=(96, 10, 26), arm_r=(70, 14, -30), body=(-6, 0, 0), head=(-6, 0, 0), leaves=3)), (17, smooth, dict(arm_l=(136, 10, 22), arm_r=(112, 10, -30), body=(-11, 0, 0), head=(-8, 0, 0), leg_r=(8, 5, 0), leg_l=(-10, 5, 0), leaves=5)), (24, snap, dict(arm_l=(24, 14, 30), arm_r=(24, 22, -30), body=(20, 0, 0), head=(4, 0, 0), leg_r=(-22, 6, 0), leg_l=(26, 6, 0), root=(-.13,), leaves=-9, tree=-6, beard=8)), (32, smooth, dict(arm_l=(24, 14, 30), arm_r=(28, 22, -30), body=(16, 0, 0), head=(2, 0, 0), leg_r=(-20, 6, 0), leg_l=(23, 6, 0), root=(-.11,))), (48, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
