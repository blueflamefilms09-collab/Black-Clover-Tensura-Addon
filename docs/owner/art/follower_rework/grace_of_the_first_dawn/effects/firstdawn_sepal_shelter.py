"""Sepal Shelter (guard, 56 ticks, lands at 14): she draws the lotus to her heart, bows her head and folds her wings while the sepals close; she looks up when they open. The magic is GraceAMoves.sepals"""
from gracea_lib import *
DURATION = 56
pose, turns = move(56, both=((6, 60), (14, 40), (40, 40), (48, 58)), head=((6, (-6, 0, 0)), (14, (20, 0, 0)), (38, (18, 0, 0)), (47, (-8, 0, 0))), body=((14, (4, 0, 0)), (40, (4, 0, 0))), wing=((4, (0, -10, 0)), (13, (0, 34, 0)), (40, (0, 34, 0)), (49, (0, -8, 0))), ribbon=((13, (0, 0, 18)), (40, (0, 0, 18))))
def effect(m, t): pass
