"""Red Poker: in the hand the hammer turns into the long poker; the shield is turned to them and the point is put into its fire until it glows, then the arm goes far back and stabs. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 32
HIDE = lambda t: (("weapon",) if 1.2 <= t <= 26 else ()) + (("weapon_turn",) if 2 <= t <= 7 else ())
FEET = dict(leg_r=(-14, 6, 0), leg_l=(14, 6, 0), root=(-.03,)); FIRE = dict(arm_l=(80, 0, -18), yaw=-58, lean=-6, head=(-10, -10, 0), **FEET)
BACK = dict(leg_r=(-26, 4, 0), leg_l=(20, 4, 0), root=(-.06,), arm_l=(80, 4, -34)); STAB = dict(leg_r=(28, 4, 0), leg_l=(-28, 4, 0), root=(-.09,), arm_l=(74, 10, -46), head=(-2, 0, 0))
def state(t): return hg.at(t, (2.2, hg.smooth, dict(arm_r=(58, 34, -26), head_up=30, **FIRE)), (4.4, hg.smooth, dict(arm_r=(62, 26, -20), head_up=30, **FIRE)), (6.4, hg.smooth, dict(arm_r=(60, 30, -22), head_up=30, **FIRE)), (7.8, hg.smooth, dict(arm_r=(-26, 8, 16), **BACK)), (9, hg.snap, dict(arm_r=(84, 6, 2), **STAB)),
    (19, hg.smooth, dict(arm_r=(80, 6, 2), **STAB)), (26, hg.smooth, dict(arm_r=(66, 14, -12), head_up=86)), (31, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
