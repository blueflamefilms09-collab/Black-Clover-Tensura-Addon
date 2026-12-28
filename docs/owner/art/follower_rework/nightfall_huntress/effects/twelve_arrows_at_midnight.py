"""Twelve Arrows at Midnight (nova, 54 ticks, 20 to 30): the hand goes up to the quiver and turns it over, the arms open while the twelve hang there, count, and throw them loose at 20. The magic itself is HuntressMoves.twelve"""
from night import *
DURATION = 54
def more(t): p = span(t, 19, 21, 24, 34); return {"cape": (24 * p, 0, 0), "hair": (16 * p, 0, 0), "ear": (14 * p, 0, 0), "skirt": (16 * p, 0, 0), "mantle": (0, 0, 10 * p), "eclipse": (0, 0, 360 * smooth((t - 10) / 12))}
UP = ("palm", (172, 10, 0), (24, 0, 0)); WAIT = ("palm", (104, -26, 0), (4, 0, 0)); THROW = ("palm", (112, 74, 0), (10, 0, 0), ((18, 8, 0), (-14, 6, 0)))
pose, turns = act("huntress_twelve_arrows_at_midnight", ((0, R, 0, 0), (4, UP, 0, 0), (9, UP, 0, 0), (13, WAIT, 0, 0), (19, WAIT, 0, 0), (21, THROW, 0, 0), (31, THROW, 0, 0), (45, R, 0, 0), (54, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
