"""Ashes Sing Again (heal, 100 ticks, lands at 44): they look at the bird, it bows and burns down; they bend over the ash and listen; then they lift the bowl and look up as it rises behind them. The magic is VestalMoves.ashes"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 100
ALLIES = [(3.6, 3.4), (-3.8, 3.0), (3.2, -3.8)]
HIDE = (1, 99, GONE)
pose, turns = move(100, arms=((8, (58, 0, 5)), (16, (62, 0, 5)), (26, (54, 0, 5)), (34, (56, 0, 5)), (44, (84, 0, 5)), (74, (82, 0, 5)), (88, (60, 0, 5))), level=False,
    head=((7, (10, 0, 0)), (14, (18, 0, 0)), (28, (22, 0, 5)), (34, (18, 0, 3)), (44, (-24, 0, 0)), (66, (-26, 0, 0)), (80, (-8, 0, 0)), (92, (12, 0, 0))), body=((16, (4, 0, 0)), (30, (6, 0, 0)), (44, (-6, 0, 0)), (70, (-5, 0, 0)), (90, (2, 0, 0))),
    turn={"hair": ((30, (-6, 0, 0)), (46, (14, 0, 0)), (62, (8, 0, 4)), (80, (4, 0, 0))), "train": ((44, (12, 0, 0)), (66, (8, 0, 0))), "ribbon": ((44, (24, 0, 6)), (66, (16, 0, -6)))})
def effect(m, t): pass
