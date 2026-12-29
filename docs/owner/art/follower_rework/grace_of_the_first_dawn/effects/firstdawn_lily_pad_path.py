"""Lily Pad Path (buff, 56 ticks, lands at 14): she lowers the lotus to the water, then lifts it ahead as if to say: walk. The magic is GraceAMoves.pads"""
from gracea_lib import *
DURATION = 56
ALLIES = [(2.9, 1.0), (-3.0, 1.6), (1.2, -4.4)]
pose, turns = move(56, both=((7, 34), (15, 72), (32, 68), (44, 56)), head=((7, (22, 0, 0)), (16, (-4, 0, 0)), (34, (-2, 0, 0))), body=((7, (8, 0, 0)), (16, (-3, 0, 0)), (34, (-2, 0, 0))), wing=((7, (6, 6, -4)), (16, (-10, -14, 8)), (34, (-6, -8, 4))), leg_l=((16, (10, 0, 0)), (40, (10, 0, 0))), leg_r=((16, (-6, 0, 0)), (40, (-6, 0, 0))))
def effect(m, t): pass
