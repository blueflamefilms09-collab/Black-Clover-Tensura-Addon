"""Fenrir Unleashed: he strains against the collar, throws his arms open as it breaks and howls after what ran free"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 60, ()
ALLIES = ((3.0, 2.4), (-3.2, 1.6), (-1.2, -3.6))
stance = lambda t: at(t, (8, smooth, dict(arm_l=(30, 20, 0), body=(6, 0, 0), head=(10, 0, 0))), (15, smooth, dict(arm_r=(44, -4, 0), up=6, arm_l=(48, -8, 0), body=(15, 0, 0), head=(12, 0, 0), leg_r=(-18, 7, 0), leg_l=(18, 7, 0), root=(-.10,))), (19, snap, dict(arm_r=(50, 76, 0), up=12, arm_l=(50, 78, 0), body=(-12, 0, 0), head=(-26, 0, 0), leg_r=(-10, 10, 0), leg_l=(12, 10, 0), jaw=28, tail=16)), (34, smooth, dict(arm_r=(46, 66, 0), up=12, arm_l=(50, 68, 0), body=(-10, 0, 0), head=(-24, 0, 0), leg_r=(-10, 10, 0), leg_l=(12, 10, 0), jaw=24, tail=12)), (46, smooth, dict(arm_l=(30, 14, 0), head=(-10, 0, 0))), (54, smooth, {}))
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
