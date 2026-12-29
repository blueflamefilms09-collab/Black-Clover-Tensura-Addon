"""Kindle the Age (buff, 62 ticks, lands at 20): they breathe on the bowl, then lift both claws and hand the fire out. The magic is DragonBMoves.kindle"""
from dragonb_lib import *
ALLIES = [(-3.6, 2.6), (3.4, 3.4), (-2.6, -2.8), (3.0, -2.2)]
DURATION = 62
pose, turns = move(62, (8, smooth, dict(arm_r=(14, 30, -32), arm_l=(24, 24, 0), head=(-10, 0, 0), body=(-4, 0, 0))), (12, snap, dict(arm_r=(10, 34, -32), arm_l=(20, 28, 0), head=(12, 0, 0), body=(9, 0, 0), jaw=(30,), beat=(-10,))), (20, smooth, dict(arm_r=(60, 60, -20), arm_l=(98, 58, 0), head=(-12, 0, 0), body=(-4, 0, 0), wing=(20,), beat=(16,))), (44, smooth, dict(arm_r=(50, 56, -24), arm_l=(84, 54, 0), head=(-8, 0, 0), wing=(14,), beat=(10,))))
