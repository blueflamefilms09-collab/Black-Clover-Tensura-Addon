"""Plucked Note: the empty string is drawn slowly, held, and let go at 16; the hand springs open. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 46
pose, turns = act("heavenpiercer_plucked_note", ((0, R, 0, 0), (4, ("aim", 0, 0), 0, 0), (12, ("aim", 1, 0), 1, 0), (16, ("aim", 1, 0), 1, 0), (17, ("aim", 1, 0, (60, 74, 0)), 0, 0), (27, ("aim", .9, 0, (52, 78, 0)), 0, 0), (40, R, 0, 0), (46, R, 0, 0)), (16,), DURATION)
def effect(m, t): pass
