"""Glacial Claw Swipe: right with the sabre, left with the bare claws, then both from above; each swipe pulls a claw of ice out of the ground (FenrirAMoves.glacial)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 38
L = dict(leg_r=(22, 6, 0), leg_l=(-24, 6, 0), root=(-.08,))
pose, turns = play(DURATION, (7, smooth, dict(arm_r=(128, 62, 0), arm_l=(20, 20, 0), head=(-4, -18, 0), leg_r=(-16, 6, 0), leg_l=(18, 6, 0), jaw=-6)), (12, snap, dict(L, arm_r=(58, -26, 0), arm_l=(112, 58, 0), head=(4, 14, 0), body=(6, 0, 0), jaw=-16, tail=12)), (16, snap, dict(arm_r=(70, 10, 0), arm_l=(58, -24, 0), head=(4, -14, 0), body=(6, 0, 0), leg_r=(-22, 6, 0), leg_l=(24, 6, 0), root=(-.08,), jaw=-16, tail=-12)),
    (18.4, smooth, dict(arm_r=(168, 16, 0), arm_l=(168, 16, 0), head=(-18, 0, 0), body=(-6, 0, 0), root=(.10,), jaw=-8)), (20.4, snap, dict(L, arm_r=(54, 6, 0), arm_l=(54, 6, 0), head=(8, 0, 0), body=(12, 0, 0), root=(-.14,), jaw=-22)), (27, smooth, dict(L, arm_r=(48, 8, 0), arm_l=(40, 10, 0), head=(0, 0, 0), body=(8, 0, 0), jaw=-6)))
def effect(m, t): pass
