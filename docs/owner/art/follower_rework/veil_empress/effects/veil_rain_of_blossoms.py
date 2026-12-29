"""Rain of Blossoms (burst, 62 ticks, lands at 20, 32 and 44): she swings the mallet once against the gong at her left, then calls the bough with the open hand and shakes it three times with the wrist; at 50 she blows the cover away with one sweep of the arm. The magic itself is VeilBMoves.bough"""
from vb import *
DURATION = 62
def more(t):
    p = span(t, 49, 52, 54, 60); s = sum(span(t, a - 1, a, a + 1, a + 5) for a in (14, 26, 38)); return {"veil": (-8 * s - 12 * p, 0, 0), "hair": (-6 * s - 12 * p, 0, 0), "sleeve": (-9 * s, 0, 8 * p), "train": (6 * s + 8 * p, 0, 0), "pearls": (-4 * s, 0, 0)}
CALL = ("hand", (150, 8, 0), (-16, 0, 0)); SHAKE = ("hand", (120, 14, 0), (-6, 0, 0))
pose, turns = act("veil_rain_of_blossoms", ((0, R, 0, 0), (4, ("hand", (96, -30, 0), (4, 14, 0), None, 0), 0, 0), (7, ("hand", (84, 34, 0), (4, 24, 0), None, 8), 0, 0), (9, ("hand", (84, 20, 0), (0, 18, 0), None, 4), 0, 0), (12.5, CALL, 0, 0), (14.5, SHAKE, 0, 0), (18, CALL, 0, 0), (24.5, CALL, 0, 0), (26.5, SHAKE, 0, 0), (30, CALL, 0, 0), (36.5, CALL, 0, 0), (38.5, SHAKE, 0, 0), (43, CALL, 0, 0), (48, ("hand", (88, -48, 0), (0, -10, 0)), 0, 0), (52, ("hand", (88, 70, 0), (0, 16, 0), None, 10), 0, 0), (55, ("hand", (76, 66, 0), (0, 12, 0), None, 6), 0, 0), (61, R, 0, 0), (62, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
