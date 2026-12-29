"""Two-Headed Shot: the string is drawn twice without an arrow; the two heads shoot at 11 and 15, their spears land at 16 and 20. Only the body is baked here; the things and the light are in PiercerBMoves.java."""
from piercerb_lib import *
DURATION = 46
FOES = ((-1.6, 11.0), (1.7, 9.0))
pose, turns = act("heavenpiercer_two_headed_shot", ((0, R, 0, 0), (4, ("aim", 0, 0), 0, 0), (9, ("aim", 1, 0), 1, 0), (11, ("aim", 1, 0), 1, 0), (12, ("aim", .9, 0), .1, 0), (14, ("aim", 1, 0), .9, 0), (15, ("aim", 1, 0), 1, 0), (16, ("aim", 1, 0, (60, 60, 0)), 0, 0), (26, ("aim", .8, 0, FREE), 0, 0), (38, R, 0, 0), (46, R, 0, 0)), (11, 15), DURATION)
def effect(m, t): pass
