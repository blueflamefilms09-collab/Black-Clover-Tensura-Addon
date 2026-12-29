"""An Apple Each (heal, 52 ticks, the apples drop at 22): they look up into the leaf shadow, reach the seed up towards the branch, watch the apples ripen, bow as they fall into the hands, and wave the branch off. The magic is OracleMoves.apples"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 52; ALLIES = FRIENDS
pose, turns = move(52, arms=((5, (26, 0, 42)), (13, (84, 0, 38)), (19, (78, 0, 38)), (23, (40, 0, 42)), (28, (44, 0, 42)), (35, (66, 0, 40)), (44, (30, 0, 42))), head=((4, (-22, 8, 0)), (13, (-30, 0, 0)), (19, (-24, -10, 0)), (23, (10, 0, 0)), (28, (2, 14, 0)), (36, (-24, 0, 0)), (45, (-6, -8, 0))),
    body=((13, (-7, 0, 0)), (19, (-6, 0, 0)), (23, (9, 0, 0)), (30, (2, 0, 0)), (36, (-4, 0, 0))), leg_r=((8, (0, 0, 0)), (13, (6, 2, 0)), (26, (0, 0, 0))), leg_l=((8, (0, 0, 0)), (13, (-6, 2, 0)), (26, (0, 0, 0))), turn={"hair": ((13, (5, 0, 0)), (23, (-2, 0, 0)), (35, (8, 0, 0)), (42, (-2, 0, 0))), "twigs": ((14, (-8, 0, 0)), (24, (8, 0, 0)), (35, (-8, 0, 0)))})
def effect(m, t): pass
