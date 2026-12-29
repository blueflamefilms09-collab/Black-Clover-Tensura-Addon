"""Snare with Silver Bells (hold, 58 ticks, 16): they go down on one knee and lay the thread, wait with a finger on it, pull it at 13.5, stand up and listen. The magic itself is HuntressMoves.snare"""
from night import *
DURATION = 58
def more(t): p = span(t, 13, 15, 17, 24); return {"cape": (14 * p, 0, 0), "hair": (10 * p, 0, 0), "ear": (-14 * span(t, 6, 9, 12, 14) + 8 * math.sin(t * .9) * span(t, 16, 18, 30, 44), 0, 0), "skirt": (8 * p, 0, 0), "eclipse": (0, 0, 30 * smooth(t / 56))}
LAY = ("palm", (46, 6, 0), (-14, 0, 0), ((26, 6, 0), (-22, 4, 0))); PULL = ("palm", (128, 24, 0), (10, 0, 0), ((14, 6, 0), (-14, 4, 0))); HEAR = ("palm", (138, -34, 0), (8, 18, 0))
pose, turns = act("huntress_snare_with_silver_bells", ((0, R, 0, 0), (4, LAY, 0, 0), (12, LAY, 0, 0), (15, PULL, 0, 0), (21, PULL, 0, 0), (28, HEAR, 0, 0), (44, HEAR, 0, 0), (57, R, 0, 0), (58, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
