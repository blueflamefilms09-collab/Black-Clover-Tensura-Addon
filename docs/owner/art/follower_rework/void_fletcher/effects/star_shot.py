"""Star Shot (line, 34 ticks, lands at 9): two fingers pick a star out of the lining of her cloak, lay it on the string, a short quick draw, the shot at 8. The magic itself is FletcherMoves.shot"""
from fletch import *
DURATION = 34
def more(t): h = span(t, 0, 2, 3, 6); p = span(t, 8, 9, 11, 19); return {"cloak": (16 * h - 20 * p, 0, -10 * h), "hair": (-16 * p, 0, 0), "locks": (-9 * p, 0, 0), "peak": (-9 * p, 0, 0), "skirt": (-9 * p, 0, 0)}
pose, turns = act("star_shot", ((0, R, 0, 0), (2, ("hand", (-34, 34, 0), (8, 14, 0)), 0, 0), (3, ("hand", (-30, 40, 0), (8, 14, 0)), 0, 0), (5, ("aim", 0, 0), 0, 0), (7.5, ("aim", 1, 0), 1, 0), (8, ("aim", 1, 0), 1, 0), (9, ("aim", 1, 0, (60, 60, 0)), 0, 0), (13, ("aim", .9, 0, (74, 62, 0)), 0, 0), (19, ("aim", .6, 0, FREE), 0, 0), (28, R, 0, 0), (34, R, 0, 0)), (8,), DURATION, more)
def effect(m, t): pass
