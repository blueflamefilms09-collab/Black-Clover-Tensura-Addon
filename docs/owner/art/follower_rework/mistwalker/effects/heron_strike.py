"""HERON STRIKE: the left arm is the neck of the bird: it points down at the water while the shadow glides in, rises with it, waits, and comes down when the heron does. The heron is MistwalkerMoves.heron"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 52; LEGS = ((10, 6, 0), (-12, 6, 0))
U = lambda a, nod: lambda q: q.hand(left=(a, 14, 0), legs=LEGS, head=(nod, 0, 16))
pose, turns = play(((0, None), (5, U(38, -14)), (8, U(48, -12)), (14, U(120, 8)), (17, U(136, 12)), (20, lambda q: q.hand(left=(56, 2, 0), legs=((22, 6, 0), (-24, 6, 0)), head=(-14, 0, 12), turn=-20, lift=-.08)), (28, U(64, -6)), (42, None), (52, None)), DURATION)
def effect(m, t): pass
