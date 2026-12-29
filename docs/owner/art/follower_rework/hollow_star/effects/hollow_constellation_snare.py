"""Constellation Snare: she points at the sky, draws the nails down with her hand, then closes the fist and the lines pull tight. The magic is HollowAMoves.snare"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 56
pose, turns = move(56, (5, smooth, dict(arm_l=(158, 14, 0), head=(-22, 0, 0), body=(-5, 0, 0))), (8, smooth, dict(arm_l=(160, 14, 0), head=(-20, 0, 0), body=(-5, 0, 0))), (13, snap, dict(arm_l=(80, 20, 0), head=(6, 0, 0), body=(7, 0, 0))), (18, snap, dict(arm_l=(62, -10, 0), arm_r=(70, 14, 0), head=(6, 0, 0), body=(4, 0, 0))), (38, smooth, dict(arm_l=(58, -8, 0), arm_r=(68, 14, 0), head=(4, 0, 0))))
def effect(m, t): pass
