"""Gust Thrust (line, 38 ticks, lands 10): the spear is drawn far back and sucks the air in, then one long lunge. The swallow of wind is GaleMoves.thrust"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gale_pose import *
DURATION = 38
pose, turns = move(38, (6.5, smooth, dict(arm_r=(-38, 14, 0), arm_l=(66, 18, 0), body=(-6, -10, 0), head=(4, 8, 0), leg_l=(20, 3, 0), leg_r=(-14, 4, 0), root=(-.06,), spear=(.06, .04, 1))), (9, snap, dict(arm_r=(86, -4, 0), arm_l=(-46, 22, 0), body=(16, 12, 0), head=(-6, 0, 0), leg_l=(42, 2, 0), leg_r=(-38, 3, 0), root=(-.16,), spear=(0, .02, 1))),
                   (21, smooth, dict(arm_r=(90, -2, 0), arm_l=(-38, 24, 0), body=(12, 8, 0), head=(-14, 0, 0), leg_l=(38, 2, 0), leg_r=(-34, 3, 0), root=(-.14,), spear=(0, .10, 1))))
def effect(m, t): pass
