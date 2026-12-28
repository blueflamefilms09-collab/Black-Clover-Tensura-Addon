"""Sapling's Gift: he kneels a little and lays a seed down with the root hand, then lifts the tree with a slow open palm"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 58
ALLIES = ((3., 2.), (-3., 2.5), (1.2, -3.2))
stance = lambda t: at(t, (3, smooth, dict(arm_r=(48, 34, -10), body=(16, 0, 0), head=(8, 0, 0), leg_r=(-14, 5, 0), leg_l=(22, 5, 0), root=(-.10,), yaw=-10, beard=6)), (7, smooth, dict(arm_r=(52, 38, -10), body=(14, 0, 0), head=(6, 0, 0), leg_r=(-14, 5, 0), leg_l=(22, 5, 0), root=(-.10,), yaw=-10)), (18, smooth, dict(arm_r=(128, 38, -20), body=(-5, 0, 0), head=(-10, 0, 0), yaw=-8, leaves=4)), (24, smooth, dict(arm_r=(104, 24, -34), body=(-2, 0, 0), head=(-5, 0, 0))), (40, smooth, dict(arm_r=(96, 22, -34), body=(-1, 0, 0), head=(-4, 0, 0))), (52, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
