"""Skater's Figure: knees bent while the ice spreads, then one long glide on the right foot, the left leg stretched out behind, the whole body leaning into the curve; at the end the skates are set across. Both arms keep the loom before them as one. Only the body is baked here; the rest is FrostweaverMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
DURATION = 30
def state(t):
    s = fw.at(t, (4, fw.smooth, dict(leg_r=(12, 3, 0), leg_l=(-14, 3, 0), root=(-.10,), head=(8, 0, 0), up=-6)), (8, fw.smooth, dict(leg_r=(10, 2, 0), leg_l=(-46, 4, 0), root=(-.03,), body=(10, 0, 0), head=(-8, 0, 0), up=8, yaw=16)), (12, fw.smooth, dict(leg_r=(12, 2, 0), leg_l=(-52, 6, 0), root=(-.03,), body=(12, 0, 0), head=(-8, 0, 0), up=10, yaw=-10)),
              (15, fw.snap, dict(leg_r=(18, 8, 0), leg_l=(-16, 14, 0), root=(-.10,), body=(-4, 0, 0), head=(4, 0, 0), up=-4, yaw=-48)), (19, fw.smooth, dict(leg_r=(14, 8, 0), leg_l=(-12, 12, 0), root=(-.07,), body=(-3, 0, 0), up=-2, yaw=-44)), (29, fw.smooth, {}))
    return s
pose = lambda t: fw.pose(state(t))
turns = lambda t: {"root": (0, state(t)["yaw"], 0)}
def effect(m, t): pass
