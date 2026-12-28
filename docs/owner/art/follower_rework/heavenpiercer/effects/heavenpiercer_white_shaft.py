"""White Shaft (line, 38 ticks, lands at 14): the long arrow is laid on, a slow full draw, one held breath, the shot. The magic is PiercerAMoves.shaft"""
from piercera import *
DURATION = 38
pose, turns = act("heavenpiercer_white_shaft", ((0, R, 0, 0), (4, ("aim", 0, 0), 0, 0), (10, ("aim", 1, 0), 1, 0), (12, ("aim", 1, 0), 1, 0), (13, ("aim", 1, 0, (60, 60, 0)), 0, 0), (18, ("aim", .9, 0, FREE), 0, 0), (26, ("aim", .7, 0, FREE), 0, 0), (36, R, 0, 0), (38, R, 0, 0)), (12,), DURATION)
def effect(m, t): pass
