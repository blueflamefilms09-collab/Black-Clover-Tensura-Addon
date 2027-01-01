"""Moon in the Well (pull, 62 ticks, 22): a hand winds a crank that is not there, the bucket goes down; the hand draws the dark in at 22, winds the moon up, lets go at 43. The magic itself is HuntressMoves.well"""
from night import *
DURATION = 62
def more(t): p = span(t, 20, 23, 25, 32); return {"cape": (-10 * p, 0, 0), "hair": (-8 * p, 0, 0), "ear": (10 * p, 0, 0), "skirt": (-6 * p, 0, 0), "eclipse": (0, 0, 60 * smooth(t / 60))}
def crank(a): return ("palm", (82 + 22 * math.cos(a), 6 + 18 * math.sin(a), 0), (4, 0, 0))
OUT = ("palm", (112, 34, 0), (6, 0, 0)); IN = ("palm", (74, -30, 0), (0, 0, 0), ((20, 4, 0), (-18, 4, 0))); GO = ("palm", (120, 26, 0), (12, 0, 0))
pose, turns = act("huntress_moon_in_the_well", ((0, R, 0, 0), *((4 + 2 * i, crank(i * 1.6), 0, 0) for i in range(5)), (17, OUT, 0, 0), (22, IN, 0, 0), *((26 + 2 * i, crank(-i * 1.6), 0, 0) for i in range(6)), (42, crank(-8), 0, 0), (45, GO, 0, 0), (52, GO, 0, 0), (61, R, 0, 0), (62, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
