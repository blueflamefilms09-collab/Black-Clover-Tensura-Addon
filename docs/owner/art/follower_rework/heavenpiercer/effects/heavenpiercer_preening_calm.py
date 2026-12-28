"""Preening Calm (heal, 62 ticks, lands at 20): the free hand lies on the chest, a deep breath, the head sinks under the wing; at the end they look up to the eagle. The magic is PiercerAMoves.calm"""
from piercera import *
DURATION = 62
ALLIES = [(2.6, 1.6), (1.4, -1.5), (-2.4, 2.2)]
pose, turns = act("heavenpiercer_preening_calm", ((0, R, 0, 0), (8, ("hand", (140, 30, 0), (16, 0, 24)), 0, 0), (17, ("hand", (62, -34, 0), (-12, 0, 0)), 0, 0), (40, ("hand", (60, -34, 0), (-14, 0, 0)), 0, 0), (50, ("hand", (30, 0, 0), (14, 0, 26)), 0, 0), (62, R, 0, 0)), (), DURATION)
def effect(m, t): pass
