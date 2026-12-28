"""Moulting Gale (cone, 44 ticks, lands at 14): both arms back as wings, the breath in, then the free hand is thrown forward with the shriek. The magic is PiercerAMoves.gale"""
from piercera import *
DURATION = 44
pose, turns = act("heavenpiercer_moulting_gale", ((0, R, 0, 0), (9, ("hand", (-24, 58, 0), (14, 0, 0), ((14, 6, 0), (-14, 6, 0)), (-26, 30, 0)), 0, 0), (11, ("hand", (-24, 58, 0), (14, 0, 0), ((14, 6, 0), (-14, 6, 0)), (-26, 30, 0)), 0, 0), (14, ("hand", (92, 14, 0), (-6, 0, 0), ((-18, 6, 0), (20, 6, 0))), 0, 0), (28, ("hand", (88, 16, 0), (-4, 0, 0), ((-18, 6, 0), (20, 6, 0))), 0, 0), (40, R, 0, 0), (44, R, 0, 0)), (), DURATION, None, lambda t: {"sway_coat": (16 * span(t, 11, 14, 27, 36), 0, 0), "sway_mantle_low": (12 * span(t, 11, 14, 27, 36), 0, 0)})
def effect(m, t): pass
