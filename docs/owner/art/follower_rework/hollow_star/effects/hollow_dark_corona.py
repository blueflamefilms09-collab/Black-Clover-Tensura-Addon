"""Dark Corona (Ultimate, control, 80 ticks, lands at 26): bent low she pulls the crown out of the ground, stands up with it and sets it alight. The magic is HollowBMoves.corona"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION = 80
pose, turns = move(80, (6, smooth, dict(arm_l=(34, 30, 0), arm_r=(56, 20, 0), head=(16, 0, 0), body=(12, 0, 0), root=(-.04,))), (20, smooth, dict(arm_l=(112, 48, 0), arm_r=(118, 34, 0), head=(-10, 0, 0), body=(-4, 0, 0), root=(0,))), (26, snap, dict(arm_l=(156, 24, 0), arm_r=(158, 18, 0), head=(-16, 0, 0), body=(-6, 0, 0))), (60, smooth, dict(arm_l=(126, 36, 0), arm_r=(130, 26, 0), head=(-10, 0, 0), body=(-3, 0, 0))))
