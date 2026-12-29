"""Nova Collapse: she lifts a star over her head, closes both hands on it, sinks, and throws them open. The magic is HollowAMoves.nova"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 56
pose, turns = move(56, (9, smooth, dict(arm_l=(158, 26, 0), arm_r=(112, 16, 0), head=(-22, 0, 0), body=(-5, 0, 0))), (16, smooth, dict(arm_l=(164, 20, 0), arm_r=(114, 14, 0), head=(-24, 0, 0), body=(-7, 0, 0))), (25, smooth, dict(arm_l=(70, -34, 0), arm_r=(76, 0, 0), head=(16, 0, 0), body=(16, 0, 0), leg_r=(-16, 4, 0), leg_l=(16, 4, 0), root=(-.10,))), (27.5, ease, dict(arm_l=(60, 82, 0), arm_r=(80, 40, 0), head=(-8, 0, 0), body=(-10, 0, 0), leg_r=(-10, 8, 0), leg_l=(10, 8, 0), root=(.10,))), (38, smooth, dict(arm_l=(46, 66, 0), arm_r=(74, 30, 0), body=(-4, 0, 0), leg_r=(-4, 6, 0), leg_l=(4, 6, 0))))
def effect(m, t): pass
