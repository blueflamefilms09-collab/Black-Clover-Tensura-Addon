"""Dead Star Bolt: the free hand draws a dead star out of the hollow in her chest, holds its weight, and pushes it off. The magic is HollowAMoves.bolt"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 38
FOES = [(-1.6, 1.0, 8.0), (2.0, 1.0, 9.5)]
pose, turns = move(38, (2.5, smooth, dict(arm_l=(58, -38, 0), head=(12, 0, 0), body=(4, 0, 0))), (7.5, smooth, dict(arm_l=(74, -6, 0), arm_r=(68, 14, 0), head=(-4, 0, 0), body=(-5, 0, 0))), (10, snap, dict(arm_l=(98, 6, 0), body=(8, 0, 0), leg_l=(12, 4, 0), leg_r=(-10, 2, 0))), (20, smooth, dict(arm_l=(88, 10, 0), body=(5, 0, 0), leg_l=(10, 4, 0), leg_r=(-8, 2, 0))))
def effect(m, t): pass
