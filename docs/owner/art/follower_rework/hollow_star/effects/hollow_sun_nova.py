"""Sun Nova (Ultimate, nova, 76 ticks, lands at 30): she calls the black sun, takes it between staff and hand, presses it together and lets it go. The magic is HollowBMoves.nova"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION = 76
pose, turns = move(76, (9, smooth, dict(arm_l=(134, 26, 0), arm_r=(140, 22, 0), head=(-20, 0, 0), body=(-4, 0, 0))), (15, smooth, dict(arm_l=(138, 26, 0), arm_r=(142, 22, 0), head=(-22, 0, 0), body=(-4, 0, 0))), (24, smooth, dict(arm_l=(82, 24, 0), arm_r=(84, 22, 0), head=(2, 0, 0), body=(2, 0, 0))), (28, smooth, dict(arm_l=(80, -6, 0), arm_r=(82, 2, 0), head=(6, 0, 0), body=(7, 0, 0))), (31, snap, dict(arm_l=(86, 70, 0), arm_r=(82, 46, 0), head=(-6, 0, 0), body=(-6, 0, 0), leg_l=(12, 0, 0), leg_r=(-12, 0, 0))), (50, smooth, dict(arm_l=(70, 56, 0), arm_r=(76, 36, 0), leg_l=(10, 0, 0), leg_r=(-10, 0, 0))))
