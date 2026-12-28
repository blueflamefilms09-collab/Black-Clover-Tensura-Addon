"""FOG BANK: a deep breath with the head back, the left hand draws the scarf aside, and they breathe out, long and bent forward; then the hand smooths the fog like a sheet over a bed. The fog is MistwalkerMoves.fogBank"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ranger import *
DURATION = 62; LEGS = ((14, 6, 0), (-18, 6, 0))
OUT = lambda nod, l, lift=-.03: lambda q: q.hand(left=l, legs=LEGS, head=(nod, 0, 14), lift=lift)
pose, turns = play(((0, None), (3, OUT(14, (128, -8, 0), .02)), (5, OUT(-4, (100, 20, 0))), (12, OUT(-17, (84, 32, 0), -.05)), (18, OUT(-8, (80, -18, 0))), (26, OUT(-6, (62, 24, 0))), (40, None), (62, None)), DURATION)
def effect(m, t): pass
