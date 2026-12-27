"""THREE DROPS: the open left hand lifts the drops, the crossbow points the way; a click, and they are bolts. The water is MistwalkerMoves.threeDrops"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 40; FOES = [(-4., 10.5), (0., 12.), (4., 10.)]
AIM = lambda q: {**q.aim(nod=0), "turn": -24., "head": V(-6, 0, 24)}
def lift(left, nod=-8.): return lambda q: (lambda s: {**s, "left": V(*left), "head": V(nod, 0, -s["turn"])})(q.aim())
pose, turns = play(((0, None), (6, lift((124, 40, 0))), (9, lift((132, 40, 0), -10)), (11, lift((94, 26, 0), 2)), (18, lift((78, 26, 0), 2)), (31, None), (40, None)), DURATION, 11)
def effect(m, t): pass
