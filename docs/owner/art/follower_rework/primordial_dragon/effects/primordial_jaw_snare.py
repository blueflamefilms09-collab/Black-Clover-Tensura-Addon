"""Jaw Snare (pull, 52 ticks, lands at 18): the left claw is held out open, closes as the trap shuts, and hauls the bite in. The magic is DragonAMoves.snare"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 52
pose, turns = move(52, (8, smooth, dict(arm_l=(84, 24, 0), body=(6, 0, 0), leg_r=(12, 4, 0), leg_l=(-10, 4, 0), jaw=(16,))), (14, smooth, dict(arm_l=(90, 28, 0), body=(8, 0, 0), leg_r=(14, 4, 0), leg_l=(-12, 4, 0), jaw=(26,))), (18, snap, dict(arm_l=(76, 4, 0), body=(4, 0, 0), leg_r=(10, 4, 0), leg_l=(-10, 4, 0), jaw=(0,))), (33, smooth, dict(arm_l=(34, 26, 0), arm_r=(10, 30, -35), body=(-10, 0, 0), head=(4, 0, 0), leg_r=(-14, 5, 0), leg_l=(16, 5, 0), beat=(14,), jaw=(0,))), (38, smooth, dict(arm_l=(40, 20, 0), body=(-2, 0, 0), jaw=(24,))), (41, snap, dict(arm_l=(44, 14, 0), body=(6, 0, 0), jaw=(0,))))
