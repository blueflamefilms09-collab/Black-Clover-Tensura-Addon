"""Siege Horn: he looks round at the horn, lifts the free hand high while it fills, and throws the arm forward: blow. The magic is BulwarkBMoves.horn"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwarkb_poses import *
DURATION = 52
pose = move(52, (6, smooth, dict(arm_l=(40, 30, 0), head=(0, 0, 0), arm_r=(20, 0, 20))), (15, smooth, dict(arm_l=(160, 12, 0), arm_r=(44, 0, 30), body=(-7, 0, 0), head=(-10, 0, 0))), (18, snap, dict(arm_l=(88, 4, 0), arm_r=(60, 0, 45), body=(9, 0, 0), leg_l=(22, 4, 6), leg_r=(-18, 4, 6))), (36, smooth, dict(arm_l=(82, 6, 0), arm_r=(56, 0, 42), body=(6, 0, 0), leg_l=(20, 4, 6), leg_r=(-16, 4, 6))))
