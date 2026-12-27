"""FOG BANK: the crossbow sinks, the open left hand draws the fog across like a sheet over a bed. The fog is MistwalkerMoves.fogBank"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 62; LEGS = ((-8, 6, 0), (12, 6, 0)); LOW = (40, 16, 60)
pose, turns = play(((0, None), (5, lambda q: q.hand(LOW, (52, 74, 0), LEGS, (4, 0, 22), 14)), (14, lambda q: q.hand(LOW, (88, -26, 0), LEGS, (6, 0, -10), -20)), (22, lambda q: q.hand(LOW, (66, -10, 0), LEGS, (12, 0, -8), -12)), (36, None), (62, None)), DURATION)
def effect(m, t): pass
