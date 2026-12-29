"""Jesses of Light (pull, 52 ticks, lands at 16): the free arm does what the great gauntlet over them does: up, thrown forward, closed, hauled in. The magic is PiercerAMoves.jesses"""
from piercera import *
DURATION = 52
pose, turns = act("heavenpiercer_jesses_of_light", ((0, R, 0, 0), (8, ("hand", (150, 16, 0), (8, 0, 0)), 0, 0), (13, ("hand", (88, 4, 0), (0, 0, 0), ((-14, 6, 0), (18, 6, 0))), 0, 0), (19, ("hand", (86, 4, 0), (0, 0, 0), ((-14, 6, 0), (18, 6, 0))), 0, 0), (29, ("hand", (28, 26, 0), (4, 0, 0), ((-22, 6, 0), (22, 6, 0))), 0, 0), (42, ("hand", (28, 24, 0), (4, 0, 0), ((-18, 6, 0), (18, 6, 0))), 0, 0), (52, R, 0, 0)), (), DURATION)
def effect(m, t): pass
