"""Frost Howl: he draws the cold in with his head low, throws it back and howls. Breath, frozen ground and standing waves are FenrirAMoves.frost"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 50
UP = dict(arm_r=(-34, 44, 0), arm_l=(-34, 44, 0), leg_r=(-14, 8, 0), leg_l=(12, 8, 0), head=(-52, 0, 0), body=(-6, 0, 0), root=(.02,), jaw=-24, tail=14, more=20)
pose, turns = play(DURATION, (7, smooth, dict(arm_r=(46, 26, 0), arm_l=(40, 26, 0), leg_r=(18, 6, 0), leg_l=(-18, 6, 0), head=(26, 0, 0), body=(12, 0, 0), root=(-.12,), jaw=2, tail=-10)), (10.5, burst, UP), (16, smooth, UP), (28, smooth, dict(UP, head=(-46, 0, 0))), (38, smooth, dict(head=(-8, 0, 0), jaw=-4)))
def effect(m, t): pass
