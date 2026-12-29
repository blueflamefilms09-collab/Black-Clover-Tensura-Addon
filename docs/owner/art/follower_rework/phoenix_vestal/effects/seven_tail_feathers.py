"""Seven Tail Feathers (line, 78 ticks, lands from 20 to 38): the bird leaves the bowl; they bow under the wide shadow, then lift the empty bowl after it as it lays its feathers down. The magic is VestalMoves.seven"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 78
HIDE = (1, 77, GONE)
pose, turns = move(78, arms=((6, (56, 0, 5)), (13, (50, 0, 5)), (20, (76, 0, 5)), (38, (84, 0, 5)), (52, (78, 0, 5)), (66, (54, 0, 5))), level=False, head=((5, (-16, 0, 0)), (13, (16, 0, 0)), (21, (-14, 0, 0)), (38, (-8, 0, 0)), (54, (-10, 0, 0)), (68, (10, 0, 0))), body=((13, (9, 0, 0)), (21, (-3, 0, 0)), (50, (-2, 0, 0))),
    turn={"hair": ((13, (-6, 0, 0)), (17, (-26, 0, 0)), (26, (-8, 0, 0)), (40, (4, 0, 0))), "ribbon": ((13, (0, 0, 0)), (18, (-30, 0, 0)), (30, (-6, 0, 0))), "train": ((18, (-8, 0, 0)), (30, (0, 0, 0))), "sleeve": ((17, (-8, 0, 0)), (28, (0, 0, 0)))})
def effect(m, t): pass
