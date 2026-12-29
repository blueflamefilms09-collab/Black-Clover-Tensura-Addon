"""Bamboo Waits: they stand before the grove with the blade low behind them; one flat cut from below at tick 19, and they stay in it until the grove has understood. The magic is RoninMoves.bambooWaits"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 46
WAIT = dict(arm_r=(-38, 14, -20), tip=(-.35, -.30, -.89), edge=(-.3, -.9, .2), arm_l=(26, 6, 0), body=(12, 22, 0), head=(-6, -16, 0), leg_l=(34, 5, 0), leg_r=(-34, 5, 0), root=-.18)
CUT = dict(arm_r=reach(.22, 1.70, .85), tip=(.62, .42, .66), edge=(.4, .5, -.7), arm_l=(-26, 14, 0), body=(2, -22, 0), head=(0, 14, 0), leg_l=(40, 5, 0), leg_r=(-38, 5, 0), root=-.20)
state = lambda t: at(t, (8, smooth, WAIT), (17.2, smooth, dict(WAIT, root=-.22)), (18.2, smooth, dict(arm_r=reach(-.72, .80, .45), tip=(-.62, -.28, .73), edge=(.3, .9, .2), body=(10, 4, 0), leg_l=(38, 5, 0), leg_r=(-36, 5, 0), root=-.22)), (19.4, ease, CUT), (31, smooth, dict(CUT, root=-.18)), (37, smooth, dict(arm_r=reach(-.72, .95, .35), tip=(-.70, -.45, .55), edge=(-.5, -.8, 0), head=(8, 0, 0))), (45, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
def effect(m, t): pass
