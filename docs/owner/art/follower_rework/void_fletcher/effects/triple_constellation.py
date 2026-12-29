"""Triple Constellation (volley, 50 ticks, lands at 16, 20 and 24): a finger writes three beasts into the air over her shoulder, star by star; she draws on them and looses at 12, they run with the arrow. While the thread is pulled tight she draws the free hand back to her side like a fisher. The magic itself is FletcherMoves.beasts"""
from fletch import *
DURATION = 50
FOES = [(-1.6, 8.6), (1.5, 7.4), (0.1, 10.0), (-0.4, 6.6)]
def more(t): p = span(t, 12, 13, 16, 24); q = span(t, 1, 4, 8, 11); return {"cloak": (-20 * p + 6 * q, 0, 0), "hair": (-16 * p, 0, 0), "locks": (-9 * p, 0, 0), "peak": (-8 * p, 0, 0), "skirt": (-8 * p, 0, 0), "quiver": (0, 0, 12 * q)}
pose, turns = act("triple_constellation", ((0, R, 0, 0), (2, ("hand", (150, 40, 0), (-14, 18, 0)), 0, 0), (4, ("hand", (166, 10, 0), (-16, 4, 0)), 0, 0), (6, ("hand", (150, -14, 0), (-12, -10, 0)), 0, 0), (8, ("aim", 0, 0), 0, 0), (11.5, ("aim", 1, 0), 1, 0), (12, ("aim", 1, 0), 1, 0), (13, ("aim", 1, 0, (60, 60, 0)), 0, 0), (18, ("aim", .8, 0, (96, 30, 0)), 0, 0), (23, ("aim", .7, 0, (96, 30, 0)), 0, 0), (27, ("aim", .5, 0, (34, 12, 0)), 0, 0), (33, ("aim", .5, 0, (34, 12, 0)), 0, 0), (43, R, 0, 0), (50, R, 0, 0)), (12,), DURATION, more)
def effect(m, t): pass
