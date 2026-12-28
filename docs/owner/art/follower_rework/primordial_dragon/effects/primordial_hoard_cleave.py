"""Hoard Cleave (cone, 42 ticks, lands at 14): Firstfang is drawn back low on the right and swept wide to the left; the hoard follows the blade. The magic is DragonAMoves.cleave"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 42
pose, turns = move(42, (5, smooth, dict(arm_r=(38, 78, -40), arm_l=(30, 26, 0), body=(6, -16, 0), head=(4, 14, 0), leg_r=(-16, 6, 0), leg_l=(18, 5, 0), beat=(8,), tail=(10,))), (12, snap, dict(arm_r=(84, -52, -20), arm_l=(-22, 34, 0), body=(8, 18, 0), head=(2, -10, 0), leg_r=(16, 6, 0), leg_l=(-16, 5, 0), wing=(12,), jaw=(16,), tail=(-14,))), (20, smooth, dict(arm_r=(74, -46, -20), arm_l=(-14, 28, 0), body=(6, 14, 0), leg_r=(12, 5, 0), leg_l=(-12, 5, 0), wing=(8,), jaw=(8,), tail=(-10,))))
