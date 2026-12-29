"""Singularity Arrow (pull, 56 ticks, lands at 18): a careful draw with the bottle on the arrow, a lobbed shot at 12, then she braces against the pull with a hand before her face; two fingers snap the stopper back on at 42. The magic itself is FletcherMoves.bottle"""
from fletch import *
DURATION = 56
UP = 14
def more(t): p = span(t, 17, 21, 36, 42); f = p * (.8 + .2 * math.sin(t * 1.1)); k = span(t, 12, 13, 14, 18); return {"cloak": (-26 * f - 14 * k, 0, 5 * f), "hair": (-22 * f - 10 * k, 0, 0), "locks": (-14 * f, 0, 0), "peak": (-14 * f, 0, 0), "skirt": (-14 * f, 0, 0), "drape": (-8 * f, 0, 0)}
GUARD = (112, -20, 0); SNAP = (92, 14, 0)
pose, turns = act("singularity_arrow", ((0, R, 0, 0), (4, ("aim", 0, UP), 0, 0), (10.5, ("aim", 1, UP), 1, 0), (12, ("aim", 1, UP), 1, 0), (13, ("aim", 1, UP, (60, 60, 0)), 0, 0), (18, ("aim", .4, 0, GUARD), 0, 0), (36, ("aim", .4, 0, GUARD), 0, 0), (40, ("aim", .4, 0, (104, 40, 0)), 0, 0), (42, ("aim", .4, 0, SNAP), 0, 0), (45, ("aim", .4, 0, SNAP), 0, 0), (54, R, 0, 0), (56, R, 0, 0)), (12,), DURATION, more)
def effect(m, t): pass
