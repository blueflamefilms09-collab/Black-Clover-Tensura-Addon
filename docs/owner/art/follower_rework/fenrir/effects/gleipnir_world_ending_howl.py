"""World-Ending Howl: he breathes in with the wolf behind him, leaning far back, and howls with it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 90, ()
stance = lambda t: at(t, (9, smooth, dict(arm_l=(20, 24, 0), body=(5, 0, 0), head=(8, 0, 0), root=(-.06,))), (19, smooth, dict(arm_l=(24, 30, 0), arm_r=(20, 28, 0), head=(0, 0, 0))), (31, smooth, dict(arm_r=(4, 58, 0), up=4, arm_l=(4, 60, 0), body=(-17, 0, 0), head=(-26, 0, 0), leg_r=(-18, 8, 0), leg_l=(16, 8, 0), root=(.02,), jaw=8)), (35.5, snap, dict(arm_r=(-20, 48, 0), up=10, arm_l=(-26, 50, 0), body=(17, 0, 0), head=(-14, 0, 0), leg_r=(-28, 9, 0), leg_l=(26, 9, 0), root=(-.10,), jaw=32, tail=24)), (52, smooth, dict(arm_r=(-18, 46, 0), up=9, arm_l=(-22, 48, 0), body=(14, 0, 0), head=(-14, 0, 0), leg_r=(-28, 9, 0), leg_l=(26, 9, 0), root=(-.09,), jaw=28, tail=20)), (66, smooth, dict(arm_l=(18, 14, 0), body=(3, 0, 0))), (80, smooth, {}))
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
