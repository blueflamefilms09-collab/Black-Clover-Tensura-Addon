"""Void Step: she parts the air like a curtain, leans in and is through; ahead she sets her foot down and draws herself up. The magic is HollowAMoves.step"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowa_poses import *
DURATION = 32
pose, turns = move(32, (3, smooth, dict(arm_l=(84, -24, 0), head=(4, 0, 0))), (6.5, ease, dict(arm_l=(78, 52, 0), arm_r=(66, 22, 0), body=(6, 0, 0))), (9, smooth, dict(arm_l=(30, 40, 0), body=(20, 0, 0), leg_l=(34, 2, 0), leg_r=(-26, 2, 0), root=(.10,))), (15, smooth, dict(arm_l=(-18, 30, 0), body=(16, 0, 0), leg_l=(-14, 2, 0), leg_r=(26, 2, 0), root=(.10,))), (20, smooth, dict(arm_l=(24, 34, 0), body=(2, 0, 0), leg_l=(4, 2, 0), leg_r=(6, 2, 0))))
def effect(m, t): pass
