"""Galactic Mending (Ultimate, heal, 72 ticks, lands at 24): she lifts the bowl on both hands and tips it for everyone. The magic is HollowBMoves.mending"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION, ALLIES = 72, [(3.4, 2.6), (-3.6, 2.2), (2.2, -3.4), (-2.6, -3.0)]
pose, turns = move(72, (6, smooth, dict(arm_l=(64, 8, 0), arm_r=(68, 8, 0), head=(6, 0, 0))), (15, smooth, dict(arm_l=(152, 18, 0), arm_r=(152, 14, 0), head=(-24, 0, 0), body=(-4, 0, 0))), (24, smooth, dict(arm_l=(138, 44, 0), arm_r=(146, 26, 0), head=(-14, 0, 4), body=(-2, 0, 4))), (56, smooth, dict(arm_l=(130, 48, 0), arm_r=(142, 28, 0), head=(-10, 0, -4), body=(-2, 0, -3))))
