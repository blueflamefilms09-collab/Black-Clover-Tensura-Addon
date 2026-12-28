"""Falling Embers: a dip, then two beats of the burning wings carry them up; they hang there, the blade lifted high, turn it point down and give their wings away: these dive as a star. They drop back on one knee themselves, blade in the ground, and rise while the wings grow again.
The burning wings are drawn by EmberwingMoves.java, so the worn ones are away; the blade is their own."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ew
DURATION, HIDE = 76, (1, 75, ("wing",))
AIR = dict(leg_r=(-22, 4, 0), leg_l=(16, 4, 0)); KNEEL = dict(leg_r=(-30, 5, 0), leg_l=(28, 5, 0), root=(-.10,), body=(-7, 0, 0))
def state(t): return ew.at(t, (4, ew.smooth, dict(root=(-.09,), leg_r=(-14, 6, 0), leg_l=(16, 6, 0), body=(-7, 0, 0), arm_r=(-20, 26, -20), arm_l=(-24, 22, 0), head=(-10, 0, 0), up=-30, out=70)),
    (7.5, ew.late, dict(root=(1.9,), arm_r=(6, 26, -10), arm_l=(-10, 34, 0), up=-50, out=40, head=(14, 0, 0), scarf=-10, **AIR)), (10, ew.smooth, dict(root=(2.5,), arm_r=(20, 28, -10), arm_l=(-4, 44, 0), up=-20, out=40, head=(14, 0, 0), scarf=8, **AIR)),
    (15.5, ew.late, dict(root=(4.7,), arm_r=(150, 18, 0), arm_l=(20, 60, 0), up=74, out=20, head=(6, 0, 0), body=(5, 0, 0), scarf=-6, **AIR)), (20.5, ew.smooth, dict(root=(4.9,), arm_r=(158, 16, 0), arm_l=(30, 62, 0), up=82, out=0, head=(-14, 0, 0), body=(6, 0, 0), scarf=6, **AIR)),
    (24.5, ew.snap, dict(root=(4.6,), arm_r=(74, 6, 14), arm_l=(66, 6, 0), up=-34, out=-4, head=(-24, 0, 0), body=(-6, 0, 0), scarf=24, **AIR)), (28, ew.snap, dict(arm_r=(50, 4, 8), arm_l=(20, 30, 0), up=-64, out=8, head=(-18, 0, 0), **KNEEL)),
    (46, ew.smooth, dict(arm_r=(50, 4, 8), arm_l=(20, 30, 0), up=-64, out=8, head=(2, 0, 0), **KNEEL)), (60, ew.smooth, dict(arm_r=(10, 20, -10), arm_l=(-6, 18, 0), head=(8, 0, 0), up=-30, out=30)), (74, ew.smooth, {}))
pose = lambda t: ew.pose(state(t)); turns = lambda t: ew.turns(state(t))
def effect(m, t): pass
