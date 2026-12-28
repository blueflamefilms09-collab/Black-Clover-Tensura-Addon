"""Crescent Guard (guard, 54 ticks, stands at 12): Firstfang is held across, wings half shut; at the end a wide sweep sends the blades out. The magic is DragonBMoves.guard"""
from dragonb_lib import *
DURATION = 54
pose, turns = move(54, (12, smooth, dict(arm_r=(66, 2, -46), arm_l=(62, 4, 0), body=(6, 0, 0), leg_l=(14, 5, 0), leg_r=(-12, 5, 0), wing=(-14,), beat=(-14,))), (38, smooth, dict(arm_r=(64, 2, -46), arm_l=(60, 4, 0), body=(6, 0, 0), leg_l=(14, 5, 0), leg_r=(-12, 5, 0), wing=(-12,), beat=(-12,))), (44, snap, dict(arm_r=(74, 66, -30), arm_l=(70, 66, 0), body=(-4, 0, 0), head=(-6, 0, 0), wing=(24,), beat=(20,), jaw=(18,))))
