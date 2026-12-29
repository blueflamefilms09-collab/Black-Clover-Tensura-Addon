"""Burning Sleeves (cone, 42 ticks, lands at 10 and 18): both arms sink, the hems begin to glow; then a wide swing to the left and one to the right, and each time a band of silk flies out of the sleeve. The bowl stays between the hands. The magic is VestalMoves.sleeves"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 42
pose, turns = move(42, arms=((4, (28, 0, 5)), (6, (30, 0, 5)), (10, (76, 0, 5)), (13, (56, 0, 5)), (18, (78, 0, 5)), (28, (66, 0, 5))), body=((4, (4, 0, 24)), (6, (4, 0, 26)), (10, (4, 0, -30)), (13, (3, 0, -32)), (18, (4, 0, 30)), (26, (2, 0, 18))), head=((4, (10, 0, -10)), (10, (0, 0, 12)), (18, (0, 0, -12)), (28, (-4, 0, 0))), leg_l=((10, (16, 0, 0)), (24, (10, 0, 0))), leg_r=((10, (-10, 0, 0)), (24, (-6, 0, 0))),
    turn={"sleeve": ((5, (8, 0, 0)), (10, (-16, 0, 14)), (14, (0, 0, 4)), (18, (-16, 0, -14)), (28, (0, 0, 0))), "hair": ((10, (4, 0, 10)), (18, (4, 0, -10)), (28, (0, 0, 0))), "train": ((10, (0, 0, 8)), (18, (0, 0, -8)), (28, (0, 0, 0)))})
def effect(m, t): pass
