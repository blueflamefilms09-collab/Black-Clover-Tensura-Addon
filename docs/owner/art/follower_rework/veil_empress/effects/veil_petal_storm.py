"""Petal Storm (nova, 88 ticks, lands at 30): she draws the pin out of her crown and the hair falls; while the peacock of petals rises behind her and opens its wheel she lifts both arms with it, holds, and at 30 throws them down and out, one knee deep; she stays low in the wind, then rises as the bird bows. The magic itself is VeilBMoves.peacock"""
from vb import *
DURATION = 88
LOW = ((34, 4, 0), (-30, 6, 0)); STAND = ((4, 4, 0), (-4, 4, 0))
def more(t):
    p = span(t, 29, 31, 36, 58); r = span(t, 14, 24, 27, 30); f = span(t, 5, 8, 60, 80); s = span(t, 24, 25, 28, 30) * math.sin(t * 2.4)
    return {"veil": (34 * r - 40 * p, 0, 4 * s), "hair": (-16 * f + 22 * r - 30 * p + 4 * math.sin(t * .5) * f, 0, 5 * math.sin(t * .37) * f), "locks": (-16 * p, 0, 0), "pearls": (-18 * p, 0, 3 * s), "sleeve": (12 * r - 18 * p, 0, 0), "skirt": (-16 * p, 0, 0), "train": (22 * p, 0, 0), "belt": (-16 * p, 0, 0), "jewel": (20 * p, 0, 0)}
pose, turns = act("veil_petal_storm", ((0, R, 0, 0), (3, ("hand", (176, 10, 0), (8, 8, 0)), 0, 0), (6, ("hand", (178, 12, 0), (10, 8, 0)), 0, 0), (10, ("hand", (96, 58, 0), (-6, -8, 0), STAND), 0, 0), (13, ("hand", (40, 40, 0), (4, 0, 0), STAND), 0, 0),
    (24, ("hand", (166, 34, 0), (-20, 0, 0), STAND, 0, (150, 34, 0), .2), 0, 0), (28.5, ("hand", (176, 30, 0), (-24, 0, 0), STAND, 0, (160, 30, 0), .2), 0, 0), (31, ("hand", (28, 66, 0), (20, 0, 0), LOW, 0, (34, 60, 0), .5), 0, 0), (46, ("hand", (24, 58, 0), (14, 0, 0), LOW, 0, (30, 52, 0), .5), 0, 0), (60, ("hand", (30, 24, 0), (4, 0, 0), STAND), 0, 0), (74, ("hand", (52, -10, 0), (12, 0, 0), STAND), 0, 0), (84, R, 0, 0), (88, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
