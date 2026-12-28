"""RAIN-SOAKED BOLT: the crossbow goes up to the shoulder and shoots at once. The water is MistwalkerMoves.rainBolt"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 32
K = lambda q: q.aim(legs=((-16, 8, -12), (18, 8, 12)), lift=-.05)
pose, turns = play(((0, None), (4, K), (16, K), (28, None), (32, None)), DURATION, 5)
def effect(m, t): pass
