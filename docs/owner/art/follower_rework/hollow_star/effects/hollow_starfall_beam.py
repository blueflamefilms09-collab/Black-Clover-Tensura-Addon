"""Starfall Beam (line, 58 ticks, lands at 18, 24, 30): she lifts the staff to the three gates and brings it down once for each column. The magic is HollowBMoves.starfall"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION = 58
UP, DOWN = dict(arm_r=(150, 14, 0), arm_l=(70, 34, 0), head=(-16, 0, 0), body=(-4, 0, 0)), dict(arm_r=(84, 4, 0), arm_l=(44, 44, 0), head=(4, 0, 0), body=(5, 0, 0), leg_l=(10, 0, 0), leg_r=(-10, 0, 0))
pose, turns = move(58, (9, smooth, UP), (14, smooth, UP), (18, snap, DOWN), (21, smooth, dict(UP, arm_r=(124, 10, 0))), (24, snap, DOWN), (27, smooth, dict(UP, arm_r=(124, 10, 0))), (30, snap, dict(DOWN, arm_r=(74, 2, 0))), (44, smooth, DOWN))
