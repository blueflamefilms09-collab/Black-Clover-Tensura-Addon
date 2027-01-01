"""Lantern of Wings: they draw themselves in, blade upright before the chest, while the wings close round them; then both arms and the wings go open. The wings are drawn by EmberwingMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ew
DURATION, HIDE = 50, (1, 49, ("wing",))
IN = dict(arm_r=(56, -12, 0), arm_l=(58, -14, 0), up=84, out=0, head=(-14, 0, 0), leg_r=(-4, 2, 0), leg_l=(4, 2, 0))
def state(t): return ew.at(t, (4, ew.smooth, dict(arm_r=(20, 44, 0), arm_l=(10, 52, 0), up=30, out=40, head=(8, 0, 0), scarf=-6)), (11, ew.smooth, IN), (38, ew.smooth, dict(IN, arm_r=(58, -12, 0), head=(-8, 0, 0))), (40, ew.smooth, dict(IN, body=(-6, 0, 0), head=(-18, 0, 0), root=(-.06,))),
    (43, ew.late, dict(arm_r=(24, 64, 0), arm_l=(16, 66, 0), up=22, out=58, head=(12, 0, 0), body=(5, 0, 0), leg_r=(-10, 5, 0), leg_l=(10, 5, 0), scarf=14)), (49, ew.smooth, {}))
pose = lambda t: ew.pose(state(t)); turns = lambda t: ew.turns(state(t))
def effect(m, t): pass
