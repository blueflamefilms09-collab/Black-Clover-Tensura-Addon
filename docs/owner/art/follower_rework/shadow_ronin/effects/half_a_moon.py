"""Half a Moon: hand on the hilt, the thumb pushes the guard; one drawing cut from left to right at tick 14; the sword is in the sheath again before the moon knows it. The magic is RoninMoves.halfMoon"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 40
READY = dict(GRIP, root=-.14, leg_l=(30, 6, 0), leg_r=(-30, 6, 0), body=(10, -18, 0), head=(-4, 8, 0))
OUT = dict(arm_r=reach(-.95, 1.55, .50), tip=(-.86, .34, .40), edge=(-.35, -.2, -.9), arm_l=(-22, 20, 0), leg_l=(42, 6, 0), leg_r=(-36, 6, 0), root=-.20, body=(6, 20, 0), head=(0, -8, 0))
state = lambda t: at(t, (3, smooth, HOME), (5, smooth, GRIP), (11.5, smooth, READY), (12.4, smooth, dict(HOME, arm_r=reach(.0, 1.1, .95), tip=(.95, -.05, .2), edge=(-.2, 0, 1), leg_l=(34, 6, 0), leg_r=(-32, 6, 0), root=-.16, body=(8, -6, 0))), (14, snap, OUT), (18, smooth, dict(OUT, tip=(-.9, .28, .32))), (21.5, smooth, dict(HOME, root=-.08, leg_l=(20, 6, 0), leg_r=(-20, 6, 0))), (23, smooth, dict(GRIP, root=-.05, leg_l=(14, 6, 0), leg_r=(-14, 6, 0))), (31, smooth, GRIP), (34, smooth, HOME), (39, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
HIDE = (4, 33, ("weapon",)); HILT = (4, 33); SWORD = (11, 22)
def effect(m, t): pass
