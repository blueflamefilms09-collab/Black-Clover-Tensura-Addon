"""Quiet Pond (heal, 74 ticks, lands at 20 to 60): she lays the light of the lotus down to the ground, then stands quite still, her wings open and close once like a breath. The magic is GraceAMoves.pond"""
from gracea_lib import *
DURATION = 74
ALLIES = [(2.9, 2.6), (-3.6, 1.4), (.8, -3.8)]
pose, turns = move(74, both=((9, 30), (15, 32), (26, 56), (60, 54)), head=((9, (24, 0, 0)), (16, (20, 0, 0)), (28, (8, 0, 4)), (46, (8, 0, -4)), (62, (2, 0, 0))), body=((9, (9, 0, 0)), (16, (8, 0, 0)), (28, (0, 0, 0))), wing=((9, (6, 10, -4)), (24, (-8, -14, 6)), (42, (-2, -2, 0)), (58, (-8, -12, 6))))
def effect(m, t): pass
