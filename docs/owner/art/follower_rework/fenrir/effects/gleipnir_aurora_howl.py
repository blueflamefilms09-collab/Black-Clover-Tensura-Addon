"""Aurora Howl: the crag lifts him up, he howls, and the northern light comes down (FenrirAMoves.aurora). LIFT = the height of its ledge there"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 64
ALLIES = ((3.2, 1.6), (-3.0, 2.4), (.8, -3.4))
LIFT = 1.32; ON = dict(leg_r=(-10, 6, 0), leg_l=(12, 6, 0), root=(LIFT,)); UP = dict(ON, arm_r=(-26, 30, 0), arm_l=(-28, 30, 0), head=(-54, 0, 0), body=(-6, 0, 0), jaw=-24, tail=16, more=18)
pose, turns = play(DURATION, (2, smooth, dict(leg_r=(12, 6, 0), leg_l=(-12, 6, 0), root=(-.06,), head=(10, 0, 0))), (11, smooth, dict(ON, head=(8, 0, 0), arm_r=(20, 18, 0), arm_l=(20, 18, 0))), (15, smooth, dict(ON, head=(16, 0, 0), body=(8, 0, 0), arm_r=(30, 20, 0), arm_l=(30, 20, 0), jaw=2)), (19, smooth, UP), (28, smooth, UP), (36, smooth, dict(UP, head=(-48, 0, 0))), (43, smooth, dict(ON, head=(-10, 0, 0))), (52, smooth, ON), (61, smooth, dict(root=(0,))))
def effect(m, t): pass
