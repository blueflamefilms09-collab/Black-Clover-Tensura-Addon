"""One Breath, One Cut: the sword goes home, they kneel and breathe in; one draw along the whole line at tick 44, they stay in it; click at 50; they stand up and only then breathe out. The magic is RoninMoves.oneBreath"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 90
KNEEL = dict(GRIP, root=-.40, leg_r=(-62, 4, 0), leg_l=(74, 6, 0), head=(16, 0, 0), body=(8, -8, 0))
CUT = dict(arm_r=reach(-.62, 1.30, .85), tip=(-.10, .04, 1), edge=(-1, -.15, 0), arm_l=(-14, 14, 0), root=-.26, leg_l=(54, 5, 0), leg_r=(-50, 5, 0), head=(-2, 0, 0), body=(10, 10, 0))
state = lambda t: at(t, (4, smooth, HOME), (6, smooth, GRIP), (13, smooth, KNEEL), (30, smooth, dict(KNEEL, head=(6, 0, 0), body=(3, -8, 0), root=-.37)), (41.5, smooth, dict(KNEEL, head=(18, 0, 0), body=(12, -14, 0), root=-.42)), (42.4, smooth, dict(HOME, arm_r=reach(.10, 1.05, .9), tip=(.95, -.1, .25), root=-.36, leg_l=(66, 5, 0), leg_r=(-58, 5, 0))), (44, snap, CUT), (47, smooth, dict(CUT, arm_r=reach(-.70, 1.28, .78))), (49.5, smooth, dict(HOME, root=-.30, leg_l=(60, 5, 0), leg_r=(-54, 5, 0))), (51, smooth, dict(KNEEL, root=-.34, head=(10, 0, 0))), (62, smooth, dict(KNEEL, root=-.34, head=(10, 0, 0))), (72, smooth, GRIP), (80, smooth, HOME), (89, smooth, {}))
pose = lambda t: kr.pose(state(t)); turns = lambda t: kr.turns(state(t))
HIDE = (6, 79, ("weapon",)); HILT = (6, 79); SWORD = (41, 50)       # a look takes a piece away only once in a move: RoninMoves draws the sword while it is out
def effect(m, t): pass
