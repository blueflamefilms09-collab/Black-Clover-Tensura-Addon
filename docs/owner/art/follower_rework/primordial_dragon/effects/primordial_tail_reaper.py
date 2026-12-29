"""Tail Reaper (burst, 50 ticks, lands at 20): the left claw rises with the great tail, waits, and is thrown down to where it shall fall. The magic is DragonAMoves.reaper"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 50
pose, turns = move(50, (9, smooth, dict(arm_l=(150, 14, 0), body=(-8, 0, 0), head=(-10, 0, 0), leg_r=(-12, 5, 0), leg_l=(12, 5, 0), beat=(14,), wing=(10,), tail=(22,))), (15, smooth, dict(arm_l=(168, 16, 0), body=(-12, 0, 0), head=(-14, 0, 0), leg_r=(-14, 5, 0), leg_l=(14, 5, 0), beat=(18,), wing=(14,), tail=(26,))), (20, snap, dict(arm_l=(58, 6, 0), body=(16, 0, 0), head=(4, 0, 0), leg_r=(18, 5, 0), leg_l=(-16, 5, 0), beat=(-8,), wing=(-4,), jaw=(20,), tail=(-8,))), (32, smooth, dict(arm_l=(52, 8, 0), body=(12, 0, 0), head=(4, 0, 0), leg_r=(14, 5, 0), leg_l=(-12, 5, 0), jaw=(6,))))
