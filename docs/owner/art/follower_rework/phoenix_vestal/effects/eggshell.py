"""Eggshell (guard, 56 ticks, closed at 14): they draw the bowl close and bow the head while the shell closes; when its top comes off like a hat they look up. The magic is VestalMoves.eggshell"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vestal_lib import *
DURATION = 56
pose, turns = move(56, arms=((5, (62, 0, 5)), (13, (40, 0, 5)), (28, (40, 0, 5)), (36, (66, 0, 5)), (46, (56, 0, 5))), head=((5, (-10, 0, 0)), (13, (18, 0, 0)), (28, (18, 0, 0)), (36, (-18, 0, 0)), (46, (-8, 0, 0))), body=((13, (6, 0, 0)), (28, (6, 0, 0)), (36, (-4, 0, 0))), turn={"hair": ((13, (-4, 0, 0)), (36, (8, 0, 0)))})
def effect(m, t): pass
