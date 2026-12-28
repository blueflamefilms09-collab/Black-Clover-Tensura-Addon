"""Lightning Maw: he calls the storm up over himself, throws his head forward and roars with it. Head, throat and stream are FenrirAMoves.maw"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 52
UP = dict(arm_r=(120, 34, 0), arm_l=(136, 30, 0), leg_r=(-10, 6, 0), leg_l=(10, 6, 0), head=(-30, 0, 0), body=(-5, 0, 0), jaw=-6, tail=8, more=0); R_ = dict(arm_r=(-34, 40, 0), arm_l=(-36, 40, 0), leg_r=(-30, 8, 0), leg_l=(30, 8, 0), head=(-4, 0, 0), body=(10, 0, 0), root=(-.12,), jaw=-28, tail=16, more=24)
pose, turns = play(DURATION, (8, smooth, UP), (16, smooth, dict(UP, head=(-36, 0, 0))), (20, snap, R_), (24, smooth, dict(R_, head=(0, 0, 0))), (28, smooth, R_), (34, smooth, dict(R_, head=(0, 0, 0))), (43, smooth, dict(head=(8, 0, 0), arm_l=(20, 14, 0))))
def effect(m, t): pass
