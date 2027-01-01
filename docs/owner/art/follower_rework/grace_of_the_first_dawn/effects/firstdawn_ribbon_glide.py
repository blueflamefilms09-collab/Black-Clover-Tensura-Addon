"""Ribbon Glide (dash, 36 ticks, lands at 8): she rises on her toes, leans into the wind and glides along the silk, a hand's breadth over it, wings laid back; then she comes down on her feet. The magic is GraceAMoves.glide"""
from gracea_lib import *
DURATION = 36
pose, turns = move(36, both=((6, 58), (10, 74), (17, 70), (25, 52)), root=((5, (.10,)), (9, (.38,)), (17, (.34,)), (24, (0.,)), (30, (0.,))), body=((5, (6, 0, 0)), (9, (-20, 0, 0)), (17, (-16, 0, 0)), (25, (4, 0, 0))), head=((9, (14, 0, 0)), (17, (12, 0, 0)), (25, (0, 0, 0))),
    leg_r=((5, (4, 0, 0)), (9, (-36, 0, 0)), (17, (-30, 0, 0)), (25, (6, 0, 0))), leg_l=((5, (-4, 0, 0)), (9, (-20, 0, 0)), (17, (-16, 0, 0)), (25, (-8, 0, 0))), wing=((5, (-6, -10, 8)), (9, (12, -26, -6)), (17, (10, -22, -4)), (26, (-8, 0, 6))), ribbon=((9, (-30, 0, 8)), (17, (-26, 0, 6)), (26, (0, 0, 0))), locks=((9, (-14, 0, 0)), (17, (-10, 0, 0)), (26, (0, 0, 0))))
def effect(m, t): pass
