"""Pearl Mirror (guard, 56 ticks, lands at 14): she breathes on the air, wipes it with her sleeve, and with the wipe the mirror swings up; at the end a turn of her hand turns it round. The magic itself is VeilAMoves.mirror"""
from va import *
DURATION = 56
def more(t): w = span(t, 4, 7, 9, 14); p = span(t, 13, 15, 18, 28); q = span(t, 33, 37, 41, 48); return {"sleeve": (0, 0, 26 * w - 18 * q), "veil": (-18 * p, 0, 8 * w), "hair": (-9 * p, 0, 5 * w), "skirt": (-7 * p, 0, 0), "train": (-8 * p, 0, 0)}
pose, turns = act("veil_pearl_mirror", ((0, R, 0, 0), (3, ("hand", (128, -18, 0), (10, 8, 0)), 0, 0), (5, ("hand", (126, -20, 0), (14, 10, 0)), 0, 0), (9, ("hand", (96, 64, 0), (-6, 24, 0), ((0, 4, 0), (8, 4, 0)), 8), 0, 0), (13, ("hand", (104, 40, 0), (-8, 20, 0), ((0, 4, 0), (8, 4, 0)), 8), 0, 0), (15, ("hand", (86, 34, 0), (0, 18, 0), ((-14, 4, 0), (16, 4, 0)), 8), 0, 0),
                                              (30, ("hand", (84, 36, 0), (0, 14, 0), ((-10, 4, 0), (12, 4, 0)), 6), 0, 0), (36, ("hand", (92, 10, 0), (0, 22, 0), None, 4), 0, 0), (42, ("hand", (80, 66, 0), (0, 14, 0), None, 4), 0, 0), (50, R, 0, 0), (56, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
