"""Rootbound Hold: he presses the open root hand down, lifts it, and closes it; each time the cage creaks he pulls again"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 58
stance = lambda t: at(t, (4, smooth, dict(arm_r=(28, 30, -20), body=(12, 0, 0), head=(4, 0, 0), leg_r=(-10, 5, 0), leg_l=(14, 5, 0), root=(-.04,))), (13, smooth, dict(arm_r=(104, 16, -24), body=(-4, 0, 0), head=(-4, 0, 0), leaves=3)), (16, snap, dict(arm_r=(70, 6, -56), body=(6, 0, 0), leg_r=(12, 4, 0), leg_l=(-14, 4, 0), root=(-.03,), leaves=-4, beard=4)), (23, smooth, dict(arm_r=(78, 8, -44), body=(4, 0, 0))), (26, snap, dict(arm_r=(58, 8, -66), body=(7, 0, 0), leaves=-3)),
    (33, smooth, dict(arm_r=(74, 8, -50), body=(4, 0, 0))), (36, snap, dict(arm_r=(52, 8, -72), body=(8, 0, 0), leaves=-3)), (44, smooth, dict(arm_r=(60, 12, -50), body=(3, 0, 0))), (54, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
