"""Light-Woven Volley (volley, 58 ticks, lands 22 to 34): one shot high up with a thread tied to the arrow, loosed at 8; then her free hand beats the cloth on, three times, and is pulled down for every row of arrows. The magic itself is VeilAMoves.loom"""
from va import *
DURATION = 58
FOES = [(-1.9, 9.2), (1.8, 8.0), (0.1, 11.0), (-0.5, 7.0)]
def beat(t): return sum(span(t, a, a + 1, a + 1.5, a + 4) for a in (12.5, 15.5, 18.5))
def more(t): p = span(t, 8, 9, 11, 18); return {"hair": (-12 * p, 0, 0), "locks": (0, 0, -5 * p), "veil": (-20 * p - 6 * beat(t), 0, 0), "skirt": (-5 * p, 0, 0), "sleeve": (-12 * p + 10 * beat(t), 0, 0)}
A_ = lambda l, f=.6: ("aim", f, 42, l)
pose, turns = act("veil_light_woven_volley", ((0, R, 0, 0), (3, ("aim", 0, 50), 0, 0), (7.5, ("aim", 1, 50), 1, 0), (8, ("aim", 1, 50), 1, 0), (9, ("aim", 1, 50, (60, 60, 0)), 0, 0), (12, A_((150, 30, 0), .8), 0, 0), (14, A_((118, 62, 0)), 0, 0), (15.5, A_((156, 20, 0)), 0, 0), (17, A_((118, 62, 0)), 0, 0), (18.5, A_((156, 20, 0)), 0, 0), (21, A_((74, 30, 0)), 0, 0),
                                                    (24, A_((140, 24, 0)), 0, 0), (27, A_((74, 30, 0)), 0, 0), (30, A_((140, 24, 0)), 0, 0), (33, A_((70, 30, 0)), 0, 0), (38, A_(FREE), 0, 0), (50, R, 0, 0), (58, R, 0, 0)), (8,), DURATION, more)
def effect(m, t): pass
