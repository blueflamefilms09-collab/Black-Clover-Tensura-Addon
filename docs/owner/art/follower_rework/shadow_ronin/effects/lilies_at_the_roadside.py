"""Lilies at the Roadside: the tip of the sword is set on the ground and stays there; they turn once on the heel and it draws a furrow; the flowers open at tick 15. The magic is RoninMoves.lilies"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kr import *
import kr
DURATION = 50
DRAG = dict(arm_r=reach(-.78, .86, .42), tip=(-.60, -.68, .54), edge=(-.45, -.8, -.3), arm_l=(-18, 26, 0), body=(8, 6, 0), head=(12, 8, 0), leg_l=(14, 7, 0), leg_r=(-12, 7, 0))
FULL = dict(DRAG, yaw=360.)
state = lambda t: at(t, (3, smooth, DRAG), (4, smooth, DRAG), (13.5, smooth, FULL), (16, smooth, dict(FULL, head=(-4, 0, 0))), (30, smooth, dict(FULL, head=(2, 0, 0), arm_l=(-8, 14, 0))), (38, smooth, dict(FULL, arm_r=reach(-.72, .95, .35), tip=(-.70, -.40, .58), head=(8, 0, 0), arm_l=(2, 6, 0), body=(2, 0, 0), leg_l=(4, 5, 0), leg_r=(-4, 5, 0))), (49, smooth, dict(yaw=360.)))
pose = lambda t: kr.pose(state(t)); turns = lambda t: {**kr.turns(state(t)), "root": (0, state(t)["yaw"], 0)}          # the bake takes the names from tick 0
def effect(m, t): pass
