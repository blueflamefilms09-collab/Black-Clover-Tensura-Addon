"""Eclipse: her hand draws the dead planet across the sky from side to side, rests under it, and lets it go on. The magic is HollowAMoves.eclipse"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 74
pose, turns = move(74, (6, smooth, dict(arm_l=(150, -30, 0), head=(-20, 0, 0), body=(-4, 0, 0))), (24, smooth, dict(arm_l=(160, 14, 0), arm_r=(80, 14, 0), head=(-24, 0, 0), body=(-7, 0, 0))), (50, smooth, dict(arm_l=(156, 16, 0), arm_r=(80, 14, 0), head=(-18, 0, 0), body=(-6, 0, 0))), (64, smooth, dict(arm_l=(110, 60, 0), head=(-8, 0, 0))))
def effect(m, t): pass
