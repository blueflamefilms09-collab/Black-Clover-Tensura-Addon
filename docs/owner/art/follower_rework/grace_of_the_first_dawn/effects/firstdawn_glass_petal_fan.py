"""Glass Petal Fan (cone, 42 ticks, lands at 14): the right hand keeps the lotus at her heart; the left opens the fan before her, draws it back to her side and sweeps it across. The magic is GraceAMoves.fan; gracea_lib.py tells it where the hand is."""
from gracea_lib import *
DURATION = 42
pose, turns = move(42, arm_r=((8, (46, 0, 16)), (30, (46, 0, 16))), arm_l=((3, (66, 14, 4)), (8, (82, 30, 0)), (11.5, (80, 58, 0)), (15.5, (84, -26, 0)), (22, (76, -20, 0)), (30, (62, 0, 8))),
    head=((8, (-4, 14, 0)), (11.5, (0, 24, 0)), (15.5, (2, -12, 0)), (24, (0, -8, 0))), body=((8, (0, 5, 0)), (11.5, (0, 9, 0)), (15.5, (2, -8, 0)), (24, (0, -4, 0))), leg_l=((11.5, (-10, 0, 0)), (15.5, (14, 0, 0)), (26, (10, 0, 0))), leg_r=((11.5, (8, 0, 0)), (15.5, (-10, 0, 0)), (26, (-6, 0, 0))), wing=((11, (0, 6, 4)), (16, (0, -16, 6)), (26, (0, -8, 2))), ribbon=((11, (0, 0, -6)), (16, (-10, 0, 12)), (26, (0, 0, 4))))
def effect(m, t): pass
