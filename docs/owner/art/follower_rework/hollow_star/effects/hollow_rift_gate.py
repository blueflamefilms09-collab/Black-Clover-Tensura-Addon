"""Rift Gate (buff, 60 ticks, lands at 16): she draws the first gate out of the ground with her free hand and opens both with a sweep of it. The magic is HollowBMoves.rift"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION, ALLIES = 60, [(-2.2, 1.8), (-1.6, -2.0), (1.2, 3.6)]
pose, turns = move(60, (4, smooth, dict(arm_l=(28, 34, 0), head=(12, 14, 0), body=(6, 6, 0))), (12, smooth, dict(arm_l=(96, 46, 0), head=(-6, 16, 0), body=(-2, 8, 0))), (16, snap, dict(arm_l=(92, -4, 0), arm_r=(82, 12, 0), head=(-2, -2, 0), body=(2, -8, 0))), (46, smooth, dict(arm_l=(76, 10, 0), arm_r=(76, 12, 0), head=(-3, 0, 0))))
