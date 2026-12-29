"""The Shadow Draws Too: the sword goes home, the hand is laid on the hilt, slowly (their shadow, as tall as a tower, does the same); both cut from above at tick 36; they stay in the cut, bow together. The magic is RoninMoves.shadowDraws"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 84
LOW = dict(GRIP, root=-.10, leg_l=(26, 4, 0), leg_r=(-26, 4, 0), body=(8, -10, 0), head=(-6, 0, 0))
UP = dict(arm_r=reach(-.12, 2.6, .35), arm_l=reach(.20, 2.4, .5, left=True), tip=(.05, .55, -.83), edge=(0, .83, .55), body=(-8, 0, 0), leg_l=(22, 4, 0), leg_r=(-20, 4, 0), head=(-10, 0, 0))
CUT = dict(arm_r=reach(-.05, .98, .95), arm_l=reach(.12, .9, .9, left=True), tip=(0, -.34, .94), edge=(0, -.94, -.34), body=(20, 0, 0), leg_l=(40, 4, 0), leg_r=(-38, 4, 0), root=-.18, head=(-8, 0, 0))
state = lambda t: at(t, (6, smooth, HOME), (10, smooth, GRIP), (18, smooth, dict(HOME, arm_r=(12, 10, -10), arm_l=(20, 2, 0))), (28, smooth, LOW), (30, smooth, LOW), (31.5, smooth, dict(HOME, arm_r=reach(.1, 1.2, .9), tip=(.7, .2, -.6))), (34, smooth, UP), (36, snap, CUT), (52, smooth, dict(CUT, root=-.16)), (62, smooth, dict(CUT, arm_r=reach(-.40, .75, .45), arm_l=(6, 6, 0), tip=(-.35, -.55, .75), body=(4, 0, 0), leg_l=(10, 4, 0), leg_r=(-8, 4, 0), root=0, head=(0, 0, 0))), (70, smooth, dict(arm_r=reach(-.42, .75, .40), tip=(-.45, -.5, .74), body=(26, 0, 0), head=(18, 0, 0), arm_l=(4, 4, 0))), (82, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
HIDE = (8, 30, ("weapon",)); HILT = (8, 31)
def effect(m, t): pass
