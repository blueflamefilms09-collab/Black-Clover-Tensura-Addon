"""Thermal: the blade goes into the ground beside them, the open left hand calls the warm air up, palm to the sky, and lets it go. Their own wings, their own blade."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ew
DURATION, HIDE = 48, ()
DOWN = dict(arm_r=(38, 16, 0), up=-66, out=14)
def state(t): return ew.at(t, (4, ew.smooth, dict(DOWN, arm_l=(46, 16, 0), head=(-18, 0, 0), body=(-10, 0, 0), leg_r=(20, 5, 0), leg_l=(-20, 5, 0), root=(-.09,))), (9, ew.smooth, dict(DOWN, arm_l=(52, 24, 0), head=(-14, 0, 0), body=(-8, 0, 0), leg_r=(18, 5, 0), leg_l=(-18, 5, 0), root=(-.08,))),
    (15, ew.late, dict(arm_r=(30, 26, 0), up=-46, out=24, arm_l=(148, 26, 0), head=(20, 0, 0), body=(4, 0, 0), leg_r=(6, 4, 0), leg_l=(-6, 4, 0), scarf=16)), (30, ew.smooth, dict(arm_r=(28, 28, 0), up=-44, out=26, arm_l=(156, 30, 0), head=(24, 0, 0), body=(5, 0, 0), leg_r=(6, 4, 0), leg_l=(-6, 4, 0), scarf=10)), (45, ew.smooth, {}))
pose = lambda t: ew.pose(state(t)); turns = lambda t: ew.turns(state(t))
def effect(m, t): pass
