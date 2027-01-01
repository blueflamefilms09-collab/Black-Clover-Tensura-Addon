"""Five Cuts, One Sound: one breath, and they run up into ink from the feet; when they stand there again they wipe the blade on the sleeve, and at tick 20 everything is cut. The magic is RoninMoves.fiveCuts"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 42
FOES = [(-2.4, 6.4), (.4, 8.4), (2.8, 6.8), (-1.6, 10.6)]
WIPE = dict(arm_r=reach(-.18, 1.22, .75), tip=(.80, .30, .42), edge=(-.2, .9, -.2), arm_l=reach(.40, 1.45, .75, left=True), head=(12, 6, 0))
state = lambda t: at(t, (3, smooth, dict(body=(-6, 0, 0), head=(-8, 0, 0), arm_r=(20, 20, -40), arm_l=(4, 12, 0))), (4, smooth, dict(body=(-6, 0, 0), head=(-8, 0, 0), arm_r=(20, 20, -40), arm_l=(4, 12, 0))), (6.5, smooth, dict(root=-2.75, head=(6, 0, 0))), (12, smooth, dict(WIPE, root=-2.75)), (15.5, ease, dict(WIPE, root=0)), (21, smooth, dict(WIPE, arm_l=reach(.78, 1.40, .55, left=True), arm_r=reach(-.40, 1.20, .7))), (28, smooth, dict(arm_r=reach(-.72, .92, .35), tip=(-.70, -.45, .55), edge=(-.5, -.8, 0), head=(14, 0, 0))), (40, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
def effect(m, t): pass
