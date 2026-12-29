"""Night Without Moon (the big line, 108 ticks, lands at 62): they stand still and look up at the moon, reach out for it, lay the long arrow on and draw while it comes down to its head; the shot at 59; they lower the bow and look for the moon. The magic itself is HuntressMoves.moonless"""
from night import *
DURATION = 108
def more(t): k, hit = span(t, 4, 14, 34, 46), span(t, 58, 61, 66, 80); return {"cape": (6 * k + 30 * hit, 0, 0), "hair": (-6 * k + 22 * hit, 0, 0), "ear": (-8 * k + 24 * hit, 0, 0), "skirt": (14 * hit, 0, 0), "mantle": (0, 0, 14 * hit), "eclipse": (0, 0, 60 * smooth((t - 6) / 90))}
UP = ("palm", (-8, 10, 0), (30, 0, 0)); REACH = ("palm", (150, 12, 0), (30, 0, 0))
pose, turns = act("huntress_night_without_moon", ((0, R, 0, 0), (9, UP, 0, 0), (17, UP, 0, 0), (27, REACH, 0, 0), (31, REACH, 0, 0), (39, ("aim", 0, 20), 0, 0), (42, ("aim", 0, 10), 0, 0), (51, ("aim", 1, 0), 1, 0), (58, ("aim", 1, 0), 1, 0), (59, ("aim", 1, 0), 1, 0), (60, ("aim", 1, 0, (60, 60, 0)), 0, 0), (70, ("aim", .8, 0, FREE), 0, 0), (82, ("aim", .5, 0, FREE), 0, 0), (92, ("palm", (-8, 10, 0), (24, 0, 0)), 0, 0), (99, ("palm", (-8, 10, 0), (24, 0, 0)), 0, 0), (107, R, 0, 0), (108, R, 0, 0)), (59,), DURATION, more)
def effect(m, t): pass
