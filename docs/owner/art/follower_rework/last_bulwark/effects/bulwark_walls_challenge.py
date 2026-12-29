"""Wall's Challenge: he sinks, the wall rises behind him; he beats his arm against the shield and spreads both arms while it roars. The magic is BulwarkBMoves.challenge"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 74
pose = move(74, (12, smooth, dict(arm_r=(60, -24, 40), arm_l=(66, -20, 0), body=(12, 0, 0), head=(12, 0, 0), leg_l=(10, 4, 8), leg_r=(-10, 4, 8))), (20, smooth, dict(arm_r=(64, -26, 40), arm_l=(70, -24, 0), body=(14, 0, 0), head=(14, 0, 0), leg_l=(10, 4, 10), leg_r=(-10, 4, 10))), (24, snap, dict(arm_r=(44, 52, 20), arm_l=(44, 56, 0), body=(-9, 0, 0), head=(-12, 0, 0), leg_l=(10, 4, 12), leg_r=(-8, 4, 12))), (48, smooth, dict(arm_r=(40, 46, 18), arm_l=(40, 50, 0), body=(-7, 0, 0), head=(-9, 0, 0), leg_l=(10, 4, 12), leg_r=(-8, 4, 12))))
