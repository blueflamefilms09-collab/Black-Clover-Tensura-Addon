"""Stooping Talon (blast at a spot, 50 ticks, lands at 20): the free hand calls the eagle down: high and open, then a hard pull down with the fist, which holds and lets go. The magic is PiercerAMoves.talon"""
from piercera import *
DURATION = 50
pose, turns = act("heavenpiercer_stooping_talon", ((0, R, 0, 0), (7, ("hand", (168, 14, 0), (18, 0, 0)), 0, 0), (15, ("hand", (172, 10, 0), (20, 0, 0)), 0, 0), (20, ("hand", (62, 6, 0), (-8, 0, 0), ((-16, 6, 0), (18, 6, 0))), 0, 0), (35, ("hand", (58, 4, 0), (-6, 0, 0), ((-16, 6, 0), (18, 6, 0))), 0, 0), (42, ("hand", (84, 26, 0), (0, 0, 0)), 0, 0), (50, R, 0, 0)), (), DURATION)
def effect(m, t): pass
