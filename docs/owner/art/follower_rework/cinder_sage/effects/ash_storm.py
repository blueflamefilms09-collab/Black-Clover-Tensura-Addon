"""Ash Storm (control, 60 ticks, lands 18): he lifts a clay urn by its neck, turns it upside down with the left hand and lets the ash run; then he follows the slow whirl with his hand. Urn, ash and the two old faces are CinderMoves.storm"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cinder_pose import *
DURATION = 60; UP = (-.10, 1, .14)
pose, turns = move(60, (5, smooth, dict(arm_l=(86, 14, 0), head=(6, -10, 0), arm_r=(46, 12, -18), staff=UP)), (10, smooth, dict(arm_l=(104, 12, 0), head=(10, -8, 0), body=(-4, 0, 0), arm_r=(46, 14, -18), staff=UP)), (22, smooth, dict(arm_l=(100, 12, 0), head=(6, -4, 0), body=(4, 0, 0), arm_r=(50, 14, -16), leg_l=(10, 2, 0), leg_r=(-8, 2, 0), staff=UP)),
                   (30, smooth, dict(arm_l=(112, -14, 0), head=(-8, 10, 0), body=(2, 8, 0), arm_r=(48, 12, -18), leg_l=(8, 2, 0), leg_r=(-6, 2, 0), staff=UP)), (44, smooth, dict(arm_l=(96, 34, 0), head=(-8, -10, 0), body=(2, -6, 0), arm_r=(48, 12, -18), leg_l=(6, 2, 0), leg_r=(-4, 2, 0), staff=UP)))
def HIDE(t): return ["grimoire"] if 2 <= t <= 34 else []      # the urn stands where his book floats
def effect(m, t): pass
