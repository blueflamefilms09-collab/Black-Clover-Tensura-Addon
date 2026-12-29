"""Cross-Stitch: the loom goes into threads, a cat's cradle between the fingers of both hands; they pull it wide, throw both arms apart, and close the fists to pull the stitches tight. Only the body is baked here; the rest is FrostweaverMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
DURATION = 38
HIDE = lambda t: ("weapon",) if 1 <= t <= 31 else ()
FOES = [(-2.6, 0, 9.), (.2, 0, 7.), (2.6, 0, 10.)]
def state(t):
    s = fw.at(t, (3, fw.smooth, dict(arm_r=(74, -8, 20), arm_l=(74, -8, 20), head=(10, 0, 0))), (9, fw.smooth, dict(arm_r=(82, 6, 4), arm_l=(82, 6, 4), head=(6, 0, 0))), (11, fw.smooth, dict(arm_r=(84, 6, 4), arm_l=(84, 6, 4), head=(4, 0, 0))), (13, fw.snap, dict(arm_r=(96, 44, 0), arm_l=(96, 44, 0), head=(-4, 0, 0), leg_r=(-12, 2, 0), leg_l=(12, 2, 0), body=(2, 0, 0))),
              (17.5, fw.smooth, dict(arm_r=(88, 40, 0), arm_l=(88, 40, 0), leg_r=(-10, 2, 0), leg_l=(10, 2, 0))), (20, fw.snap, dict(arm_r=(62, -6, 18), arm_l=(62, -6, 18), head=(8, 0, 0), leg_r=(8, 2, 0), leg_l=(-8, 2, 0), body=(-3, 0, 0))), (24, fw.smooth, dict(arm_r=(60, -4, 16), arm_l=(60, -4, 16), head=(6, 0, 0))), (31, fw.smooth, {}))
    return s
pose = lambda t: fw.pose(state(t))
def effect(m, t): pass
