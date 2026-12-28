"""Ember Wake: a crouch while the wings lift, one beat down, then low along the ground, leaning far forward, the blade trailing. Drawn in the moving frame of the caster; the wings are drawn by EmberwingMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ew
DURATION, HIDE = 30, (1, 29, ("wing",))
FLY = dict(root=(.06,), body=(-36, 0, 0), arm_r=(-46, 22, 0), arm_l=(-54, 26, 0), leg_r=(-46, 4, 0), leg_l=(-30, 4, 0), head=(20, 0, 0), up=-6, out=158)
def state(t): return ew.at(t, (5, ew.smooth, dict(root=(-.20,), body=(-22, 0, 0), arm_r=(-22, 26, 0), arm_l=(30, 24, 0), leg_r=(-36, 6, 0), leg_l=(34, 6, 0), head=(10, 0, 0), up=-14, out=130, scarf=-6)), (8, ew.late, dict(FLY, scarf=40)), (14, ew.smooth, dict(FLY, body=(-32, 0, 0), scarf=30)),
    (17.5, ew.smooth, dict(root=(-.14,), body=(-8, 0, 0), arm_r=(-12, 34, 0), arm_l=(10, 44, 0), leg_r=(28, 6, 0), leg_l=(-30, 6, 0), up=-20, out=96, scarf=-14)), (29, ew.smooth, {}))
pose = lambda t: ew.pose(state(t)); turns = lambda t: ew.turns(state(t))
def effect(m, t): pass
