"""Morning Bell (burst, 62 ticks, lands at 28): she lifts the lotus to call the bell down, leans back with its swing, and offers the flower forward as it rings; then she listens. The magic is GraceAMoves.bell"""
from gracea_lib import *
DURATION = 62
pose, turns = move(62, both=((9, 90), (16, 86), (23, 58), (28, 84), (38, 74), (50, 58)), head=((8, (-22, 0, 0)), (17, (-14, 0, 0)), (23, (-10, 0, 5)), (29, (2, 0, 0)), (40, (10, 0, 7)), (52, (6, 0, 4))), body=((9, (-4, 0, 0)), (23, (7, 0, 0)), (28, (-6, 0, 0)), (42, (0, 0, 0))), wing=((9, (-8, -10, 6)), (23, (4, 14, -4)), (29, (-12, -28, 12)), (44, (-2, -6, 2))), leg_l=((28, (12, 0, 0)), (48, (8, 0, 0))), leg_r=((28, (-8, 0, 0)), (48, (-4, 0, 0))), ribbon=((23, (6, 0, 0)), (30, (-14, 0, 12)), (44, (0, 0, 2))))
def effect(m, t): pass
