"""Kneel and Hold: down on one knee, the shield before him, the free hand on its rim. The magic is BulwarkBMoves.bastion"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 76
pose = move(76, (7, smooth, dict(arm_r=(60, -20, 45), arm_l=(58, -24, 0), leg_l=(76, 6, 0), leg_r=(-62, 4, 0), root=(-.42,), body=(8, 0, 0), head=(4, 0, 0))), (15, smooth, dict(arm_r=(66, -20, 48), arm_l=(62, -24, 0), leg_l=(76, 6, 0), leg_r=(-62, 4, 0), root=(-.42,), body=(12, 0, 0), head=(8, 0, 0))), (62, smooth, dict(arm_r=(62, -20, 45), arm_l=(58, -24, 0), leg_l=(76, 6, 0), leg_r=(-62, 4, 0), root=(-.42,), body=(9, 0, 0), head=(4, 0, 0))))
