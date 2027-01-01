"""Coil of Ages (Ultimate, control, 84 ticks, first heave at 28): the claw stabs at the ground, then closes three times with the coil. The magic is DragonBMoves.coil"""
from dragonb_lib import *
DURATION = 84
OPEN, FIST = dict(arm_l=(88, 34, 0), body=(-2, 0, 0), wing=(12,), tail=(14,)), dict(arm_l=(70, -4, 0), body=(10, 0, 0), head=(6, 0, 0), jaw=(14,), wing=(-6,), leg_l=(12, 4, 0), leg_r=(-10, 4, 0), tail=(20,))
pose, turns = move(84, (6, snap, dict(arm_l=(20, 20, 0), body=(16, 0, 0), head=(10, 0, 0), leg_l=(14, 4, 0), leg_r=(-12, 4, 0), tail=(10,))), (22, smooth, OPEN), (28, snap, FIST), (34, smooth, OPEN), (38, snap, FIST), (44, smooth, OPEN), (48, snap, FIST), (64, smooth, dict(arm_l=(56, 4, 0), body=(5, 0, 0), tail=(12,))))
