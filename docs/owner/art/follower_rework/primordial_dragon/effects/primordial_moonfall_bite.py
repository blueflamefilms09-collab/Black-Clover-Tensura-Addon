"""Moonfall Bite (burst, 58 ticks, lands at 26): the head goes back, the jaws snap at the moon, and the claw drags the piece down. The magic is DragonBMoves.moonfall"""
from dragonb_lib import *
DURATION = 58
pose, turns = move(58, (9, smooth, dict(head=(-30, 0, 0), body=(-6, 0, 0), arm_l=(150, 16, 0), jaw=(30,), wing=(14,))), (13, snap, dict(head=(-24, 0, 0), body=(-2, 0, 0), arm_l=(156, 12, 0), jaw=(0,), wing=(18,))), (20, smooth, dict(head=(-16, 0, 0), arm_l=(150, 12, 0), wing=(18,), beat=(10,))), (26, snap, dict(head=(8, 0, 0), body=(10, 0, 0), arm_l=(52, 6, 0), arm_r=(14, 40, -30), leg_l=(16, 3, 0), leg_r=(-14, 3, 0), wing=(-6,), jaw=(14,))), (42, smooth, dict(arm_l=(46, 8, 0), body=(6, 0, 0), leg_l=(12, 3, 0), leg_r=(-10, 3, 0))))
