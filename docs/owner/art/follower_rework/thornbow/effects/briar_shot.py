"""Briar Shot (line, 34 ticks, lands at 8): a real draw and shot; the magic itself is ThornbowMoves.briar"""
from scout import *
DURATION = 34
R = ("rest",)
pose, turns = act("thornbow_briar_shot", ((0, R, 0, 0), (3, ("aim", 0, 0), 0, 1), (6, ("aim", 1, 0), 1, 1), (7, ("aim", 1, 0), 1, 1), (8, ("aim", 1, 0, (60, 60, 0)), 0, 0), (12, ("aim", .85, 0, FREE), 0, 0), (18, ("aim", .6, 0, FREE), 0, 0), (30, R, 0, 0), (34, R, 0, 0)), (7,), DURATION)
def effect(m, t): pass
