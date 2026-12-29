"""Moonlit Mending (heal, 92 ticks, lands at 30): a silver sewing box opens on her palm; she looks up as the lamp comes down, and while the great hands sew she follows every stitch with her own two fingers, small; when the thread is bitten off she lays the hand on her heart. The magic itself is VeilBMoves.mending"""
from vb import *
DURATION = 92
ALLIES = ((3.4, 0, 0.8), (-2.9, 0, 2.4), (2.6, 0, -3.0), (-3.6, 0, -1.4))
def more(t):
    b = math.sin(t * .22) * span(t, 8, 16, 60, 84); return {"veil": (6 * b, 0, 3 * b), "hair": (4 * b, 0, 3 * b), "pearls": (0, 0, 4 * b), "sleeve": (5 * b, 0, 0), "train": (4 * b, 0, 0)}
BOX = ("hand", (78, 6, 0), (16, -10, 0)); UP = ("hand", (84, 10, 0), (-26, 6, 0)); sew = lambda i: ("hand", (104 + 16 * (i % 2), 4 + 18 * (i % 2), 0), (-18 + 3 * i, 12, 0))
pose, turns = act("veil_moonlit_mending", ((0, R, 0, 0), (3.5, BOX, 0, 0), (9, BOX, 0, 0), (15, UP, 0, 0), (20, UP, 0, 0), *((24 + 4.7 * i, sew(i), 0, 0) for i in range(6)), (55, ("hand", (62, -34, 0), (8, 6, 0)), 0, 0), (74, ("hand", (62, -36, 0), (12, 8, 0)), 0, 0), (86, R, 0, 0), (92, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
