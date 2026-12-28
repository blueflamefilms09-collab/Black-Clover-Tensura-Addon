"""Singularity Lance: the free hand sets three lenses in line, she sights along them, the shot pushes her back. The magic is HollowAMoves.lance"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 42
pose, turns = move(42, (4, smooth, dict(arm_l=(80, -14, 0))), (12, smooth, dict(arm_l=(90, -16, 0), arm_r=(66, 20, 0), head=(2, 0, 0), body=(5, 0, 0), leg_l=(14, 3, 0), leg_r=(-12, 3, 0))), (15.5, smooth, dict(arm_l=(88, -16, 0), arm_r=(66, 20, 0), body=(8, 0, 0), leg_l=(16, 3, 0), leg_r=(-14, 3, 0))), (17.5, ease, dict(arm_l=(100, -12, 0), arm_r=(60, 24, 0), body=(-8, 0, 0), leg_l=(18, 3, 0), leg_r=(-18, 3, 0))), (28, smooth, dict(arm_l=(92, -14, 0), arm_r=(64, 20, 0), body=(-2, 0, 0), leg_l=(14, 3, 0), leg_r=(-12, 3, 0))))
def effect(m, t): pass
