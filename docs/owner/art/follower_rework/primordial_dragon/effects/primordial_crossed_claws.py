"""Crossed Claws (cone, 40 ticks, lands at 14): both arms wide open and high, then they cross in front of the breast as the great hands do. The magic is DragonAMoves.claws"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 40
pose, turns = move(40, (8, smooth, dict(arm_r=(96, 66, -10), arm_l=(96, 66, 0), body=(-10, 0, 0), head=(-10, 0, 0), leg_r=(-12, 6, 0), leg_l=(12, 6, 0), beat=(18,), wing=(14,), jaw=(10,))), (14, snap, dict(arm_r=(62, -36, -20), arm_l=(66, -36, 0), body=(14, 0, 0), head=(6, 0, 0), leg_r=(16, 6, 0), leg_l=(-14, 6, 0), beat=(-12,), jaw=(28,))), (22, smooth, dict(arm_r=(54, -30, -20), arm_l=(58, -30, 0), body=(10, 0, 0), head=(4, 0, 0), leg_r=(12, 5, 0), leg_l=(-10, 5, 0), jaw=(14,))))
