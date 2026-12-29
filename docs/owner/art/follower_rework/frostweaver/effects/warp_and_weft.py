"""Warp and Weft: the loom is drawn slowly up as the threads rise, held while the cloth closes, and torn down in one stroke. Both arms move as one. Only the body is baked here; the rest is FrostweaverMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
DURATION = 46
def state(t):
    s = fw.at(t, (3, fw.smooth, dict(up=-10, head=(10, 0, 0))), (11, fw.smooth, dict(up=40, head=(-10, 0, 0), root=(.02,))), (17, fw.smooth, dict(up=46, head=(-12, 0, 0), body=(-3, 0, 0), root=(.03,))), (21, fw.snap, dict(up=-18, head=(12, 0, 0), body=(6, 0, 0), leg_r=(-16, 2, 0), leg_l=(14, 2, 0), root=(-.05,))), (26, fw.smooth, dict(up=-14, head=(8, 0, 0), body=(4, 0, 0), leg_r=(-14, 2, 0), leg_l=(12, 2, 0), root=(-.04,))), (38, fw.smooth, {}))
    return s
pose = lambda t: fw.pose(state(t))
def effect(m, t): pass
