"""Falling Sparks (burst, 52 ticks, lands 20): he points up at the grate that swings in over the spot, lifts the staff and raps it on the ground: the grate tips. Crane, grate and coals are CinderMoves.sparks"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cinder_pose import *
DURATION = 52; UP = (-.06, 1, .10)
pose, turns = move(52, (5, smooth, dict(arm_l=(134, 10, 0), head=(-22, 0, 0), arm_r=(48, 12, -14), staff=UP)), (10, smooth, dict(arm_l=(142, 10, 0), head=(-24, 0, 0), body=(-8, 0, 0), arm_r=(86, 14, -10), staff=UP)),
                   (12.5, snap, dict(arm_l=(128, 16, 0), head=(4, 0, 0), body=(10, 0, 0), arm_r=(40, 14, -14), root=(-.05,), leg_l=(12, 2, 0), leg_r=(-10, 2, 0), staff=UP)), (20, smooth, dict(arm_l=(84, 8, 0), head=(-6, 0, 0), body=(6, 6, 0), arm_r=(44, 14, -14), root=(-.03,), leg_l=(14, 2, 0), leg_r=(-10, 2, 0), staff=UP)),
                   (36, smooth, dict(arm_l=(70, 12, 0), head=(-10, 0, 0), body=(2, 3, 0), arm_r=(46, 12, -16), leg_l=(6, 2, 0), leg_r=(-4, 2, 0), staff=UP)))
def effect(m, t): pass
