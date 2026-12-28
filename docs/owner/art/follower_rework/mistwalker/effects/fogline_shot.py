"""FOGLINE SHOT: kneels, aims, waits until the fog has become one line, one bolt; stays down until the rain is over. The magic is MistwalkerMoves.fogline"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 70
K = lambda q: q.aim(lift=-.36, legs=KNEEL, nod=4)
pose, turns = play(((0, None), (4, lambda q: q.aim(pitch=-14, d=(.2, -.2, 1), lift=-.12, nod=10)), (10, K), (48, K), (62, None), (70, None)), DURATION, 25)
def effect(m, t): pass
