"""Wingclap (nova, 46 ticks, lands at 14): they rear up with open arms and wings, then arms and wings strike together in front. The magic is DragonAMoves.clap"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 46
pose, turns = move(46, (8, smooth, dict(arm_r=(30, 74, 0), arm_l=(30, 74, 0), head=(-14, 0, 0), body=(-8, 0, 0), wing=(16,), beat=(30,), leg_r=(-10, 6, 0), leg_l=(10, 6, 0), jaw=(8,))), (14, snap, dict(arm_r=(82, -8, 0), arm_l=(82, -8, 0), head=(8, 0, 0), body=(10, 0, 0), wing=(4,), beat=(-34,), leg_r=(14, 6, 0), leg_l=(-12, 6, 0), jaw=(24,))), (21, smooth, dict(arm_r=(74, 4, 0), arm_l=(74, 4, 0), head=(4, 0, 0), body=(7, 0, 0), beat=(-24,), leg_r=(10, 5, 0), leg_l=(-9, 5, 0), jaw=(12,))))
