"""Six Slow Feathers (volley, 58 ticks, lands at 26 to 41): the wings open wide and let six feathers go; her eyes follow them up and slowly down again. The magic is GraceAMoves.feathers"""
from gracea_lib import *
DURATION = 58
FOES = [(-3.6, 8.0), (-.6, 10.5), (2.4, 8.6), (4.6, 11.5)]
pose, turns = move(58, both=((7, 66), (14, 74), (28, 68), (42, 60)), head=((5, (-20, 0, 0)), (13, (-26, 0, 4)), (30, (-8, 0, -3)), (44, (6, 0, 0))), body=((8, (-4, 0, 0)), (24, (-2, 0, 0))), wing=((5, (-10, -24, 10)), (9, (8, -8, -8)), (14, (-8, -20, 8)), (30, (-4, -10, 4)), (44, (0, -4, 0))), ribbon=((9, (-8, 0, 8)), (30, (0, 0, 3))))
def effect(m, t): pass
