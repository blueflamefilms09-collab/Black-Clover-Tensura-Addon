"""Dark Star Arrow (line, 44 ticks, lands at 14): her free hand goes over the shoulder and into a hole in the air, up to the elbow; she hauls the obelisk out over her head like something heavy, lays it on the string, leans back and looses at 12. The bow kicks hard. The magic itself is FletcherMoves.obelisk"""
from fletch import *
DURATION = 44
def more(t): h = span(t, 2, 4, 6, 9); p = span(t, 12, 13.5, 17, 28); return {"cloak": (10 * h - 30 * p, 0, 0), "hair": (8 * h - 24 * p, 0, 0), "locks": (-14 * p, 0, 0), "peak": (-14 * p, 0, 0), "skirt": (-14 * p, 0, 0), "quiver": (0, 0, -10 * h)}
REACH = (196, 14, 0); HAUL = (172, 8, 0)
pose, turns = act("dark_star_arrow", ((0, R, 0, 0), (3, ("hand", REACH, (6, -10, 0)), 0, 0), (5, ("hand", (204, 14, 0), (10, -14, 0), None, 6), 0, 0), (7, ("aim", 0, 0, HAUL), 0, 0), (9, ("aim", 0, 0), 0, 0), (11, ("aim", 1, 0), 1, 0), (12, ("aim", 1, 0), 1, 0), (13, ("aim", 1, 0, (60, 60, 0)), 0, 0), (17, ("aim", .9, 0, (70, 66, 0)), 0, 0), (26, ("aim", .6, 0, FREE), 0, 0), (36, R, 0, 0), (44, R, 0, 0)), (12,), DURATION, more)
def effect(m, t): pass
