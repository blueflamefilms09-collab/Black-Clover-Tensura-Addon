"""Storm Fang: the sabre shows the prey, he opens his jaws and snaps them shut; three times the jaws of the storm do the same out there (FenrirAMoves.fang)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 40
FOES = ((-1.9, 6.4), (2.3, 8.2), (-.6, 11.2))
AIM = dict(arm_r=(88, 10, 0), arm_l=(-22, 26, 0), leg_r=(24, 5, 0), leg_l=(-24, 5, 0), body=(4, 0, 0), root=(-.08,), more=14)
O, C = dict(AIM, head=(-16, 0, 0), jaw=-26), dict(AIM, head=(12, 0, 0), jaw=8, arm_r=(80, 6, 0), arm_l=(20, 24, 0))
pose, turns = play(DURATION, (7, smooth, dict(O, head=(-22, 0, 0))), (12, smooth, O), (14, snap, C), (16.8, smooth, O), (19, snap, C), (21.8, smooth, O), (24, snap, C), (29, smooth, dict(C, jaw=0, head=(4, 0, 0))))
def effect(m, t): pass
