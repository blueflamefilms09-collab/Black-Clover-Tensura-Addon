"""Pinion Screen (guard, 54 ticks, lands at 14): the free hand draws an arc from their left to their right and the feathers follow it; it stands flat against the screen when the blows come, and sweeps it away at the end. The magic is PiercerAMoves.screen"""
from piercera import *
DURATION = 54
pose, turns = act("heavenpiercer_pinion_screen", ((0, R, 0, 0), (3, ("hand", (96, 62, 0), (0, 0, -30)), 0, 0), (12, ("hand", (98, -34, 0), (0, 0, 26)), 0, 0), (15, ("hand", (84, 4, 0), (4, 0, 0), ((-12, 6, 0), (14, 6, 0))), 0, 0), (41, ("hand", (84, 4, 0), (4, 0, 0), ((-12, 6, 0), (14, 6, 0))), 0, 0), (45, ("hand", (88, 70, 0), (0, 0, 0)), 0, 0), (54, R, 0, 0)), (), DURATION)
def effect(m, t): pass
