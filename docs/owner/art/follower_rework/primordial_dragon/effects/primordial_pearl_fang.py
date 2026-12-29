"""Pearl Fang (line, 42 ticks, lands at 14): Firstfang is drawn back at the hip and thrust out level. The magic is DragonBMoves.fang"""
from dragonb_lib import *
DURATION = 42
pose, turns = move(42, (9, smooth, dict(arm_r=(-34, 14, -10), arm_l=(70, 10, 0), body=(4, 0, 0), leg_l=(18, 3, 0), leg_r=(-20, 3, 0), wing=(-8,), beat=(-10,), sword=(30,))), (14, snap, dict(arm_r=(84, -2, 0), arm_l=(-26, 24, 0), body=(12, 0, 0), leg_l=(26, 3, 0), leg_r=(-28, 3, 0), head=(-6, 0, 0), wing=(18,), beat=(22,), jaw=(18,), sword=(4,))), (27, smooth, dict(arm_r=(82, -2, 0), arm_l=(-20, 22, 0), body=(10, 0, 0), leg_l=(24, 3, 0), leg_r=(-24, 3, 0), wing=(12,), sword=(4,))))
