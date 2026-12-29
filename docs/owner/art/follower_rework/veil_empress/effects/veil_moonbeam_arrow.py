"""Moonbeam Arrow (line, 40 ticks, lands at 12): the moon lies in a sake cup on her palm; she draws it out onto the string, loosed at 10. The magic itself is VeilAMoves.moonbeam"""
from va import *
DURATION = 40
def more(t): p = span(t, 10, 11, 13, 21); return {"hair": (-15 * p, 0, 0), "locks": (0, 0, -7 * p), "veil": (-28 * p, 0, 0), "skirt": (-7 * p, 0, 0), "train": (-10 * p, 0, 0), "sleeve": (-16 * p, 0, 0)}
pose, turns = act("veil_moonbeam_arrow", ((0, R, 0, 0), (2.5, ("hand", (74, 22, 0), (16, 14, 0), None, 14), 0, 0), (4, ("hand", (84, 18, 0), (12, 12, 0), None, 20), 0, 0), (6.5, ("aim", 0, 0), 0, 0), (9.6, ("aim", 1, 0), 1, 0), (10, ("aim", 1, 0), 1, 0), (11, ("aim", 1, 0, (60, 60, 0)), 0, 0), (15, ("aim", .95, 0, (74, 62, 0)), 0, 0), (23, ("aim", .6, 0, FREE), 0, 0), (33, R, 0, 0), (40, R, 0, 0)), (10,), DURATION, more)
def effect(m, t): pass
