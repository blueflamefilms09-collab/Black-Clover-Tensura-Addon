"""CURTAIN OF RAIN: they hold still and listen to the first drops on the hat; the drops come faster, the left hand pulls the brim down, and it pours. The rain is MistwalkerMoves.curtain"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 50; LEGS = ((-3, 6, 0), (3, 6, 0))
B = lambda q: q.hand(left=(143, 4, 0), legs=LEGS, head=(-17, 0, 8))
pose, turns = play(((0, None), (3, lambda q: {**q.rest_(), "head": V(7, 4, 43)}), (5, lambda q: {**q.rest_(), "head": V(5, 4, 43)}), (10, B), (13, lambda q: q.hand(left=(137, 4, 0), legs=LEGS, head=(-23, 0, 8), lift=-.02)), (31, B), (42, None), (50, None)), DURATION)
def effect(m, t): pass
