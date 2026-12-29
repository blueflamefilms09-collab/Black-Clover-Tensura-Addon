"""Coal Scuttle: the scuttle hangs on the shaft of the hammer; they let it swing back and fling it forward and up. HearthguardMoves.coals knows the same moments of arm and hammer. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 40
def state(t): return hg.at(t, (3, hg.smooth, dict(arm_r=(66, 6, -4), head_up=24)), (6, hg.smooth, dict(arm_r=(38, 8, -6), head_up=4, leg_r=(-18, 4, 0), leg_l=(14, 4, 0), root=(-.03,))), (8, hg.snap, dict(arm_r=(104, 4, 2), head_up=58, leg_r=(16, 4, 0), leg_l=(-18, 4, 0), root=(-.03,), head=(8, 0, 0))),
    (11, hg.smooth, dict(arm_r=(112, 4, 2), head_up=64, leg_r=(14, 4, 0), leg_l=(-14, 4, 0), root=(-.02,), head=(8, 0, 0))), (18, hg.smooth, dict(arm_r=(84, 5, 0), head_up=36)), (24, hg.smooth, dict(arm_r=(84, 5, 0), head_up=40)), (36, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
