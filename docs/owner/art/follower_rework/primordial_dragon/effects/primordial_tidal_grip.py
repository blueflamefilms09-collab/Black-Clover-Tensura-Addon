"""Tidal Grip (pull, 56 ticks, closes at 20): the left claw is raised open and shut as the water does. The magic is DragonBMoves.tide"""
from dragonb_lib import *
DURATION = 56
pose, turns = move(56, (12, smooth, dict(arm_l=(118, 26, 0), body=(-4, 0, 0), head=(-10, 0, 0), arm_r=(10, 36, -32), wing=(12,))), (16, smooth, dict(arm_l=(130, 22, 0), body=(-6, 0, 0), head=(-12, 0, 0), arm_r=(8, 38, -32), wing=(16,))), (20, snap, dict(arm_l=(70, -4, 0), body=(8, 0, 0), head=(4, 0, 0), leg_l=(14, 3, 0), leg_r=(-12, 3, 0), wing=(-8,), jaw=(16,))), (38, smooth, dict(arm_l=(58, -10, 0), body=(2, 0, 0), leg_l=(10, 3, 0), leg_r=(-8, 3, 0))))
