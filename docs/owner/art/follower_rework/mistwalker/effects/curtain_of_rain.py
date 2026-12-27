"""CURTAIN OF RAIN: the left hand pulls the brim of the hat down, the crossbow rests under the cloak. The rain is MistwalkerMoves.curtain"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 50; LEGS = ((-3, 5, 0), (3, 5, 0)); LOW = (38, 12, 62)
B = lambda q: q.hand(LOW, (143, 4, 0), LEGS, (17, 0, 0))
pose, turns = play(((0, None), (6, B), (12, lambda q: q.hand(LOW, (137, 4, 0), LEGS, (22, 0, 0), lift=-.02)), (30, B), (42, None), (50, None)), DURATION)
def effect(m, t): pass
