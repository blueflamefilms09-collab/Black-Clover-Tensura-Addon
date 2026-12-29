"""Two Leaves Open (heal, 58 ticks, the leaves are open at 20): they lift the seed to the mouth and breathe on it, hold it low and out while the seedling climbs from their palms, look up at the roof, and draw the hands back in as it sinks into the seed. The magic is OracleMoves.twoLeaves"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 58; ALLIES = FRIENDS
pose, turns = move(58, arms=((5, (76, 0, 40)), (8, (76, 0, 40)), (13, (46, 0, 42)), (20, (58, 0, 40)), (24, (52, 0, 40)), (42, (54, 0, 40)), (51, (30, 0, 42))), head=((5, (24, 0, 0)), (8, (26, 0, 0)), (13, (4, 0, 0)), (20, (-26, 0, 0)), (32, (-20, 12, 0)), (42, (-22, -10, 0)), (50, (8, 0, 0))),
    body=((5, (4, 0, 0)), (8, (6, 0, 0)), (14, (-3, 0, 0)), (20, (-7, 0, 0)), (42, (-5, 0, 0)), (50, (4, 0, 0))), leg_r=((12, (0, 0, 0)), (18, (-10, 3, 0)), (44, (-8, 3, 0))), leg_l=((12, (0, 0, 0)), (18, (8, 3, 0)), (44, (6, 3, 0))), turn={"hair": ((16, (0, 0, 0)), (22, (9, 0, 0)), (30, (2, 0, 0)), (42, (4, 0, 0))), "twigs": ((14, (0, 0, 0)), (21, (-14, 0, 0)), (34, (-4, 0, 0)))})
def effect(m, t): pass
