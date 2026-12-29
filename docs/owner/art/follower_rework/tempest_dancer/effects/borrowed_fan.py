"""BORROWED FAN: the fan stands on one raised finger and begins to turn; the hand gives it a flick and it is gone, edge first; the finger follows it, calls it back, and the hand takes it out of the air. The flying fan is FandanceMoves.borrowed"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dancer import *
DURATION = 40
UP = stand((-.30, .90, .42), None, (.86, -.30, .20), ((.55, .72, -.25), (.5, -.2, .8)), head=(16, 0, 12), turn=-8, legs=((10, 5, 0), (-10, 5, 0)), tail=(-6, 0, 8))
COCK = stand((-.84, .46, -.12), None, (.86, .05, .40), ((.55, .80, .10), (.3, -.2, .9)), head=(2, 0, 26), turn=-34, legs=((-18, 6, -8), (20, 6, 8)), lift=-.05, tail=(4, 0, -10))
FLICK = stand((.16, .06, 1.), None, (.80, .10, -.62), ((.50, .66, -.56), (.6, .2, .75)), head=(-2, 0, -12), turn=16, legs=((28, 5, 0), (-26, 5, 0)), lift=-.06, tail=(-14, 0, 12))
FOLLOW = stand((-.10, .20, 1.), None, (.84, .16, -.46), ((.50, .70, -.50), (.6, .2, .75)), head=(2, 0, -6), turn=6, legs=((20, 5, 0), (-18, 5, 0)), lift=-.03)
CALL = stand((-.66, .30, .72), None, (.84, .20, -.30), ((.50, .74, -.40), (.6, .2, .75)), head=(2, 0, 8), turn=-6, legs=((14, 5, 0), (-14, 5, 0)), lift=-.02)
TAKE = stand((-.86, .22, .46), ((-.40, .88, .20), (.35, -.05, .94)), (.86, .10, .10), ((.55, .82, -.10), (.4, -.2, .9)), head=(4, 0, 10), turn=-20, legs=((8, 6, 0), (-8, 6, 0)), lift=-.05, tail=(6, 0, -8))
pose, turns = play(((0, None), (3, UP), (7, UP), (8.6, COCK), (10.4, FLICK, fast), (15, FOLLOW), (21, CALL), (26.5, CALL), (28.5, TAKE, fast), (32, TAKE), (39, None), (40, None)), DURATION)
def HIDE(t): return ["weapon"] if 1 <= t <= 28 else []
def effect(m, t): pass
