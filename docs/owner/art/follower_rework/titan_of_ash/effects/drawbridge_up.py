"""Drawbridge Up: twice the keep is knocked on the ground, they listen, then haul with the great hand at a chain nobody sees, down past the hip, and lean against the closed gate; one more look over the shield. The magic is TitanMoves.gate."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ti import *
DURATION = 58
K = dict(arm_l=(44, 10, 0), arm_r=(40, 30, 0), head=(-6, 0, 0)); D = dict(arm_l=(14, 8, 0), arm_r=(40, 30, 0), head=(-10, 0, 0), body=(-6, 0, 0), root=(-.06,))
UP = dict(arm_r=(158, 8, 0), arm_l=(24, 14, 0), head=(14, 0, 0), body=(6, 0, 0), leg_r=(8, 6, 0), leg_l=(-8, 6, 0))
HAUL = dict(arm_r=(28, 16, 0), arm_l=(30, 12, 0), head=(-10, 0, 0), body=(-20, 0, 0), leg_r=(-20, 6, 0), leg_l=(26, 6, 0), root=(-.14,), robe=(8, 0, 0))
pose, turns = move(58, (1.6, smooth, K), (2.8, snap, D), (4.4, smooth, K), (5.6, snap, D), (9.5, smooth, UP), (16, snap, HAUL), (21, smooth, HAUL), (27, smooth, dict(arm_r=(84, 10, 0), arm_l=(46, 10, 0), body=(-8, 0, 0), leg_r=(-16, 6, 0), leg_l=(18, 6, 0), head=(4, 0, 0))), (46, smooth, dict(arm_r=(84, 10, 0), arm_l=(46, 10, 0), body=(-8, 0, 0), leg_r=(-16, 6, 0), leg_l=(18, 6, 0), head=(4, 12, 0))))
