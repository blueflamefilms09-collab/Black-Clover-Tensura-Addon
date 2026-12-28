"""Constellation Seal (nova, 58 ticks, lands at 24): the dead stars leave her hat, her arms open like the crane's wings and strike down with them. The magic is HollowBMoves.crane"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION, HIDE = 58, (2, 54, ("dead_stars",))
pose, turns = move(58, (8, smooth, dict(arm_l=(96, 60, 0), arm_r=(96, 40, 0), head=(-18, 0, 0))), (14, smooth, dict(arm_l=(120, 74, 0), arm_r=(122, 50, 0), head=(-22, 0, 0), body=(-5, 0, 0))), (20, smooth, dict(arm_l=(146, 40, 0), arm_r=(146, 26, 0), head=(-16, 0, 0), body=(-6, 0, 0), root=(.10,))), (24, snap, dict(arm_l=(38, 58, 0), arm_r=(56, 44, 0), head=(8, 0, 0), body=(8, 0, 0), leg_l=(12, 4, 0), leg_r=(-8, 4, 0), root=(0,))), (40, smooth, dict(arm_l=(40, 46, 0), arm_r=(60, 34, 0))))
