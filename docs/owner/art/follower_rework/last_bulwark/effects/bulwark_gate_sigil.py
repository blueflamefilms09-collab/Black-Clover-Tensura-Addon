"""Gate Sigil: both arms draw the seal upward and wide, call the gate down with one hard pull, and hold it. The magic is BulwarkBMoves.gate"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 72
ALLIES = [(2.6, 1.6), (-2.8, 1.2), (0.6, -2.6)]
pose = move(72, (10, smooth, dict(arm_r=(140, 14, 10), arm_l=(150, 18, 0), body=(-6, 0, 0), head=(-16, 0, 0))), (17.5, smooth, dict(arm_r=(146, 20, 10), arm_l=(156, 24, 0), body=(-9, 0, 0), head=(-18, 0, 0))), (22, snap, dict(arm_r=(70, 4, 50), arm_l=(52, 10, 0), body=(12, 0, 0), leg_l=(24, 4, 6), leg_r=(-22, 4, 6), root=(-.06,))), (56, smooth, dict(arm_r=(78, 0, 58), arm_l=(20, 0, 14), body=(3, 0, 0), leg_l=(14, 4, 6), leg_r=(-14, 4, 6))))
