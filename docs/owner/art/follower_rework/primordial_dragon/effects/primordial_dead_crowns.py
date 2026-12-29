"""Rain of Dead Crowns (Ultimate, burst, 76 ticks, lands from 28 to 48): one claw goes up to the crowns, one slow gesture lets them all go. The magic is DragonBMoves.crowns"""
from dragonb_lib import *
DURATION = 76
pose, turns = move(76, (12, smooth, dict(arm_l=(152, 20, 0), head=(-22, 0, 0), body=(-5, 0, 0), wing=(14,))), (22, smooth, dict(arm_l=(160, 14, 0), head=(-26, 0, 0), body=(-6, 0, 0), wing=(20,), beat=(10,))), (28, snap, dict(arm_l=(72, 18, 0), head=(2, 0, 0), body=(6, 0, 0), leg_l=(12, 3, 0), leg_r=(-12, 3, 0), jaw=(16,), wing=(4,))), (50, smooth, dict(arm_l=(64, 24, 0), head=(0, 0, 0), body=(3, 0, 0), leg_l=(10, 3, 0), leg_r=(-10, 3, 0), wing=(8,))))
