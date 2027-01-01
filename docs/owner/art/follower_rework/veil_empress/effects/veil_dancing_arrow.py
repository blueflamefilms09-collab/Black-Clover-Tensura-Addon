"""Dancing Arrow (volley, 56 ticks, lands at 14, 21, 28 and 34): she holds the arrow up before her face, ties its skirt and kisses it, nocks and shoots it at 10; then she lowers the bow and beats the time with her free hand; when the dancer curtsies she curtsies too. The magic itself is VeilBMoves.dance"""
from vb import *
DURATION = 56
FOES = [(0., 8.), (3., 10.), (-2.6, 11.), (1.2, 5.5)]
def more(t):
    p = span(t, 10, 11, 13, 22); d = sum(span(t, a - 2, a, a, a + 3) for a in (14, 21, 28, 34)); return {"veil": (-12 * p - 3 * d, 0, 0), "hair": (-11 * p - 3 * d, 0, 0), "locks": (-6 * p, 0, 0), "sleeve": (-6 * p - 4 * d, 0, 0), "train": (7 * p, 0, 0), "pearls": (-6 * p, 0, 0)}
KISS = ("hand", (112, -22, 0), (8, 0, 0)); UP = ("hand", (112, 20, 0), (-6, 0, 0)); DOWN = ("hand", (84, 26, 0), (2, 0, 0))
pose, turns = act("veil_dancing_arrow", ((0, R, 0, 0), (2.5, KISS, 0, 0), (5, KISS, 0, 0), (7, ("aim", 0, 0), 0, 0), (9, ("aim", 1, 0), 0, 0), (10, ("aim", 1, 0), 0, 0), (10.8, ("aim", 1, 0, (60, 60, 0)), 0, 0), (13, ("aim", .9, 0, (66, 62, 0)), 0, 0), (17.5, UP, 0, 0), (21, DOWN, 0, 0), (24.5, UP, 0, 0), (28, DOWN, 0, 0), (31, UP, 0, 0), (34, DOWN, 0, 0), (40, ("hand", (40, -34, 0), (26, 0, 0), ((18, 0, 0), (-16, 0, 0))), 0, 0), (46, ("hand", (40, -34, 0), (26, 0, 0), ((18, 0, 0), (-16, 0, 0))), 0, 0), (54, R, 0, 0), (56, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
