"""Hedge Gap (dash, 30 ticks, lands at 7): both arms part the leaves, then sideways through; the magic itself is ThornbowMoves.gap"""
from scout import *
DURATION = 30
R = ("rest",)
pose, turns = act("thornbow_hedge_gap", ((0, R, 0, 0), (3, ("part", .1), 0, 0), (6, ("part", 1.), 0, 0), (10, ("slip",), 0, 0), (17, ("slip",), 0, 0), (26, R, 0, 0), (30, R, 0, 0)), (), DURATION)
def effect(m, t): pass
