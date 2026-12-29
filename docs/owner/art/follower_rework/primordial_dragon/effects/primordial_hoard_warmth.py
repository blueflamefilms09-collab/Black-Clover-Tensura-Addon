"""Hoard Warmth (heal, 66 ticks, first breath at 20): they bow over the nest, spread a sheltering arm and breathe slowly with the sleeper. The magic is DragonAMoves.warmth"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 66
ALLIES = [(-3.6, 0, 1.6), (3.4, 0, 3.4), (-2.2, 0, 5.6)]
pose, turns = move(66, (12, smooth, dict(arm_l=(54, 22, 0), arm_r=(16, 34, -40), body=(10, 0, 0), head=(16, 0, 0), beat=(-16,), wing=(6,))), (22, smooth, dict(arm_l=(62, 34, 0), arm_r=(16, 36, -40), body=(6, 0, 0), head=(10, 0, 0), beat=(-24,), wing=(12,))), (32, smooth, dict(arm_l=(56, 26, 0), arm_r=(16, 34, -40), body=(11, 0, 0), head=(16, 0, 0), beat=(-18,), wing=(6,))), (40, smooth, dict(arm_l=(62, 34, 0), arm_r=(16, 36, -40), body=(6, 0, 0), head=(10, 0, 0), beat=(-24,), wing=(12,))), (52, smooth, dict(arm_l=(54, 26, 0), body=(9, 0, 0), head=(14, 0, 0), beat=(-14,), wing=(5,))))
