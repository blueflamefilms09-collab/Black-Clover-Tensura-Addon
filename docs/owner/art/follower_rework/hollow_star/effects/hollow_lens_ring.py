"""Lens Ring (guard, 54 ticks, lands at 14): both arms draw the lenses up, the staff's star feeds them, then her hand pushes the light out. The magic is HollowBMoves.lens"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hollowb_lib import *
DURATION = 54
pose, turns = move(54, (4, smooth, dict(arm_l=(30, 40, 0), arm_r=(60, 30, 0), head=(8, 0, 0))), (11, smooth, dict(arm_l=(104, 40, 0), arm_r=(112, 30, 0), head=(-8, 0, 0), body=(-3, 0, 0))), (14, snap, dict(arm_l=(82, 62, 0), arm_r=(80, 46, 0), head=(3, 0, 0), body=(3, 0, 0))), (42, smooth, dict(arm_l=(60, 34, 0), arm_r=(74, 18, 0))))
