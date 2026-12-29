"""Barricade Line: he drags the shield low from his right to his left, and the pillars come up in its way; then he locks the arm. The magic is BulwarkBMoves.barricade"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 58
pose = move(58, (3, smooth, dict(arm_r=(38, 42, 10), arm_l=(14, 0, 14), body=(4, 0, 0), leg_r=(-10, 4, 6), leg_l=(12, 4, 6))), (14, smooth, dict(arm_r=(66, -34, 34), arm_l=(10, 0, 20), body=(6, 0, 0), head=(4, 0, 0), leg_r=(-16, 4, 6), leg_l=(16, 4, 6))), (16, snap, dict(arm_r=(80, 0, 60), arm_l=(-20, 0, 18), body=(2, 0, 0), leg_r=(-18, 4, 6), leg_l=(18, 4, 6))), (42, smooth, dict(arm_r=(76, 0, 56), arm_l=(-18, 0, 16), leg_r=(-14, 4, 6), leg_l=(14, 4, 6))))
