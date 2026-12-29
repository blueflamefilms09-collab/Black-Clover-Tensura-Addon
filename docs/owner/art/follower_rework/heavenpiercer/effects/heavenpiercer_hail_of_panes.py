"""Hail of Panes: he aims up at the window while the sigil draws itself, looses at 18, holds the bow up while the glass comes down. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 70
pose, turns = act("heavenpiercer_hail_of_panes", ((0, R, 0, 0), (7, ("aim", 0, 50), 0, 1), (14, ("aim", 1, 50), 1, 1), (18, ("aim", 1, 50), 1, 1), (19, ("aim", 1, 50, (60, 60, 0)), 0, 0), (28, ("aim", .7, 45, FREE), 0, 0), (46, ("aim", .4, 20, FREE), 0, 0), (60, R, 0, 0), (70, R, 0, 0)), (18,), DURATION)
def effect(m, t): pass
