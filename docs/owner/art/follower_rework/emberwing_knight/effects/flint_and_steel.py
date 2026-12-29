"""Flint and Steel: the left arm is held up as a flint, the blade is drawn slowly down over its plate; then the point goes down to where the spark falls and follows it out."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ew
DURATION, HIDE = 38, ()
FLINT = dict(arm_l=(66, -8, 0), head=(-14, 0, 0), body=(-5, 0, 0), leg_r=(16, 4, 0), leg_l=(-14, 4, 0), root=(-.05,))
def state(t): return ew.at(t, (2.5, ew.smooth, dict(FLINT, arm_r=(74, 2, 0), up=14, out=-52)), (8, ew.smooth, dict(FLINT, arm_r=(40, 40, 0), up=30, out=-58, scarf=4)),
    (10.5, ew.late, dict(arm_r=(52, 12, 0), arm_l=(-20, 34, 0), up=-34, out=-4, head=(-16, 0, 0), body=(-12, 0, 0), leg_r=(26, 4, 0), leg_l=(-26, 4, 0), root=(-.12,), scarf=12)), (13, ew.smooth, dict(arm_r=(74, 10, 0), arm_l=(-26, 34, 0), up=-6, out=0, head=(-4, 0, 0), body=(-9, 0, 0), leg_r=(24, 4, 0), leg_l=(-24, 4, 0), root=(-.10,), scarf=6)),
    (20, ew.smooth, dict(arm_r=(72, 10, 0), arm_l=(-22, 30, 0), up=-6, out=0, body=(-7, 0, 0), leg_r=(22, 4, 0), leg_l=(-22, 4, 0), root=(-.09,))), (33, ew.smooth, {}))
pose = lambda t: ew.pose(state(t)); turns = lambda t: ew.turns(state(t))
def effect(m, t): pass
