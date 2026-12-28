"""Brick by Brick: the hammer goes high over the head and comes down flat beside the front foot. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 34
LOW = dict(leg_r=(-24, 5, 0), leg_l=(26, 5, 0), root=(-.075,))
def state(t): return hg.at(t, (5, hg.smooth, dict(arm_r=(168, 4, 0), head_up=140, arm_l=(48, 6, -34), leg_r=(-10, 4, 0), leg_l=(8, 4, 0), head=(12, 0, 0), root=(.02,))), (6.5, hg.smooth, dict(arm_r=(172, 4, 0), head_up=148, arm_l=(48, 6, -34), leg_r=(-10, 4, 0), leg_l=(8, 4, 0), head=(14, 0, 0), root=(.03,))),
    (9, hg.snap, dict(arm_r=(50, 8, 2), head_up=-36, arm_l=(66, 8, -30), head=(-16, 0, 0), **LOW)), (19, hg.smooth, dict(arm_r=(49, 8, 2), head_up=-35, arm_l=(62, 8, -30), head=(-4, 0, 0), **LOW)), (32, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
