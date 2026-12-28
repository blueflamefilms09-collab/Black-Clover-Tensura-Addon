"""THREE DROPS: a bow of the head, and the rain that lay on the hat runs to the brim and hangs there in three heavy drops; the head comes up slowly, the crossbow with it, the drops stay in the air; a click, and they are bolts. The water is MistwalkerMoves.threeDrops"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 40; FOES = [(-4., 10.5), (0., 12.), (4., 10.)]
BOW = lambda nod: lambda q: {**q.rest_(), "head": V(-nod, 0, 43), "lift": -.03}
AIM = lambda q: q.aim(pitch=0, nod=0)
pose, turns = play(((0, None), (3, BOW(27)), (6.5, BOW(30)), (10, AIM), (18, AIM), (31, None), (40, None)), DURATION, 11)
def effect(m, t): pass
