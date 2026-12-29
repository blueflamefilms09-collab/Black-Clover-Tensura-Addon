"""Red Poker: in the hand the hammer turns into the long poker; the arm goes far back, waits for the heat, and stabs. HearthguardMoves.poker knows the same moments of the arm. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 32
HIDE = lambda t: ("weapon",) if 2 <= t <= 26 else ()
BACK = dict(leg_r=(-26, 4, 0), leg_l=(20, 4, 0), root=(-.06,), arm_l=(70, 4, -34)); STAB = dict(leg_r=(28, 4, 0), leg_l=(-28, 4, 0), root=(-.09,), arm_l=(40, 10, -46), head=(-2, 0, 0))
def state(t): return hg.at(t, (2, hg.smooth, dict(arm_r=(70, 2, 4), head_up=110)), (6, hg.smooth, dict(arm_r=(-24, 4, 0), **BACK)), (7.4, hg.smooth, dict(arm_r=(-30, 4, 0), **BACK)), (9, hg.snap, dict(arm_r=(84, 2, 4), **STAB)), (19, hg.smooth, dict(arm_r=(80, 2, 4), **STAB)), (26, hg.smooth, dict(arm_r=(70, 2, 6), head_up=100)), (31, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
