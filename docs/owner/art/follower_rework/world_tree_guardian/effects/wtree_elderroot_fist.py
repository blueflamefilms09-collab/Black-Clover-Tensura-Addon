"""Elderroot Fist: the root hand calls the arm out of the ground, draws back with it, closes and punches with it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from treea_pose import *
DURATION = 40
stance = lambda t: at(t, (6, smooth, dict(arm_r=(96, 26, -20), body=(-5, 0, 0), head=(-6, 0, 0), leaves=3)), (10.6, smooth, dict(arm_r=(-34, 24, -20), body=(-9, 0, 0), yaw=-16, leg_r=(-20, 5, 0), leg_l=(16, 5, 0), root=(-.04,), leaves=6)), (14, snap, dict(arm_r=(92, -4, -10), arm_l=(6, 22, 30), body=(13, 0, 0), yaw=14, leg_r=(20, 5, 0), leg_l=(-26, 5, 0), root=(-.09,), leaves=-7, beard=6)),
    (22, smooth, dict(arm_r=(86, -2, -12), arm_l=(8, 22, 30), body=(10, 0, 0), yaw=11, leg_r=(18, 5, 0), leg_l=(-23, 5, 0), root=(-.07,))), (35, smooth, {}))
pose = lambda t: limbs(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by TreeAMoves
