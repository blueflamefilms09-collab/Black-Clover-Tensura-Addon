"""Open the Grate: feet set, the shield swings in from the side and stands in front of them while the hearth breathes out, the kick of it pushes the arm back a little. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 36
FEET = dict(leg_r=(-22, 6, 0), leg_l=(22, 6, 0), root=(-.06,))
def state(t): return hg.at(t, (4, hg.smooth, dict(arm_l=(34, 12, -52), yaw=38, roll=-20, arm_r=(80, 6, 6), head_up=158, head=(0, 0, 0), **FEET)), (9, hg.snap, dict(arm_l=(74, 0, 22), yaw=0, lean=-14, arm_r=(70, 14, -6), head_up=140, **FEET)), (12, hg.smooth, dict(arm_l=(68, 0, 20), yaw=0, lean=-18, arm_r=(70, 14, -6), head_up=140, **FEET)),
    (24, hg.smooth, dict(arm_l=(72, 0, 20), yaw=0, lean=-14, arm_r=(72, 12, -4), head_up=142, **FEET)), (35, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
