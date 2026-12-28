"""Frost Shawl: the loom is lifted and the cloth grows under it row by row, the head follows the shuttle; one swing, and it lies round the shoulders; at the end the arms go up and throw it open. Both arms move as one (`up`, the same numbers as SHAWL_UP in the Java file). Only the body is baked here; the rest is FrostweaverMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
DURATION = 50
import math
def state(t):
    s = fw.at(t, (3, fw.smooth, dict(up=24)), (9, fw.smooth, dict(up=30, head=(6, 0, 0))), (13, fw.snap, dict(up=6, head=(8, 0, 0), leg_r=(-6, 3, 0), leg_l=(6, 3, 0), root=(-.05,))), (18, fw.smooth, dict(up=10, head=(2, 0, 0))), (38, fw.smooth, dict(up=12, head=(-2, 0, 0))), (41, fw.snap, dict(up=30, head=(-12, 0, 0), body=(-3, 0, 0), root=(.03,))), (48, fw.smooth, {}))
    if t < 10: s['head'] = (s['head'][0], 14 * math.sin(t * math.pi / 2) * min(1, t / 3) * (1 - fw.smooth((t - 8) / 2)), 0)
    return s
pose = lambda t: fw.pose(state(t))
def effect(m, t): pass
