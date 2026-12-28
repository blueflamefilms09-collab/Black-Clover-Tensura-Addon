"""Storm and Blizzard: the sabre calls the two wolves out of the sky and sweeps from the one to the other"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 86, ()
stance = lambda t: at(t, (4, smooth, dict(arm_r=(60, 10, 0), up=20)), (11, smooth, dict(arm_r=(150, 12, 0), up=82, arm_l=(24, 30, 0), body=(-8, 0, 0), head=(-20, 0, 0))), (18, smooth, dict(arm_r=(154, 12, 0), up=84, arm_l=(28, 34, 0), body=(-9, 0, 0), head=(-22, 0, 0), jaw=14)), (20.4, snap, dict(arm_r=(84, 26, 0), up=16, arm_l=(40, 40, 0), body=(8, 0, 0), head=(-10, 0, 0), leg_r=(-24, 6, 0), leg_l=(20, 6, 0), jaw=20)), (34, smooth, dict(arm_r=(88, 32, 0), up=20, arm_l=(44, 40, 0), body=(5, 0, 0), head=(-12, 0, 0), leg_r=(-22, 6, 0), leg_l=(20, 6, 0), jaw=10)),
    (39, smooth, dict(arm_r=(116, 24, 0), up=60, arm_l=(128, 34, 0), body=(-7, 0, 0), head=(-20, 0, 0), jaw=10)), (43, snap, dict(arm_r=(44, 40, 0), up=6, arm_l=(74, 24, 0), body=(9, 0, 0), head=(-10, 0, 0), leg_r=(-22, 6, 0), leg_l=(22, 6, 0), jaw=22)), (64, smooth, dict(arm_r=(48, 44, 0), up=8, arm_l=(68, 40, 0), body=(5, 0, 0), head=(-12, 0, 0), leg_r=(-22, 6, 0), leg_l=(22, 6, 0), jaw=12)), (78, smooth, {}))
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
