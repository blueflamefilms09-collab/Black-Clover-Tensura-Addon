"""Dewdrop Mending (heal, 48 ticks, lands at 20): she looks up to the bending bud, lifts the lotus under it like a cup, and bows when the drops fall. The magic is GraceAMoves.dew"""
from gracea_lib import *
DURATION = 48
ALLIES = [(2.7, 3.0), (-3.0, 2.6), (3.0, -2.2)]
pose, turns = move(48, both=((8, 64), (14, 72), (20, 56), (34, 54)), head=((6, (-16, 0, 4)), (14, (-20, 0, 5)), (21, (12, 0, 0)), (34, (6, 0, 0))), body=((20, (4, 0, 0)), (34, (2, 0, 0))), wing=((10, (-8, 0, 4)), (20, (-16, 0, 8)), (34, (-6, 0, 2))))
def effect(m, t): pass
