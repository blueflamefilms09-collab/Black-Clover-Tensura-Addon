"""Maple Keys (volley, 50 ticks, the keys land at 20 to 28): one small winged seed turns down past their face, they follow it with the eyes, smile and look up, and lower the seed as the big ones come down. The magic is OracleMoves.mapleKeys"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 50
pose, turns = move(50, arms=((7, (24, 0, 42)), (12, (58, 0, 40)), (17, (66, 0, 40)), (21, (22, 0, 46)), (30, (26, 0, 44)), (38, (34, 0, 42))), head=((2, (-22, 0, 0)), (5, (0, -6, 0)), (8, (20, -8, 4)), (13, (-26, 0, 0)), (17, (-22, 0, 0)), (22, (10, 0, 0)), (32, (4, 0, 0))),
    body=((8, (5, 0, 0)), (14, (-7, 0, 0)), (18, (-7, 0, 0)), (22, (10, 0, 0)), (32, (4, 0, 0))), leg_r=((17, (0, 0, 0)), (22, (-14, 2, 0)), (34, (-8, 2, 0))), leg_l=((17, (0, 0, 0)), (22, (12, 2, 0)), (34, (6, 2, 0))), turn={"hair": ((14, (8, 0, 0)), (20, (4, 0, 0)), (24, (13, 0, 0)), (34, (0, 0, 0))), "twigs": ((14, (-10, 0, 0)), (23, (8, 0, 0)))})
def effect(m, t): pass
