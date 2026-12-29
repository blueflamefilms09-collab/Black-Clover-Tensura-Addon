"""Star-Eater Arrow (line, ultimate, 88 ticks, lands at 34): she lays an empty hand on the string and draws the fish out of the night bone by bone, leans back against its weight, holds one breath while it stares at the small sun, lets go at 32; the shot throws her cloak forward and she follows it with the bow. The magic itself is FletcherMoves.eater"""
from fletch import *
DURATION = 88
def more(t): p = span(t, 32, 34, 38, 52); q = span(t, 14, 28, 31, 33); w = math.sin(t * .8) * .2; return {"cloak": (-30 * p + 12 * q * (1 + w), 0, 0), "hair": (-24 * p + 10 * q, 0, 0), "locks": (-16 * p, 0, 0), "peak": (-16 * p + 6 * q, 0, 0), "skirt": (-16 * p + 6 * q, 0, 0), "drape": (-10 * p, 0, 0), "quiver": (0, 0, 6 * q)}
pose, turns = act("star_eater_arrow", ((0, R, 0, 0), (7, ("aim", 0, 0), 0, 0), (10, ("aim", 0, 0), 0, 0), (28, ("aim", 1, 0), 1, 0), (32, ("aim", 1, 0), 1, 0), (33, ("aim", 1, 0, (60, 60, 0)), 0, 0), (38, ("aim", .9, 0, (70, 66, 0)), 0, 0), (52, ("aim", .7, 0, (66, 58, 0)), 0, 0), (68, R, 0, 0), (88, R, 0, 0)), (32,), DURATION, more)
def effect(m, t): pass
