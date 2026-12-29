"""Chain Lash: the left fist throws the broken chain over the shoulder, cracks it like a whip and hauls it back. The chain is FenrirAMoves.lash"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 30
pose, turns = play(DURATION, (4.5, smooth, dict(arm_l=(196, 16, 0), arm_r=(-8, 24, 0), leg_l=(22, 5, 0), leg_r=(-20, 5, 0), head=(-8, -8, 0), body=(-4, 0, 0), root=(.02,), jaw=6)), (9, snap, dict(arm_l=(84, 4, 0), arm_r=(-26, 30, 0), leg_l=(30, 5, 0), leg_r=(-28, 5, 0), head=(4, 0, 0), body=(6, 0, 0), root=(-.10,), jaw=-14, tail=8)),
    (11, smooth, dict(arm_l=(66, 2, 0), arm_r=(-26, 30, 0), leg_l=(32, 5, 0), leg_r=(-30, 5, 0), head=(6, 0, 0), body=(8, 0, 0), root=(-.12,), jaw=-14, tail=8)), (14, smooth, dict(arm_l=(64, 2, 0), arm_r=(-20, 26, 0), leg_l=(30, 5, 0), leg_r=(-28, 5, 0), head=(4, 0, 0), body=(6, 0, 0), root=(-.10,), jaw=-6)),
    (19, smooth, dict(arm_l=(20, 18, 0), arm_r=(10, 14, 0), leg_l=(24, 5, 0), leg_r=(-26, 5, 0), head=(0, 10, 0), body=(-3, 0, 0), root=(-.08,))), (24, smooth, dict(arm_l=(-24, 22, 0), leg_l=(16, 4, 0), leg_r=(-16, 4, 0), head=(0, 8, 0), root=(-.03,))))
def effect(m, t): pass
