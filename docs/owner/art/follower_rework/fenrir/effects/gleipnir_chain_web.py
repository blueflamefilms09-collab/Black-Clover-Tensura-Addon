"""Chain Web: he stamps the stakes up with his fist, then closes his claw and pulls the chains tight"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 58, ()
stance = lambda t: at(t, (3, smooth, dict(arm_l=(112, 18, 0), body=(-6, 0, 0), head=(-4, 0, 0))), (6, snap, dict(arm_l=(34, 10, 0), body=(16, 0, 0), head=(-4, 0, 0), leg_r=(18, 6, 0), leg_l=(-28, 6, 0), root=(-.10,))), (11, smooth, dict(arm_l=(98, -8, 0), arm_r=(16, 20, 0), body=(8, 0, 0), leg_r=(18, 6, 0), leg_l=(-26, 6, 0), root=(-.04,))), (14.4, smooth, dict(arm_l=(102, -10, 0), arm_r=(16, 20, 0), body=(10, 0, 0), leg_r=(18, 6, 0), leg_l=(-26, 6, 0), root=(-.04,))), (16.4, snap, dict(arm_l=(46, 30, 0), arm_r=(4, 26, 0), up=-6, body=(-12, 0, 0), head=(4, 0, 0), leg_r=(-22, 6, 0), leg_l=(22, 6, 0), root=(-.08,), jaw=14)),
    (42, smooth, dict(arm_l=(54, 26, 0), arm_r=(8, 24, 0), up=-6, body=(-8, 0, 0), head=(3, 0, 0), leg_r=(-18, 6, 0), leg_l=(18, 6, 0), root=(-.06,), jaw=6)), (52, smooth, {}))
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
