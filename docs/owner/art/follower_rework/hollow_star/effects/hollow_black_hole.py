"""Black Hole: an open hand towards the spot, the fingers turn it open; she leans back against its pull, and closes the hand at the end. The magic is HollowAMoves.hole"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 64
pose, turns = move(64, (6, smooth, dict(arm_l=(70, 8, 0), body=(3, 0, 0))), (18, smooth, dict(arm_l=(98, 4, 40), arm_r=(76, 16, 0), body=(-4, 0, 0), head=(-6, 0, 0))), (24, smooth, dict(arm_l=(96, 6, 20), arm_r=(80, 18, 0), body=(-10, 0, 0), leg_r=(-14, 4, 0), leg_l=(10, 4, 0))), (50, smooth, dict(arm_l=(92, 8, 0), arm_r=(80, 18, 0), body=(-12, 0, 0), leg_r=(-16, 4, 0), leg_l=(12, 4, 0))), (55, smooth, dict(arm_l=(60, -14, 0), body=(2, 0, 0), leg_r=(-6, 2, 0), leg_l=(4, 2, 0))))
def effect(m, t): pass
