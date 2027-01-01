"""The Mask Mends: two fingers touch the broken mask at the side of the head; the open hand is held out, and before it the mask grows whole. The magic is RoninMoves.maskMends"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 52
DOWN = dict(arm_r=(-4, 16, -30), tip=(-.62, -.35, .70), edge=(-.5, -.8, 0))
state = lambda t: at(t, (3, smooth, dict(DOWN, arm_l=reach(.72, 2.05, .42, left=True), head=(4, -14, 0))), (8, smooth, dict(DOWN, arm_l=reach(.72, 2.07, .40, left=True), head=(8, -14, 0))), (13, smooth, dict(DOWN, arm_l=reach(.36, 1.42, .8, left=True), leg_l=(26, 5, 0), leg_r=(-26, 5, 0), root=-.10, body=(6, 6, 0))), (15, ease, dict(DOWN, arm_l=reach(.32, 1.45, .9, left=True), leg_l=(32, 5, 0), leg_r=(-30, 5, 0), root=-.14, body=(9, 8, 0))),
    (38, smooth, dict(DOWN, arm_l=reach(.32, 1.42, .9, left=True), leg_l=(28, 5, 0), leg_r=(-28, 5, 0), root=-.12, body=(6, 6, 0))), (44, smooth, dict(DOWN, arm_l=reach(.62, 1.1, .6, left=True), leg_l=(10, 5, 0), leg_r=(-8, 5, 0))), (51, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
def effect(m, t): pass
