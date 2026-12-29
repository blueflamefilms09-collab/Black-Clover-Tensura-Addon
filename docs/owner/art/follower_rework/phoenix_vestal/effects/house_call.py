"""House Call (heal, 56 ticks, the first feather lands at 18): they lift the bowl, the bird shakes itself and goes; their eyes follow it round, then the bowl takes it back. The magic is VestalMoves.houseCall"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 56
ALLIES = [(3.4, 3.2), (-3.6, 2.8), (2.8, -3.6)]
HIDE = (1, 55, GONE)
pose, turns = move(56, arms=((5, (66, 0, 5)), (9, (58, 0, 5)), (36, (56, 0, 5)), (44, (68, 0, 5)), (50, (52, 0, 5))), level=False, head=((4, (6, 0, 0)), (9, (-12, 0, 0)), (16, (-14, 0, -22)), (26, (-14, 0, 20)), (38, (-10, 0, -8)), (45, (0, 0, 0)), (51, (14, 0, 4))), body=((5, (3, 0, 0)), (10, (-3, 0, 0)), (40, (-2, 0, 0))), turn={"hair": ((10, (6, 0, 0)), (30, (2, 0, 2)))})
def effect(m, t): pass
