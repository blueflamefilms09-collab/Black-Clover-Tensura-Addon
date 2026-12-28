"""Canopy Rest: he raises the root hand and the shield like two boughs and lets them sink when the roof stands"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 66
ALLIES = ((2.55, 1.5), (-2.55, 1.88), (1.02, -2.4))
stance = lambda t: at(t, (4, smooth, dict(arm_r=(30, 16, -30), body=(8, 0, 0), head=(5, 0, 0), root=(-.04,))), (17, smooth, dict(arm_r=(140, 30, -20), arm_l=(92, 34, 20), body=(-6, 0, 0), head=(-12, 0, 0), leaves=6, tree=4)), (24, smooth, dict(arm_r=(126, 34, -22), arm_l=(74, 30, 24), body=(-4, 0, 0), head=(-9, 0, 0), leaves=3)), (44, smooth, dict(arm_r=(108, 34, -26), arm_l=(52, 26, 26), body=(-2, 0, 0), head=(-6, 0, 0), leaves=-2)), (58, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
