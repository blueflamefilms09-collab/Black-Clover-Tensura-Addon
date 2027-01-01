"""Pearl Rain (volley, 52 ticks, lands 18 to 32): she takes the string of pearls from her neck and throws it up high, then beckons the pearls down with an open palm. The magic itself is VeilAMoves.pearls"""
from va import *
DURATION = 52
FOES = [(-1.9, 9.0), (1.8, 7.8), (0.2, 10.8), (-0.6, 6.8)]
def HIDE(t): return ("pearls",) if 3 <= t <= 46 else ()      # they fly up with the string
def more(t): p = span(t, 5, 7, 9, 15); q = sum(span(t, a, a + 1, a + 1.3, a + 3) for a in (17, 20, 23, 26, 29, 31)); return {"sleeve": (-26 * p + 7 * q, 0, 0), "veil": (-12 * p, 0, 0), "hair": (-7 * p, 0, 0), "skirt": (-3 * p, 0, 0)}
pose, turns = act("veil_pearl_rain", ((0, R, 0, 0), (2.5, ("hand", (134, -24, 0), (14, -6, 0)), 0, 0), (4, ("hand", (30, 26, 0), (4, 6, 0), ((0, 3, 0), (-8, 3, 0))), 0, 0), (6.5, ("hand", (172, 16, 0), (-26, 0, 0), ((-8, 3, 0), (12, 3, 0))), 0, 0), (12, ("hand", (164, 20, 0), (-24, 0, 0), ((-6, 3, 0), (10, 3, 0))), 0, 0), (17, ("hand", (112, 26, 0), (-14, 0, 0)), 0, 0), (32, ("hand", (96, 24, 0), (-8, 0, 0)), 0, 0), (39, ("hand", (66, 10, 0), (0, 0, 0)), 0, 0), (47, R, 0, 0), (52, R, 0, 0)), (), DURATION, more)
def effect(m, t): pass
