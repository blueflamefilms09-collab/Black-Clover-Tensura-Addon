"""Crown Mirage (buff, 60 ticks, lands at 18): she looks into her polished nails; the screen unfolds behind her; with one turn of the wrist she calls the painted ladies out, beats a slow dance step while they run, and beckons them back. The magic itself is VeilBMoves.mirage"""
from vb import *
DURATION = 60
ALLIES = ((3.4, 0, 0.8), (-2.9, 0, 2.4), (2.6, 0, -3.0), (-3.6, 0, -1.4))
def more(t):
    s = math.sin(t * .28) * span(t, 18, 24, 44, 54); p = span(t, 16, 19, 20, 30); return {"veil": (-8 * p + 5 * abs(s), 0, 6 * s), "hair": (-6 * p, 0, 5 * s), "sleeve": (-6 * p, 0, 5 * s), "train": (6 * p, 0, 5 * s), "pearls": (0, 0, 5 * s), "skirt": (-3 * p, 0, 3 * s)}
NAILS = ("hand", (104, -30, 0), (16, 14, 0)); step = lambda s: ("hand", (122, 26 + 14 * s, 0), (-8, 16 * s, 0), ((10 * s, 3, 0), (-10 * s, 3, 0)), 10 * s)
pose, turns = act("veil_crown_mirage", ((0, R, 0, 0), (3.5, NAILS, 0, 0), (8, NAILS, 0, 0), (13, ("hand", (60, 50, 0), (0, 20, 0)), 0, 0), (18, ("hand", (150, 40, 0), (-14, 0, 0), None, 6), 0, 0), (25, step(1), 0, 0), (32, step(-1), 0, 0), (39, step(1), 0, 0), (47, ("hand", (96, -10, 0), (4, 18, 0)), 0, 0), (52, ("hand", (60, -30, 0), (12, 0, 0)), 0, 0), (58, R, 0, 0), (60, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
