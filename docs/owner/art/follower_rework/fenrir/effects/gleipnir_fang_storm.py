"""Fang Storm: he crouches, then whirls three times on the spot with sabre and claws held out while the pack runs round him (FenrirAMoves.storm)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fenrira import *
DURATION = 44
W = dict(arm_r=(38, 74, 0), arm_l=(30, 78, 0), leg_r=(-16, 12, 0), leg_l=(18, 12, 0), head=(4, 0, 0), body=(6, 0, 0), root=(-.10,), jaw=-16, tail=20, more=0)
pose, _turns = play(DURATION, (6, smooth, dict(arm_r=(-20, 34, 0), arm_l=(60, 10, 0), leg_r=(20, 8, 0), leg_l=(-20, 8, 0), head=(6, 0, 0), body=(12, 0, 0), root=(-.18,), jaw=2)), (10, smooth, W), (30, smooth, W), (36, smooth, dict(arm_r=(20, 30, 0), arm_l=(20, 30, 0), root=(-.12,), leg_r=(-14, 8, 0), leg_l=(16, 8, 0))))
def turns(t): k = max(0., min(1., (t - 6.5) / 27)); return {**_turns(t), "root": (0, 1080 * (.55 * k + .45 * smooth(k)), 0)}
def effect(m, t): pass
