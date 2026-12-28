"""Snare Root (hold, 50 ticks, lands at 13): an arrow into the ground, then the free hand closes and the noose with it; the magic itself is ThornbowMoves.snare"""
from scout import *
DURATION = 50
R = ("rest",)
pose, turns = act("thornbow_snare_root", ((0, R, 0, 0), (4, ("aim", 0, -10), 0, 1), (8, ("aim", 1, -10), 1, 1), (10, ("aim", 1, -10), 1, 1), (11, ("aim", 1, -10, (60, 60, 0)), 0, 0), (17, ("palm", (92, 30, 0), 10), 0, 0), (22, ("palm", (86, -18, 0), 14), 0, 0), (25, ("palm", (70, -24, 0), 16), 0, 0), (36, ("palm", (70, -24, 0), 16), 0, 0), (46, R, 0, 0), (50, R, 0, 0)), (10,), DURATION)
def effect(m, t): pass
