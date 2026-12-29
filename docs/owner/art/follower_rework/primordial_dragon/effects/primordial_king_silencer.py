"""King Silencer (control, 58 ticks, lands at 18): a deep breath with closed wings, then the roar with everything thrown open. The magic is DragonAMoves.king"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dragona_lib import *
DURATION = 58
pose, turns = move(58, (12, smooth, dict(arm_r=(14, 14, -35), arm_l=(20, 6, 0), body=(-10, 0, 0), head=(12, 0, 0), beat=(-18,), wing=(-8,))), (18, snap, dict(arm_r=(6, 62, -30), arm_l=(6, 62, 0), body=(8, 0, 0), head=(-20, 0, 0), leg_r=(-14, 8, 0), leg_l=(14, 8, 0), beat=(22,), wing=(24,), jaw=(34,), tail=(14,))), (34, smooth, dict(arm_r=(4, 58, -30), arm_l=(4, 58, 0), body=(6, 0, 0), head=(-18, 0, 0), leg_r=(-14, 8, 0), leg_l=(14, 8, 0), beat=(18,), wing=(20,), jaw=(30,), tail=(20,))))
