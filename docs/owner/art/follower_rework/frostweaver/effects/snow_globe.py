"""Snow Globe: the loom goes into light, the left hand opens and holds the little globe up to look at it, then lobs it over; the right one shows the way. It comes back when both hands are home. Only the body is baked here; the rest is FrostweaverMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
DURATION = 62
HIDE = lambda t: ("weapon",) if 1 <= t <= 25 else ()
def state(t):
    s = fw.at(t, (4, fw.smooth, dict(arm_l=(70, -4, -6), arm_r=(24, 10, 0), head=(12, 0, 8), up=0)), (6.5, fw.smooth, dict(arm_l=(62, -4, -6), arm_r=(26, 12, 0), head=(12, 0, 8), root=(-.02,))), (9, fw.snap, dict(arm_l=(128, 6, 0), arm_r=(40, 14, 0), head=(-10, 0, 0), leg_r=(12, 2, 0), leg_l=(-14, 2, 0))),
              (14, fw.smooth, dict(arm_l=(88, 10, 0), arm_r=(60, 14, 0), head=(-6, 0, 0), leg_r=(8, 2, 0), leg_l=(-8, 2, 0))), (22, fw.smooth, {}), (24, fw.smooth, {}), (30, fw.smooth, dict(up=16, head=(-6, 0, 6))), (37, fw.smooth, dict(up=-3, head=(3, 0, -4))), (46, fw.smooth, {}))
    return s
pose = lambda t: fw.pose(state(t))
def effect(m, t): pass
