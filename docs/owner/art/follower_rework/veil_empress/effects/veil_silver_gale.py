"""Silver Gale (cone, 48 ticks, lands at 15): she lifts both arms to the rail, pulls the curtain apart with a wide sweep and at 14 throws both hands forward with the wind; she leans into it, then draws the curtain shut. The magic itself is VeilBMoves.gale"""
from vb import *
DURATION = 48
def more(t):
    g = span(t, 13, 16, 34, 42); f = math.sin(t * 1.1) * g; return {"veil": (34 * g + 5 * f, 0, 6 * f), "hair": (24 * g + 4 * f, 0, 4 * f), "locks": (16 * g, 0, 3 * f), "pearls": (14 * g, 0, 4 * f), "sleeve": (20 * g + 5 * f, 0, 0), "skirt": (8 * g, 0, 0), "train": (-6 * g, 0, 4 * f), "belt": (10 * g + 3 * f, 0, 0)}
LEAN_ = ((26, 4, 0), (-22, 4, 0))
pose, turns = act("veil_silver_gale", ((0, R, 0, 0), (4, ("hand", (172, -6, 0), (-22, 0, 0), None, 0, (150, 6, 0), .1), 0, 0), (7, ("hand", (174, -8, 0), (-22, 0, 0), None, 0, (152, 4, 0), .1), 0, 0), (12, ("hand", (128, 74, 0), (-10, 0, 0), None, 0, (110, 66, 0), .5), 0, 0), (15, ("hand", (86, 14, 0), (6, 0, 0), LEAN_, 0, (74, 16, 0), .2), 0, 0), (30, ("hand", (90, 18, 0), (4, 0, 0), LEAN_, 0, (76, 20, 0), .2), 0, 0), (35, ("hand", (108, 66, 0), (-4, 0, 0), None, 0, (90, 56, 0), .4), 0, 0), (41, ("hand", (80, -20, 0), (6, 0, 0), None, 0, (50, 6, 0), .1), 0, 0), (47, R, 0, 0), (48, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
