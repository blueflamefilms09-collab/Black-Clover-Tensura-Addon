"""Tall Grass: the hand goes out over the first stalk as if over water; it follows what walks in the grass; one turn of the hand and the wind takes the plumes. The magic is RoninMoves.tallGrass"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 60
LOW = dict(arm_r=(-14, 20, -20), tip=(-.45, -.42, -.79), edge=(-.5, -.8, .2))
state = lambda t: at(t, (6, smooth, dict(LOW, arm_l=reach(.42, 1.0, .6, left=True), head=(12, 0, 0))), (12, smooth, dict(LOW, arm_l=reach(.50, 1.15, .6, left=True), head=(4, 0, 0), body=(4, 0, 0))), (16, smooth, dict(LOW, arm_l=reach(.36, 1.62, .7, left=True), head=(-4, 0, 0), leg_l=(16, 4, 0), leg_r=(-14, 4, 0))),
    (26, smooth, dict(LOW, arm_l=reach(.75, 1.5, .6, left=True), head=(-2, 10, 0), body=(0, -6, 0), leg_l=(16, 4, 0), leg_r=(-14, 4, 0))), (36, smooth, dict(LOW, arm_l=reach(.05, 1.5, .7, left=True), head=(-2, -8, 0), body=(0, 6, 0), leg_l=(16, 4, 0), leg_r=(-14, 4, 0))), (43, smooth, dict(LOW, arm_l=reach(.15, 1.4, .6, left=True), head=(0, 0, 0), leg_l=(16, 4, 0), leg_r=(-14, 4, 0))),
    (47, smooth, dict(LOW, arm_l=(60, 62, 0), head=(-6, 10, 0), body=(0, -8, 0), leg_l=(16, 4, 0), leg_r=(-14, 4, 0))), (59, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
def effect(m, t): pass
