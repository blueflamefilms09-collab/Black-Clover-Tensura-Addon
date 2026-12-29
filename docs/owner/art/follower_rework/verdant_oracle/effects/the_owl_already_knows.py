"""The Owl Already Knows (control, 86 ticks, the eyes open at 36): they lower the head and listen, stand quite still while it grows behind them, look up with it, hold the seed high in the light of its eyes, and bow a little to it. The magic is OracleMoves.owl"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 86
pose, turns = move(86, arms=((10, (24, 0, 44)), (30, (24, 0, 44)), (37, (74, 0, 40)), (58, (70, 0, 40)), (68, (40, 0, 42)), (76, (30, 0, 42))), head=((8, (20, 0, 0)), (18, (18, 0, 0)), (23, (4, -20, 0)), (32, (4, 24, 0)), (37, (-12, 0, 0)), (58, (-8, 0, 0)), (70, (18, 0, 0)), (78, (14, 0, 0))),
    body=((10, (3, 0, 0)), (30, (2, 0, 0)), (37, (-6, 0, 0)), (58, (-4, 0, 0)), (70, (9, 0, 0)), (78, (6, 0, 0))), leg_r=((34, (0, 0, 0)), (39, (-8, 2, 0)), (62, (-6, 2, 0))), leg_l=((34, (0, 0, 0)), (39, (8, 2, 0)), (62, (6, 2, 0))),
    turn={"hair": ((34, (0, 0, 0)), (42, (6, 0, 0)), (48, (-4, 0, 0)), (54, (9, 0, 0)), (62, (0, 0, 0))), "twigs": ((34, (0, 0, 0)), (40, (-12, 0, 0)), (52, (-4, 0, 0)))})
def effect(m, t): pass
