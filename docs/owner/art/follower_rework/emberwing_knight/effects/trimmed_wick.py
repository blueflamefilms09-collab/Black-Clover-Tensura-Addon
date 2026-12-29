"""Trimmed Wick: the blade is held across the chest, two fingers of the left hand run up it from the guard to the point; a wind-up to their right, one wide cut from right to left, and slowly back.
The wings are their own. While the fire is pinched down the sword is drawn by EmberwingMoves.java (EmberwingModels.HILT)."""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ew
import numpy as np
DURATION = 34; HIDE = lambda t: ("weapon",) if 3 <= t <= 29 else ()
HOLD = dict(arm_r=(52, 8, 10), up=22, out=-62, head=(-10, 0, 0))
def state(t):
    s = ew.at(t, (3, ew.smooth, HOLD), (7.4, ew.smooth, dict(HOLD, arm_r=(56, 12, 10), up=26, out=-56)), (9.6, ew.smooth, dict(arm_r=(48, 62, 0), arm_l=(20, 40, 0), up=12, out=104, body=(-4, 0, 0), leg_r=(-18, 5, 0), leg_l=(16, 5, 0), root=(-.06,), scarf=-8)),
        (12.2, ew.late, dict(arm_r=(72, -26, 0), arm_l=(-24, 36, 0), up=0, out=-88, body=(-12, 0, 0), leg_r=(24, 5, 0), leg_l=(-26, 5, 0), root=(-.12,), scarf=22)), (19, ew.smooth, dict(arm_r=(66, -26, 0), arm_l=(-18, 32, 0), up=-6, out=-98, body=(-10, 0, 0), leg_r=(22, 5, 0), leg_l=(-24, 5, 0), root=(-.10,), scarf=8)), (31, ew.smooth, {}))
    k = min(ew.smooth(t / 2.6), 1 - ew.smooth((t - 7.8) / 1.6))
    if k > 0:
        f, d, _ = ew.world(s); p = f + d * (.34 + 1.2 * ew.smooth((t - 3) / 4.8)); a = ew.reach(*p); s["arm_l"] = tuple(x + (y - x) * k for x, y in zip(s["arm_l"], a))
    return s
pose = lambda t: ew.pose(state(t)); turns = lambda t: ew.turns(state(t))
def effect(m, t): pass
