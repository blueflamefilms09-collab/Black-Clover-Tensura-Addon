"""Lifted by the Shoulders (dash, 36 ticks, lands at 8): they look up, the bird takes them by the shoulders, the feet leave the ground and trail behind; it sets them down softly. The magic is VestalMoves.lifted"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 36
HIDE = (1, 35, GONE)
LIFT = ((3, (0,)), (8, (.95,)), (24, (1.05,)), (31, (0,)))
pose, turns = move(36, arms=((3, (56, 0, 5)), (9, (38, 0, 5)), (24, (36, 0, 5)), (31, (54, 0, 5))), level=False, root=LIFT, head=((3, (-16, 0, 0)), (9, (-14, 0, 0)), (24, (-8, 0, 0)), (32, (8, 0, 0))), body=((8, (12, 0, 0)), (22, (10, 0, 0)), (29, (-4, 0, 0))), leg_r=((8, (-30, 0, 0)), (22, (-26, 0, 0)), (29, (10, 0, 0))), leg_l=((8, (-18, 0, 0)), (15, (-34, 0, 0)), (22, (-20, 0, 0)), (29, (4, 0, 0))),
    turn={"hair": ((9, (26, 0, 0)), (22, (22, 0, 0)), (30, (-4, 0, 0))), "train": ((9, (30, 0, 0)), (22, (26, 0, 0)), (30, (0, 0, 0))), "ribbon": ((9, (40, 0, 0)), (22, (34, 0, 6)), (30, (0, 0, 0)))})
def effect(m, t): pass
