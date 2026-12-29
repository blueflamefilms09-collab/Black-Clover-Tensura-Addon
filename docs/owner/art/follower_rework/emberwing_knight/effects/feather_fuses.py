"""Feather Fuses: the wings spread and four feathers stand up over the shoulders; the blade rises with them and points at the foes when they glide off. The wings are drawn by EmberwingMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ew
DURATION, FOES, HIDE = 44, [(-4.4, 11.5), (-1.4, 13.5), (1.8, 12.), (4.6, 10.5)], (1, 43, ("wing",))
def state(t): return ew.at(t, (5, ew.smooth, dict(arm_r=(-14, 34, -10), arm_l=(20, 44, 0), up=-34, out=54, head=(6, 0, 0), leg_r=(-10, 4, 0), leg_l=(10, 4, 0), scarf=-6)), (9, ew.smooth, dict(arm_r=(140, 22, 0), arm_l=(-26, 34, 0), up=78, out=20, head=(-2, 0, 0), body=(4, 0, 0), leg_r=(-14, 4, 0), leg_l=(12, 4, 0), scarf=-8)),
    (11.6, ew.snap, dict(arm_r=(84, 6, 0), arm_l=(-34, 32, 0), up=2, out=0, body=(-9, 0, 0), leg_r=(20, 4, 0), leg_l=(-22, 4, 0), root=(-.07,), scarf=18)), (19, ew.smooth, dict(arm_r=(80, 6, 0), arm_l=(-28, 30, 0), up=-2, out=0, body=(-7, 0, 0), leg_r=(18, 4, 0), leg_l=(-20, 4, 0), root=(-.06,), scarf=4)), (34, ew.smooth, {}))
pose = lambda t: ew.pose(state(t)); turns = lambda t: ew.turns(state(t))
def effect(m, t): pass
