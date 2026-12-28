"""Nest of Dusk (control, 90 ticks, closes at 28): they crouch, tear both claws upward as the bones come, and clench them as the ribs shut. The magic is DragonBMoves.nest"""
from dragonb_lib import *
DURATION = 90
pose, turns = move(90, (10, smooth, dict(arm_r=(18, 38, -30), arm_l=(18, 38, 0), body=(10, 0, 0), head=(12, 0, 0), leg_l=(12, 4, 0), leg_r=(-10, 4, 0), wing=(-10,), beat=(-12,))), (22, smooth, dict(arm_r=(96, 46, -20), arm_l=(112, 52, 0), body=(-5, 0, 0), head=(-14, 0, 0), wing=(22,), beat=(20,), jaw=(10,), sword=(-20,))), (28, snap, dict(arm_r=(70, 12, -30), arm_l=(74, -6, 0), body=(8, 0, 0), head=(4, 0, 0), wing=(4,), beat=(-10,), jaw=(26,))), (60, smooth, dict(arm_r=(64, 14, -30), arm_l=(70, 0, 0), body=(4, 0, 0), head=(-4, 0, 0), wing=(12,), jaw=(8,), tail=(8,))))
