"""Shed Hide (guard, 56 ticks, lands at 14): they draw in under the old skin, then rear up out of it with open arms. The magic is DragonAMoves.shed"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 56
pose, turns = move(56, (8, smooth, dict(arm_r=(56, -14, -30), arm_l=(60, -20, 0), body=(16, 0, 0), head=(18, 0, 0), leg_r=(-6, 4, 0), leg_l=(8, 4, 0), beat=(-52,), wing=(-26,))), (12, smooth, dict(arm_r=(60, -18, -30), arm_l=(64, -24, 0), body=(20, 0, 0), head=(22, 0, 0), beat=(-56,), wing=(-28,))), (16, snap, dict(arm_r=(34, 72, -20), arm_l=(34, 72, 0), body=(-9, 0, 0), head=(-18, 0, 0), leg_r=(-12, 7, 0), leg_l=(12, 7, 0), beat=(16,), wing=(20,), jaw=(26,))), (26, smooth, dict(arm_r=(28, 56, -26), arm_l=(26, 54, 0), body=(-6, 0, 0), head=(-10, 0, 0), beat=(10,), wing=(12,), jaw=(12,))))
