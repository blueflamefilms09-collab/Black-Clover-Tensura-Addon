"""Iron-Fang Bite: his arms open like a jaw, one over and one under, and clap together"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 34, ()
stance = lambda t: at(t, (6, smooth, dict(arm_r=(138, 16, 0), up=70, arm_l=(22, 26, 0), body=(-8, 0, 0), head=(-6, 0, 0), leg_r=(12, 6, 0), leg_l=(-18, 6, 0), jaw=16)), (10, smooth, dict(arm_r=(150, 18, 0), up=84, arm_l=(12, 32, 0), body=(-11, 0, 0), head=(-8, 0, 0), leg_r=(14, 6, 0), leg_l=(-20, 6, 0), jaw=26)), (12, snap, dict(arm_r=(82, -4, 0), up=6, arm_l=(68, -6, 0), body=(15, 0, 0), head=(4, 0, 0), leg_r=(24, 6, 0), leg_l=(-30, 6, 0), root=(-.06,), jaw=0)), (15, smooth, dict(arm_r=(78, -4, 0), up=4, arm_l=(70, -6, 0), body=(12, 0, 0), head=(6, 0, 0), leg_r=(22, 6, 0), leg_l=(-28, 6, 0), root=(-.05,))),
    (22, smooth, dict(arm_r=(40, 14, 0), up=0, arm_l=(50, 6, 0), body=(-4, 0, 0), head=(-10, 0, 0), leg_r=(8, 5, 0), leg_l=(-12, 5, 0), jaw=8)), (31, smooth, {}))
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
