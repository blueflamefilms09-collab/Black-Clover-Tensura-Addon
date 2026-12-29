"""Under the Willow (guard, 64 ticks, the curtains are down at 18): the hair creeps into the ground, they straighten as the trunk grows behind them, stand sheltered with the seed held close, breathing slowly, and shake the hair loose at the end. The magic is OracleMoves.willow"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 64
pose, turns = move(64, arms=((7, (22, 0, 44)), (14, (44, 0, 42)), (18, (66, 0, 38)), (24, (52, 0, 42)), (36, (56, 0, 42)), (48, (52, 0, 42)), (56, (28, 0, 42))), head=((7, (14, 0, 0)), (14, (-14, 0, 0)), (19, (-10, 0, 0)), (28, (2, 14, 0)), (40, (2, -14, 0)), (50, (0, 0, 0)), (57, (12, 0, 0))),
    body=((7, (6, 0, 0)), (14, (-6, 0, 0)), (24, (-2, 0, 0)), (36, (-4, 0, 0)), (48, (-2, 0, 0)), (57, (5, 0, 0))), leg_r=((14, (-8, 3, 0)), (50, (-8, 3, 0))), leg_l=((14, (7, 3, 0)), (50, (7, 3, 0))), turn={"hair": ((7, (-4, 0, 0)), (14, (10, 0, 0)), (24, (12, 0, 0)), (50, (10, 0, 0)), (58, (2, 0, 0))), "twigs": ((14, (-10, 0, 0)), (24, (-4, 0, 0)))})
def effect(m, t): pass
