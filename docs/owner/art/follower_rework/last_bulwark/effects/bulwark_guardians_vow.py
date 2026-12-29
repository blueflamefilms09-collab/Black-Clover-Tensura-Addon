"""Guardian's Vow: he lays the shield over his heart, bows his head, and holds the free hand out to the weakest. The magic is BulwarkBMoves.vow"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 60
ALLIES = [(2.4, 3.2), (-3.0, 1.4)]
pose = move(60, (9, smooth, dict(arm_r=(62, -34, 40), arm_l=(20, 0, 12), head=(14, 0, 0), body=(5, 0, 0))), (20, smooth, dict(arm_r=(62, -34, 40), arm_l=(72, 6, 0), head=(6, 0, 0), body=(6, 0, 0), leg_l=(8, 4, 6), leg_r=(-6, 4, 6))), (44, smooth, dict(arm_r=(62, -34, 40), arm_l=(68, 6, 0), head=(6, 0, 0), body=(6, 0, 0), leg_l=(8, 4, 6), leg_r=(-6, 4, 6))))
