"""The Shadow Leaves First: they stand quite still while their shadow draws and runs; at tick 7 they sink into ink where they stand and rise out of the shadow at its end, the sword already lowered. The magic is RoninMoves.shadowLeaves"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 32
END = dict(arm_r=reach(-.80, .85, .25), tip=(-.66, -.62, .42), edge=(-.5, -.6, -.5), head=(16, 0, 0), leg_l=(20, 5, 0), leg_r=(-22, 5, 0), body=(10, 0, 0))
state = lambda t: at(t, (5, smooth, dict(head=(10, 0, 0))), (6, smooth, dict(head=(12, 0, 0))), (9.5, smooth, dict(head=(16, 0, 0), root=-2.7)), (13, smooth, dict(END, root=-2.7)), (19, ease, dict(END, root=-.10)), (24, smooth, dict(END, root=-.08)), (31, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
def effect(m, t): pass
