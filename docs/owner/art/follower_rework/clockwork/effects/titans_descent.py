"""Titan's Descent: one arm goes up and calls the tower, click by click; it springs, and fist and tower come down together. Only the body is baked here; the tower is in ClockAMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clock_poses import *
DURATION = 84
UP = dict(arm_r=(158, 10, 0), arm_l=(46, 50, 0), body=(-8, 0, 0), head=(-20, 0, 0), leg_r=(-8, 8, 0), leg_l=(8, 8, 0)); LOW = dict(arm_r=(172, 8, 0), arm_l=(40, 44, 0), body=(12, 0, 0), head=(-22, 0, 0), leg_r=(-22, 8, 0), leg_l=(20, 8, 0), root=(-.14,)); AIR = dict(UP, arm_r=(176, 8, 0), root=(1.15,), leg_r=(-26, 8, 0), leg_l=(22, 8, 0), body=(-10, 0, 0))
HIT = dict(arm_r=(46, 6, 0), arm_l=(20, 58, 0), body=(24, 0, 0), head=(-12, 0, 0), leg_r=(-34, 8, 0), leg_l=(30, 8, 0), root=(-.20,))
pose = lambda t: at(t, (5, click, dict(UP, arm_r=(60, 14, 0))), (9, click, dict(UP, arm_r=(95, 14, 0))), (13, click, dict(UP, arm_r=(128, 12, 0))), (17, click, UP), (23, smooth, UP), (26, smooth, LOW), (30, smooth, AIR), (34, snap, HIT), (46, smooth, dict(HIT, body=(18, 0, 0))), (58, smooth, dict(arm_r=(16, 18, 0), body=(2, 0, 0))), (66, smooth, {}))
def effect(m, t): pass
