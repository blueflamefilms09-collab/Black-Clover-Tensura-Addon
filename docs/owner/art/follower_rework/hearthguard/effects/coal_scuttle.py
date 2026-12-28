"""Coal Scuttle: the scuttle hangs on the shaft of the hammer and is held out while the coals in it hop and catch fire; they let it swing back and fling it forward and up. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 40
def state(t):
    s = hg.at(t, (2, hg.smooth, dict(arm_r=(66, 10, -8), head_up=18, head=(-4, 0, 0))), (5, hg.smooth, dict(arm_r=(68, 10, -8), head_up=20, head=(-4, 0, 0))), (6.6, hg.smooth, dict(arm_r=(40, 12, -10), head_up=6, leg_r=(-18, 4, 0), leg_l=(14, 4, 0), root=(-.03,))), (8, hg.snap, dict(arm_r=(104, 8, -4), head_up=58, leg_r=(16, 4, 0), leg_l=(-18, 4, 0), root=(-.03,), head=(8, 0, 0))),
    (11, hg.smooth, dict(arm_r=(112, 8, -4), head_up=64, leg_r=(14, 4, 0), leg_l=(-14, 4, 0), root=(-.02,), head=(8, 0, 0))), (18, hg.smooth, dict(arm_r=(80, 10, -8), head_up=36)), (24, hg.smooth, dict(arm_r=(78, 10, -8), head_up=40)), (36, hg.smooth, {}))
    return s
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
