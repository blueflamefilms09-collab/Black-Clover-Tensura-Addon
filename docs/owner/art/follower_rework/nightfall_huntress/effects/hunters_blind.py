"""Hunter's Blind (guard, 56 ticks, 14): one step back, a hand draws the twigs together, the hide springs; they lean out with the bow half drawn, and let it fall to leaves. The magic itself is HuntressMoves.blind"""
from night import *
DURATION = 56
def more(t): p = span(t, 13, 15, 17, 26); return {"cape": (8 * p, 0, 0), "hair": (8 * p, 0, 0), "ear": (-10 * span(t, 14, 18, 40, 48), 0, 0), "eclipse": (0, 0, 30 * smooth(t / 54))}
BACK = ("palm", (96, 34, 0), (6, 0, 0), ((26, 4, 0), (-22, 4, 0))); DRAW = ("palm", (120, -34, 0), (0, 0, 0), ((10, 4, 0), (-16, 4, 0)))
pose, turns = act("huntress_hunters_blind", ((0, R, 0, 0), (4, BACK, 0, 0), (9, DRAW, 0, 0), (14, BACK, 0, 0), (21, ("aim", 0, 0), 0, 0), (28, ("aim", .5, 0), .5, 1), (42, ("aim", .5, 0), .5, 1), (48, ("aim", 0, 0), 0, 0), (55, R, 0, 0), (56, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
