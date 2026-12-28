"""Running Stitch: the loom goes up while the thread is pulled out of it, is thrust forward with a step, and is torn back when the seam is drawn tight. Both arms move as one (`up`, the same numbers as STITCH_UP in the Java file). Only the body is baked here; the rest is FrostweaverMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
DURATION = 36
def state(t):
    s = fw.at(t, (6, fw.smooth, dict(up=20, head=(-6, 0, 0), leg_r=(6, 2, 0), leg_l=(-6, 2, 0))), (9, fw.snap, dict(up=2, head=(4, 0, 0), leg_r=(-20, 2, 0), leg_l=(20, 2, 0), body=(3, 0, 0), root=(-.05,))), (15, fw.smooth, dict(up=2, head=(4, 0, 0), leg_r=(-18, 2, 0), leg_l=(18, 2, 0), body=(3, 0, 0), root=(-.05,))),
              (19, fw.snap, dict(up=26, head=(-8, 0, 0), leg_r=(14, 2, 0), leg_l=(-14, 2, 0), body=(-3, 0, 0), root=(-.02,))), (22, fw.smooth, dict(up=20, head=(-4, 0, 0), leg_r=(10, 2, 0), leg_l=(-10, 2, 0))), (32, fw.smooth, {}))
    return s
pose = lambda t: fw.pose(state(t))
def effect(m, t): pass
