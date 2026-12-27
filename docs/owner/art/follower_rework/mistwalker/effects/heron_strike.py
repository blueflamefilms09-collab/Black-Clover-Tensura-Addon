"""HERON STRIKE: the left arm is the neck of the bird: it rises, waits, and comes down when the heron does. The heron is MistwalkerMoves.heron"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 52; LEGS = ((-10, 6, 0), (12, 6, 0)); LOW = (44, 16, 62)
U = lambda a, nod: lambda q: q.hand(LOW, (a, 30, 0), LEGS, (nod, 0, 6), 6)
pose, turns = play(((0, None), (9, U(112, -6)), (16.5, U(126, -12)), (20, lambda q: q.hand(LOW, (58, 4, 0), ((-20, 6, 0), (24, 6, 0)), (14, 0, -8), -10, -.08)), (28, U(64, 6)), (42, None), (52, None)), DURATION)
def effect(m, t): pass
