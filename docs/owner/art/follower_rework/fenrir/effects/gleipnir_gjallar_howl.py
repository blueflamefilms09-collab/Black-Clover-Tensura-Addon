"""Gjallar Howl: he leans back and draws breath, then howls twice into the great horn beside him"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrirb import *
DURATION, HIDE = 54, ()
stance = lambda t: at(t, (8, smooth, dict(arm_l=(58, 6, 0), head=(4, 0, 0))), (13, smooth, dict(arm_l=(66, 10, 0), arm_r=(6, 24, 0), up=-8, body=(-9, 0, 0), head=(-16, 0, 0), root=(.02,), jaw=6)), (14.6, snap, dict(arm_l=(74, 2, 0), arm_r=(-14, 34, 0), up=1, body=(12, 0, 0), head=(6, 0, 0), leg_r=(-20, 6, 0), leg_l=(18, 6, 0), jaw=28, tail=14)), (18, smooth, dict(arm_l=(74, 2, 0), arm_r=(-12, 32, 0), up=1, body=(10, 0, 0), head=(5, 0, 0), leg_r=(-20, 6, 0), leg_l=(18, 6, 0), jaw=26, tail=14)),
    (24.5, smooth, dict(arm_l=(62, 12, 0), arm_r=(10, 28, 0), up=-8, body=(-12, 0, 0), head=(-20, 0, 0), leg_r=(-16, 6, 0), leg_l=(16, 6, 0), jaw=6)), (26.6, snap, dict(arm_l=(76, 0, 0), arm_r=(-20, 40, 0), up=2, body=(15, 0, 0), head=(7, 0, 0), leg_r=(-26, 7, 0), leg_l=(22, 7, 0), jaw=30, tail=18)), (32, smooth, dict(arm_l=(76, 0, 0), arm_r=(-18, 38, 0), up=2, body=(13, 0, 0), head=(6, 0, 0), leg_r=(-26, 7, 0), leg_l=(22, 7, 0), jaw=26, tail=16)), (42, smooth, dict(arm_l=(40, 8, 0))), (50, smooth, {}))
pose = lambda t: fist(stance(t))
turns = lambda t: turned(stance(t))
def effect(m, t): pass                                 # all of it is drawn by FenrirBMoves
