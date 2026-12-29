"""OPENING BOW: a deep curtsy with the closed fan before the breast; it opens rib by rib while the other arm goes back; then one wide sweep forward, and the pleated wind goes out. Fan and wind are FandanceMoves.bow"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dancer import *
DURATION = 32
B = dict(legs=((-34, 4, 0), (38, 6, 0)), lift=-.20)
BOW = stand((-.10, -.35, .94), ((-.25, .62, .74), (.0, .77, -.64)), (.80, -.42, -.52), ((.55, .20, -.75), (.4, .9, .5)), head=(-30, 0, 0), body=(-4, 0, 0), tail=(16, 0, 0), turn=-14, **B)
BACK = stand((-.86, .10, .45), ((-.75, .55, .30), (.35, .75, -.50)), (.70, -.50, -.60), ((.55, .10, -.75), (.4, .9, .5)), head=(-8, 0, 16), turn=-26, tail=(10, 0, -8), legs=((-26, 4, 0), (30, 6, 0)), lift=-.12)
SWEEP = stand((.30, .02, 1.), ((.62, .10, .75), (-.10, 1., -.10)), (.75, .10, -.66), ((.50, .62, -.55), (.6, .2, .75)), head=(0, 0, -14), turn=18, tail=(-14, 0, 10), legs=((30, 5, 0), (-28, 5, 0)), lift=-.06)
OUT = stand((.62, .12, .78), ((.80, .32, .45), (-.30, .95, -.10)), (.78, .16, -.60), ((.50, .66, -.50), (.6, .2, .75)), head=(4, 0, -20), turn=26, legs=((24, 5, 0), (-24, 5, 0)), lift=-.04)
pose, turns = play(((0, None), (3, BOW), (7, BOW), (8.6, BACK), (11, SWEEP, fast), (15, OUT), (20, OUT), (30, None), (32, None)), DURATION)
def HIDE(t): return ["weapon"] if 1 <= t <= 28 else []
def effect(m, t): pass
