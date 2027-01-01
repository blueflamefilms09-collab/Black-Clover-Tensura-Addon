"""Winter's Weave: they let go of the loom, both hands lift it into the sky, hold it there while it grows, and draw the net down over the spot; at the end it comes back between the hands. Only the body is baked here; the rest is FrostweaverMoves.java (it knows ARMS)."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
DURATION = 78
HIDE = lambda t: ("weapon",) if 3 <= t <= 71 else ()
def state(t):
    s = fw.at(t, (3, fw.smooth, dict(up=-7, head=(8, 0, 0))), (9, fw.smooth, dict(arm_r=(138, 20, 0), arm_l=(138, 20, 0), head=(-26, 0, 0), body=(-4, 0, 0), root=(.03,))), (21, fw.smooth, dict(arm_r=(146, 30, 0), arm_l=(146, 30, 0), head=(-28, 0, 0), body=(-5, 0, 0), root=(.04,))),
              (28, fw.snap, dict(arm_r=(58, 26, 8), arm_l=(58, 26, 8), head=(12, 0, 0), body=(5, 0, 0), leg_r=(-10, 2, 0), leg_l=(9, 2, 0), root=(-.03,))), (33, fw.smooth, dict(arm_r=(52, 24, 8), arm_l=(52, 24, 8), head=(10, 0, 0), body=(5, 0, 0), leg_r=(-10, 2, 0), leg_l=(9, 2, 0), root=(-.03,))),
              (52, fw.smooth, dict(arm_r=(48, 26, 8), arm_l=(48, 26, 8), head=(6, 0, 0), body=(3, 0, 0), leg_r=(-8, 2, 0), leg_l=(7, 2, 0), root=(-.02,))), (58, fw.smooth, dict(arm_r=(66, 34, 0), arm_l=(66, 34, 0), head=(-4, 0, 0))), (70, fw.smooth, {}))
    return s
pose = lambda t: fw.pose(state(t))
def effect(m, t): pass
