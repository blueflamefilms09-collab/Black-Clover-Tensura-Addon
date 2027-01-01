"""Last Ember (Ultimate, nova, 74 ticks, bursts at 30): they fold up as the crust closes, and throw everything open when it breaks. The magic is DragonBMoves.ember"""
from dragonb_lib import *
DURATION = 74
SHUT = dict(arm_r=(52, -22, -20), arm_l=(56, -24, 0), body=(16, 0, 0), head=(24, 0, 0), leg_l=(4, 2, 0), leg_r=(-4, 2, 0), wing=(-24,), beat=(-34,), sword=(-60,))
pose, turns = move(74, (16, smooth, SHUT), (28, smooth, {**SHUT, "body": (20, 0, 0), "head": (28, 0, 0)}), (31, snap, dict(arm_r=(70, 84, -10), arm_l=(76, 88, 0), body=(-10, 0, 0), head=(-26, 0, 0), leg_l=(14, 8, 0), leg_r=(-12, 8, 0), wing=(34,), beat=(26,), jaw=(34,))), (50, smooth, dict(arm_r=(46, 62, -20), arm_l=(52, 66, 0), body=(-5, 0, 0), head=(-12, 0, 0), leg_l=(10, 6, 0), leg_r=(-10, 6, 0), wing=(20,), beat=(12,), jaw=(14,))))
