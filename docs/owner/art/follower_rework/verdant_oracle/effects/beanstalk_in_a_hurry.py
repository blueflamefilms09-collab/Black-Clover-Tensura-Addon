"""Beanstalk in a Hurry (line, 50 ticks, it runs from 10 to 20): a bean falls off the seed, they look after it, step back surprised when the stalk shoots away, point after it with the seed, and watch it go yellow. The magic is OracleMoves.beanstalk"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from oracle_lib import *
DURATION = 50
pose, turns = move(50, arms=((3, (56, 0, 40)), (7, (40, 0, 42)), (10, (82, 0, 40)), (20, (88, 0, 40)), (30, (60, 0, 40)), (42, (34, 0, 42))), head=((3, (14, 0, 0)), (7, (18, 0, 0)), (10, (-8, 0, 0)), (20, (-12, 0, 0)), (30, (-4, 10, 0)), (42, (4, 0, 0))),
    body=((3, (7, 0, 0)), (7, (9, 0, 0)), (11, (-10, 0, 0)), (20, (-6, 0, 0)), (32, (2, 0, 0))), leg_r=((7, (0, 0, 0)), (11, (22, 2, 0)), (24, (16, 2, 0)), (36, (0, 0, 0))), leg_l=((7, (0, 0, 0)), (11, (-14, 2, 0)), (24, (-10, 2, 0)), (36, (0, 0, 0))), turn={"hair": ((8, (0, 0, 0)), (13, (18, 0, 0)), (22, (10, 0, 0)), (34, (0, 0, 0))), "twigs": ((9, (0, 0, 0)), (13, (-18, 0, 0)), (24, (-4, 0, 0)))})
def effect(m, t): pass
