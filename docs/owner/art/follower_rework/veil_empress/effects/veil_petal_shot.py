"""Petal Shot (volley, 42 ticks, lands 14 to 20): a closed peony bud on the string, a quick draw, loosed at 8. The magic itself is VeilAMoves.petals"""
from va import *
DURATION = 42
FOES = [(-2.2, 8.4), (1.9, 7.2), (0.2, 10.4), (-0.6, 6.2)]
def more(t): p = span(t, 8, 9, 11, 20); h = span(t, 0, 3, 6, 8); return {"hair": (-14 * p, 0, 0), "locks": (0, 0, -6 * p), "veil": (-26 * p + 8 * h, 0, 0), "skirt": (-6 * p, 0, 0), "train": (-10 * p, 0, 0), "sleeve": (-16 * p, 0, 0)}
pose, turns = act("veil_petal_shot", ((0, R, 0, 0), (3, ("aim", 0, 0), 0, 0), (7.5, ("aim", 1, 0), 1, 0), (8, ("aim", 1, 0), 1, 0), (9, ("aim", 1, 0, (60, 60, 0)), 0, 0), (14, ("aim", .9, 0, (74, 62, 0)), 0, 0), (22, ("aim", .6, 0, FREE), 0, 0), (34, R, 0, 0), (42, R, 0, 0)), (8,), DURATION, more)
def effect(m, t): pass
