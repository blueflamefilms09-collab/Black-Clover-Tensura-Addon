"""Rose Thorn Snare (line, 52 ticks, lands at 15): a green cane with a closed bud on the string, loosed at 9; then her free hand closes and draws the canes tight. The magic itself is VeilAMoves.snare"""
from va import *
DURATION = 52
def more(t): p = span(t, 9, 10, 12, 20); q = span(t, 14, 16, 20, 30); return {"hair": (-13 * p, 0, 0), "locks": (0, 0, -6 * p), "veil": (-24 * p, 0, 0), "skirt": (-6 * p, 0, 0), "train": (-9 * p, 0, 0), "sleeve": (-14 * p + 10 * q, 0, 0)}
pose, turns = act("veil_rose_thorn_snare", ((0, R, 0, 0), (3, ("aim", 0, 0), 0, 0), (8.4, ("aim", 1, 0), 1, 0), (9, ("aim", 1, 0), 1, 0), (10, ("aim", 1, 0, (60, 60, 0)), 0, 0), (13, ("aim", .9, 0, (96, 44, 0)), 0, 0), (16, ("aim", .8, 0, (58, 14, 0)), 0, 0), (30, ("aim", .7, 0, (56, 12, 0)), 0, 0), (36, ("aim", .5, 0, FREE), 0, 0), (45, R, 0, 0), (52, R, 0, 0)), (9,), DURATION, more)
def effect(m, t): pass
