"""Thistledown (blast, 44 ticks, lands at 14): a quick low shot, then they follow the down with their eyes; the magic itself is ThornbowMoves.thistle"""
from scout import *
DURATION = 44
R = ("rest",)
pose, turns = act("thornbow_thistledown", ((0, R, 0, 0), (2, ("aim", 0, -10), 0, 1), (5, ("aim", 1, -10), 1, 1), (6, ("aim", 1, -10), 1, 1), (7, ("aim", 1, -10, (60, 60, 0)), 0, 0), (12, ("aim", .6, -4, FREE), 0, 0), (18, ("palm", (96, 22, 0), -8), 0, 0), (28, ("palm", (108, 30, 0), -14), 0, 0), (39, R, 0, 0), (44, R, 0, 0)), (6,), DURATION)
def effect(m, t): pass
