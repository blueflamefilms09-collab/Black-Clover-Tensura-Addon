"""Gravity Well Mine (burst, 62 ticks, lands at 30): she sets the mine down with an open hand, presses it into the ground, waits, and closes the fist. The magic is HollowBMoves.mine"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION = 62
pose, turns = move(62, (4, smooth, dict(arm_l=(112, 8, 0), head=(-6, -4, 0))), (12, smooth, dict(arm_l=(58, 6, 0), head=(10, -3, 0), body=(6, 0, 0))), (26, smooth, dict(arm_l=(62, 6, 0), head=(10, -3, 0), body=(6, 0, 0))), (30, snap, dict(arm_l=(134, 14, 0), arm_r=(84, 12, 0), head=(-10, 0, 0), body=(-5, 0, 0))), (40, smooth, dict(arm_l=(112, 16, 0), head=(-6, 0, 0))))
