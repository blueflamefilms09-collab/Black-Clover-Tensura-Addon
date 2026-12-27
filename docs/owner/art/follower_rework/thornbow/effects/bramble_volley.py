"""Bramble Volley (big blast, 74 ticks, lands at 24): the pose; the magic itself is ThornbowMoves.volley"""
from scout import *
DURATION = 74
R = ("rest",)
pose, turns = act("thornbow_bramble_volley", ((0, R, 0, 0), (6, ("aim", 0, 38), 0, 1), (7, ("aim", 0, 38), 0, 1), (12, ("aim", 1, 38), 1, 1), (14, ("aim", 1, 38), 1, 1), (15, ("aim", 1, 38, (60, 60, 0)), 0, 0), (23, ("aim", .5, 20, (24, 40, 0)), 0, 0), (28, ("palm", (112, 34, 0), 0), 0, 0), (35, ("palm", (150, 24, 0), -6), 0, 0), (50, ("palm", (150, 24, 0), -6), 0, 0), (62, R, 0, 0), (74, R, 0, 0)), (14,), DURATION)
def effect(m, t): pass
