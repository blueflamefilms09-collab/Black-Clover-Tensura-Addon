"""Ember Bolt (line, 42 ticks, lands 12): he reaches over to the head of the staff with small tongs, takes a coal, holds it before his mouth and blows on it once, then flicks it down the lane. Tongs, coal and arrow are CinderMoves.bolt"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cinder_pose import *
DURATION = 42; UP = (-.10, 1, .16)
pose, turns = move(42, (3, smooth, dict(arm_l=(110, 0, 40), head=(4, 24, 0), arm_r=(52, 6, -14), staff=UP)), (4, smooth, dict(arm_l=(112, 0, 42), head=(4, 24, 0), arm_r=(52, 6, -14), staff=UP)),
                   (6.5, smooth, dict(arm_l=(58, 4, 26), head=(-6, 0, 0), body=(-6, 0, 0), arm_r=(48, 12, -18), staff=UP)), (8.5, snap, dict(arm_l=(58, 4, 24), head=(16, 0, 0), body=(8, 0, 0), arm_r=(48, 12, -18), staff=UP)),
                   (10, smooth, dict(arm_l=(136, 14, 0), head=(-4, -8, 0), body=(-10, -14, 0), leg_l=(14, 2, 0), leg_r=(-12, 2, 0), arm_r=(50, 14, -14), staff=UP)), (12, snap, dict(arm_l=(82, 2, 8), head=(4, 0, 0), body=(14, 12, 0), leg_l=(26, 2, 0), leg_r=(-22, 3, 0), root=(-.05,), arm_r=(56, 16, -10), staff=(-.10, 1, .30))),
                   (26, smooth, dict(arm_l=(72, 6, 6), body=(6, 5, 0), leg_l=(14, 2, 0), leg_r=(-12, 2, 0), root=(-.02,), arm_r=(50, 12, -16), staff=UP)))
def effect(m, t): pass
