"""Tide Pushback: he plants himself behind the shield, is pressed back, and then leans into it, step for step, until the tide has turned. The magic is BulwarkBMoves.tide"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 76
pose = move(76, (8, smooth, dict(arm_r=(80, 0, 60), arm_l=(60, -10, 0), body=(6, 0, 0), leg_l=(26, 4, 6), leg_r=(-26, 4, 6))), (22, smooth, dict(arm_r=(72, -6, 56), arm_l=(64, -16, 0), body=(-5, 0, 0), leg_l=(30, 4, 6), leg_r=(-22, 4, 6), root=(-.08,))), (27, snap, dict(arm_r=(92, 0, 66), arm_l=(74, -10, 0), body=(20, 0, 0), leg_l=(34, 4, 6), leg_r=(-36, 4, 6), root=(-.10,))), (54, smooth, dict(arm_r=(88, 0, 64), arm_l=(66, -10, 0), body=(15, 0, 0), leg_l=(28, 4, 6), leg_r=(-30, 4, 6), root=(-.07,))))
