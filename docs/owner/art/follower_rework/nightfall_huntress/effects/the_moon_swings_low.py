"""The Moon Swings Low (volley, 78 ticks, lands at 26 and 46): a hand beckons the chain down, swings back with it, sweeps through with the first arc, back with the second, and opens as the chain runs up. The magic itself is HuntressMoves.swing"""
from night import *
DURATION = 78
FOES = [(-1.6, 7.2), (1.4, 8.6), (0.2, 6.4), (-0.4, 9.8)]
def more(t): s = 0 if t < 16.5 or t > 56.5 else math.sin((t - 16.5) * math.pi / 20); return {"cape": (6 + 10 * abs(s), 0, 16 * s) if 6 < t < 68 else (0, 0, 0), "hair": (0, 0, 14 * s), "ear": (8 * abs(s), 0, 10 * s), "skirt": (0, 0, 8 * s), "eclipse": (0, 0, 24 * s)}
UP = ("palm", (158, 14, 0), (24, 0, 0)); BACK = ("palm", (118, 62, 0), (12, 30, 0), None, 14); OVER = ("palm", (78, -48, 0), (4, -22, 0), None, -16); OPEN = ("palm", (112, 30, 0), (20, 0, 0))
pose, turns = act("huntress_the_moon_swings_low", ((0, R, 0, 0), (6, UP, 0, 0), (9, UP, 0, 0), (16, BACK, 0, 0), (20, BACK, 0, 0), (28, OVER, 0, 0), (39, OVER, 0, 0), (47, BACK, 0, 0), (56, BACK, 0, 0), (63, OPEN, 0, 0), (68, OPEN, 0, 0), (77, R, 0, 0), (78, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
