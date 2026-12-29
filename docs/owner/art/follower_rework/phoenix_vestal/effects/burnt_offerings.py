"""Burnt Offerings (volley, 46 ticks, lands at 15): the left hand pulls a strip of red paper out of the wide sleeve like a scarf, high up, and lets it go forward. The magic is VestalMoves.offerings"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 46
FOES = [(-2.4, 7), (0, 8.5), (2.6, 7.4), (4.4, 9.6)]
pose, turns = move(46, arm_r=((6, (50, 0, 5)), (14, (44, 0, 5)), (36, (46, 0, 5))), arm_l=((3, (58, -22, 5)), (8, (150, 14, 0)), (13, (88, 6, 0)), (28, (84, 10, 0)), (38, (60, 4, 4))), head=((4, (10, 0, 0)), (8, (-12, 0, 0)), (14, (2, 0, 0)), (34, (2, 0, 0))), body=((8, (-4, 0, 0)), (14, (6, 0, 0)), (30, (3, 0, 0))), leg_l=((8, (0, 0, 0)), (14, (14, 0, 0)), (32, (10, 0, 0))),
    turn={"sleeve": ((8, (-10, 0, 0)), (14, (14, 0, 0)), (30, (4, 0, 0))), "hair": ((8, (4, 0, 0)), (14, (-8, 0, 0)))})
def effect(m, t): pass
