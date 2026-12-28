"""Chimney Smoke: the hammer points at the spot, low, and they lift it slowly as if the chimney hung on it; at the end it is let down again. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 60
FEET = dict(leg_r=(-14, 5, 0), leg_l=(16, 5, 0), root=(-.025,))
def state(t): return hg.at(t, (3, hg.smooth, dict(arm_r=(50, 12, -8), head_up=-14, head=(-8, 0, 0), **FEET)), (5, hg.smooth, dict(arm_r=(52, 12, -8), head_up=-12, head=(-8, 0, 0), **FEET)), (13, hg.smooth, dict(arm_r=(116, 12, -8), head_up=52, head=(12, 0, 0), **FEET)), (15, hg.smooth, dict(arm_r=(122, 12, -8), head_up=60, head=(14, 0, 0), **FEET)),
    (26, hg.smooth, dict(arm_r=(94, 12, -8), head_up=62, **FEET)), (46, hg.smooth, dict(arm_r=(94, 12, -8), head_up=64, **FEET)), (58, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
