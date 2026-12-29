"""Leaf Blade Rain (volley, 46 ticks, lands 16 19 22 26): the butt of the spear taps the ground, he leans back with the sapling and whips forward with it. The sapling and its blades are GaleMoves.leaves"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gale_pose import *
DURATION = 46
FOES = [(-2.4, 6.0), (.6, 7.6), (2.8, 5.4), (-.8, 9.4)]
pose, turns = move(46, (2.5, smooth, dict(arm_r=(74, 12, 0), arm_l=(10, 20, 0), spear=(-.05, 1, .02))), (4.5, snap, dict(arm_r=(48, 14, 0), arm_l=(30, 40, 0), head=(6, 10, 0), body=(4, 0, 0), spear=(-.05, 1, .02))),
                   (12, smooth, dict(arm_r=(52, 16, 0), arm_l=(-34, 40, 0), head=(-14, 14, 0), body=(-12, 10, 0), leg_l=(16, 2, 0), leg_r=(-8, 3, 0), spear=(-.05, 1, -.16))), (15, snap, dict(arm_r=(70, 8, 0), arm_l=(104, 6, 0), head=(4, 0, 0), body=(14, -10, 0), leg_l=(26, 2, 0), leg_r=(-22, 3, 0), root=(-.06,), spear=(-.02, 1, .34))),
                   (30, smooth, dict(arm_r=(60, 10, 0), arm_l=(84, 12, 0), head=(0, 0, 0), body=(6, -4, 0), leg_l=(14, 2, 0), leg_r=(-12, 3, 0), root=(-.03,), spear=(-.03, 1, .14))))
def effect(m, t): pass
