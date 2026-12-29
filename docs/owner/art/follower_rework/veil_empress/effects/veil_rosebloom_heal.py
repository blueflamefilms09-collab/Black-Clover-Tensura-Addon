"""Rosebloom Heal (heal, 58 ticks, lands at 18): she turns to the pot beside her, tips a small silver can, then lifts the open hand as the roses open. The magic itself is VeilAMoves.roses"""
from va import *
DURATION = 58
ALLIES = [(-2.4, 2.2), (2.7, 2.6), (-3.0, -1.6), (0.6, 4.0)]
def more(t): p = span(t, 16, 19, 30, 44); w = span(t, 1, 4, 8, 12); return {"sleeve": (0, 0, 14 * w + 8 * p), "veil": (-8 * p, 0, 0), "hair": (-5 * p, 0, 3 * w), "skirt": (-4 * p, 0, 0)}
pose, turns = act("veil_rosebloom_heal", ((0, R, 0, 0), (3, ("hand", (-8, 74, 0), (12, 44, 0), None, 22), 0, 0), (9, ("hand", (-4, 82, 0), (16, 48, 0), None, 24), 0, 0), (12, ("hand", (20, 62, 0), (0, 36, 0), None, 18), 0, 0), (17, ("hand", (120, 52, 0), (-14, 22, 0), None, 10), 0, 0), (34, ("hand", (112, 46, 0), (-10, 14, 0), None, 6), 0, 0), (44, ("hand", (52, 12, 0), (6, 4, 0), None, 2), 0, 0), (52, R, 0, 0), (58, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
