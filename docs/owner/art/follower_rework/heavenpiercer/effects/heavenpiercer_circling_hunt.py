"""Circling Hunt (nova, 50 ticks, lands at 18): the falcons start from the raised arm, and the arm leads them once round and lets them go. The magic is PiercerAMoves.hunt"""
from piercera import *
DURATION = 50
pose, turns = act("heavenpiercer_circling_hunt", ((0, R, 0, 0), (6, ("hand", (112, 34, 0), (10, 0, -20)), 0, 0), (10, ("hand", (150, 40, 0), (10, 0, -24)), 0, 0), (17, ("hand", (104, -26, 0), (2, 0, 26)), 0, 0), (25, ("hand", (96, 74, 0), (4, 0, -30)), 0, 0), (32, ("hand", (160, 24, 0), (22, 0, 0)), 0, 0), (44, R, 0, 0), (50, R, 0, 0)), (), DURATION)
def effect(m, t): pass
