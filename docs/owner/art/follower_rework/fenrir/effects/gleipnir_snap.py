"""Gleipnir Snap: the chains haul his arms down, he strains against them, shaking, and tears them. The chains are FenrirAMoves.snap"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 48
D = dict(arm_r=(14, 34, 0), arm_l=(14, 34, 0), leg_r=(-8, 10, 0), leg_l=(10, 10, 0), head=(20, 0, 0), body=(8, 0, 0), root=(-.10,), jaw=4, more=-10); S1 = dict(arm_r=(20, 50, 0), arm_l=(20, 50, 0), leg_r=(-8, 12, 0), leg_l=(10, 12, 0), head=(4, 0, 0), body=(2, 0, 0), root=(-.05,), jaw=-8, more=-14)
OUT = dict(arm_r=(30, 96, 0), arm_l=(30, 96, 0), leg_r=(-10, 14, 0), leg_l=(12, 14, 0), head=(-38, 0, 0), body=(-8, 0, 0), root=(.06,), jaw=-26, tail=16, more=0)
shake = [(t, smooth, dict(S1, arm_r=(20 + 2 * (-1) ** t, 46 + 1.2 * (t - 8), 0), arm_l=(20 - 2 * (-1) ** t, 46 + 1.2 * (t - 8), 0), head=(6 - .9 * (t - 8) + 1.5 * (-1) ** t, 0, 0))) for t in range(9, 17)]
pose, turns = play(DURATION, (6, smooth, D), *shake, (18.6, burst, OUT), (28, smooth, dict(OUT, head=(-32, 0, 0), arm_r=(30, 88, 0), arm_l=(30, 88, 0))), (38, smooth, dict(arm_r=(26, 20, 0), arm_l=(18, 20, 0), head=(-4, 0, 0))))
def effect(m, t): pass
