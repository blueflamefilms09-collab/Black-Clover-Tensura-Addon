"""Open the Grate: feet set, the shield is brought square in front of them; twice it is drawn in while the hearth breathes (the two wings of the grate swing open meanwhile), then they push it forward and the fire goes out. Only the body is baked here; the rest is HearthguardMoves.java."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hg
DURATION = 36
HIDE = lambda t: ("weapon_turn",) if 1 <= t <= 29 else ()      # the grate of the shield itself: its two swinging wings are drawn by HearthguardMoves
FEET = dict(leg_r=(-22, 6, 0), leg_l=(22, 6, 0), root=(-.05,), arm_r=(46, 24, -24), head_up=70)
IN = dict(arm_l=(76, 0, 6), yaw=-10, lean=-8, head=(6, 0, 0), **FEET); OUT = dict(arm_l=(82, 0, 10), yaw=-10, lean=-2, **FEET)
def state(t): return hg.at(t, (2.5, hg.smooth, OUT), (4.5, hg.smooth, IN), (6, hg.smooth, OUT), (8.2, hg.smooth, {**IN, "arm_l": (72, 0, 4), "lean": -14, "head": (10, 0, 0)}), (9.6, hg.snap, dict(arm_l=(92, 0, 14), yaw=-10, lean=-10, head=(-4, 0, 0), **FEET)),
    (12, hg.smooth, dict(arm_l=(86, 0, 12), yaw=-10, lean=-14, head=(4, 0, 0), **FEET)), (20, hg.smooth, dict(arm_l=(88, 0, 12), yaw=-10, lean=-12, head=(2, 0, 0), **FEET)), (26, hg.smooth, dict(arm_l=(84, 0, 6), yaw=-10, lean=-4, **FEET)), (35, hg.smooth, {}))
pose = lambda t: hg.pose(state(t)); turns = lambda t: hg.turns(state(t))
def effect(m, t): pass
