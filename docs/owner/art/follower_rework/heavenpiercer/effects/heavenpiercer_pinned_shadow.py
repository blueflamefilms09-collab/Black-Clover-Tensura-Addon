"""Pinned Shadow (control at a spot, 58 ticks, lands at 18): one shot into the sky; the nails come down where the shadows lie, and the open hand presses them to the ground. The magic is PiercerAMoves.pinned"""
from piercera import *
DURATION = 58
pose, turns = act("heavenpiercer_pinned_shadow", ((0, R, 0, 0), (4, ("aim", 0, 34), 0, 1), (8, ("aim", 1, 55), 1, 1), (9, ("aim", 1, 55), 1, 1), (10, ("aim", 1, 55, (60, 60, 0)), 0, 0), (17, ("hand", (52, 14, 0), (-8, 0, 0)), 0, 0), (40, ("hand", (48, 14, 0), (-8, 0, 0)), 0, 0), (52, R, 0, 0), (58, R, 0, 0)), (9,), DURATION)
def effect(m, t): pass
