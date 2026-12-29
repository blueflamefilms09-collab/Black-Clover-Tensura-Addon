"""True Shape (Ultimate, buff, 84 ticks, stands at 26): the claw writes, both arms and wings go up with the old shape, they bow with it and take it in. The magic is DragonBMoves.shape"""
from dragonb_lib import *
ALLIES = [(0., 0.)]
DURATION = 84
pose, turns = move(84, (10, smooth, dict(arm_l=(80, 20, 0), head=(8, 0, 0), body=(5, 0, 0), wing=(-8,))), (26, smooth, dict(arm_r=(100, 60, -20), arm_l=(128, 58, 0), head=(-20, 0, 0), body=(-7, 0, 0), wing=(30,), beat=(18,), jaw=(30,), sword=(-16,))), (42, smooth, dict(arm_r=(96, 58, -20), arm_l=(122, 58, 0), head=(-16, 0, 0), body=(-5, 0, 0), wing=(26,), beat=(14,), jaw=(12,), sword=(-16,))), (52, smooth, dict(arm_r=(40, 4, -36), arm_l=(58, -20, 0), head=(26, 0, 0), body=(14, 0, 0), wing=(-6,), beat=(-10,))), (64, smooth, dict(arm_r=(30, 44, -30), arm_l=(34, 44, 0), head=(-12, 0, 0), body=(-5, 0, 0), wing=(24,), beat=(16,), jaw=(22,), leg_l=(10, 6, 0), leg_r=(-8, 6, 0))))
